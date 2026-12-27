package cn.bit101.android.data.repo

import cn.bit101.android.config.user.base.LoginStatus
import cn.bit101.android.data.BuildConfig
import cn.bit101.android.data.net.AppHttpClients
import cn.bit101.android.data.net.SchoolServiceSessionLock
import cn.bit101.android.data.net.WebViewCookieSync
import cn.bit101.android.data.repo.base.CampusCardRepo
import cn.bit101.android.data.repo.base.LoginRefreshResult
import cn.bit101.android.data.repo.base.LoginRepo
import cn.bit101.android.data.school.CampusCardLogic
import cn.bit101.android.data.school.CampusCardSnapshot
import cn.bit101.android.data.school.CampusServiceSessionPolicy
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import okhttp3.Request
import javax.inject.Inject
import javax.inject.Singleton

/**
 * [CampusCardRepo] 的实现：一卡通首页（`dkykt.info.bit.edu.cn`）抓取。
 *
 * ## 会话（2026-12-27 借鉴鸿蒙 `CampusCardService` 加固）
 *
 * 1. WebView cookie **只补缺、不覆盖** OkHttp jar 里已有的同名 cookie（防旧值顶掉新会话）；
 * 2. 跟随重定向 GET 首页（`SsoAwareCookieJar` 在 CAS 域自动补 CAS 总钥匙，正常情况一条链直接建立会话）；
 * 3. 确认最终 URL 落回 CAS 登录域（= CAS 会话失效）时，才调一次
 *    `loginRepo.refreshLogin(allowInteractive = false)` 静默续期：
 *    - 成功则带新 CAS cookie **重走完整跳转链再取一次**（只重试一次，防递归）；
 *    - 需短信/图形验证（`NEEDS_INTERACTIVE`）、冷却中（`COOLDOWN`）、无凭据或失败 → 如实返回未登录，
 *      交回 WebView 手动登录入口；**自动路径绝不触发短信**；
 * 4. 网络失败 / 非 2xx 一律报 `failed = true`（「重试」），**绝不当成未登录去撞密码重登**。
 *
 * 与图书馆共用 [SchoolServiceSessionLock]，防并发写共享 cookie jar。
 */
@Singleton
internal class DefaultCampusCardRepo @Inject constructor(
    private val loginStatus: LoginStatus,
    private val loginRepo: LoginRepo,
) : CampusCardRepo {

    // ⚠️ 首页地址统一在 [CampusCardLogic.HOME_URL] —— 它同时是「校园服务」页
    //    「登录一卡通」按钮的目标，两边必须是同一个字符串
    private val client = AppHttpClients.school(loginStatus.cookieManager)

    private data class HomeResponse(
        val httpCode: Int,
        val html: String,
        val finalUrl: String,
        val networkFailed: Boolean,
    )

    private fun getHome(): HomeResponse = runCatching {
        client.newCall(
            Request.Builder()
                .url(CampusCardLogic.HOME_URL)
                .header("Accept", "text/html,application/xhtml+xml")
                .build()
        ).execute().use { resp ->
            HomeResponse(
                httpCode = resp.code,
                html = resp.body?.string().orEmpty(),
                finalUrl = resp.request.url.toString(),
                networkFailed = false,
            )
        }
    }.getOrElse {
        if (it is CancellationException) throw it
        HomeResponse(httpCode = -1, html = "", finalUrl = CampusCardLogic.HOME_URL, networkFailed = true)
    }

    private fun toSnapshot(res: HomeResponse): CampusCardSnapshot {
        // HTTP 非 2xx（如 502 网关错误页）不是登录成功，也不是 CAS 未登录 → 报「获取失败，重试」
        if (res.networkFailed || res.httpCode !in 200..299) {
            return CampusCardSnapshot(emptyList(), res.html.take(1200), loggedIn = false, failed = true)
        }
        return CampusCardLogic.parse(res.html, res.finalUrl)
    }

    private suspend fun fetchLocked(): CampusCardSnapshot {
        WebViewCookieSync.fillMissing(loginStatus.cookieManager, listOf(CampusCardLogic.HOME_URL))

        val first = getHome()
        val snap = toSnapshot(first)
        if (BuildConfig.DEBUG) {
            android.util.Log.i(
                "CampusCardRepo",
                "finalUrl=${first.finalUrl} http=${first.httpCode} len=${first.html.length} " +
                    "loggedIn=${snap.loggedIn} failed=${snap.failed} entries=${snap.entries.size}",
            )
        }
        if (snap.loggedIn || snap.failed) return snap
        if (!CampusServiceSessionPolicy.isCardSessionInvalid(first.finalUrl)) return snap

        // 刚因需短信/图形验证停过手：本轮不再重复打密码登录（5 分钟短路）
        if (CampusServiceSessionPolicy.shouldSkipRenewForInteractive(
                SchoolServiceSessionLock.lastInteractiveStopMs,
                System.currentTimeMillis(),
            )
        ) return snap

        // 确认落回 CAS（会话失效）才尝试静默续期（内部有 LoginRetryPolicy 冷却与单锁去重；
        // backoffOnTransient=false：弱网瞬断不把全局教务身份登录也冷却 24h）
        val renew = runCatching {
            loginRepo.refreshLogin(allowInteractive = false, backoffOnTransient = false)
        }.getOrElse {
            if (it is CancellationException) throw it
            LoginRefreshResult.TRANSIENT
        }
        if (renew == LoginRefreshResult.NEEDS_INTERACTIVE) {
            SchoolServiceSessionLock.lastInteractiveStopMs = System.currentTimeMillis()
        }
        if (CampusServiceSessionPolicy.shouldRetryAfterRenew(renew)) {
            // 注意：loginSchool 会 replace 整个学校 cookie 域，这里重走 HOME_URL 完整 CAS 链拿新的一卡通 cookie
            return toSnapshot(getHome())
        }
        // 冷却中 / 需短信交互 / 失败：保持未登录，让页面给出手动 WebView 登录入口
        return snap
    }

    override suspend fun fetchSnapshot(): CampusCardSnapshot =
        withContext(Dispatchers.IO) {
            SchoolServiceSessionLock.mutex.withLock { fetchLocked() }
        }
}
