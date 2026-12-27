package cn.bit101.android.data.repo

import cn.bit101.android.data.net.AppHttpClients
import cn.bit101.android.data.school.LibCatalogLogic
import com.google.gson.Gson
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.IOException
import java.net.URLEncoder
import java.util.concurrent.ConcurrentHashMap
import javax.inject.Inject
import javax.inject.Singleton

/**
 * 图书馆「馆藏找书」数据层：直连 LSP 公开书目检索接口（`libsearch.bit.edu.cn/find/...`）。
 *
 * 使用**不带 cookie 的 `plain` 客户端**（接口实测公开免登录，不带学校会话 cookie 最干净，
 * 也不会与卡/馆会话自愈争抢共享 cookie jar）。所有请求均为只读检索，绝无预约/续借写操作。
 */
@Singleton
class DefaultLibCatalogRepo @Inject constructor() {

    private val client = AppHttpClients.plain(connectSec = 10, readSec = 15)
    private val jsonMedia = "application/json;charset=UTF-8".toMediaType()
    private val gson = Gson()

    /** 单册明细会话内缓存：展开/收起同一本书不重复打接口；进程退出自然失效，不跨会话存陈旧库存。 */
    private val copiesCache = ConcurrentHashMap<Long, List<LibCatalogLogic.CopyItem>>()

    suspend fun search(keyword: String, fieldCode: String = "02"): LibCatalogLogic.SearchResult = withContext(Dispatchers.IO) {
        if (!LibCatalogLogic.isValidKeyword(keyword)) throw IOException("关键词无效（请控制在 $LibCatalogLogic.MAX_KEYWORD_LEN 字以内且不含换行）")

        val tplUrl = buildString {
            append(LibCatalogLogic.BASE).append("/find/unify/getUnifyReruestBody")
            append("?searchType=").append(URLEncoder.encode(fieldCode, "UTF-8"))
            append("&keyword=").append(URLEncoder.encode(keyword.trim(), "UTF-8"))
            append("&matchType=01")
        }
        val tplJson = getString(tplUrl)
        val bodyJson = LibCatalogLogic.buildSearchBody(tplJson)
            ?: throw IOException("无法构造检索请求（模板解析失败）")

        val postReq = Request.Builder()
            .url("${LibCatalogLogic.BASE}/find/unify/search")
            .header("Content-Type", "application/json;charset=UTF-8")
            .header("Accept", "application/json")
            .header("Origin", LibCatalogLogic.BASE)
            .header("Referer", "${LibCatalogLogic.BASE}/")
            .post(bodyJson.toRequestBody(jsonMedia))
            .build()
        val respJson = client.newCall(postReq).execute().use { r ->
            if (r.code !in 200..299) throw IOException("书目服务返回 HTTP ${r.code}")
            r.body?.string().orEmpty()
        }
        LibCatalogLogic.parseSearchResponse(respJson)
            ?: throw IOException(LibCatalogLogic.serverErrorMessage(respJson) ?: "书目检索响应无法识别")
    }

    suspend fun fetchCopies(recordId: Long): List<LibCatalogLogic.CopyItem> = withContext(Dispatchers.IO) {
        copiesCache[recordId]?.let { return@withContext it }

        val bodyJson = gson.toJson(mapOf("recordId" to recordId, "groupCode" to LibCatalogLogic.GROUP_CODE))
        val req = Request.Builder()
            .url("${LibCatalogLogic.BASE}/find/physical/groupitems")
            .header("Content-Type", "application/json;charset=UTF-8")
            .header("Accept", "application/json")
            .header("Origin", LibCatalogLogic.BASE)
            .header("Referer", "${LibCatalogLogic.BASE}/")
            .post(bodyJson.toRequestBody(jsonMedia))
            .build()
        val respJson = client.newCall(req).execute().use { r ->
            if (r.code !in 200..299) throw IOException("馆藏明细返回 HTTP ${r.code}")
            r.body?.string().orEmpty()
        }
        val list = LibCatalogLogic.parseItemsResponse(respJson)
            ?: throw IOException(LibCatalogLogic.serverErrorMessage(respJson) ?: "馆藏明细响应无法识别")
        copiesCache[recordId] = list
        list
    }

    private fun getString(url: String): String {
        val req = Request.Builder()
            .url(url)
            .header("Accept", "application/json")
            .header("Referer", "${LibCatalogLogic.BASE}/")
            .get()
            .build()
        return client.newCall(req).execute().use { r ->
            if (r.code !in 200..299) throw IOException("检索模板接口返回 HTTP ${r.code}")
            r.body?.string().orEmpty()
        }
    }
}
