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

    @Test fun enforcesUtf8ByteLimitRatherThanCharacterCount() {
        assertTrue(isAgentExportContentWithinLimit("完成".repeat(20)))
        assertFalse(isAgentExportContentWithinLimit("中".repeat(MAX_AGENT_EXPORT_BYTES / 3 + 1)))
        assertFalse(isAgentExportContentWithinLimit(""))
    }
}
