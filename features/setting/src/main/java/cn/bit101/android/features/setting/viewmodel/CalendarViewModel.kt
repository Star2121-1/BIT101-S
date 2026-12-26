package cn.bit101.android.features.setting.viewmodel

import android.content.Context
import android.content.Intent
import androidx.core.content.FileProvider
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cn.bit101.android.config.setting.base.CourseColorFamily
import cn.bit101.android.config.setting.base.CourseScheduleSettings
import cn.bit101.android.config.setting.base.toTimeTable
import cn.bit101.android.data.database.entity.CustomScheduleEntity
import cn.bit101.android.data.repo.base.CoursesRepo
import cn.bit101.android.data.repo.base.LoginRepo
import cn.bit101.android.features.common.helper.SimpleDataState
import cn.bit101.android.features.common.helper.SimpleState
import cn.bit101.android.features.common.helper.withScope
import cn.bit101.android.features.common.helper.withSimpleDataStateLiveData
import cn.bit101.android.features.common.helper.withSimpleStateLiveData
import cn.bit101.android.features.common.utils.ScheduleCreateInfo
import cn.bit101.android.features.common.utils.addScheduleToSystemCalendar
import cn.bit101.android.features.setting.utils.LogRedact
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeout
import java.io.File
import javax.inject.Inject

internal data class SettingData(
    val showDivider: Boolean,
    val showSaturday: Boolean,
    val showSunday: Boolean,
    val showHighlightToday: Boolean,
    val showBorder: Boolean,
    val showCurrentTime: Boolean,
    val showExamInfo: Boolean,
) {
    companion object {
        val default = SettingData(
            showDivider = false,
            showSaturday = false,
            showSunday = false,
            showHighlightToday = false,
            showBorder = false,
            showCurrentTime = false,
            showExamInfo = false,
        )
    }
}

/**
 * 课表显示设置里**单个**开关的身份。
 *
 * ⚠️ 存在的理由是一次真事故：设置页原来每个开关都调 `onSettingChange(settingData.copy(x = it))`，
 * ViewModel 再 `setSettingData(...)` 把 **7 个 key 全写一遍**。而 `settingData` 的首帧是
 * [SettingData.default]（全 false，`collectAsState(initial=…)` 到 DataStore 真值发射之间
 * 有几十~几百毫秒）——在这段窗口里点任意一个开关，其余 6 个会被一起写成 false。
 * 用户看到的现象就是「我没动它，课表上的时间线/分割线自己没了」。
 *
 * 所以每个开关只准写自己那一个 key，靠这个枚举分派。
 */
internal enum class CalendarToggle {
    Saturday,
    Sunday,
    Border,
    HighlightToday,
    Divider,
    CurrentTime,
    ExamInfo,
}

@HiltViewModel
internal class CalendarViewModel @Inject constructor(
    private val coursesRepo: CoursesRepo,
    private val loginRepo: LoginRepo,
    private val courseScheduleSettings: CourseScheduleSettings
) : ViewModel() {

    // 设置的当前学期
    val currentTermFlow = coursesRepo.getCurrentTermFromLocal()

    // 当前学期的第一天
    val firstDayFlow = courseScheduleSettings.firstDay.flow

    // 课程配色族（默认 Legacy 原版统色）
    val courseColorFamilyFlow = courseScheduleSettings.courseColorFamily.flow

    fun setCourseColorFamily(family: CourseColorFamily) = withScope {
        courseScheduleSettings.courseColorFamily.set(family)
    }

    val settingDataFlow = combine(
        courseScheduleSettings.showSaturday.flow,
        courseScheduleSettings.showSunday.flow,
        courseScheduleSettings.showBorder.flow,
        courseScheduleSettings.highlightToday.flow,
        courseScheduleSettings.showDivider.flow,
        courseScheduleSettings.showCurrentTime.flow,
        courseScheduleSettings.showExamInfo.flow,
    ) { settings ->
        SettingData(
            showSaturday = settings[0],
            showSunday = settings[1],
            showBorder = settings[2],
            showHighlightToday = settings[3],
            showDivider = settings[4],
            showCurrentTime = settings[5],
            showExamInfo = settings[6],
        )
    }

    val timeTableFlow = courseScheduleSettings.timeTable.flow

    // 学期列表获取状态
    val getTermListStateLiveData = MutableLiveData<SimpleDataState<List<String>>?>(null)

    // 学期起始日期获取状态
    val getFirstDayStateLiveData = MutableLiveData<SimpleState?>(null)

    // 课程获取状态
    val getCoursesStateLiveData = MutableLiveData<SimpleState?>(null)

    // 考试安排获取状态
    // 数据表示更新的条数
    val getExamsStateLiveData = MutableLiveData<SimpleDataState<Int>?>(null)

    // 设置当前学期的状态
    val setCurrentTermStateLiveData = MutableLiveData<SimpleState?>(null)

    // 设置时间表的状态
    val setTimeTableStateLiveData = MutableLiveData<SimpleState?>(null)

    // 自定义日程获取状态
    val getCustomScheduleStateLiveData = MutableLiveData<SimpleDataState<List<CustomScheduleEntity>>?>(null)
    // 自定义日程删除状态
    val deleteCustomScheduleStateLiveData = MutableLiveData<SimpleState?>(null)
    // 自定义日程编辑状态
    val editCustomScheduleStateLiveData = MutableLiveData<SimpleState?>(null)

    val addScheduleToSysCalendarStateLiveData = MutableLiveData<SimpleState?>(null)

    fun getTermList() = withSimpleDataStateLiveData(getTermListStateLiveData) {
        loginRepo.doOperationRequiresLogin(coursesRepo::getTermListFromNet)
    }

    fun setCurrentTerm(term: String) {
        setCurrentTermStateLiveData.value = SimpleState.Loading

        viewModelScope.launch(Dispatchers.IO) {
            val oldTerm = currentTermFlow.first() ?: ""

            try {
                loginRepo.doOperationRequiresLogin {
                    courseScheduleSettings.term.set(term)

                    // 重新获取第一天
                    getFirstDayWithoutState()

                    // 重新获取课程
                    getCoursesWithoutState()

                    // 重新获取考试安排
                    getExamsWithoutState()

                    setCurrentTermStateLiveData.postValue(SimpleState.Success)
                }
            } catch (e: Exception) {
                try {
                    courseScheduleSettings.term.set(oldTerm)

                    // 重新获取第一天
                    getFirstDayWithoutState()

                    // 重新获取课程
                    getCoursesWithoutState()

                    // 重新获取考试安排
                    getExamsWithoutState()
                } catch (e: Exception) {
                    e.printStackTrace()
                }
                e.printStackTrace()
                setCurrentTermStateLiveData.postValue(SimpleState.Fail)
            }
        }
    }

    fun getCustomSchedules() = withSimpleDataStateLiveData(getCustomScheduleStateLiveData) {
        coursesRepo
            .getCustomSchedules()
            .first()
            .sortedBy { it.date.atTime(it.beginTime) }
    }

    fun deleteCustomSchedule(scheduleEntity: CustomScheduleEntity) = withSimpleStateLiveData(deleteCustomScheduleStateLiveData) {
        coursesRepo.deleteCustomSchedule(scheduleEntity)
    }

    fun addScheduleToSysCalendar(context: Context, schedule: CustomScheduleEntity) = withSimpleStateLiveData(addScheduleToSysCalendarStateLiveData) {
        addScheduleToSystemCalendar(context, schedule)
    }

    /** 导出课表 ICS 的状态。⚠️ 失败要**带原因** —— 响应形状没实测过，出错时得看到服务端回了什么。 */
    internal sealed interface IcsExport {
        object Idle : IcsExport
        object Loading : IcsExport
        object Done : IcsExport
        data class Failed(val message: String) : IcsExport
    }

    val exportIcsStateLiveData = MutableLiveData<IcsExport>(IcsExport.Idle)

    /**
     * 把**服务端生成**的课表 ICS 交给系统日历。
     *
     * ## 为什么不自己拼 ICS
     *
     * 教务的节假日调整、单双周、补课这些规则官方那边已经算好了。
     * 我们本地也有一套课表数据，但自己拼只会拼出一份对不上的日历 ——
     * 这是个「看着能做、做了会错」的功能，所以用 `/api/jxzxehall/schedule_ics`。
     */
    fun exportScheduleIcs(context: Context, term: String) {
        if (exportIcsStateLiveData.value is IcsExport.Loading) return
        exportIcsStateLiveData.value = IcsExport.Loading
        viewModelScope.launch(Dispatchers.IO) {
            // 清理旧版落在 USB MTP 可见的外部目录里的 .ics / last_error.txt
            cleanLegacyExternalIcs(context)
            // ⚠️ 必须有超时：服务端要现生成整个学期的日历，慢是正常的，
            // 但**永久转圈**是 bug（按钮会一直灰着，用户以为卡死）。
            // 真机上第一版就是卡在 Loading 不动，所以这里兜一层。
            val result = runCatching {
                withTimeout(EXPORT_TIMEOUT_MS) {
                    val bytes = loginRepo.doOperationRequiresLogin { coursesRepo.scheduleIcsFromNet(term) }
                    openIcsInCalendarApp(context, term, bytes)
                }
            }
            val state = result.fold(
                onSuccess = { IcsExport.Done },
                onFailure = {
                    val rawMessage = if (it is TimeoutCancellationException) {
                        "服务端 ${EXPORT_TIMEOUT_MS / 1000} 秒内没给出来，稍后再试"
                    } else {
                        it.message ?: it::class.simpleName ?: "未知错误"
                    }
                    val message = LogRedact.mask(rawMessage).take(200)
                    // release 包日志被 strip：脱敏后的失败详情落内部 cacheDir（配 FileProvider cache-path）
                    runCatching {
                        val detail = LogRedact.mask("${it::class.java.name}\n${it.message}\n\n${it.stackTraceToString()}")
                        val dir = File(context.cacheDir, "ics").apply { mkdirs() }
                        File(dir, "last_error.txt").writeText(detail)
                    }
                    IcsExport.Failed(message)
                },
            )
            exportIcsStateLiveData.postValue(state)
        }
    }

    private fun cleanLegacyExternalIcs(context: Context) {
        runCatching {
            val legacyDir = File(context.getExternalFilesDir(null), "ics")
            legacyDir.listFiles()?.forEach { file -> if (file.isFile) file.delete() }
            legacyDir.delete()
        }
    }

    private companion object {
        /** 服务端要现生成整学期日历，给足时间但不无限等。 */
        const val EXPORT_TIMEOUT_MS = 60_000L
    }

    /** 写盘 → FileProvider → 交给能处理 `text/calendar` 的 App。 */
    private fun openIcsInCalendarApp(context: Context, term: String, bytes: ByteArray) {
        val dir = File(context.cacheDir, "ics").apply { mkdirs() }
        val safeTerm = term.replace(Regex("[^0-9A-Za-z\\-]"), "")
        val file = File(dir, "schedule-$safeTerm.ics")
        file.writeBytes(bytes)

        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        val intent = Intent(Intent.ACTION_VIEW)
            .setDataAndType(uri, "text/calendar")
            .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        // 用 chooser：就算系统没有任何日历 App 能接，至少不会静默无反应
        context.startActivity(
            Intent.createChooser(intent, "导入课表到日历").addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
        )
    }

    fun updateCustomSchedule(
        scheduleEntity: CustomScheduleEntity,
        scheduleCreateInfo: ScheduleCreateInfo
    ) = withSimpleStateLiveData(editCustomScheduleStateLiveData) {
        coursesRepo.updateCustomSchedule(
            scheduleCreateInfo.toEntity().copy(
                id = scheduleEntity.id,
            )
        )
    }

    /**
     * 改写**单个**显示开关（见 [CalendarToggle] 的事故说明）。
     *
     * 绝不要再回到「把整个 SettingData 写一遍」：那会让首帧占位值（全 false）
     * 顺手把用户没碰过的开关关掉。
     */
    fun setToggle(toggle: CalendarToggle, value: Boolean) = withScope {
        when (toggle) {
            CalendarToggle.Saturday -> courseScheduleSettings.showSaturday.set(value)
            CalendarToggle.Sunday -> courseScheduleSettings.showSunday.set(value)
            CalendarToggle.Border -> courseScheduleSettings.showBorder.set(value)
            CalendarToggle.HighlightToday -> courseScheduleSettings.highlightToday.set(value)
            CalendarToggle.Divider -> courseScheduleSettings.showDivider.set(value)
            CalendarToggle.CurrentTime -> courseScheduleSettings.showCurrentTime.set(value)
            CalendarToggle.ExamInfo -> courseScheduleSettings.showExamInfo.set(value)
        }
    }

    private suspend fun getFirstDayWithoutState() {
        val term = currentTermFlow.first() ?: throw Exception("no term")
        val firstDay = coursesRepo.getFirstDayFromNet(term)
        courseScheduleSettings.firstDay.set(firstDay)
    }

    fun getFirstDay() = withSimpleStateLiveData(getFirstDayStateLiveData) {
        loginRepo.doOperationRequiresLogin(this::getFirstDayWithoutState)
    }

    private suspend fun getCoursesWithoutState() {
        val term = currentTermFlow.first() ?: throw Exception("no term")
        val courses = coursesRepo.getCoursesFromNet(term)
        coursesRepo.saveCourses(courses)
    }

    fun getCourses() = withSimpleStateLiveData(getCoursesStateLiveData) {
        loginRepo.doOperationRequiresLogin(this::getCoursesWithoutState)
    }

    private suspend fun getExamsWithoutState() {
        val term = currentTermFlow.first() ?: throw Exception("no term")

        val exams = coursesRepo.getExamsFromNet(term)
        coursesRepo.saveExams(exams)
    }

    fun getExams() = withSimpleDataStateLiveData(getExamsStateLiveData) {
        // 额外统计这次更新实际更新了几条考试信息 (我是急急国王.jpg)
        val previousExams = coursesRepo.getExamsFromLocal().first()

        loginRepo.doOperationRequiresLogin(this::getExamsWithoutState)

        val nowExams = coursesRepo.getExamsFromLocal().first()

        val updateCount = nowExams.count { nowExam ->
            previousExams.none { prevExam ->
                nowExam.copy(id = prevExam.id) == prevExam
            }
        }

        updateCount
    }

    fun setTimeTable(timeTableStr: String) = withSimpleStateLiveData(setTimeTableStateLiveData) {
        courseScheduleSettings.timeTable.set(timeTableStr.toTimeTable())
    }
}