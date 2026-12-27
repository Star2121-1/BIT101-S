package cn.bit101.android.data.net

import android.webkit.CookieManager as WebCookieManager
import java.net.CookieManager
import java.net.HttpCookie
import java.net.URI

/**
 * 把 WebView 里的 cookie 同步到 OkHttp 使用的 `java.net.CookieManager`。
 *
 * ## 为什么需要它
 *
 * 延河课堂（eclass）的登录在 **WebView** 里完成（用户手走统一身份认证），
 * 那一刻 cookie 只存在于 WebView 的存储中；而后续接口请求由 **OkHttp** 发出。
 * 两者的 cookie 存储**彼此独立** —— 不同步的话，登录看起来是成功的，
 * 但接口全部拿不到数据（302 回登录页），而且很难看出是「没登录」还是「同步漏了」。
 *
 * ## 与座位模块那份的关系（2026-09-30 已统一）
 *
 * `features:seat` 的 `SeatHttp.syncWebViewCookies()` 原先自己写了一份一样的事，
 * 而且是**没有逐条容错**的版本 —— 同一件事两种行为。
 * 现在座位侧改为调用本对象 ⇒ **全 App 只有这一份实现**
 * （eclass / 图书馆 / 一卡通 / 座位 共用）。
 *
 * ⚠️ 目标 `cookieManager` 是**全局共用**的那一份（`LoginStatus.cookieManager`），
 * 学校域下的会话就是这样在 BIT101 登录 / 座位 / eclass 之间互通的。
 */
object WebViewCookieSync {

    /**
     * 把 [urls] 这些地址在 WebView 中的 cookie 写入 [target]。
     *
     * ⚠️ **逐条容错**：某一条 cookie 坏掉（名字非法、值里带 `HttpCookie` 不接受的字符）
     * 不能让整次同步失败 —— 那会让整个延河课堂会话都拿不到数据，
     * 而且失败得很安静（调用方只会看到「没数据」）。跳过坏的那条，继续同步其余的；
     * 某个地址整体出问题也只影响它自己。
     *
     * @return 每个地址同步成功的 cookie 数量（仅用于日志排障）
     */
    fun sync(target: CookieManager, urls: List<String>): Map<String, Int> {
        val web = WebCookieManager.getInstance()
        val result = mutableMapOf<String, Int>()

        urls.forEach { url ->
            result[url] = runCatching { syncOne(target, web, url) }.getOrDefault(0)
        }
        return result
    }

    /**
     * 只在 jar 缺该主机可用的同名 cookie 时补入；jar 已有未过期同名 cookie 时**不动**。
     *
     * 为什么单开这个方法而不改 [sync]：eclass / 座位依赖 [sync] 原有的覆盖语义；
     * 一卡通 / 图书馆的 OkHttp 会话会通过 CAS 跳转链自己刷新 cookie，若每次抓取前都用
     * WebView 旧值覆盖，刚换的新会话立刻被顶回旧值（「时好时坏」）。
     *
     * 注意：`web.getCookie` 只给 `name=value` 串、不给属性，这里只在**兜底补缺失**时用
     * 目标主机域 + `path=/` + `secure`（https 时），绝不 `remove` 已有 cookie。
     */
    fun putIfMissing(target: CookieManager, uri: URI, name: String, value: String): Boolean {
        if (name.isEmpty()) return false
        val exists = runCatching {
            target.cookieStore.get(uri).any { it.name == name && !it.hasExpired() }
        }.getOrDefault(false)
        if (exists) return false

        return runCatching {
            target.cookieStore.add(
                uri,
                HttpCookie(name, value).apply {
                    domain = uri.host
                    path = "/"
                    secure = uri.scheme.equals("https", ignoreCase = true)
                },
            )
            true
        }.getOrDefault(false)
    }

    /**
     * 把 WebView 中 [urls] 的 cookie **补缺式**同步进 [target]（不覆盖 jar 里已有的同名 cookie）。
     * @return 新补入的 cookie 条数
     */
    fun fillMissing(target: CookieManager, urls: List<String>): Int = runCatching {
        // CookieManager.getInstance() 在部分机型/后台无线程 Looper 首次调用时可能抛异常，
        // 必须整体兜底（调用方跑在 Dispatchers.IO）：补 cookie 失败绝不能打断正常取数。
        val web = WebCookieManager.getInstance()
        var total = 0
        urls.forEach { url ->
            runCatching {
                val raw = web.getCookie(url)?.takeIf { it.isNotEmpty() } ?: return@forEach
                val uri = URI.create(url)
                raw.split(';').forEach { part ->
                    val eq = part.indexOf('=')
                    if (eq <= 0) return@forEach
                    val name = part.substring(0, eq).trim()
                    val value = part.substring(eq + 1).trim()
                    if (name.isNotEmpty() && putIfMissing(target, uri, name, value)) total++
                }
            }
        }
        total
    }.getOrDefault(0)

    /** 同步单个地址，返回成功的条数。 */
    private fun syncOne(
        target: CookieManager,
        web: WebCookieManager,
        url: String,
    ): Int {
        val raw = web.getCookie(url)?.takeIf { it.isNotEmpty() } ?: return 0

        val uri = URI.create(url)
        var count = 0
        raw.split(';').forEach { part ->
            val eq = part.indexOf('=')
            if (eq <= 0) return@forEach
            val name = part.substring(0, eq).trim()
            val value = part.substring(eq + 1).trim()
            if (name.isEmpty()) return@forEach

            if (runCatching { put(target, uri, name, value) }.isSuccess) count++
        }
        return count
    }

    /** 以「同名覆盖」写入，避免同名 cookie 在 store 里越堆越多、旧值先生效。 */
    private fun put(target: CookieManager, uri: URI, name: String, value: String) {
        target.cookieStore.get(uri)
            .filter { it.name == name }
            .forEach { target.cookieStore.remove(uri, it) }

        target.cookieStore.add(
            uri,
            HttpCookie(name, value).apply {
                domain = uri.host
                path = "/"
            },
        )
    }
}
