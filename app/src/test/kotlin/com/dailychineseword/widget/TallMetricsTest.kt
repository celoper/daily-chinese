package com.dailychineseword.widget

import androidx.compose.ui.unit.dp
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * The tall card is the only one that grows without changing composition, so its type has to
 * be read from the height it is given: four rows must not be a three row card with a hole in
 * it, and the example must never grow past the character it is an example of.
 */
class TallMetricsTest {

    private val three = tallMetrics(373.dp, 310.dp, 2)
    private val four = tallMetrics(373.dp, 420.dp, 2)
    private val five = tallMetrics(373.dp, 520.dp, 2)

    private fun used(type: BandSentenceType): Float =
        1.32f * type.hanzi.value * type.hanziLines +
            1.25f * type.pinyin.value * (type.pinyinLines + type.englishLines) + 2f

    @Test
    fun `each row of height buys a bigger character`() {
        assertTrue(three.hanzi.value < four.hanzi.value)
        assertTrue(four.hanzi.value < five.hanzi.value)
    }

    @Test
    fun `each row of height buys a bigger example`() {
        assertTrue(three.sentenceScale.maxHanzi < four.sentenceScale.maxHanzi)
        assertTrue(four.sentenceScale.maxHanzi < five.sentenceScale.maxHanzi)
        assertTrue(three.exampleRoom < four.exampleRoom)
        assertTrue(four.exampleRoom < five.exampleRoom)
    }

    @Test
    fun `the example never outranks the character`() {
        for (metrics in listOf(three, four, five)) {
            assertTrue(metrics.sentenceScale.maxHanzi < metrics.hanzi.value)
        }
    }

    @Test
    fun `the example room leaves the word its own block`() {
        for ((metrics, height) in listOf(three to 310.dp, four to 420.dp, five to 520.dp)) {
            assertTrue(metrics.exampleRoom.value <= height.value - 28f - 90f)
            assertTrue(metrics.exampleRoom.value >= 48f)
        }
    }

    @Test
    fun `a long word is capped by the width before the height`() {
        val narrow = tallMetrics(240.dp, 520.dp, 4)
        val widest = (240f - 28f) / (4 * 0.95f)
        assertTrue(narrow.hanzi.value <= widest)
        assertTrue(narrow.hanzi.value < five.hanzi.value)
    }

    @Test
    fun `the example there is a full width sentence that fits its room`() {
        val type = bandSentenceType(9, 30, 22, 345.dp, four.exampleRoom, four.sentenceScale)
        assertTrue(used(type) <= four.exampleRoom.value)
        assertTrue(type.hanzi.value > 24f)
    }

    @Test
    fun `a three row example spends the width a band does not have`() {
        // A long sentence is where the full width pays: the band's 222 dp column runs out
        // first, so four by three sets the same sentence larger than four by two does.
        val tall = bandSentenceType(30, 90, 60, 345.dp, three.exampleRoom, three.sentenceScale)
        val band = bandSentenceType(30, 90, 60, 222.dp, 190.dp, BandScale.Room)
        assertTrue("tall=${tall} room=${three.exampleRoom} used=${used(tall)} band=${band}", tall.hanzi.value > band.hanzi.value)
        assertTrue("tall=${tall} room=${three.exampleRoom} used=${used(tall)}", used(tall) <= three.exampleRoom.value)
    }

    @Test
    fun `the three row example is no longer a 13 sp footnote`() {
        val short = bandSentenceType(9, 30, 22, 345.dp, three.exampleRoom, three.sentenceScale)
        val long = bandSentenceType(30, 90, 60, 345.dp, three.exampleRoom, three.sentenceScale)
        assertTrue("short=${short} long=${long} room=${three.exampleRoom}", short.hanzi.value >= 20f && long.hanzi.value >= 18f && short.pinyin.value >= 13f)
    }
}
