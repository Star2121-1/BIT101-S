package cn.bit101.api.service.bit101

import cn.bit101.api.model.http.bit101.JxzxehallCoursesModel
import com.google.gson.JsonElement
import okhttp3.ResponseBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.Path

/**
 * 认证主机上的**教学中心**接口。
 *
 * 与 [ScoreQueryApiService] 同一台主机（`login.bit101.flwfdd.xyz`）：
 * 教务类数据都由它转发，业务主机上同路径是 404。
 *
 * ⚠️ 注意与 `cn.bit101.api.service.school.SchoolJxzxehallService` 的区别 ——
 * 那边走 BIT-Login SDK + cookie 直接访问教务站点，这边走我们自己的代理主机。
 * 两条路并存，别混用。
 */
interface JxzxehallApiService {

    /**
     * 生成课表的 ICS 文件。
     *
     * ⚠️ **响应形状未实测**（OpenAPI 里 response schema 是空的 `{}`）。
     * 合理猜测是 `{"filename": "xxx.ics"}`，再拿文件名去 [download] 取内容；
     * 也可能直接回 ICS 文本。所以这里不写死模型，取原始 `JsonElement` 由上层判断
     * （上层还会把原文落盘，便于下次直接看形状）。
     */
    @POST("/api/jxzxehall/schedule_ics")
    suspend fun scheduleIcs(
        @Body body: JxzxehallCoursesModel.Body,
        @Header("Authorization") authorization: String,
    ): Response<JsonElement>

    /** 下载 [scheduleIcs] 生成出来的临时文件。 */
    @GET("/tmp/{filename}")
    suspend fun download(
        @Path("filename") filename: String,
    ): Response<ResponseBody>
}
