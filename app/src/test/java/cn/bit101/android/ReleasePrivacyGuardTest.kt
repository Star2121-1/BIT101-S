package cn.bit101.android

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.w3c.dom.Element
import java.io.File
import javax.xml.parsers.DocumentBuilderFactory

/**
 * 发布包隐私配置守卫（纯 JVM 解析 XML，不依赖 Android 运行时）：
 * 1. 旧版 `backup_rules.xml` 与新版 `data_extraction_rules.xml` 的 `<cloud-backup>` /
 *    `<device-transfer>` 三个 section 的 exclude 集合必须完全一致；
 * 2. 新版规则的 `<exclude>` 绝不能写在 `<data-extraction-rules>` 顶层（AOSP 会静默忽略）；
 * 3. 成绩表缓存 / 状态、ICS 导出与旧版外置诊断文件必须排除在云备份与换机直传之外；
 * 4. `file_paths.xml` 的 `ics` 必须指向内部 `cache-path`（不暴露到 USB MTP 可见的外部目录）。
 */
class ReleasePrivacyGuardTest {

    private fun repoRoot(): File {
        var dir: File? = File(System.getProperty("user.dir")).absoluteFile
        repeat(6) {
            val d = dir ?: return@repeat
            if (File(d, "features/theme").isDirectory && File(d, "app").isDirectory) return d
            dir = d.parentFile
        }
        error("找不到仓库根（user.dir=${System.getProperty("user.dir")}）")
    }

    private fun parse(file: File) = DocumentBuilderFactory.newInstance()
        .apply { isNamespaceAware = false }
        .newDocumentBuilder()
        .parse(file)
        .apply { documentElement.normalize() }

    private fun directChildrenByTag(parent: Element, tag: String): List<Element> =
        (0 until parent.childNodes.length)
            .map { parent.childNodes.item(it) }
            .filterIsInstance<Element>()
            .filter { it.tagName == tag }

    private fun excludesUnder(section: Element): Set<String> =
        directChildrenByTag(section, "exclude").map {
            "${it.getAttribute("domain")}:${it.getAttribute("path")}"
        }.toSet()

    @Test
    fun `三处备份排除集合一致且无顶层exclude`() {
        val xmlDir = File(repoRoot(), "features/common/src/main/res/xml")
        val legacy = parse(File(xmlDir, "backup_rules.xml")).documentElement
        val modern = parse(File(xmlDir, "data_extraction_rules.xml")).documentElement

        assertTrue("data-extraction-rules 顶层不允许直接写 exclude", directChildrenByTag(modern, "exclude").isEmpty())

        val legacySet = excludesUnder(legacy)
        val cloud = directChildrenByTag(modern, "cloud-backup").singleOrNull()
            ?: error("缺少 <cloud-backup> section")
        val transfer = directChildrenByTag(modern, "device-transfer").singleOrNull()
            ?: error("缺少 <device-transfer> section")
        assertEquals("cloud-backup 与 backup_rules 排除项不一致", legacySet, excludesUnder(cloud))
        assertEquals("device-transfer 与 backup_rules 排除项不一致", legacySet, excludesUnder(transfer))
    }

    @Test
    fun `成绩缓存与ICS及旧诊断残留不进备份`() {
        val modern = parse(File(repoRoot(), "features/common/src/main/res/xml/data_extraction_rules.xml")).documentElement
        val cloud = excludesUnder(directChildrenByTag(modern, "cloud-backup").single())
        val required = setOf(
            "file:score_snapshot.json",
            "file:score_table_cache.txt",
            "file:score_last_check_status",
            "external:logcat",
            "external:ics",
            "external:score_debug.json",
            "external:score_debug_cur.json",
            "external:score_debug_all.json",
        )
        required.forEach { rule ->
            assertTrue("缺少备份排除规则 $rule", rule in cloud)
        }
    }

    @Test
    fun `FileProvider的ics只映射内部缓存目录`() {
        val doc = parse(File(repoRoot(), "app/src/main/res/xml/file_paths.xml")).documentElement
        val children = (0 until doc.childNodes.length).mapNotNull { doc.childNodes.item(it) as? Element }
        val ics = children.filter { it.getAttribute("name") == "ics" }
        assertEquals("应恰有一个 name=ics 的映射", 1, ics.size)
        assertEquals("ics 必须使用 cache-path", "cache-path", ics.single().tagName)
        assertFalse("不得保留 external-files-path 的 ics 映射", children.any {
            it.tagName == "external-files-path" && it.getAttribute("path").trimStart('/').startsWith("ics")
        })
    }
}
