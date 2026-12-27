package cn.bit101.android.data.school

import cn.bit101.android.data.repo.base.LoginRefreshResult
import cn.bit101.android.data.school.CampusServiceSessionPolicy.SessionState
import org.junit.Assert.assertEquals
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertTrue
import org.junit.Test

class LibBorrowFetchEngineTest {

    private class Harness(
        initialUserInfo: List<SessionState>? = null,
        userInfoFixed: SessionState? = null,
        private val bootstrapFixesUserInfo: Boolean = true,
        private val renewFixesUserInfo: Boolean = true,
        private val dataReplies: MutableList<LibBorrowFetchEngine.DataReply>,
    ) {
        private var currentUserInfo: SessionState =
            userInfoFixed ?: initialUserInfo?.first() ?: SessionState.LOGGED_IN
        private val fixedUserInfo = userInfoFixed
        private val userInfoQueue = ArrayDeque<SessionState>(initialUserInfo ?: emptyList())

        var userInfoCalls = 0
            private set
        var bootstrapCalls = 0
            private set
        var renewCalls = 0
            private set
        var dataCalls = 0
            private set

        val engine = LibBorrowFetchEngine(
            checkUserInfo = {
                userInfoCalls++
                if (fixedUserInfo != null) return@LibBorrowFetchEngine fixedUserInfo
                if (userInfoQueue.isNotEmpty()) currentUserInfo = userInfoQueue.removeFirst()
                currentUserInfo
            },
            bootstrapFromSso = {
                bootstrapCalls++
                if (bootstrapFixesUserInfo) currentUserInfo = SessionState.LOGGED_IN
                true
            },
            renewSilently = {
                renewCalls++
                if (renewFixesUserInfo) {
                    currentUserInfo = SessionState.LOGGED_IN
                    LoginRefreshResult.SUCCESS
                } else {
                    LoginRefreshResult.NEEDS_INTERACTIVE
                }
            },
            fetchSversion = { "123" },
            fetchData = { _, _ ->
                val r = dataReplies.getOrElse(dataCalls) { dataReplies.last() }
                dataCalls++
                if (r.code == -100) {
                    // 测试专用标记：模拟「会话在中途掉了」
                    currentUserInfo = SessionState.LOGGED_OUT
                    LibBorrowFetchEngine.DataReply(200, "not-json")
                } else r
            },
            parseRecords = { body -> if (body.startsWith("ok")) listOf(BorrowRecord("", "", "", "", null, null, "")) else null },
        )
    }

    private fun okReply() = LibBorrowFetchEngine.DataReply(200, "ok-records")
    private fun cas302() = LibBorrowFetchEngine.DataReply(302, "", "https://login.bit.edu.cn/authserver/login?service=x")

    @Test
    fun `user-info掉线先bootstrap恢复且完全不碰密码续期`() {
        val h = Harness(
            initialUserInfo = mutableListOf(SessionState.LOGGED_OUT, SessionState.LOGGED_IN),
            dataReplies = mutableListOf(okReply()),
        )
        assertTrue(runBlocking { h.engine.fetch("1715437") } is LibBorrowResult.Ok)
        assertEquals(1, h.bootstrapCalls)
        assertEquals(0, h.renewCalls)
    }

    @Test
    fun `user-info与bootstrap都失败才续期一次且成功后完整取到`() {
        val h = Harness(
            initialUserInfo = mutableListOf(SessionState.LOGGED_OUT),
            bootstrapFixesUserInfo = false,
            dataReplies = mutableListOf(okReply()),
        )
        assertTrue(runBlocking { h.engine.fetch("1715437") } is LibBorrowResult.Ok)
        assertEquals(1, h.renewCalls)
        assertTrue(h.bootstrapCalls >= 1)
    }

    @Test
    fun `data接口302但user-info仍登录时必须做恢复且最终如实报Failed而非LoggedOut`() {
        val h = Harness(
            userInfoFixed = SessionState.LOGGED_IN,
            bootstrapFixesUserInfo = false,
            renewFixesUserInfo = false,
            dataReplies = mutableListOf(cas302()),
        )
        val result = runBlocking { h.engine.fetch("1715437") }
        // 修复前：递归重试 user-info 一直 LOGGED_IN，从不 bootstrap/renew，最后谎报 LoggedOut
        assertTrue("期望 Failed，实际 $result", result is LibBorrowResult.Failed)
        assertTrue("至少尝试过 bootstrap", h.bootstrapCalls >= 1)
        assertEquals(1, h.renewCalls)
        assertTrue("data 请求必须有界", h.dataCalls <= 8)
    }

    @Test
    fun `data接口302恢复到cas后静默续期成功可拿到数据`() {
        val h = Harness(
            userInfoFixed = SessionState.LOGGED_IN,
            bootstrapFixesUserInfo = false,
            renewFixesUserInfo = true,
            dataReplies = mutableListOf(cas302(), cas302(), okReply()),
        )
        assertTrue(runBlocking { h.engine.fetch("1715437") } is LibBorrowResult.Ok)
        assertEquals(1, h.renewCalls)
        assertEquals(3, h.dataCalls)
    }

    @Test
    fun `data接口302跳外域时不bootstrap不续期直接报失败`() {
        val h = Harness(
            userInfoFixed = SessionState.LOGGED_IN,
            dataReplies = mutableListOf(LibBorrowFetchEngine.DataReply(302, "", "https://evil.example.com/")),
        )
        assertTrue(runBlocking { h.engine.fetch("1715437") } is LibBorrowResult.Failed)
        assertEquals(0, h.bootstrapCalls)
        assertEquals(0, h.renewCalls)
        assertEquals(1, h.dataCalls)
    }

    @Test
    fun `网络或5xx错误绝不触发密码续期`() {
        val h = Harness(
            userInfoFixed = SessionState.TRANSIENT_ERROR,
            dataReplies = mutableListOf(okReply()),
        )
        assertTrue(runBlocking { h.engine.fetch("1715437") } is LibBorrowResult.Failed)
        assertEquals(0, h.renewCalls)
        assertEquals(0, h.dataCalls)
    }

    @Test
    fun `会话在取数中途反复掉线时引擎有界终止不死循环`() {
        // 取数中途掉线，bootstrap 救不回，只能靠续期；而 data 持续模拟「拿到后又掉线」
        val h = Harness(
            initialUserInfo = listOf(SessionState.LOGGED_IN),
            bootstrapFixesUserInfo = false,
            renewFixesUserInfo = true,
            dataReplies = mutableListOf(LibBorrowFetchEngine.DataReply(-100, "")),
        )
        val result = runBlocking { h.engine.fetch("1715437") }
        assertTrue(h.dataCalls <= 10)
        assertTrue(h.renewCalls <= 1)
        assertTrue(h.bootstrapCalls <= 2)
        assertTrue(result is LibBorrowResult.Failed || result is LibBorrowResult.LoggedOut)
    }
}
