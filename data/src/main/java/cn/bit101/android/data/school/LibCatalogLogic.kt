package cn.bit101.android.data.school

import com.google.gson.JsonArray
import com.google.gson.JsonElement
import com.google.gson.JsonObject
import com.google.gson.JsonParser
import com.google.gson.JsonPrimitive

/**
 * 图书馆「馆藏找书」纯逻辑（LSP 检索后端 `libsearch.bit.edu.cn/find/...`，无 Android 依赖）。
 *
 * 接口契约（2026-12-27 实测）：
 * - `GET  /find/unify/getUnifyReruestBody?searchType=<code>&keyword=<kw>&matchType=01` → 检索参数模板 JSON 对象
 * - `POST /find/unify/search`（JSON body = 模板 + `groupCode=800305` + page/rows）→ `{success:true, data:{numFound, searchResult:[...]}}`
 * - `POST /find/physical/groupitems`（JSON body `{recordId, groupCode}`）→ `{success:true, data:[册次...]}`
 *
 * 注意：以上接口是公开书目查询，不需要学校登录态，也不产生任何借阅/预约写操作。
 */
object LibCatalogLogic {

    const val GROUP_CODE = "800305"
    const val BASE = "https://libsearch.bit.edu.cn"
    const val MAX_KEYWORD_LEN = 80

    /** 检索字段选项（code 传给 `getUnifyReruestBody` 的 `searchType`）。 */
    val FIELDS = listOf(
        "02" to "题名",
        "03" to "作者",
        "04" to "ISBN",
        "08" to "索书号",
    )

    data class BookSummary(
        val recordId: Long,
        val title: String,
        val author: String,
        val publisher: String,
        val publishYear: String,
        val isbn: String,
        val callNo: String,
        val physicalCount: Int,
        val onShelfCount: Int?,
        val docName: String,
    )

    data class SearchResult(
        val numFound: Int,
        val books: List<BookSummary>,
    )

    data class CopyItem(
        val itemId: Long,
        val callNo: String,
        val locationName: String,
        val curLocationName: String,
        val processType: String,
        val locationId: Long?,
        val curLocationId: Long?,
    ) {
        /** 真在书架上：processType 为「在架」且当前位置与馆藏位置一致（排除委托到服务台待取）。 */
        val onOriginalShelf: Boolean
            get() = processType == "在架" && sameLocation

        private val sameLocation: Boolean
            get() = if (locationId != null && curLocationId != null) {
                locationId == curLocationId
            } else {
                locationName == curLocationName
            }

        /** 册次状态文案（不把服务台待取的标成「在架可取」）。 */
        val statusLabel: String
            get() {
                val base = processType.ifBlank { "未知状态" }
                return if (!sameLocation && curLocationName.isNotBlank()) {
                    "$base，当前在：$curLocationName"
                } else {
                    base
                }
            }
    }

    fun isValidKeyword(raw: String): Boolean {
        val t = raw.trim()
        return t.isNotEmpty() && t.length <= MAX_KEYWORD_LEN && t.none { it.isISOControl() }
    }

    fun buildSearchBody(templateJson: String, rows: Int = 15): String? = runCatching {
        val obj = JsonParser.parseString(templateJson).takeIf { it.isJsonObject }?.asJsonObject ?: return null
        obj.addProperty("groupCode", GROUP_CODE)
        obj.addProperty("page", 1)
        obj.addProperty("rows", rows)
        obj.toString()
    }.getOrNull()

    /** 解析书目检索响应；`success!=true` 或结构非法返回 null（绝不把失败当 0 本）。 */
    fun parseSearchResponse(json: String): SearchResult? = runCatching {
        val root = JsonParser.parseString(json).asJsonObjectOrNull() ?: return null
        if (root.bool("success") != true) return null
        val data = root.obj("data") ?: return null
        val numFound = data.intOrNull("numFound") ?: return null
        val arr = data.arr("searchResult") ?: return null

        val books = mutableListOf<BookSummary>()
        for (el in arr) {
            val o = el.asJsonObjectOrNull() ?: continue
            val recordId = o.longOrNull("recordId") ?: continue
            if (recordId <= 0L) continue
            val callNoOne = o.str("callNoOne")
            val callNoArr = o.arr("callNo")?.let { a ->
                (0 until a.size()).firstNotNullOfOrNull { i -> a.get(i).strValue().takeIf { s -> s.isNotBlank() } }
            }.orEmpty()
            val isbn = o.str("isbn").ifBlank {
                o.arr("isbns")?.let { a -> if (a.size() > 0) a.get(0).strValue() else "" }.orEmpty()
            }
            books.add(
                BookSummary(
                    recordId = recordId,
                    title = o.str("title").ifBlank { "（无题名）" },
                    author = o.str("author"),
                    publisher = o.str("publisher"),
                    publishYear = o.str("publishYear"),
                    isbn = isbn,
                    callNo = callNoOne.ifBlank { callNoArr },
                    physicalCount = o.intOrNull("physicalCount") ?: 0,
                    onShelfCount = o.intOrNull("onShelfCountI"),
                    docName = o.str("docName").ifBlank { "图书" },
                )
            )
        }
        SearchResult(numFound = numFound, books = books)
    }.getOrNull()

    /** 服务端明确拒绝（如缺 Referer 返回 `系统访问中断，请稍后再试！`）时提取安全的短错误文案。 */
    fun serverErrorMessage(json: String): String? = runCatching {
        val root = JsonParser.parseString(json).asJsonObjectOrNull() ?: return null
        val msg = root.str("message")
        msg.takeIf { it.isNotBlank() && it.length <= 60 && it.none { c -> c.isISOControl() } }
    }.getOrNull()

    /** 解析单册明细响应；失败返回 null，空列表只表示接口明确返回空数组。 */
    fun parseItemsResponse(json: String): List<CopyItem>? = runCatching {
        val root = JsonParser.parseString(json).asJsonObjectOrNull() ?: return null
        if (root.bool("success") != true) return null
        val data = root.get("data")
        val arr: JsonArray = (when {
            data == null || data.isJsonNull -> null
            data.isJsonArray -> data.asJsonArray
            data.isJsonObject -> data.asJsonObject.arr("list")
            else -> null
        } ?: return null)

        val out = mutableListOf<CopyItem>()
        for (el in arr) {
            val o = el.asJsonObjectOrNull() ?: continue
            val locName = o.str("locationName")
            out.add(
                CopyItem(
                    itemId = o.longOrNull("itemId") ?: 0L,
                    callNo = o.str("callNo"),
                    locationName = locName,
                    curLocationName = o.str("curLocationName").ifBlank { locName },
                    processType = o.str("processType"),
                    locationId = o.longOrNull("locationId"),
                    curLocationId = o.longOrNull("curLocationId"),
                )
            )
        }
        out
    }.getOrNull()

    // ── 小工具（沿用 LibBorrowLogic 的安全空值语义）──
    private fun JsonObject.obj(name: String): JsonObject? = get(name)?.takeIf { it.isJsonObject }?.asJsonObject
    private fun JsonObject.arr(name: String): JsonArray? = get(name)?.takeIf { it.isJsonArray }?.asJsonArray
    private fun JsonObject.bool(name: String): Boolean? = (get(name) as? JsonPrimitive)?.let { runCatching { it.asBoolean }.getOrNull() }
    private fun JsonObject.str(name: String): String = (get(name) as? JsonPrimitive)?.let { runCatching { it.asString }.getOrNull() }.orEmpty().let { if (it == "null") "" else it }
    private fun JsonObject.intOrNull(name: String): Int? = (get(name) as? JsonPrimitive)?.takeIf { !it.isJsonNull }?.let { runCatching { it.asInt }.getOrNull() }
    private fun JsonObject.longOrNull(name: String): Long? = (get(name) as? JsonPrimitive)?.takeIf { !it.isJsonNull }?.let { runCatching { it.asLong }.getOrNull() }
    private fun JsonElement?.strValue(): String = (this as? JsonPrimitive)?.let { runCatching { it.asString }.getOrNull() }.orEmpty()
    private fun String.asJsonObjectOrNull(): JsonObject? = runCatching { JsonParser.parseString(this) }.getOrNull()?.takeIf { it.isJsonObject }?.asJsonObject
    private fun JsonElement.asJsonObjectOrNull(): JsonObject? = if (isJsonObject) asJsonObject else null
}
