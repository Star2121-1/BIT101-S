package cn.bit101.api.model.http.bit101

/**
 * 认证主机上「教学中心（一站式大厅）」相关的请求体。
 *
 * 与成绩一样挂在**认证主机**（`login.bit101.flwfdd.xyz`）上，不是业务主机。
 * 契约来源：`/openapi.json` 的 `JxzxehallCoursesRequest`（2026-10-31 核实）。
 */
object JxzxehallCoursesModel {

    /**
     * @param kksj 开课学期。**留 null 时不序列化**，行为由服务端决定（未实测）。
     *   教务中心这边的学期串与成绩表「开课学期」列未必同格式，取值前先确认。
     */
    data class Body(
        val username: String,
        val password: String,
        val challengeId: String? = null,
        val kksj: String? = null,
    )
}
