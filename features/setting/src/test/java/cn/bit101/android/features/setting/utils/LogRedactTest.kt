package cn.bit101.android.features.setting.utils

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LogRedactTest {
    @Test
    fun `学号与手机号脱敏`() {
        val out = LogRedact.mask("user 1120241355 phone 13812345678")
        assertFalse(out.contains("1120241355"))
        assertTrue(out.contains("112****55"))
        assertFalse(out.contains("13812345678"))
        assertTrue(out.contains("138****5678"))
    }

    @Test
    fun `JWT与Bearer脱敏`() {
        val jwt = "eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiIxIn0.abc123signature"
        val out = LogRedact.mask("Authorization: Bearer $jwt")
        assertFalse(out.contains(jwt))
        assertFalse(out.contains("abc123signature"))
        assertTrue(out.contains("Bearer"))
    }

    @Test
    fun `ticket与cookie脱敏`() {
        val out = LogRedact.mask("GET /cas?ticket=ST-1-abcdefgh & Cookie: SESSION=supersecret")
        assertFalse(out.contains("ST-1-abcdefgh"))
        assertFalse(out.contains("supersecret"))
        assertTrue(out.contains("ticket="))
    }

    @Test
    fun `短密码中文密码与username整段脱敏`() {
        val out = LogRedact.mask("login?username=1120241355&password=a&pwd=中文密&token=ab")
        assertFalse(out.contains("1120241355"))
        assertFalse(out.contains("password=a"))
        assertFalse(out.contains("中文密"))
        assertFalse(out.contains("token=ab"))
        assertTrue(out.contains("username=***"))
        assertTrue(out.contains("password=***"))
    }

    @Test
    fun `形似键名的普通参数不误伤`() {
        val out = LogRedact.mask("nottoken=abcdef&mycode=123456")
        assertTrue(out.contains("nottoken=abcdef"))
        assertTrue(out.contains("mycode=123456"))
    }

    @Test
    fun `无敏感内容保持不变`() {
        assertTrue(LogRedact.mask("调整主题配色").contains("调整主题配色"))
    }
}
