package com.horizon.aiworkstation

import java.nio.charset.StandardCharsets

internal const val MAX_AGENT_EXPORT_BYTES = 200 * 1024

internal data class AgentExportSpec(
    val fileName: String,
    val mimeType: String
)

/** Allow only bounded, user-visible document exports with an explicit extension. */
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

internal fun isAgentExportContentWithinLimit(content: String): Boolean {
    val byteCount = content.toByteArray(StandardCharsets.UTF_8).size
    return content.isNotBlank() && byteCount <= MAX_AGENT_EXPORT_BYTES
}
