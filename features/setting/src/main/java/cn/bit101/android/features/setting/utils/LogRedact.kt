package cn.bit101.android.features.setting.utils

/**
 * 日志导出前的 PII/凭据脱敏（2026-11-16 安全审查）。
 *
 * LogExporter 导出本应用 uid 的全部 logcat 并经系统分享发给任意接收方 —— 应用自身日志
 * 大多已脱敏，但第三方库 / 系统组件打印的 URL、token 可能带凭据。导出前统一过一遍。
 *
 * 与 data 层 PiiRedact 规则对齐并扩充 logcat 常见形态：
 * - 10 位学号 / 11 位手机号
 * - Bearer / JWT（eyJ 开头的三段式）/ ticket=ST / code / token / password 参数
 * - Cookie / Set-Cookie 整段值
 */
internal object LogRedact {
    private val STUDENT_ID = Regex("""\b(\d{10})\b""")
    private val PHONE = Regex("""\b(1[3-9]\d{9})\b""")
    private val JWT = Regex("""\beyJ[A-Za-z0-9_-]+\.[A-Za-z0-9_-]+\.[A-Za-z0-9_-]+\b""")
    private val BEARER = Regex("""(?i)(Bearer\s+)[\w.~\-+/=]+""")
    private val SENSITIVE_KV = Regex(
        """((?<![A-Za-z0-9_])(?:ticket|token|access_token|code|password|passwd|pwd|username|session|jsessionid)=)([^&\s"';<>]+)""",
        RegexOption.IGNORE_CASE
    )
    private val COOKIE = Regex("""(?i)((?:cookie|set-cookie)[:\s]+)([^\n\r]+)""")

    fun mask(text: String): String {
        if (text.isEmpty()) return text
        var out = JWT.replace(text) { "***JWT***" }
        out = BEARER.replace(out) { m -> m.groupValues[1] + "***" }
        out = SENSITIVE_KV.replace(out) { m -> m.groupValues[1] + "***" }
        out = COOKIE.replace(out) { m -> m.groupValues[1] + "***" }
        out = STUDENT_ID.replace(out) { m ->
            val v = m.value
            v.substring(0, 3) + "****" + v.substring(v.length - 2)
        }
        out = PHONE.replace(out) { m ->
            val v = m.value
            v.substring(0, 3) + "****" + v.substring(v.length - 4)
        }
        return out
    }
}
