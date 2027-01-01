package com.horizon.aiworkstation

import java.io.ByteArrayInputStream
import java.nio.charset.StandardCharsets
import org.junit.Assert.*
import org.junit.Test

class TextFileReaderTest {
    @Test fun readsCompleteUtf8TextBeyondFormer64KbLimit() {
        val expected = "中文内容🙂\n".repeat(18_000)
        val actual = readUtf8TextFile(ByteArrayInputStream(expected.toByteArray(StandardCharsets.UTF_8)))
        assertEquals(expected.length, actual.length)
        assertEquals(expected, actual)
    }

    @Test fun rejectsMalformedUtf8InsteadOfReplacingBytes() {
        val invalid = byteArrayOf(0xE4.toByte(), 0xB8.toByte(), 0x20)
        try {
            readUtf8TextFile(ByteArrayInputStream(invalid))
            fail("Malformed UTF-8 should be rejected")
        } catch (_: java.nio.charset.MalformedInputException) {
            // Expected: preserve exact text rather than silently corrupting it.
        }
    }

    @Test fun rejectsBinaryNullBytes() {
        try {
            readUtf8TextFile(ByteArrayInputStream(byteArrayOf(65, 0, 66)))
            fail("NUL bytes should be rejected")
        } catch (e: IllegalArgumentException) {
            assertTrue(e.message.orEmpty().contains("二进制"))
        }
    }

    @Test fun rejectsEmptyOrWhitespaceOnlyFiles() {
        try {
            readUtf8TextFile(ByteArrayInputStream("  \n".toByteArray(StandardCharsets.UTF_8)))
            fail("Blank files should be rejected")
        } catch (e: IllegalArgumentException) {
            assertTrue(e.message.orEmpty().contains("文件为空"))
        }
    }
}
