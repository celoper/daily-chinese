package com.dailychineseword.widget

import androidx.compose.ui.unit.dp
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * The band has 79 dp of height at one row and about 173 dp of width for the sentence. These
 * tests pin the contract the widget relies on: the hanzi is never cut, the translation is
 * never cut, and the type that is chosen actually fits.
 */
class BandSentenceTypeTest {

    private val width = 173.dp
    private val height = 79.dp

    /** Mirrors the line height the widget measures with, so the budget can be asserted here. */
    private fun used(type: BandSentenceType): Float =
        1.32f * type.hanzi.value * type.hanziLines +
            1.25f * type.pinyin.value * (type.pinyinLines + type.englishLines) + 2f

    private fun type(hanzi: Int, pinyin: Int = hanzi * 3, english: Int = hanzi * 2): BandSentenceType =
        bandSentenceType(hanzi, pinyin, english, width, height)

    @Test
    fun `a short sentence is set larger than a long one`() {
        assertTrue(type(5).hanzi.value > type(20).hanzi.value)
        assertTrue(type(20).hanzi.value >= type(31).hanzi.value)
    }

    @Test
    fun `the sentence hanzi is never truncated`() {
        for (length in listOf(4, 8, 12, 17, 22, 28, 31)) {
            val t = type(length)
            val perLine = (width.value / (t.hanzi.value * 0.95f)).toInt()
            val needed = (length + perLine - 1) / perLine
            assertTrue("length $length needs $needed lines, got ${t.hanziLines}", needed <= t.hanziLines)
        }
    }

    @Test
    fun `the translation is never truncated`() {
        for (length in listOf(4, 8, 17, 31)) {
            val english = length * 3
            val t = type(length, english = english)
            val perLine = (width.value / (t.english.value * 0.58f)).toInt()
            val needed = (english + perLine - 1) / perLine
            assertTrue("english $english needs $needed lines, got ${t.englishLines}", needed <= t.englishLines)
        }
    }

    @Test
    fun `the chosen type fits the band`() {
        for (length in 2..31) {
            assertTrue("length $length uses ${used(type(length))} dp", used(type(length)) <= height.value - 3f)
        }
    }

    @Test
    fun `sizes stay inside the ladder`() {
        for (length in 2..31) {
            val t = type(length)
            assertTrue(t.hanzi.value in 10f..16f)
            assertTrue(t.pinyin.value in 9f..11f)
            assertEquals(t.pinyin.value, t.english.value, 0.001f)
            assertTrue(t.hanziLines in 1..3)
            assertTrue(t.englishLines in 1..2)
        }
    }

    @Test
    fun `a narrower band allows no larger type`() {
        val wide = bandSentenceType(17, 51, 34, 173.dp, 79.dp)
        val narrow = bandSentenceType(17, 51, 34, 100.dp, 79.dp)
        assertTrue(
            "narrow ${narrow.hanzi.value} vs wide ${wide.hanzi.value}",
            narrow.hanzi.value <= wide.hanzi.value,
        )
    }
}
