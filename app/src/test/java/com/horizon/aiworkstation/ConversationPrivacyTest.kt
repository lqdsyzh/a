package com.horizon.aiworkstation

import org.junit.Assert.*
import org.junit.Test

class ConversationPrivacyTest {
    @Test fun redactsLocalAttachmentSearchResults() {
        val result = redactToolContentForHistory("search_attachments", "身份证号码：123")
        assertFalse(result.contains("123"))
        assertTrue(result.contains("未保存在聊天历史"))
    }

    @Test fun redactsLocalAttachmentLineReads() {
        val result = redactToolContentForHistory("read_attachment_lines", "private line")
        assertFalse(result.contains("private line"))
    }

    @Test fun identifiesStorageOnlyToolAnnotations() {
        assertTrue(isLocalToolStorageField("tool", "tool_name"))
        assertFalse(isLocalToolStorageField("assistant", "tool_name"))
        assertFalse(isLocalToolStorageField("tool", "tool_call_id"))
        assertFalse(isLocalToolStorageField("tool", "content"))
    }

    @Test fun preservesNonFileToolResults() {
        assertEquals("2 + 2 = 4", redactToolContentForHistory("calculate", "2 + 2 = 4"))
        assertEquals("https://example.com", redactToolContentForHistory("search_web", "https://example.com"))
    }
}
