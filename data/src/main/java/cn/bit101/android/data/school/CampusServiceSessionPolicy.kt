package cn.bit101.android.data.school

import cn.bit101.android.data.repo.base.LoginRefreshResult
import cn.bit101.api.model.common.SchoolDomains
import java.net.URI

/**
 * 一卡通/图书馆会话判定的纯策略（无 Android 框架依赖，JVM 单测可跑）。
 *
 * 借鉴鸿蒙 `LibBorrowService` / `AutoReloginLogic` 的核心纪律：
 * - **302 / HTML 登录页** = 会话失效（不是「响应无法识别」或「门户改版」）；
 * - **网络异常 / 5xx** = 临时错误，**绝不据此触发学校密码重登**（防空耗 CAS 撞风控）；
 * - 只有 `LoginRefreshResult.SUCCESS` 才值得重试原请求。
 */
object CampusServiceSessionPolicy {

    enum class SessionState {
        LOGGED_IN,
        LOGGED_OUT,
        /** 网络异常或非 2xx（非 3xx）——不是会话失效，绝不据此触发密码重登。 */
        TRANSIENT_ERROR,
        /** 非 HTML 且 JSON 结构无法识别 —— 疑似门户改版，如实报失败。 */
        UNRECOGNIZED,
    }

    fun classifyUserInfo(httpCode: Int?, body: String?, location: String? = null): SessionState {
        if (httpCode == null) return SessionState.TRANSIENT_ERROR
        if (httpCode in 300..399) {
            return if (isPortalSessionRedirect(location)) SessionState.LOGGED_OUT else SessionState.UNRECOGNIZED
        }
        if (httpCode !in 200..299) return SessionState.TRANSIENT_ERROR
        return when (LibBorrowLogic.isLoggedIn(body.orEmpty())) {
            true -> SessionState.LOGGED_IN
            false -> SessionState.LOGGED_OUT
            null -> if (isHtml(body)) SessionState.LOGGED_OUT else SessionState.UNRECOGNIZED
        }
    }

    /**
     * 判断 3xx 的 `Location` 是否属于登录跳转：
     * - 无 Location 或 `/login` 这类相对登录路径 → true（门户 XHR 302 常不带 Location）；
     * - CAS 域（`login.bit.edu.cn` / `sso.bit.edu.cn`）→ true；
     * - 学校其它域仅当路径含 login/cas/sso 时才算（排除 `/maintenance` 这类普通页面跳转）；
     * - 外域、`javascript:` 等非 http(s) 地址一律 false —— 绝不因它触发密码重登。
     */
    fun isPortalSessionRedirect(location: String?): Boolean {
        if (location.isNullOrBlank()) return true
        val raw = location.trim()
        val uri = runCatching { URI(raw) }.getOrNull() ?: return false
        if (uri.scheme != null && !uri.scheme.equals("http", true) && !uri.scheme.equals("https", true)) {
            return false
        }
        val path = uri.rawPath.orEmpty().lowercase()
        val looksLikeLogin = path.contains("login") || path.contains("cas") || path.contains("sso")
        val host = uri.host ?: return raw.startsWith("/") && looksLikeLogin
        return if (SchoolDomains.isSsoDomain(host)) true else SchoolDomains.isSchoolDomain(host) && looksLikeLogin
    }

    private fun isHtml(body: String?): Boolean =
        body?.trimStart()?.startsWith("<") == true

    /** 一卡通请求跟随重定向后，最终 URL 是否落在 CAS 登录域（sso / login 两个域都算）。 */
    fun isCardSessionInvalid(finalUrl: String): Boolean {
        val host = runCatching { URI(finalUrl).host }.getOrNull()
        return SchoolDomains.isSsoDomain(host)
    }

    /** 只有静默续期明确成功才值得重试原请求。 */
    fun shouldRetryAfterRenew(result: LoginRefreshResult): Boolean =
        result == LoginRefreshResult.SUCCESS

    const val INTERACTIVE_SKIP_MS: Long = 5 * 60 * 1000L

    /**
     * 刚因需用户交互（短信/图形验证）停手后，短时间内其它子系统不再重复打密码登录。
     * （`NEEDS_INTERACTIVE` 不进 `identityRetryAt` 冷却，若不加这道闸，同一次页面刷新里
     * 卡、当前借阅、历史借阅会接连发好几次密码登录。）
     */
    fun shouldSkipRenewForInteractive(lastInteractiveMs: Long, nowMs: Long, backoffMs: Long = INTERACTIVE_SKIP_MS): Boolean {
        if (lastInteractiveMs <= 0L) return false
        return nowMs < lastInteractiveMs || nowMs - lastInteractiveMs < backoffMs
    }
}
