package cn.bit101.android.data.school

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class LibCatalogLogicTest {

    @Test
    fun `关键词校验拒绝空白超长和控制字符`() {
        assertTrue(LibCatalogLogic.isValidKeyword("深入理解计算机系统"))
        assertFalse(LibCatalogLogic.isValidKeyword("   "))
        assertFalse(LibCatalogLogic.isValidKeyword("a".repeat(100)))
        assertFalse(LibCatalogLogic.isValidKeyword("book\nsleep"))
    }

    @Test
    fun `构造检索体从模板出发并强制写入馆代码与分页`() {
        val tpl = """{"searchFieldContent":"测试","searchField":"title","groupCode":null,"page":99,"rows":50}"""
        val body = LibCatalogLogic.buildSearchBody(tpl)
        assertNotNull(body)
        assertTrue(body!!.contains("\"groupCode\":\"800305\""))
        assertTrue(body.contains("\"searchFieldContent\":\"测试\""))
        assertTrue(body.contains("\"rows\":15") || body.contains("\"rows\": 15"))
    }

    @Test
    fun `解析书目结果区分真零条与接口失败`() {
        assertNull(LibCatalogLogic.parseSearchResponse("""{"success":false,"message":"元数据异常","data":null}"""))
        assertNull(LibCatalogLogic.parseSearchResponse("not json"))

        val empty = LibCatalogLogic.parseSearchResponse(
            """{"success":true,"data":{"numFound":0,"searchResult":[],"levelResultList":[]}}"""
        )
        assertNotNull(empty)
        assertEquals(0, empty!!.numFound)
        assertTrue(empty.books.isEmpty())

        val real = LibCatalogLogic.parseSearchResponse(REAL_SEARCH_JSON)
        assertNotNull(real)
        assertEquals(6, real!!.numFound)
        val b = real.books.first()
        assertEquals(796174L, b.recordId)
        assertTrue(b.title.contains("深入理解计算机系统"))
        assertEquals("TP3/1581", b.callNo)
        assertEquals(2, b.physicalCount)
        assertEquals(2, b.onShelfCount)
        // 第 2 条 onShelfCountI 为 null 时保留 null，不能瞎写成 0
        assertNull(real.books[1].onShelfCount)
        // 第 3 条没有 callNoOne 但有 callNo 数组 → 兜底取第一个索书号
        assertEquals("TP3/427", real.books[2].callNo)
    }

    @Test
    fun `服务端拒绝时提取错误文案而不泄露脏内容`() {
        assertEquals("系统访问中断，请稍后再试！", LibCatalogLogic.serverErrorMessage("""{"success":false,"message":"系统访问中断，请稍后再试！"}"""))
        assertNull(LibCatalogLogic.serverErrorMessage("not json"))
        assertNull(LibCatalogLogic.serverErrorMessage("""{"success":false,"message":""}"""))
    }

    @Test
    fun `册次解析严格区分书架在架与服务台待取`() {
        assertNull(LibCatalogLogic.parseItemsResponse("""{"success":false,"errCode":7000104}"""))

        val list = LibCatalogLogic.parseItemsResponse(REAL_ITEMS_JSON)
        assertNotNull(list)
        assertEquals(3, list!!.size)

        assertTrue(list[0].onOriginalShelf)
        assertTrue(list[0].statusLabel.contains("在架"))

        // 关键边界：processType 是「在架」，但 curLocationId(71)!=locationId(8)，书在良乡总服务台
        assertFalse(list[1].onOriginalShelf)
        assertTrue("文案应指出当前在总服务台: ${list[1].statusLabel}", list[1].statusLabel.contains("良乡总服务台"))
        assertTrue(list[1].statusLabel.contains("在架"))

        // 借出状态：永不判在原书架
        assertFalse(list[2].onOriginalShelf)
        assertTrue(list[2].statusLabel.contains("应还"))
    }

    companion object {
        private val REAL_SEARCH_JSON = """
        {"success":true,"data":{"numFound":6,"searchResult":[
          {"recordId":796174,"title":"深入理解计算机系统 : a programmer's perspective","author":"(美) 兰德尔 E.布莱恩特著","publisher":"机械工业出版社","isbn":"978-7-111-54493-7","publishYear":"2016","physicalCount":2,"onShelfCountI":2,"callNoOne":"TP3/1581","docName":"图书"},
          {"recordId":610905,"title":"深入理解计算机系统","author":"Randal E. Bryant著","publisher":"机械工业出版社","isbn":"978-7-111-32133-0","publishYear":"2011","physicalCount":2,"onShelfCountI":null,"callNoOne":"TP3/1326","docName":"图书"},
          {"recordId":259866,"title":"深入理解计算机系统","author":"Brian","publisher":"中国电力出版社","isbn":"7-5083-2175-8","publishYear":"2004","physicalCount":4,"callNo":["TP3/427","TP3/X"],"docName":"图书"}
        ]}}
        """.trimIndent()

        private val REAL_ITEMS_JSON = """
        {"success":true,"data":[
          {"itemId":1,"callNo":"TP3/1581","locationId":8,"locationName":"中关村校区图书馆-中关村中文自科开架-3层","curLocationId":8,"curLocationName":"中关村校区图书馆-中关村中文自科开架-3层","processType":"在架"},
          {"itemId":2,"callNo":"TP3/1326","locationId":8,"locationName":"中关村校区图书馆-中关村中文自科开架-3层","curLocationId":71,"curLocationName":"良乡校区图书馆-良乡总服务台","processType":"在架"},
          {"itemId":3,"callNo":"TP3/1326","locationId":8,"locationName":"中关村校区图书馆-中关村中文自科开架-3层","curLocationId":8,"curLocationName":"中关村校区图书馆-中关村中文自科开架-3层","processType":"外借-应还日期:2026-11-18"}
        ]}
        """.trimIndent()
    }
}
