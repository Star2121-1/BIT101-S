package cn.bit101.android.features.seat.api

import okhttp3.Cookie
import okhttp3.HttpUrl.Companion.toHttpUrl
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.net.CookieManager
import java.net.HttpCookie
import java.net.URI

/**
 * 2026-12-27 真机 bug 回归：座位页报「加载校区信息失败 / unexpected domain: .bit.edu.cn」。
 *
 * 根因：共享 `CookieManager` 里学校 CAS cookie 的 `domain` 常带前导点（如 `.bit.edu.cn`），
 * Java `CookieStore` 按父域规则把它匹配给 `seatlib.bit.edu.cn` 后，
 * `SeatCookieJar` 原样传给 OkHttp 5 的 `Cookie.Builder.domain()` —— OkHttp 5 不再剥前导点，
 * 直接抛 `IllegalArgumentException: unexpected domain: .bit.edu.cn`，且无单条容错导致整页崩。
 */
class SeatCookieJarTest {

    @Test
    fun `带前导点的父域cookie在座位域加载不崩溃且去掉前导点`() {
        val cm = CookieManager()
        cm.cookieStore.add(
            URI("https://bit.edu.cn/"),
            HttpCookie("CASTGC", "TGT-123").apply {
                domain = ".bit.edu.cn"
                path = "/"
            },
        )
        val jar = SeatCookieJar(cm)
        val loaded = jar.loadForRequest("https://seatlib.bit.edu.cn/api/seat/tree".toHttpUrl())
        assertEquals(1, loaded.size)
        assertEquals("CASTGC", loaded[0].name)
        assertEquals("TGT-123", loaded[0].value)
        assertEquals("bit.edu.cn", loaded[0].domain)
    }

    @Test
    fun `单条非法cookie只跳过自己不影响其它有效cookie`() {
        val cm = CookieManager()
        val uri = URI("https://seatlib.bit.edu.cn/")
        cm.cookieStore.add(
            uri,
            HttpCookie("JSESSIONID", "good-session").apply {
                domain = "seatlib.bit.edu.cn"
                path = "/"
            },
        )
        // domain 含空格 → OkHttp toCanonicalHost 返回 null，抛 unexpected domain
        cm.cookieStore.add(
            uri,
            HttpCookie("BAD", "1").apply {
                domain = "bad domain name"
                path = "/"
            },
        )

        val jar = SeatCookieJar(cm)
        val loaded = jar.loadForRequest("https://seatlib.bit.edu.cn/".toHttpUrl())
        assertEquals(listOf("JSESSIONID"), loaded.map { it.name })
    }

    @Test
    fun `saveFromResponse与loadForRequest正常往返`() {
        val cm = CookieManager()
        val jar = SeatCookieJar(cm)
        val url = "https://seatlib.bit.edu.cn/".toHttpUrl()
        jar.saveFromResponse(
            url,
            listOf(
                Cookie.Builder().name("token").value("abc").domain("seatlib.bit.edu.cn").path("/").build(),
            ),
        )
        val loaded = jar.loadForRequest(url)
        assertEquals(1, loaded.size)
        assertEquals("abc", loaded[0].value)
        assertTrue(!loaded[0].hostOnly || loaded[0].domain == "seatlib.bit.edu.cn")
    }
}
