package cn.bit101.android.data.net

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.net.CookieManager
import java.net.HttpCookie
import java.net.URI

class WebViewCookieSyncTest {

    @Test
    fun `putIfMissing不覆盖jar里已有的新会话cookie`() {
        val cm = CookieManager()
        val uri = URI("https://dkykt.info.bit.edu.cn/home/openHomePageByCas")
        cm.cookieStore.add(
            uri,
            HttpCookie("JSESSIONID", "fresh-okhttp-value").apply {
                domain = "dkykt.info.bit.edu.cn"
                path = "/"
            },
        )

        val added = WebViewCookieSync.putIfMissing(cm, uri, "JSESSIONID", "stale-webview-value")
        assertFalse(added)
        val all = cm.cookieStore.cookies.filter { it.name == "JSESSIONID" }
        assertEquals(1, all.size)
        assertEquals("fresh-okhttp-value", all.single().value)
    }

    @Test
    fun `putIfMissing在jar缺该cookie时补齐且保留https属性`() {
        val cm = CookieManager()
        val uri = URI("https://mylib.bit.edu.cn/engine2/header/user-info")
        assertTrue(WebViewCookieSync.putIfMissing(cm, uri, "satoken", "tok-1"))
        val c = cm.cookieStore.get(uri).single { it.name == "satoken" }
        assertEquals("tok-1", c.value)
        assertTrue(c.secure)
    }
}
