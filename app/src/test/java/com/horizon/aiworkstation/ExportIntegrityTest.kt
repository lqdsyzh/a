package com.horizon.aiworkstation

import java.io.ByteArrayInputStream
import java.nio.charset.StandardCharsets
import java.security.MessageDigest
import org.junit.Assert.*
import org.junit.Test

class ExportIntegrityTest {
    private fun sha256(bytes: ByteArray): String =
        MessageDigest.getInstance("SHA-256").digest(bytes).joinToString("") { "%02x".format(it) }

    @Test fun verifiesExactUtf8DocumentBytes() {
        val bytes = "Horizon AI\n中文内容 🚀\n".toByteArray(StandardCharsets.UTF_8)
        val actual = digestExportStream(ByteArrayInputStream(bytes))
        assertEquals(bytes.size.toLong(), actual.byteCount)
        assertTrue(isVerifiedExport(bytes.size.toLong(), sha256(bytes), actual))
    }

    @Test fun rejectsSameLengthButDifferentContent() {
        val expected = "report".toByteArray(StandardCharsets.UTF_8)
        val actual = digestExportStream(ByteArrayInputStream("reporT".toByteArray(StandardCharsets.UTF_8)))
        assertFalse(isVerifiedExport(expected.size.toLong(), sha256(expected), actual))
    }

    @Test fun rejectsTruncatedDocument() {
        val expected = "complete document".toByteArray(StandardCharsets.UTF_8)
        val actual = digestExportStream(ByteArrayInputStream("complete".toByteArray(StandardCharsets.UTF_8)))
        assertFalse(isVerifiedExport(expected.size.toLong(), sha256(expected), actual))
    }

    @Test fun hashesEmptyStreamDeterministically() {
        val actual = digestExportStream(ByteArrayInputStream(byteArrayOf()))
        assertEquals(0L, actual.byteCount)
        assertTrue(isVerifiedExport(0L, sha256(byteArrayOf()), actual))
    }
}
