package com.horizon.aiworkstation

import java.io.ByteArrayInputStream
import java.io.IOException
import java.nio.charset.StandardCharsets
import org.junit.Assert.*
import org.junit.Test

class HttpResponseReaderTest {
    @Test fun readsUtf8TextWithinLimit() {
        val expected = "Horizon AI · 中文 · 🚀"
        val bytes = expected.toByteArray(StandardCharsets.UTF_8)
        assertEquals(expected, readUtf8Bounded(ByteArrayInputStream(bytes), bytes.size))
    }

    @Test fun acceptsResponseExactlyAtByteLimit() {
        val bytes = "0123456789".toByteArray(StandardCharsets.UTF_8)
        assertEquals("0123456789", readUtf8Bounded(ByteArrayInputStream(bytes), 10))
    }

    @Test fun rejectsResponseThatExceedsByteLimit() {
        val bytes = "0123456789A".toByteArray(StandardCharsets.UTF_8)
        try {
            readUtf8Bounded(ByteArrayInputStream(bytes), 10)
            fail("Expected oversized response to be rejected")
        } catch (expected: IOException) {
            assertTrue(expected.message.orEmpty().contains("安全上限"))
        }
    }

    @Test fun enforcesLimitAgainstUtf8BytesNotCharacterCount() {
        val bytes = "中文".toByteArray(StandardCharsets.UTF_8)
        try {
            readUtf8Bounded(ByteArrayInputStream(bytes), 5)
            fail("Expected multibyte response to exceed the byte limit")
        } catch (_: IOException) {
            // Each Chinese character occupies three UTF-8 bytes.
        }
    }

    @Test fun rejectsNonPositiveLimit() {
        try {
            readUtf8Bounded(ByteArrayInputStream(byteArrayOf()), 0)
            fail("Expected invalid limit to be rejected")
        } catch (_: IllegalArgumentException) {
            // Expected.
        }
    }
}
