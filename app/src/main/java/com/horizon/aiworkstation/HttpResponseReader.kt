package com.horizon.aiworkstation

import java.io.ByteArrayOutputStream
import java.io.InputStream
import java.io.IOException
import java.nio.charset.StandardCharsets

internal object HttpResponseLimits {
    const val MAX_CHAT_RESPONSE_BYTES = 1_048_576
    const val MAX_MODEL_CATALOG_BYTES = 2_097_152
}

/**
 * Read a UTF-8 HTTP response with a strict byte ceiling.
 * The limit is checked while streaming, not after allocating the full body.
 */
internal fun readUtf8Bounded(input: InputStream, maxBytes: Int): String {
    require(maxBytes > 0) { "响应字节上限必须大于 0" }
    val output = ByteArrayOutputStream(minOf(maxBytes, 8192))
    val buffer = ByteArray(8192)
    var total = 0
    while (true) {
        val count = input.read(buffer)
        if (count < 0) break
        if (count == 0) continue
        if (count > maxBytes - total) {
            throw IOException("HTTP 响应超过安全上限（" + maxBytes + " 字节），已停止读取。")
        }
        output.write(buffer, 0, count)
        total += count
    }
    return String(output.toByteArray(), StandardCharsets.UTF_8)
}
