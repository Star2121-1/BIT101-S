package cn.bit101.android.data.school

import cn.bit101.android.data.repo.base.LoginRefreshResult
import cn.bit101.android.data.school.CampusServiceSessionPolicy.SessionState

/**
 * 图书馆「会话确认 → 取数」的纯状态机（不含网络与 Android 依赖，JVM 单测直接驱动）。
 *
 * 所有 I/O 以函数参数注入；单次 [fetch] 的预算硬上限：
 * - `bootstrapFromSso` 全程最多 2 次；
 * - `renewSilently`（密码静默续期）全程最多 1 次；
 * - `data` 接口 302 / 中途掉线的恢复性重取最多 2 次（第 1 次 bootstrap，第 2 次续期）。
 *
 * 任何循环回边都严格消耗上述预算之一，不存在无界递归或「user-info 仍登录就反复白打 data」的死循环。
 */
internal class LibBorrowFetchEngine(
    private val checkUserInfo: () -> SessionState,
    private val bootstrapFromSso: () -> Boolean,
    private val renewSilently: suspend () -> LoginRefreshResult?,
    private val fetchSversion: () -> String,
    private val fetchData: (appId: String, sversion: String) -> DataReply,
    private val parseRecords: (String) -> List<BorrowRecord>? = LibBorrowLogic::parseRecords,
) {
    data class DataReply(val code: Int, val body: String, val location: String? = null)

    suspend fun fetch(appId: String): LibBorrowResult {
        var bootstrapsLeft = 2
        var renewsLeft = 1
        var dataRecoveriesLeft = 2

        sessionLoop@ while (true) {
            var state = checkUserInfo()
            if (state == SessionState.LOGGED_OUT) {
                sessionCheck@ while (state == SessionState.LOGGED_OUT) {
                    if (bootstrapsLeft > 0) {
                        bootstrapsLeft--
                        val chained = bootstrapFromSso()
                        state = if (chained) checkUserInfo() else state
                        if (state != SessionState.LOGGED_OUT) break@sessionCheck
                        // 只有「链走完但会话仍无效」才值得再试一次 bootstrap；
                        // 链都没走成（无 CAS 票根 / 网络失败）直接转续期，不原地空转
                        if (chained && bootstrapsLeft > 0) continue@sessionCheck
                    }
                    if (renewsLeft <= 0) break@sessionCheck
                    renewsLeft--
                    if (renewSilently() != LoginRefreshResult.SUCCESS) return LibBorrowResult.LoggedOut
                    state = checkUserInfo()
                }
            }

            when (state) {
                SessionState.TRANSIENT_ERROR -> return LibBorrowResult.Failed("会话检查请求失败")
                SessionState.UNRECOGNIZED -> return LibBorrowResult.Failed("会话响应无法识别")
                SessionState.LOGGED_OUT -> return LibBorrowResult.LoggedOut
                SessionState.LOGGED_IN -> Unit
            }

            while (true) {
                val sv = fetchSversion()
                val resp = fetchData(appId, sv)
                if (resp.code in 300..399) {
                    if (!CampusServiceSessionPolicy.isPortalSessionRedirect(resp.location)) {
                        return LibBorrowResult.Failed("借阅接口返回非登录跳转")
                    }
                    if (dataRecoveriesLeft <= 0) {
                        return if (checkUserInfo() == SessionState.LOGGED_OUT) LibBorrowResult.LoggedOut
                        else LibBorrowResult.Failed("借阅接口会话未恢复，请稍后重试")
                    }
                    dataRecoveriesLeft--
                    // data 302 而 user-info 仍 LOGGED_IN（数据子会话失效）时，同样主动恢复：
                    // 第 1 次恢复先试 SSO bootstrap，第 2 次恢复（bootstrap 没救回来）再静默续期
                    when {
                        dataRecoveriesLeft == 1 && bootstrapsLeft > 0 -> {
                            bootstrapsLeft--
                            bootstrapFromSso()
                        }
                        renewsLeft > 0 -> {
                            renewsLeft--
                            renewSilently()
                        }
                        bootstrapsLeft > 0 -> {
                            bootstrapsLeft--
                            bootstrapFromSso()
                        }
                    }
                    continue@sessionLoop
                }
                if (resp.code <= 0) return LibBorrowResult.Failed("借阅接口请求失败")
                if (resp.code !in 200..299) {
                    return LibBorrowResult.Failed("借阅接口请求失败（HTTP ${resp.code}）")
                }
                val records = parseRecords(resp.body)
                if (records != null) return LibBorrowResult.Ok(records)

                // 解析失败先复查会话：只有会话真的掉了才走恢复预算，否则报「门户可能已改版」
                if (checkUserInfo() == SessionState.LOGGED_OUT) {
                    if (dataRecoveriesLeft <= 0) return LibBorrowResult.LoggedOut
                    dataRecoveriesLeft--
                    continue@sessionLoop
                }
                return LibBorrowResult.Failed("借阅响应无法识别（门户可能已改版）")
            }
        }
    }
}
