package com.dailychineseword.widget

import androidx.compose.ui.unit.dp
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * One row and four by two are the same band: the same box model, the same two to four split,
 * the same sentence ladder — only set on a higher step. These tests pin that, plus the
 * contract the taller card relies on: the sentence still fits its own height, and its hanzi
 * and translation are never cut.
 */
class BandMetricsTest {

    private val band = bandMetrics(373.dp, 99.dp)
    private val room = bandMetrics(373.dp, 210.dp)

    private fun used(type: BandSentenceType): Float =
        1.32f * type.hanzi.value * type.hanziLines +
            1.25f * type.pinyin.value * (type.pinyinLines + type.englishLines) + 2f

    private fun roomType(hanzi: Int, pinyin: Int = hanzi * 3, english: Int = hanzi * 2) =
        bandSentenceType(hanzi, pinyin, english, room.sentenceWidth, room.sentenceHeight, room.sentenceScale)

    @Test
    fun `the two bands share one box model`() {
        assertEquals(band.padding.value, room.padding.value, 0.01f)
        assertEquals(band.wordWidth.value, room.wordWidth.value, 0.01f)
        assertEquals(band.sentenceWidth.value, room.sentenceWidth.value, 0.01f)
        assertTrue(room.roomy && !band.roomy)
    }

    @Test
    fun `the measured columns are the ones the band was designed around`() {
        assertEquals(114f, band.wordWidth.value, 0.5f)
        assertEquals(222f, band.sentenceWidth.value, 0.5f)
        assertEquals(79f, band.sentenceHeight.value, 0.01f)
        assertEquals(190f, room.sentenceHeight.value, 0.01f)
    }

    @Test
    fun `the taller card is set one step larger`() {
        assertTrue(room.hanziCap > band.hanziCap)
        assertTrue(room.lonelyHanzi.value > band.lonelyHanzi.value)
        assertTrue(room.pinyin.value > band.pinyin.value)
        assertTrue(room.english.value > band.english.value)
        assertTrue(room.sentenceScale.maxHanzi > band.sentenceScale.maxHanzi)
        assertTrue(room.lonelyPinyin.value > band.lonelyPinyin.value)
        assertTrue(room.lonelyEnglish.value > band.lonelyEnglish.value)
        assertEquals(band.hanziFloor, room.hanziFloor, 0.01f)
    }

    @Test
    fun `the taller card gives the character more of its column`() {
        assertTrue(room.hanziClearance < band.hanziClearance)
        val two = (room.wordWidth.value - room.hanziClearance) / (2 * 0.95f)
        assertEquals(room.hanziCap, two.coerceAtMost(room.hanziCap), 0.01f)
        for (length in 3..4) {
            val roomy = (room.wordWidth.value - room.hanziClearance) / (length * 0.95f)
            val banded = (band.wordWidth.value - band.hanziClearance) / (length * 0.95f)
            assertTrue(roomy > banded)
        }
    }

    @Test
    fun `the taller card never sets a sentence smaller than the band does`() {
        for (length in 2..31) {
            val oneRow = bandSentenceType(length, length * 3, length * 2, band.sentenceWidth, band.sentenceHeight)
            val twoRow = roomType(length)
            assertTrue(twoRow.hanzi.value >= oneRow.hanzi.value)
        }
    }

    @Test
    fun `the sentence fits the taller card`() {
        for (length in 2..31) {
            assertTrue(used(roomType(length)) <= room.sentenceHeight.value - 3f)
        }
    }

    @Test
    fun `the taller sentence hanzi is never truncated`() {
        for (length in listOf(4, 8, 12, 17, 22, 28, 31)) {
            val t = roomType(length)
            val perLine = (room.sentenceWidth.value / (t.hanzi.value * 0.95f)).toInt()
            val needed = (length + perLine - 1) / perLine
            assertTrue(needed <= t.hanziLines)
        }
    }

    @Test
    fun `the taller translation is never truncated`() {
        for (length in listOf(4, 8, 17, 31)) {
            val english = length * 3
            val t = roomType(length, english = english)
            val perLine = (room.sentenceWidth.value / (t.english.value * 0.58f)).toInt()
            val needed = (english + perLine - 1) / perLine
            assertTrue(needed <= t.englishLines)
        }
    }

    @Test
    fun `the taller ladder stays inside its own bounds`() {
        for (length in 2..31) {
            val t = roomType(length)
            assertTrue(t.hanzi.value in 12f..24f)
            assertTrue(t.pinyin.value in 11f..16f)
            assertEquals(t.pinyin.value, t.english.value, 0.001f)
            assertTrue(t.hanziLines in 1..3)
            assertTrue(t.englishLines in 1..3)
        }
    }
}
