package com.horizon.aiworkstation

import java.io.InputStream
import java.security.MessageDigest

internal data class ExportStreamDigest(
    val byteCount: Long,
    val sha256: String
)

/** Hash a saved document by streaming it back from Android's document provider. */
internal fun digestExportStream(input: InputStream): ExportStreamDigest {
    val digest = MessageDigest.getInstance("SHA-256")
    val buffer = ByteArray(8192)
    var total = 0L
    while (true) {
        val count = input.read(buffer)
        if (count < 0) break
        if (count == 0) continue
        digest.update(buffer, 0, count)
        total += count.toLong()
    }
    val hash = digest.digest().joinToString("") { "%02x".format(it) }
    return ExportStreamDigest(total, hash)
}

internal fun isVerifiedExport(
    expectedBytes: Long,
    expectedSha256: String,
    actual: ExportStreamDigest
): Boolean = expectedBytes == actual.byteCount &&
    expectedSha256.equals(actual.sha256, ignoreCase = true)
