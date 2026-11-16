package cn.bit101.android.data.repo

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * 日志脱敏守卫（2026-11-16）。与鸿蒙 corelogic/Redact.ts 的判据对齐。
 */
class PiiRedactTest {
    @Test
    fun `学号10位被抹且保前3后2`() {
        val out = PiiRedact.mask("学号 1120241355 登录失败")
        assertFalse(out.contains("1120241355"))
        assertTrue(out.contains("112****55"))
        assertTrue(out.contains("登录失败"))
    }

    @Test
    fun `手机号11位被抹且保前3后4`() {
        val out = PiiRedact.mask("手机 13812345678")
        assertFalse(out.contains("13812345678"))
        assertTrue(out.contains("138****5678"))
    }

    @Test
    fun `URL敏感参数值被抹非敏感保留`() {
        val out = PiiRedact.mask("GET /api/auth?ticket=ST-999&code=XYZ&normal=keep")
        assertFalse(out.contains("ST-999"))
        assertFalse(out.contains("XYZ"))
        assertTrue(out.contains("normal=keep"))
    }

    @Test
    fun `空串与无PII原文不变`() {
        assertEquals("", PiiRedact.mask(""))
        assertEquals("无数字 nothing", PiiRedact.mask("无数字 nothing"))
    }
}
