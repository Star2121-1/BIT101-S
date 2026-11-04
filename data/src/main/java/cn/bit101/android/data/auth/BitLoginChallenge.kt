package cn.bit101.android.data.auth

import cn.bit101.android.data.score.ScoreCheckStore
import cn.bit101.android.data.score.ScoreQueryLogic
import cn.bit101.api.model.http.bit101.ScoreQueryModel
import cn.bit101.api.service.bit101.ScoreQueryApiService
import kotlinx.coroutines.delay

/**
 * 「起挑战 → 轮询 → 拿 token」的**唯一实现**。
 *
 * ## 为什么抽出来
 *
 * 认证主机上所有教务类接口（成绩、课表 ICS、学分、学籍…）都要先走这套流程
 * 换一个 `access_token`。原先这段只写在 `DefaultScoreRepo` 里，再接第二个接口时
 * 就面临「复制一遍 30 行轮询」还是「共用」的选择 —— 复制的话，两边对
 * 「要短信 / 密码错 / 过期」的归类迟早分叉，用户看到的说法就不一致了。
 *
 * ## 归类的含义（别简化）
 *
 * 每一步失败都给一个 [Outcome.Err.code]，因为**这几种失败的下一步动作完全不同**：
 * 要短信 → 去设置页补验证码；密码错 → 改密码；超时 → 稍后重试。
 * 归成一句「网络失败，稍后重试」，用户会一直重试却永远成功不了。
 */
internal object BitLoginChallenge {

    sealed interface Outcome {
        data class Ok(
            val challengeId: String,
            val token: String,
            /** 挑战结束时服务端标记的已就绪服务，便于下游排查（如 jxzxehall 是否真就绪）。 */
            val readyServices: List<String> = emptyList(),
        ) : Outcome

        /**
         * @param code 归类
         * @param detail 服务端给的原始原因（**必须带回给用户**，如
         *   `用户名或密码错误 [status=401, risk=ustc-token, flow=replaced, captcha=no]`）
         */
        data class Err(val code: ScoreCheckStore.Code, val detail: String? = null) : Outcome
    }

    suspend fun run(
        api: ScoreQueryApiService,
        username: String,
        password: String,
        services: List<String>? = null,
    ): Outcome {
        val start = runCatching {
            api.start(ScoreQueryModel.Body(username = username, password = password, services = services))
        }.getOrNull()?.body()?.detail ?: return Outcome.Err(ScoreCheckStore.Code.FAILED)

        val challengeId = start.challengeId ?: return Outcome.Err(ScoreCheckStore.Code.FAILED)
        val token = start.accessToken ?: return Outcome.Err(ScoreCheckStore.Code.FAILED)

        // ⚠️ 起挑战阶段就已经终结时**立刻返回，绝不进轮询循环**。
        // 2026-09-27 实测：凭据不对时 `start` 直接返回 `status=failed` + 上面那条 error；
        // 只拦 `waiting_sms` 的话会白轮询 25 次（10 秒空转、白打 25 个请求），
        // 最后还把「密码错」误报成「网络失败，稍后重试」。
        if (ScoreQueryLogic.needsSms(start.status)) {
            return Outcome.Err(ScoreCheckStore.Code.NEED_SMS, start.error)
        }
        if (ScoreQueryLogic.isRejected(start.status)) {
            return Outcome.Err(ScoreCheckStore.Code.AUTH_FAILED, start.error)
        }
        if (ScoreQueryLogic.isExpired(start.status)) {
            return Outcome.Err(ScoreCheckStore.Code.TIMEOUT)
        }

        var ready = ScoreQueryLogic.isReady(start.readyServices)
        var lastReady = start.readyServices ?: emptyList()
        var attempts = 0
        while (!ready && attempts < ScoreQueryLogic.POLL_MAX_ATTEMPTS) {
            delay(ScoreQueryLogic.POLL_INTERVAL_MS)
            attempts++
            val status = runCatching { api.poll(challengeId, token) }.getOrNull()?.body()
                ?: return Outcome.Err(ScoreCheckStore.Code.FAILED)
            status.readyServices?.let { lastReady = it }
            ready = ScoreQueryLogic.isReady(status.readyServices)
            if (ready) break
            // 要短信验证（后台没交互通道）→ 明确记下来
            if (ScoreQueryLogic.needsSms(status.status)) {
                return Outcome.Err(ScoreCheckStore.Code.NEED_SMS, status.error)
            }
            if (ScoreQueryLogic.isRejected(status.status)) {
                return Outcome.Err(ScoreCheckStore.Code.AUTH_FAILED, status.error)
            }
            if (ScoreQueryLogic.isExpired(status.status)) {
                return Outcome.Err(ScoreCheckStore.Code.TIMEOUT, status.error)
            }
        }
        if (!ready) return Outcome.Err(ScoreCheckStore.Code.TIMEOUT)

        return Outcome.Ok(challengeId, token, lastReady)
    }
}
