package com.horizon.aiworkstation

/** A half-open range into the original String; no chunk-sized copies are retained. */
internal data class TextChunk(
    val index: Int,
    val total: Int,
    val start: Int,
    val endExclusive: Int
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
        }
        if (end <= start) end = minOf(start + maxChars, text.length)
        ranges.add(start until end)
        start = end
    }

    return ranges.mapIndexed { index, range ->
        TextChunk(index = index + 1, total = ranges.size, start = range.first, endExclusive = range.last + 1)
    }
}
