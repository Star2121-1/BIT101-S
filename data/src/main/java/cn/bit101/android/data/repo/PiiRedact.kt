package cn.bit101.android.data.repo

/**
 * 日志/诊断文本的 PII 脱敏（2026-11-16 安全审查）。
 *
 * 背景：DefaultLibBorrowRepo 的异常日志注释写着「含学号，脱敏后再打」，实际只做了
 * `take(80)` 截断 —— 那是截断不是脱敏，10 位学号原样进 logcat，且 release 也执行。
 * 这里给一份 data 层可复用的纯函数（放 data 层，因为 features/seat 的 SeatLog 不能反向依赖）。
 *
 * 规则与鸿蒙 `corelogic/Redact.ts` 对齐：
 * - 10 位学号：前 3 + **** + 后 2
 * - 11 位手机号：前 3 + **** + 后 4
 * - URL 敏感参数（ticket/token/code/password/...）的整段值抹掉
 */
internal object PiiRedact {
    private val STUDENT_ID = Regex("""\b(\d{10})\b""")
    private val PHONE = Regex("""\b(1[3-9]\d{9})\b""")
    private val SENSITIVE_QUERY = Regex(
        """([?&;](?:ticket|token|access_token|code|password|passwd|pwd|username|session|jsessionid)=)([^&\s"'<>]+)""",
        RegexOption.IGNORE_CASE
    )

    fun mask(text: String): String {
        if (text.isEmpty()) return text
        var out = STUDENT_ID.replace(text) { m ->
            val v = m.value
            v.substring(0, 3) + "****" + v.substring(v.length - 2)
        }
        out = PHONE.replace(out) { m ->
            val v = m.value
            v.substring(0, 3) + "****" + v.substring(v.length - 4)
        }
        out = SENSITIVE_QUERY.replace(out) { m -> m.groupValues[1] + "***" }
        return out
    }
}
