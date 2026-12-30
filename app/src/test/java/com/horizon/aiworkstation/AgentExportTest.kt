package com.horizon.aiworkstation

import org.junit.Assert.*
import org.junit.Test

class AgentExportTest {
    @Test fun permitsSupportedFileTypesAndMimes() {
        assertEquals(AgentExportSpec("report.md", "text/markdown"), normalizeAgentExportFileName("report.md"))
        assertEquals(AgentExportSpec("data.csv", "text/csv"), normalizeAgentExportFileName("data.csv"))
        assertEquals(AgentExportSpec("data.json", "application/json"), normalizeAgentExportFileName("data.json"))
        assertEquals(AgentExportSpec("page.html", "text/html"), normalizeAgentExportFileName("page.html"))
        assertEquals(AgentExportSpec("main.kt", "text/plain"), normalizeAgentExportFileName("main.kt"))
    }

    @Test fun stripsPathComponentsButDoesNotAllowUnsupportedExtensions() {
        assertEquals("report.md", normalizeAgentExportFileName("../../report.md")?.fileName)
        assertNull(normalizeAgentExportFileName("report.pdf"))
        assertNull(normalizeAgentExportFileName("README"))
        assertNull(normalizeAgentExportFileName(".secret"))
    }

    @Test fun rejectsEmptyOversizedAndControlCharacterNames() {
        assertNull(normalizeAgentExportFileName(" "))
        assertNull(normalizeAgentExportFileName("a".repeat(121) + ".txt"))
        assertNull(normalizeAgentExportFileName("bad\nname.txt"))
    }

    @Test fun acceptsContentLargerThanTheFormer200KbLimit() {
        val content = "中".repeat(100_000)
        assertTrue(content.toByteArray(Charsets.UTF_8).size > 200 * 1024)
        assertTrue(isAgentExportContentValid(content))
    }

    @Test fun rejectsBlankExportContent() {
        assertFalse(isAgentExportContentValid(""))
        assertFalse(isAgentExportContentValid("   "))
    }

    @Test fun streamsLargeUtf8ContentWithoutFormerSizeLimit() {
        val content = "平板 Agent 文件导出测试。".repeat(30_000)
        val output = java.io.ByteArrayOutputStream()
        writeAgentExportContent(content, output)
        val bytes = output.toByteArray()
        assertTrue(bytes.size > 200 * 1024)
        assertEquals(content, String(bytes, Charsets.UTF_8))
    }

    @Test fun multipleChunksPreserveExactOrderAndUtf8Text() {
        val output = java.io.ByteArrayOutputStream()
        val chunks = listOf("第一部分：", "中文内容🌍", "\n第三部分。")
        chunks.forEach { writeAgentExportContent(it, output) }
        assertEquals(chunks.joinToString(""), String(output.toByteArray(), Charsets.UTF_8))
    }
}
