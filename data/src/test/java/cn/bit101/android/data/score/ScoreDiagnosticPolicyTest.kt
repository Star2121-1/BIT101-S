package cn.bit101.android.data.score

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class ScoreDiagnosticPolicyTest {

    @Test
    fun `release构建不落任何诊断文件`() {
        val cacheDir = File("/data/user/0/cn.bit101.android/cache")
        ScoreDiagnosticPolicy.LEGACY_EXTERNAL_FILES.forEach { name ->
            assertNull(ScoreDiagnosticPolicy.debugTarget(cacheDir, false, name))
        }
    }

    @Test
    fun `debug构建只写cacheDir白名单子目录且拒绝越界`() {
        val cacheDir = File("/data/user/0/cn.bit101.android/cache")
        ScoreDiagnosticPolicy.LEGACY_EXTERNAL_FILES.forEach { name ->
            val target = ScoreDiagnosticPolicy.debugTarget(cacheDir, true, name)
            assertEquals(File(File(cacheDir, "score_debug"), name), target)
        }
        assertNull(ScoreDiagnosticPolicy.debugTarget(cacheDir, true, "../secret.txt"))
        assertNull(ScoreDiagnosticPolicy.debugTarget(cacheDir, true, "other.json"))
    }

    @Test
    fun `旧版外部残留清理目标精确且不越界`() {
        val ext = File("/storage/emulated/0/Android/data/cn.bit101.android/files")
        val targets = ScoreDiagnosticPolicy.legacyExternalTargets(ext)
        assertEquals(3, targets.size)
        assertTrue(targets.all { it.parentFile == ext })
        assertTrue(targets.map { it.name }.containsAll(listOf("score_debug.json", "score_debug_cur.json", "score_debug_all.json")))
        assertTrue(ScoreDiagnosticPolicy.legacyExternalTargets(null).isEmpty())
    }

    @Test
    fun `cleanDetail脱敏学号URL参数与Bearer并限长`() {
        val raw = "GET https://x.example/score?username=1120241355&password=abc123 " +
            "Authorization: Bearer eyJhbGciOiJIUzI1NiJ9.payload.sig " + "a".repeat(500)
        val cleaned = ScoreDiagnosticPolicy.cleanDetail(raw) ?: error("不应为 null")
        assertFalse(cleaned.contains("1120241355"))
        assertFalse(cleaned.contains("password=abc123"))
        assertFalse(cleaned.contains("eyJhbGciOiJIUzI1NiJ9"))
        assertTrue(cleaned.length <= ScoreDiagnosticPolicy.DETAIL_MAX_LEN)
        assertEquals(null, ScoreDiagnosticPolicy.cleanDetail(null))
    }
}
