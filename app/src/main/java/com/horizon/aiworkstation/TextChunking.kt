package com.horizon.aiworkstation

/** A half-open range into the original String; no chunk-sized copies are retained. */
internal data class TextChunk(
    val index: Int,
    val total: Int,
    val start: Int,
    val endExclusive: Int,
    val startLine: Int,
    val endLine: Int
)

/**
 * Splits text into contiguous ranges. Every original character appears exactly
 * once and in the original order; line breaks stay with the preceding chunk.
 * The returned list stores offsets only, not copies of the file contents.
 */
internal fun splitTextIntoChunks(text: String, maxChars: Int = 8_000): List<TextChunk> {
    require(maxChars > 0) { "maxChars must be positive" }
    if (text.isEmpty()) return emptyList()

    val ranges = ArrayList<IntRange>()
    var start = 0
    while (start < text.length) {
        var end = minOf(start + maxChars, text.length)
        if (end < text.length) {
            val newline = text.lastIndexOf('\n', end - 1)
            if (newline >= start + maxChars / 2) {
                end = newline + 1
            }
            // Never split a UTF-16 surrogate pair (for example an emoji).
            if (end > start && Character.isHighSurrogate(text[end - 1]) &&
                Character.isLowSurrogate(text[end])
            ) {
                end--
            }
        }
        if (end <= start) {
            // A single Unicode code point can require two UTF-16 code units.
            end = minOf(start + maxOf(maxChars, 2), text.length)
        }
        ranges.add(start until end)
        start = end
    }

    var currentLine = 1
    return ranges.mapIndexed { index, range ->
        val startLine = currentLine
        var endLine = currentLine
        for (position in range.first..range.last) {
            if (text[position] == '\\n') {
                endLine = currentLine
                currentLine++
            } else {
                endLine = currentLine
            }
        }
        TextChunk(
            index = index + 1,
            total = ranges.size,
            start = range.first,
            endExclusive = range.last + 1,
            startLine = startLine,
            endLine = endLine
        )
    }
}
