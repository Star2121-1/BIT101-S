package cn.bit101.android.data.repo

import cn.bit101.android.config.setting.base.CourseScheduleSettings
import cn.bit101.android.config.user.base.LoginStatus
import cn.bit101.android.data.database.BIT101Database
import cn.bit101.android.data.database.entity.CourseOverlayEntity
import cn.bit101.android.data.database.entity.CourseScheduleEntity
import cn.bit101.android.data.database.entity.CustomScheduleEntity
import cn.bit101.android.data.database.entity.ExamScheduleEntity
import cn.bit101.android.data.database.entity.toEntity
import cn.bit101.android.data.net.SchoolCookieStore
import cn.bit101.android.data.net.base.APIManager
import cn.bit101.android.data.auth.BitLoginChallenge
import cn.bit101.android.data.repo.base.CoursesRepo
import cn.bit101.android.data.schedule.CourseOverlayLogic
import cn.bit101.api.model.common.SchoolCookie
import cn.bit101.api.model.http.bit101.JxzxehallCoursesModel
import com.google.gson.JsonElement
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.time.LocalDate
import javax.inject.Inject

internal class DefaultCoursesRepo @Inject constructor(
    private val database: BIT101Database,
    private val apiManager: APIManager,
    private val courseScheduleSettings: CourseScheduleSettings,
    private val loginStatus: LoginStatus,
) : CoursesRepo {
    private suspend fun schoolCookies(): List<SchoolCookie> =
        SchoolCookieStore.snapshot(loginStatus.cookieManager.cookieStore)

    private suspend fun webVpn(): Boolean = loginStatus.webVpn.get()

    override suspend fun getCoursesFromNet(
        term: String
    ) = withContext(Dispatchers.IO) {
        if(term.isBlank()) throw Exception("term is empty error")

        logApiCall(TAG, "获取课程表(term=$term)", result = { "成功, 共 ${it.size} 条课程" }) {
            apiManager.api.schoolJxzxehall.getCourseSchedule(
                cookies = schoolCookies(),
                webVpn = webVpn(),
                term = term,
            ).map { it.toEntity() }
        }
    }

    /**
     * 课表 ICS（服务端生成，导入系统日历用）。
     *
     * ⚠️ **响应形状未实测**：OpenAPI 里 schema 是空的。合理猜测有三种：
     * `{"filename": "x.ics"}`（再去 `/tmp/{filename}` 下载）、顶层包一层 `data`、
     * 或者直接回 ICS 文本。这里三种都接，认不出来时把原文前缀塞进异常消息 ——
     * 用户点一下就能在提示里看到，不用 adb pull。
     */
    override suspend fun scheduleIcsFromNet(
        term: String
    ) = withContext(Dispatchers.IO) {
        val sid = loginStatus.sid.get()
        val password = loginStatus.password.get()
        if (sid.isBlank() || password.isBlank()) throw Exception("还没登录，拿不到课表")

        // ⚠️ 必须声明 jxzxehall：不声明时 /schedule_ics 回 HTTP 409（空体）。
        // 实测服务端对 jxzxehall 这个下游服务的鉴权不总是就绪（偶发 409 / 挑战超时），
        // 所以失败时要带原始信息，方便定位是「服务名写错」还是「服务端该服务挂了」。
        val auth = BitLoginChallenge.run(
            apiManager.api.scoreQuery, sid, password, services = listOf("jxzxehall"),
        )
        if (auth !is BitLoginChallenge.Outcome.Ok) {
            val err = auth as BitLoginChallenge.Outcome.Err
            throw Exception(err.detail ?: "登录失败（${err.code}）")
        }

        val api = apiManager.api.jxzxehallAuth
        val response = api.scheduleIcs(
            body = JxzxehallCoursesModel.Body(
                username = sid,
                password = password,
                challengeId = auth.challengeId,
                kksj = term.takeIf { it.isNotBlank() },
            ),
            authorization = "Bearer ${auth.token}",
        )
        val element = response.body()
        if (element == null) {
            val code = response.code()
            val errBody = runCatching { response.errorBody()?.string() }.getOrDefault(null)?.take(500) ?: ""
            throw Exception(
                "schedule_ics HTTP $code | declaredServices=[jxzxehall] | " +
                    "readyServices=${auth.readyServices} | errBody=[$errBody]",
            )
        }

        // 形状一：直接回 ICS 文本
        if (element.isJsonPrimitive) {
            val text = element.asString
            if (text.trimStart().startsWith("BEGIN:VCALENDAR", ignoreCase = true)) {
                return@withContext text.toByteArray(Charsets.UTF_8)
            }
        }
        // 形状二：给一个文件名，再去 `/tmp/{filename}` 取
        val fileName = extractFileName(element)
        if (fileName != null) {
            val file = api.download(fileName).body()
                ?: throw Exception("ICS 下载失败：$fileName")
            return@withContext file.bytes()
        }
        // 两种都不是 ⇒ 把原文前缀塞进异常，用户点一下就能看到，不用 adb pull
        throw Exception(
            "没认出 ICS。服务端回的是：${element.toString().take(160)}",
        )
    }

    /** 从 JSON 里找 `.ics` 文件名；`data` 层套几层都能扫到。 */
    private fun extractFileName(element: JsonElement): String? {
        if (!element.isJsonObject) return null
        element.asJsonObject.entrySet().forEach { (key, value) ->
            when {
                !value.isJsonPrimitive -> {
                    extractFileName(value)?.let { return it }
                }
                (key.contains("file", ignoreCase = true) || key.contains("url", ignoreCase = true)) &&
                    value.asString.contains(".ics", ignoreCase = true) -> {
                    return value.asString.trim().trimStart('/').substringAfterLast('/')
                }
            }
        }
        return null
    }

    override suspend fun getExamsFromNet(
        term: String
    ) = withContext(Dispatchers.IO) {
        if(term.isBlank()) throw Exception("term is empty error")

        logApiCall(TAG, "获取考试安排(term=$term)", result = { "成功, 共 ${it.size} 场考试" }) {
            apiManager.api.schoolJxzxehall.getExamList(
                cookies = schoolCookies(),
                webVpn = webVpn(),
                term = term,
            ).map { it.toEntity() }
        }
    }

    override suspend fun saveCourses(
        courses: List<CourseScheduleEntity>
    ) = withContext(Dispatchers.IO) {
        // 删掉所有课程
        database.coursesDao().deleteAllCourses()

        // 放入进现在获得的所有课程
        database.coursesDao().insertCourses(courses)
    }

    override suspend fun saveExams(
        exams: List<ExamScheduleEntity>
    ) = withContext(Dispatchers.IO) {
        database.examsDao().deleteAllExams()

        database.examsDao().insertExams(exams)
    }

    override fun getCoursesFromLocal(
        term: String,
    ) = database.coursesDao().getCoursesByTerm(term)
        .withOverlay(database.courseOverlayDao().getByTerm(term))

    /**
     * 指定学期 + 指定周。
     *
     * ⚠️ 这里**刻意不直接在 SQL 里按周过滤**（`getCoursesByTermWeek`）：
     * 那个 SQL 的 `weeks LIKE '%[n]%'` 作用在**原始表**上，而用户手动改过周次之后，
     * 原始行的周次可能压根不包含本周 → 这一行查不出来 → 合并时也就没有基准，
     * 用户的修改在那一周**凭空消失**。
     * 所以：先取整学期（含覆盖层合并），再在 Kotlin 侧按周过滤 —— 合并后的周次才是用户看到的。
     */
    override fun getCoursesFromLocal(
        term: String,
        week: Int
    ) = getCoursesFromLocal(term)
        .map { courses -> courses.filter { it.weeks.contains("[$week]") } }

    override fun getCoursesFromLocal() =
        database.coursesDao().getAllCourses()
            .withOverlay(database.courseOverlayDao().getAll())

    /**
     * 把**手动修改的覆盖层**合并进课表读数。
     *
     * 合并放在读路径是刻意的：调用方（App 表格、桌面组件、通知排期）都走
     * `getCoursesFromLocal`，谁也不用知道覆盖层的存在，也就不会有人漏掉它。
     */
    private fun Flow<List<CourseScheduleEntity>>.withOverlay(
        overlays: Flow<List<CourseOverlayEntity>>,
    ): Flow<List<CourseScheduleEntity>> = combine(overlays) { courses, overlayList ->
        CourseOverlayLogic.merge(courses, overlayList)
    }

    override fun getExamsFromLocal(
        term: String,
    ) = database.examsDao().getExamsByTerm(term)

    override fun getExamsFromLocal() = database.examsDao().getAllExams()

    override suspend fun addCustomSchedule(
        schedule: CustomScheduleEntity,
    ) = withContext(Dispatchers.IO) {
        database.customScheduleDao().insertSchedule(schedule)
    }

    override fun getCustomSchedules() = database.customScheduleDao().getAllSchedules()

    override suspend fun deleteCustomSchedule(scheduleEntity: CustomScheduleEntity) = withContext(Dispatchers.IO) {
        database.customScheduleDao().deleteSchedule(scheduleEntity)
    }

    override suspend fun updateCustomSchedule(scheduleEntity: CustomScheduleEntity) = withContext(Dispatchers.IO) {
        database.customScheduleDao().updateSchedule(scheduleEntity)
    }

    override suspend fun getTermListFromNet() = withContext(Dispatchers.IO) {
        logApiCall(TAG, "获取学期列表", result = { "成功: $it" }) {
            apiManager.api.schoolJxzxehall.getTermList(
                cookies = schoolCookies(),
                webVpn = webVpn(),
            )
        }
    }

    override suspend fun getCurrentTermFromNet() = withContext(Dispatchers.IO) {
        logApiCall(TAG, "获取当前学期", result = { "成功: $it" }) {
            apiManager.api.schoolJxzxehall.getCurrentTerm(
                cookies = schoolCookies(),
                webVpn = webVpn(),
            )
        }
    }

    override fun getCurrentTermFromLocal() = courseScheduleSettings.term.flow

    override suspend fun getFirstDayFromNet(
        term: String
    ) = withContext(Dispatchers.IO) {
        val firstDay = logApiCall(TAG, "获取学期开始日期(term=$term)", result = { "成功: $it" }) {
            apiManager.api.schoolJxzxehall.getFirstDay(
                cookies = schoolCookies(),
                webVpn = webVpn(),
                term = term,
            )
        }
        LocalDate.parse(firstDay)
    }

    override fun getFirstDayFromLocal() =
        courseScheduleSettings.firstDay.flow

    private companion object {
        const val TAG = "CoursesRepo"
    }
}
