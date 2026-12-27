package cn.bit101.android.data.school

import cn.bit101.android.data.repo.base.LoginRefreshResult
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CampusServiceSessionPolicyTest {

    @Test
    fun `user-info的302与HTML登录页都判会话失效而非响应改版`() {
        assertEquals(
            CampusServiceSessionPolicy.SessionState.LOGGED_OUT,
            CampusServiceSessionPolicy.classifyUserInfo(302, ""),
        )
        assertEquals(
            CampusServiceSessionPolicy.SessionState.LOGGED_OUT,
            CampusServiceSessionPolicy.classifyUserInfo(200, "<html><body>用户登录</body></html>"),
        )
        assertEquals(
            CampusServiceSessionPolicy.SessionState.LOGGED_OUT,
            CampusServiceSessionPolicy.classifyUserInfo(200, """{"data":{"uid":null}}"""),
        )
        assertEquals(
            CampusServiceSessionPolicy.SessionState.LOGGED_OUT,
            CampusServiceSessionPolicy.classifyUserInfo(200, """{"data":{"uid":""}}"""),
        )
    }

    @Test
    fun `user-info已登录与网络或服务端错误严格区分`() {
        assertEquals(
            CampusServiceSessionPolicy.SessionState.LOGGED_IN,
            CampusServiceSessionPolicy.classifyUserInfo(200, """{"data":{"uid":"12345"}}"""),
        )
        // 5xx / 网络异常绝不能判未登录去撞 CAS
        assertEquals(
            CampusServiceSessionPolicy.SessionState.TRANSIENT_ERROR,
            CampusServiceSessionPolicy.classifyUserInfo(502, "<html>Bad Gateway</html>"),
        )
        assertEquals(
            CampusServiceSessionPolicy.SessionState.TRANSIENT_ERROR,
            CampusServiceSessionPolicy.classifyUserInfo(null, null),
        )
        assertEquals(
            CampusServiceSessionPolicy.SessionState.UNRECOGNIZED,
            CampusServiceSessionPolicy.classifyUserInfo(200, """{"unexpected":123}"""),
        )
    }

    @Test
    fun `302跳转只有指向学校或相对路径才判掉线外域跳转发UNRECOGNIZED`() {
        assertEquals(
            CampusServiceSessionPolicy.SessionState.LOGGED_OUT,
            CampusServiceSessionPolicy.classifyUserInfo(302, "", "https://login.bit.edu.cn/authserver/login?service=x"),
        )
        assertEquals(
            CampusServiceSessionPolicy.SessionState.LOGGED_OUT,
            CampusServiceSessionPolicy.classifyUserInfo(302, "", "/login"),
        )
        assertEquals(
            CampusServiceSessionPolicy.SessionState.LOGGED_OUT,
            CampusServiceSessionPolicy.classifyUserInfo(302, "", null),
        )
        // 外域或非登录跳转绝不能触发密码重登
        assertEquals(
            CampusServiceSessionPolicy.SessionState.UNRECOGNIZED,
            CampusServiceSessionPolicy.classifyUserInfo(302, "", "https://evil.example.com/phish"),
        )
        assertEquals(
            CampusServiceSessionPolicy.SessionState.UNRECOGNIZED,
            CampusServiceSessionPolicy.classifyUserInfo(301, "", "https://mylib.bit.edu.cn/maintenance"),
        )
        assertFalse(CampusServiceSessionPolicy.isPortalSessionRedirect("https://evil.example.com/"))
        assertFalse(CampusServiceSessionPolicy.isPortalSessionRedirect("javascript:alert(1)"))
    }

    @Test
    fun `一卡通CAS会话失效识别覆盖两个CAS域名`() {
        assertTrue(CampusServiceSessionPolicy.isCardSessionInvalid("https://sso.bit.edu.cn/cas/login?service=x"))
        assertTrue(CampusServiceSessionPolicy.isCardSessionInvalid("https://login.bit.edu.cn/authserver/login?service=x"))
        assertFalse(CampusServiceSessionPolicy.isCardSessionInvalid("https://dkykt.info.bit.edu.cn/home/openHomePageByCas"))
        assertFalse(CampusServiceSessionPolicy.isCardSessionInvalid("not a uri"))
    }

    @Test
    fun `需交互停手后五分钟内跳过其它子系统密码重登`() {
        val backoff = CampusServiceSessionPolicy.INTERACTIVE_SKIP_MS
        assertFalse(CampusServiceSessionPolicy.shouldSkipRenewForInteractive(0L, 10_000_000L))
        assertTrue(CampusServiceSessionPolicy.shouldSkipRenewForInteractive(1_000_000L, 1_060_000L))
        assertTrue(CampusServiceSessionPolicy.shouldSkipRenewForInteractive(5_000_000L, 4_999_999L))
        assertFalse(CampusServiceSessionPolicy.shouldSkipRenewForInteractive(1_000_000L, 1_000_000L + backoff))
    }

    @Test
    fun `只有续期成功才重试原请求`() {
        assertTrue(CampusServiceSessionPolicy.shouldRetryAfterRenew(LoginRefreshResult.SUCCESS))
        LoginRefreshResult.entries.filter { it != LoginRefreshResult.SUCCESS }.forEach {
            assertFalse("不该在 $it 后自动重试", CampusServiceSessionPolicy.shouldRetryAfterRenew(it))
        }
    }


    @Test
    fun `用户主动短信恢复只有SUCCESS触发刷新且各分支文案不混淆`() {
        assertTrue(CampusServiceSessionPolicy.shouldRefreshAfterUserSms(LoginRefreshResult.SUCCESS))
        LoginRefreshResult.entries.filter { it != LoginRefreshResult.SUCCESS }.forEach {
            assertFalse("不该在 $it 后自动刷新", CampusServiceSessionPolicy.shouldRefreshAfterUserSms(it))
        }
        val cool = CampusServiceSessionPolicy.userSmsRecoveryHint(LoginRefreshResult.COOLDOWN)
        val inter = CampusServiceSessionPolicy.userSmsRecoveryHint(LoginRefreshResult.NEEDS_INTERACTIVE)
        val trans = CampusServiceSessionPolicy.userSmsRecoveryHint(LoginRefreshResult.TRANSIENT)
        val fail = CampusServiceSessionPolicy.userSmsRecoveryHint(LoginRefreshResult.FAILED)
        assertTrue(cool.contains("冷却"))
        assertTrue(inter.contains("取消") || inter.contains("未完成"))
        assertTrue(trans.contains("网络"))
        assertFalse(cool == inter || inter == trans || fail == inter)
        assertTrue(CampusServiceSessionPolicy.userSmsRecoveryHint(LoginRefreshResult.SUCCESS).contains("已恢复") || CampusServiceSessionPolicy.userSmsRecoveryHint(LoginRefreshResult.SUCCESS).contains("成功"))
    }
}
