package com.horizon.aiworkstation

import org.junit.Assert.*
import org.junit.Test

class TextChunkingTest {
    @Test fun preservesEveryCharacterAcrossChunks() {
        val source = ("第一行：中文🙂\n" + "x".repeat(7_991) + "\n") .repeat(4)
        val chunks = splitTextIntoChunks(source, 8_000)
        assertTrue(chunks.size > 1)
        assertEquals(source, chunks.joinToString("") { it.content })
    }

    @Test fun chunksDoNotExceedConfiguredSize() {
        val source = "文本".repeat(20_001)
        val chunks = splitTextIntoChunks(source, 4_096)
        assertTrue(chunks.all { it.content.length <= 4_096 })
        assertEquals(chunks.size, chunks.first().total)
        chunks.forEachIndexed { index, chunk -> assertEquals(index + 1, chunk.index) }
    }

    @Test fun keepsNewlineAtEndOfPreviousChunkWhenPossible() {
        val source = "a".repeat(4_000) + "\n" + "b".repeat(4_500)
        val chunks = splitTextIntoChunks(source, 8_000)
        assertTrue(chunks.first().content.endsWith("\n"))
        assertEquals(source, chunks.joinToString("") { it.content })
    }

    @Test fun handlesEmptyAndSingleChunkInputs() {
        assertTrue(splitTextIntoChunks("").isEmpty())
        assertEquals(listOf("short"), splitTextIntoChunks("short", 8).map { it.content })
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectsNonPositiveChunkSize() {
        splitTextIntoChunks("content", 0)
    }
}
