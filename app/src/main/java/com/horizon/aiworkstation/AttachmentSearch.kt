package com.horizon.aiworkstation

internal data class AttachmentLineMatch(
    val lineNumber: Int,
    val text: String
)

/** Case-insensitive literal search; returns one-based line numbers. */
internal fun searchAttachmentLines(
    content: String,
    query: String,
    maxResults: Int = 8
): List<AttachmentLineMatch> {
    require(query.isNotBlank()) { "搜索词不能为空" }
    require(maxResults in 1..20) { "结果数量必须为 1 到 20" }
    val needle = query.lowercase(java.util.Locale.ROOT)
    val matches = ArrayList<AttachmentLineMatch>()
    for ((index, line) in content.lineSequence().withIndex()) {
        if (line.lowercase(java.util.Locale.ROOT).contains(needle)) {
            matches.add(AttachmentLineMatch(index + 1, line.take(600)))
            if (matches.size >= maxResults) return matches
        }
    }
    return matches
}

/** Read a bounded line range without splitting the entire file into an array. */
internal fun readAttachmentLines(
    content: String,
    startLine: Int,
    lineCount: Int
): List<AttachmentLineMatch> {
    require(startLine >= 1) { "起始行必须从 1 开始" }
    require(lineCount in 1..20) { "每次最多读取 20 行" }
    val result = ArrayList<AttachmentLineMatch>()
    val endExclusive = startLine + lineCount
    for ((index, line) in content.lineSequence().withIndex()) {
        val lineNumber = index + 1
        if (lineNumber >= startLine && lineNumber < endExclusive) {
            result.add(AttachmentLineMatch(lineNumber, line.take(500)))
        }
        if (lineNumber >= endExclusive) return result
    }
    return result
}
