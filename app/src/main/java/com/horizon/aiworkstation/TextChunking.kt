package com.horizon.aiworkstation

internal data class TextChunk(
    val index: Int,
    val total: Int,
    val content: String
)

/**
 * Splits text into contiguous chunks. Every original character appears exactly
 * once and in the original order; line breaks are kept with the preceding chunk.
 */
internal fun splitTextIntoChunks(text: String, maxChars: Int = 8_000): List<TextChunk> {
    require(maxChars > 0) { "maxChars must be positive" }
    if (text.isEmpty()) return emptyList()

    val pieces = ArrayList<String>()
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
        pieces.add(text.substring(start, end))
        start = end
    }

    return pieces.mapIndexed { index, piece ->
        TextChunk(index = index + 1, total = pieces.size, content = piece)
    }
}
