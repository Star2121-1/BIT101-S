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
import cn.bit101.android.data.school.LibBorrowLogic
import cn.bit101.android.data.school.LibBorrowResult
import cn.bit101.android.data.school.CampusServiceSessionPolicy
import cn.bit101.android.data.school.CampusServiceSessionPolicy.SessionState
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import okhttp3.Request
import javax.inject.Inject
import javax.inject.Singleton

/**
 * [LibBorrowRepo] 的实现：抓图书馆「我的借阅」（2026-12-27 借鉴鸿蒙 `LibBorrowService` 加固）。
 *
 * ## 一次抓取的顺序
 * 1. WebView cookie **只补缺、不覆盖** OkHttp jar（防旧 WebView 值顶掉新会话）；
 * 2. `GET /engine2/header/user-info` 判登录态（**关闭重定向**）：
 *    - uid 非空 → 已登录；
 *    - `uid` 空、302 或 200 返回 HTML 登录页 → 会话失效：先用 CAS 总钥匙走一次
 *      [LibBorrowLogic.LOGIN_URL] 完整 CAS 链（`bootstrapFromSso`）再重判 `user-info`；
 *    - 仍 `uid` 空才考虑一次静默续期（`refreshLogin(false)`，绝不自动发短信），成功则完整重试一次；
 *    - 网络异常 / 5xx / 非 HTML 的未知 JSON → 如实报失败，**绝不触发密码重登，绝不显示 0 本**；
 * 3. 抓借阅页取 `sversion`（门户缓存失效参数；取不到用兜底值）；
 * 4. 请求 `/application/<appId>/data`（**关闭重定向**）：
 *    - 302 → 会话失效，有限次重走 bootstrap 或续期；
 *    - 200 解析失败时先复查一次 `user-info` 确认会话是否掉了，只有会话还在才报「门户可能已改版」。
 *
 * 与一卡通共用 [SchoolServiceSessionLock]：当前在借 / 历史借阅并发调用进来也会串行执行，
 * 后者直接命中前者刚建好的会话，不再同时改共享 cookie jar。
 */
@Singleton
internal class DefaultLibBorrowRepo @Inject constructor(
    private val loginStatus: LoginStatus,
    private val loginRepo: LoginRepo,
) : LibBorrowRepo {

    private companion object {
        const val TAG = "LibBorrowRepo"

        /**
         * 门户部署版本号的**兜底值**：正常路径从借阅页里现取，
         * 只有页面抓取失败时才用它（它只是缓存失效参数，不影响数据正确性）。
         */
        const val FALLBACK_SVERSION = "20260928388"

        /** 单次 fetch 内部最大重走会话链次数（bootstrap 重试 + 续期重试），硬上限防递归。 */
        const val MAX_DEPTH = 3
    }

    /** 跟随重定向：只用于走完整 CAS 登录链建立会话、抓页面取 `sversion`。 */
    private val chainClient = AppHttpClients.school(loginStatus.cookieManager)

    /** 不跟随重定向：判登录态 / 取数据时必须看得见 302，不能悄悄跟去 HTML 登录页。 */
    private val apiClient = AppHttpClients.school(loginStatus.cookieManager, followRedirects = false)

    private data class Resp(val code: Int, val body: String)

    private fun get(url: String, client: okhttp3.OkHttpClient, xhr: Boolean = true): Resp? =
        runCatching {
            val builder = Request.Builder()
                .url(url)
                .header("Accept", if (xhr) "*/*" else "text/html,application/xhtml+xml")
            if (xhr) builder.header("X-Requested-With", "XMLHttpRequest")
            client.newCall(builder.build()).execute().use { resp ->
                Resp(resp.code, if (resp.code in 200..299) resp.body?.string().orEmpty() else "")
            }
        }.onFailure {
            // ⚠️ URL 可能带会话参数，异常可能含门户回显的学号 ⇒ 都过脱敏（release 也执行）
            Log.w(TAG, "GET ${PiiRedact.mask(url)} 失败: ${it.message?.let(PiiRedact::mask)}")
        }.getOrNull()

    private fun checkUserInfo(): SessionState {
        val resp = get(LibBorrowLogic.USER_INFO_URL, apiClient) ?: return SessionState.TRANSIENT_ERROR
        return CampusServiceSessionPolicy.classifyUserInfo(resp.code, resp.body)
    }

    /**
     * 用 jar 里已有的 CAS 域 cookie 静默走一次 `LOGIN_URL` 302 链建立图书馆会话。
     * 返回 true 只表示链走完了；**是否真登录必须重查 `user-info` 再判**。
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
            loginRepo.refreshLogin(allowInteractive = false)
        }.getOrElse {
            if (it is CancellationException) throw it
            LoginRefreshResult.TRANSIENT
        }
        if (result == LoginRefreshResult.NEEDS_INTERACTIVE) {
            SchoolServiceSessionLock.lastInteractiveStopMs = System.currentTimeMillis()
        }
        return result
    }

    override suspend fun fetchCurrent(): LibBorrowResult = fetchLockedOuter(LibBorrowLogic.APP_ID_CURRENT)

    override suspend fun fetchHistory(): LibBorrowResult = fetchLockedOuter(LibBorrowLogic.APP_ID_HISTORY)

    private suspend fun fetchLockedOuter(appId: String): LibBorrowResult = withContext(Dispatchers.IO) {
        SchoolServiceSessionLock.mutex.withLock {
            fetchInner(appId, allowRenew = true, allowBootstrap = true, depth = 0)
        }
    }

    private suspend fun fetchInner(
        appId: String,
        allowRenew: Boolean,
        allowBootstrap: Boolean,
        depth: Int,
    ): LibBorrowResult {
        if (depth == 0) {
            WebViewCookieSync.fillMissing(
                loginStatus.cookieManager,
                listOf(LibBorrowLogic.PAGE_URL, LibBorrowLogic.LOGIN_URL),
            )
        }
        if (depth >= MAX_DEPTH) return LibBorrowResult.LoggedOut

        var loginState = checkUserInfo()
        if (loginState == SessionState.LOGGED_OUT && allowBootstrap && bootstrapFromSso()) {
            loginState = checkUserInfo()
        }

        when (loginState) {
            SessionState.TRANSIENT_ERROR -> return LibBorrowResult.Failed("会话检查请求失败")
            SessionState.UNRECOGNIZED -> return LibBorrowResult.Failed("会话响应无法识别")
            SessionState.LOGGED_OUT -> {
                if (!allowRenew) {
                    Log.i(TAG, "lib loggedOut (uid empty after bootstrap) appId=$appId")
                    return LibBorrowResult.LoggedOut
                }
                val renew = renewSilently()
                if (renew != null && CampusServiceSessionPolicy.shouldRetryAfterRenew(renew)) {
                    return fetchInner(appId, allowRenew = false, allowBootstrap = true, depth = depth + 1)
                }
                Log.i(TAG, "lib loggedOut (renew=$renew) appId=$appId")
                return LibBorrowResult.LoggedOut
            }
            SessionState.LOGGED_IN -> Unit
        }

        val sversion = get(LibBorrowLogic.PAGE_URL, chainClient)
            ?.let { if (it.code in 200..299) LibBorrowLogic.parseSversion(it.body) else null }
            ?: FALLBACK_SVERSION

        val dataUrl = LibBorrowLogic.dataUrl(appId, sversion)
        val dataResp = get(dataUrl, apiClient)
            ?: return LibBorrowResult.Failed("借阅接口请求失败")

        // 302 = 会话失效（不跟随，因此看得见）；302 后重走 bootstrap / 续期（受 depth 上限保护）
        if (dataResp.code in 300..399) {
            if (depth + 1 < MAX_DEPTH) {
                return fetchInner(appId, allowRenew = allowRenew, allowBootstrap = true, depth = depth + 1)
            }
            return LibBorrowResult.LoggedOut
        }
        if (dataResp.code !in 200..299) {
            return LibBorrowResult.Failed("借阅接口请求失败（HTTP ${dataResp.code}）")
        }

        val records = LibBorrowLogic.parseRecords(dataResp.body)
        if (records != null) {
            if (BuildConfig.DEBUG) {
                Log.i(TAG, "appId=$appId sversion=$sversion 共 ${records.size} 条")
            }
            return LibBorrowResult.Ok(records)
        }

        // 解析失败先复查会话：可能是中途掉线返回了 JSON 形式的未登录或异常，不能直接赖「门户改版」
        if (checkUserInfo() == SessionState.LOGGED_OUT) {
            if (depth + 1 < MAX_DEPTH) {
                return fetchInner(appId, allowRenew = allowRenew, allowBootstrap = true, depth = depth + 1)
            }
            return LibBorrowResult.LoggedOut
        }
        return LibBorrowResult.Failed("借阅响应无法识别（门户可能已改版）")
    }
}
