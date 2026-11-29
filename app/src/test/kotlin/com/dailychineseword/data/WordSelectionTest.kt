package com.dailychineseword.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class WordSelectionTest {

    private fun word(hanzi: String, level: Int, example: HskExample? = null) =
        HskWord(hanzi = hanzi, pinyin = "pinyin-$hanzi", english = "meaning-$hanzi", level = level, example = example)

    private val words = listOf(
        word("一", 1),
        word("二", 1),
        word("三", 1),
        word("四", 2),
        word("五", 3),
        word("六", 7),
    )

    private val everyLevel = setOf(1, 2, 3, 7)

    @Test
    fun `only words from the chosen levels are candidates`() {
        val pool = WordSelection.candidates(words, setOf(2, 7))

        assertEquals(listOf("四", "六"), pool.map { it.hanzi })
    }

    @Test
    fun `selection never leaves the chosen levels`() {
        for (slot in 0L until 500L) {
            val picked = WordSelection.select(words, setOf(1), slot)!!
            assertEquals(1, picked.level)
        }
    }

    @Test
    fun `same slot always gives the same word`() {
        val first = WordSelection.select(words, everyLevel, 1_234_567L)
        val second = WordSelection.select(words, everyLevel, 1_234_567L)

        assertEquals(first, second)
    }

    @Test
    fun `a word shown last slot is not shown again this slot`() {
        for (slot in 1L until 1_000L) {
            val previous = WordSelection.select(words, everyLevel, slot - 1)!!
            val current = WordSelection.select(words, everyLevel, slot, previous = previous)

            assertNotEquals("slot $slot repeated the previous word", previous, current)
        }
    }

    @Test
    fun `walking forward slot by slot never repeats a word`() {
        var previous: HskWord? = null

        for (slot in 1L until 2_000L) {
            val current = WordSelection.select(words, everyLevel, slot, previous = previous)
            assertNotEquals(previous, current)
            previous = current
        }
    }

    @Test
    fun `offset walks to a different word`() {
        val base = WordSelection.select(words, everyLevel, 42L)
        val next = WordSelection.select(words, everyLevel, 42L, offset = 1)

        assertNotEquals(base, next)
    }

    @Test
    fun `offset wraps around the candidate list`() {
        val base = WordSelection.select(words, setOf(1), 7L)
        val wrapped = WordSelection.select(words, setOf(1), 7L, offset = 3)

        assertEquals(base, wrapped)
    }

    @Test
    fun `words without an example are still selectable`() {
        val noExample = listOf(word("七", 1))

        assertEquals("七", WordSelection.select(noExample, setOf(1), 3L)?.hanzi)
    }

    @Test
    fun `no levels selected and empty vocabulary both give null`() {
        assertNull(WordSelection.select(words, emptySet(), 5L))
        assertNull(WordSelection.select(emptyList(), setOf(1, 2), 5L))
    }

    @Test
    fun `every candidate is reachable across slots`() {
        val seen = mutableSetOf<String>()
        for (slot in 0L until 2_000L) {
            seen += WordSelection.select(words, setOf(1), slot)!!.hanzi
        }

        assertEquals(setOf("一", "二", "三"), seen)
        assertTrue(seen.size == 3)
    }
}