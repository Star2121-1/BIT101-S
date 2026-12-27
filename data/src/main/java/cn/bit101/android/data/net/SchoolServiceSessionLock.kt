package cn.bit101.android.data.net

import kotlinx.coroutines.sync.Mutex

/**
 * 一卡通 / 图书馆共用的会话串行锁。
 *
 * 两个 repo 共写同一个 `LoginStatus.cookieManager`（持久化 `CookieStore`），而一次
 * 会话建立是「改 cookie → 请求 → 读 Set-Cookie 再写 cookie」的多步过程。并发跑
 * `user-info` × 2 + 卡首页会让跳转链互相覆盖 cookie、把一次恢复放大成多次 CAS 请求。
 * 因此两个 repo 的同一段会话确认/取数都放在同一把锁里串行执行。
 *
 * [lastInteractiveStopMs] 仅在持有本锁时读写：记录最近一次因「需短信/图形验证」
 * 停手的时刻，避免同一次页面刷新里卡/馆接连发起密码登录。
 */
internal object SchoolServiceSessionLock {
    val mutex = Mutex()
    var lastInteractiveStopMs: Long = 0L
}
