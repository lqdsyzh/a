package com.horizon.aiworkstation

import org.junit.Assert.*
import org.junit.Test

class AttachmentSearchTest {
    private val source = "Header\n用户名称：张三\nStatus: READY\n用户名称：李四\n尾行"

    @Test fun findsLiteralTextCaseInsensitivelyWithLineNumbers() {
        val matches = searchAttachmentLines(source, "用户名称")
        assertEquals(listOf(2, 4), matches.map { it.lineNumber })
        assertEquals("用户名称：张三", matches.first().text)
    }

    @Test fun supportsResultLimit() {
        val matches = searchAttachmentLines(source, "用户", maxResults = 1)
        assertEquals(1, matches.size)
        assertEquals(2, matches.first().lineNumber)
    }

    @Test fun readsOnlyRequestedLineRange() {
        val lines = readAttachmentLines(source, startLine = 2, lineCount = 2)
        assertEquals(listOf(2, 3), lines.map { it.lineNumber })
    }

    @Test fun returnsAvailableLinesAtEndOfFile() {
        val lines = readAttachmentLines(source, startLine = 4, lineCount = 20)
        assertEquals(listOf(4, 5), lines.map { it.lineNumber })
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectsBlankSearchQuery() {
        searchAttachmentLines(source, " ")
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectsUnboundedLineRead() {
        readAttachmentLines(source, startLine = 1, lineCount = 500)
    }
}
