package com.horizon.aiworkstation

import org.junit.Assert.*
import org.junit.Test

class TextChunkingTest {
    @Test fun preservesEveryCharacterAcrossChunks() {
        val source = ("第一行：中文🙂\n" + "x".repeat(7_991) + "\n").repeat(4)
        val chunks = splitTextIntoChunks(source, 8_000)
        assertTrue(chunks.size > 1)
        assertEquals(
            source,
            chunks.joinToString("") { source.substring(it.start, it.endExclusive) }
        )
    }

    @Test fun chunksDoNotExceedConfiguredSize() {
        val source = "文本".repeat(20_001)
        val chunks = splitTextIntoChunks(source, 4_096)
        assertTrue(chunks.all { it.endExclusive - it.start <= 4_096 })
        assertEquals(chunks.size, chunks.first().total)
        chunks.forEachIndexed { index, chunk -> assertEquals(index + 1, chunk.index) }
    }

    @Test fun keepsNewlineAtEndOfPreviousChunkWhenPossible() {
        val source = "a".repeat(4_000) + "\n" + "b".repeat(4_500)
        val chunks = splitTextIntoChunks(source, 8_000)
        assertTrue(source.substring(chunks.first().start, chunks.first().endExclusive).endsWith("\n"))
        assertEquals(source, chunks.joinToString("") { source.substring(it.start, it.endExclusive) })
    }

    @Test fun tracksOriginalLineRangesForEveryChunk() {
        val source = "line1\\nline2\\nline3\\nline4\\n"
        val chunks = splitTextIntoChunks(source, 7)
        assertTrue(chunks.size > 1)
        assertEquals(listOf(1, 2, 3, 4), chunks.map { it.startLine })
        assertEquals(listOf(1, 2, 3, 4), chunks.map { it.endLine })
    }

    @Test fun longLinesCanSpanChunksWithoutChangingTheirSourceLineNumber() {
        val source = "abcdefghij\\nX\\n"
        val chunks = splitTextIntoChunks(source, 4)
        assertEquals(listOf(1, 1, 1, 2), chunks.map { it.startLine })
        assertEquals(listOf(1, 1, 1, 2), chunks.map { it.endLine })
    }
    @Test fun neverSplitsUtf16SurrogatePairs() {
        val source = "x".repeat(7_999) + "🙂" + "y".repeat(8_000)
        val chunks = splitTextIntoChunks(source, 8_000)
        assertEquals(source, chunks.joinToString("") { source.substring(it.start, it.endExclusive) })
        chunks.dropLast(1).forEach { chunk ->
            assertFalse(
                Character.isHighSurrogate(source[chunk.endExclusive - 1]) &&
                    Character.isLowSurrogate(source[chunk.endExclusive])
            )
        }
    }

    @Test fun handlesEmptyAndSingleChunkInputs() {
        assertTrue(splitTextIntoChunks("").isEmpty())
        val chunks = splitTextIntoChunks("short", 8)
        assertEquals(1, chunks.size)
        assertEquals("short", "short".substring(chunks[0].start, chunks[0].endExclusive))
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectsNonPositiveChunkSize() {
        splitTextIntoChunks("content", 0)
    }
}
