package com.horizon.aiworkstation

import java.io.InputStream
import java.io.InputStreamReader
import java.nio.charset.CodingErrorAction
import java.nio.charset.StandardCharsets

/**
 * Reads the complete UTF-8 text stream without an application-defined byte cap.
 * The caller remains responsible for device-memory and downstream model-context limits.
 */
internal fun readUtf8TextFile(input: InputStream): String {
    val decoder = StandardCharsets.UTF_8.newDecoder()
        .onMalformedInput(CodingErrorAction.REPORT)
        .onUnmappableCharacter(CodingErrorAction.REPORT)
    val result = StringBuilder()
    InputStreamReader(input, decoder).use { reader ->
        val buffer = CharArray(8192)
        while (true) {
            val count = reader.read(buffer)
            if (count < 0) break
            for (index in 0 until count) {
                require(buffer[index] != '\u0000') {
                    "文件包含二进制数据，已拒绝导入。"
                }
            }
            result.append(buffer, 0, count)
        }
    }
    require(result.isNotBlank()) { "文件为空或没有可读取的文本内容。" }
    return result.toString()
}
