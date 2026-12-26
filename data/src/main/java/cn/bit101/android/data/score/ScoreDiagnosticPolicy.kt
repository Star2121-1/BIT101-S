package cn.bit101.android.data.score

import cn.bit101.android.data.repo.PiiRedact
import java.io.File

/**
 * 成绩查询诊断落盘与错误详情的隐私策略（纯函数，便于 JVM 单测守卫）。
 *
 * 背景：旧实现把完整成绩 JSON（含课程名/分数/学号字段）写到 `getExternalFilesDir(null)`，
 * 无 `BuildConfig.DEBUG` 限制，正常「本学期空、全学年非空」分支也会写，且从不清理；
 * 外部私有目录在 USB MTP 下对电脑可见。现在：
 * - 只在 debug 构建写诊断文件，且写到内部 `cacheDir/score_debug/`（系统可回收，USB 不可见）；
 * - 升级后首次 `load` / `syncAndDiff` 都会清理旧版外置 `score_debug*.json` 残留；
 * - 上屏与持久化的 `detail` 先脱敏再限长。
 */
internal object ScoreDiagnosticPolicy {
    val LEGACY_EXTERNAL_FILES: Set<String> = setOf(
        "score_debug.json",
        "score_debug_cur.json",
        "score_debug_all.json",
    )
    const val CACHE_SUBDIR = "score_debug"
    const val DETAIL_MAX_LEN = 300

    private val SENSITIVE_KV = Regex(
        """((?<![A-Za-z0-9_])(?:ticket|token|access_token|code|password|passwd|pwd|username|session|jsessionid)=)([^&\s"';<>]+)""",
        RegexOption.IGNORE_CASE,
    )
    private val BEARER = Regex("""(?i)(Bearer\s+)[\w.~\-+/=]+""")

    /** 旧版外部目录待清理文件；externalFilesDir 为 null（未挂载）时返回空列表。 */
    fun legacyExternalTargets(externalFilesDir: File?): List<File> {
        externalFilesDir ?: return emptyList()
        return LEGACY_EXTERNAL_FILES.sorted().map { File(externalFilesDir, it) }
    }

    /** 仅 debug 构建且名字在白名单内才允许写入内部 cacheDir/score_debug/。 */
    fun debugTarget(cacheDir: File, isDebugBuild: Boolean, name: String): File? {
        if (!isDebugBuild || name !in LEGACY_EXTERNAL_FILES) return null
        return File(File(cacheDir, CACHE_SUBDIR), name)
    }

    fun cleanDetail(raw: String?): String? = raw?.let {
        val masked = SENSITIVE_KV.replace(BEARER.replace(PiiRedact.mask(it)) { m -> m.groupValues[1] + "***" }) {
            m -> m.groupValues[1] + "***"
        }
        masked.take(DETAIL_MAX_LEN)
    }
}
