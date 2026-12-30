package com.horizon.aiworkstation

import java.io.OutputStream
import java.io.OutputStreamWriter
import java.nio.charset.StandardCharsets

internal data class AgentExportSpec(
    val fileName: String,
    val mimeType: String
)

/** Allow user-visible text exports with an explicit, supported extension. */
internal fun normalizeAgentExportFileName(rawName: String): AgentExportSpec? {
    val name = rawName.trim()
        .replace('\\', '/')
        .substringAfterLast('/')
        .trim()
    if (name.isBlank() || name.length > 120 || name.startsWith(".")) return null
    if (name.any { it.isISOControl() }) return null

    val extension = name.substringAfterLast('.', "").lowercase()
    val mimeType = when (extension) {
        "txt", "log", "properties", "sh", "kt", "kts", "java", "py",
        "js", "ts", "css", "sql", "gradle", "toml" -> "text/plain"
        "md", "markdown" -> "text/markdown"
        "csv", "tsv" -> "text/csv"
        "json" -> "application/json"
        "html", "htm" -> "text/html"
        "xml" -> "application/xml"
        "yaml", "yml" -> "text/yaml"
        else -> return null
    }
    return AgentExportSpec(name, mimeType)
}

/** No app-imposed file-size limit; empty content is still rejected. */
internal fun isAgentExportContentValid(content: String): Boolean = content.isNotBlank()

/** Stream UTF-8 characters to the selected destination without copying the whole file to a byte array. */
internal fun writeAgentExportContent(content: String, output: OutputStream) {
    OutputStreamWriter(output, StandardCharsets.UTF_8).use { writer ->
        writer.write(content)
    }
}
