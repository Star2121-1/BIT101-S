package cn.bit101.android.data.repo

import android.util.Log
import cn.bit101.android.config.user.base.LoginStatus
import cn.bit101.android.data.BuildConfig
import cn.bit101.android.data.net.AppHttpClients
import cn.bit101.android.data.net.SchoolCookieStore
import cn.bit101.android.data.net.SchoolServiceSessionLock
import cn.bit101.android.data.net.WebViewCookieSync
import cn.bit101.android.data.repo.base.LibBorrowRepo
import cn.bit101.android.data.repo.base.LoginRefreshResult
import cn.bit101.android.data.repo.base.LoginRepo
import cn.bit101.android.data.school.CampusServiceSessionPolicy
import cn.bit101.android.data.school.CampusServiceSessionPolicy.SessionState
import cn.bit101.android.data.school.LibBorrowFetchEngine
import cn.bit101.android.data.school.LibBorrowLogic
import cn.bit101.android.data.school.LibBorrowResult
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import javax.inject.Inject
import javax.inject.Singleton

/**
 * [LibBorrowRepo] 的实现：抓图书馆「我的借阅」（2026-12-27 借鉴鸿蒙 `LibBorrowService` 加固）。
 *
 * 会话恢复状态机（bootstrap 优先、静默续期至多一次、预算硬上限）收敛在纯类
 * [LibBorrowFetchEngine] 中（JVM 单测覆盖各分支与有界终止），本类只负责 OkHttp I/O、
 * cookie 同步与串行锁。
 */
@Singleton
internal class DefaultLibBorrowRepo @Inject constructor(
    private val loginStatus: LoginStatus,
    private val loginRepo: LoginRepo,
) : LibBorrowRepo {

    private companion object {
        const val TAG = "LibBorrowRepo"

        /** 门户部署版本号的兜底值（仅缓存失效参数，不影响数据正确性）。 */
        const val FALLBACK_SVERSION = "20260928388"
    }

    /** 跟随重定向：只用于走完整 CAS 登录链建立会话、抓页面取 `sversion`。 */
    private val chainClient = AppHttpClients.school(loginStatus.cookieManager)

    /** 不跟随重定向：判登录态 / 取数据时必须看得见 302，不能悄悄跟去 HTML 登录页。 */
    private val apiClient = AppHttpClients.school(loginStatus.cookieManager, followRedirects = false)

    private data class Resp(val code: Int, val body: String, val location: String?)

    private fun get(url: String, client: OkHttpClient, xhr: Boolean = true): Resp? =
        runCatching {
            val builder = Request.Builder()
                .url(url)
                .header("Accept", if (xhr) "*/*" else "text/html,application/xhtml+xml")
            if (xhr) builder.header("X-Requested-With", "XMLHttpRequest")
            client.newCall(builder.build()).execute().use { resp ->
                Resp(
                    code = resp.code,
                    body = if (resp.code in 200..299) resp.body?.string().orEmpty() else "",
                    location = resp.header("Location"),
                )
            }
        }.onFailure {
            // ⚠️ URL 可能带会话参数，异常可能含门户回显的学号 ⇒ 都过脱敏（release 也执行）
            Log.w(TAG, "GET ${PiiRedact.mask(url)} 失败: ${it.message?.let(PiiRedact::mask)}")
        }.getOrNull()

    private fun checkUserInfo(): SessionState {
        val resp = get(LibBorrowLogic.USER_INFO_URL, apiClient) ?: return SessionState.TRANSIENT_ERROR
        return CampusServiceSessionPolicy.classifyUserInfo(resp.code, resp.body, resp.location)
    }

    /**
     * 用 jar 里已有的 CAS 域 cookie 静默走一次 `LOGIN_URL` 302 链建立图书馆会话。
     * 返回 true 只表示链走完了；是否真登录由状态机重查 `user-info` 再判。
     */
    private fun bootstrapFromSso(): Boolean {
        val seeded = runCatching {
            SchoolCookieStore.ssoSnapshot(loginStatus.cookieManager.cookieStore).isNotEmpty()
        }.getOrDefault(false)
        if (!seeded) return false

        val resp = get(LibBorrowLogic.LOGIN_URL, chainClient, xhr = false) ?: return false
        Log.i(TAG, "lib bootstrap sso http=${resp.code}")
        return true
    }

    private suspend fun renewSilently(): LoginRefreshResult? {
        // 需交互停手后 5 分钟内不重复打密码登录（同锁内读写）
        if (CampusServiceSessionPolicy.shouldSkipRenewForInteractive(
                SchoolServiceSessionLock.lastInteractiveStopMs,
                System.currentTimeMillis(),
            )
        ) return null

        val result = runCatching {
            // backoffOnTransient=false：弱网瞬断不写全局 24h 身份冷却，避免误伤教务/课表登录
            loginRepo.refreshLogin(allowInteractive = false, backoffOnTransient = false)
        }.getOrElse {
            if (it is CancellationException) throw it
            LoginRefreshResult.TRANSIENT
        }
        if (result == LoginRefreshResult.NEEDS_INTERACTIVE) {
            SchoolServiceSessionLock.lastInteractiveStopMs = System.currentTimeMillis()
        }
        return result
    }

    private val engine = LibBorrowFetchEngine(
        checkUserInfo = ::checkUserInfo,
        bootstrapFromSso = ::bootstrapFromSso,
        renewSilently = ::renewSilently,
        fetchSversion = {
            get(LibBorrowLogic.PAGE_URL, chainClient)
                ?.let { if (it.code in 200..299) LibBorrowLogic.parseSversion(it.body) else null }
                ?: FALLBACK_SVERSION
        },
        fetchData = { appId, sversion ->
            val r = get(LibBorrowLogic.dataUrl(appId, sversion), apiClient)
            if (r == null) LibBorrowFetchEngine.DataReply(code = -1, body = "")
            else LibBorrowFetchEngine.DataReply(code = r.code, body = r.body, location = r.location)
        },
        parseRecords = { body ->
            LibBorrowLogic.parseRecords(body).also { records ->
                if (BuildConfig.DEBUG && records != null) {
                    Log.i(TAG, "parseRecords 共 ${records.size} 条")
                }
            }
        },
    )

    override suspend fun fetchCurrent(): LibBorrowResult = fetchLocked(LibBorrowLogic.APP_ID_CURRENT)

    override suspend fun fetchHistory(): LibBorrowResult = fetchLocked(LibBorrowLogic.APP_ID_HISTORY)

    private suspend fun fetchLocked(appId: String): LibBorrowResult = withContext(Dispatchers.IO) {
        SchoolServiceSessionLock.mutex.withLock {
            WebViewCookieSync.fillMissing(
                loginStatus.cookieManager,
                listOf(LibBorrowLogic.PAGE_URL, LibBorrowLogic.LOGIN_URL),
            )
            engine.fetch(appId)
        }
    }
}
