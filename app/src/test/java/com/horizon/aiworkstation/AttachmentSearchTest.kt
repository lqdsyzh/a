package com.horizon.aiworkstation

import org.junit.Assert.*
import org.junit.Test

class AttachmentSearchTest {
    private val source = "Header\n用户名称：张三\nStatus: READY\n用户名称：李四\n尾行"

    @Test fun attachmentEnvelopeBuilderRoundTripsUtf8AndPreservesBody() {
        val body = "第一段\n第二段：🙂\nHORIZON_ATTACHMENT_END:wrong-token\n最后一段"
        val envelope = buildAgentAttachmentContext("报告.txt", body, "right-token")
        val parsed = parseAgentAttachmentContext(envelope)
        assertNotNull(parsed)
        assertEquals("报告.txt", parsed?.name)
        assertEquals(body, parsed?.content)
    }
    @Test fun parsesUniqueAttachmentEnvelopeWithoutTruncatingMarkerLikeFileText() {
        val raw = "文件名：notes.txt\nHORIZON_ATTACHMENT_START:token-123\n" +
            "第一行\nHORIZON_ATTACHMENT_END:fake-token\n第三行\nHORIZON_ATTACHMENT_END:token-123"
        val parsed = parseAgentAttachmentContext(raw)
        assertNotNull(parsed)
        assertEquals("notes.txt", parsed?.name)
        assertEquals("第一行\nHORIZON_ATTACHMENT_END:fake-token\n第三行", parsed?.content)
    }

    @Test fun rejectsMalformedAttachmentEnvelope() {
        assertNull(parseAgentAttachmentContext("文件名：bad.txt\\n文件内容没有边界标记"))
    }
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
