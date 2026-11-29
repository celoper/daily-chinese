package com.dailychineseword.data

import java.io.File
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.BeforeClass
import org.junit.Test

/** Guards the bundled asset against a broken regeneration. */
class VocabularyDataTest {

    @Test
    fun `every entry has the fields the widget prints`() {
        val broken = WORDS.filter {
            it.hanzi.isBlank() || it.pinyin.isBlank() || it.english.isBlank()
        }

        assertEquals(emptyList<HskWord>(), broken)
    }

    @Test
    fun `levels stay inside the seven HSK bands`() {
        val outside = WORDS.filter { it.level !in 1..7 }

        assertEquals(emptyList<HskWord>(), outside)
    }

    @Test
    fun `all seven levels are represented`() {
        assertEquals((1..7).toSet(), WORDS.map { it.level }.toSet())
    }

    @Test
    fun `no entry is stored twice under the same hanzi and pinyin`() {
        val duplicates = WORDS
            .groupBy { it.hanzi to it.pinyin }
            .filterValues { it.size > 1 }
            .keys

        assertEquals(emptySet<Pair<String, String>>(), duplicates)
    }

    @Test
    fun `different readings of one hanzi are kept apart`() {
        val readings = WORDS.filter { it.hanzi == "行" }.map { it.pinyin }.toSet()

        assertTrue("行 should keep both readings, saw $readings", readings.size > 1)
    }

    @Test
    fun `example sentences are complete when present`() {
        val examples = WORDS.mapNotNull { it.example }
        val broken = examples.filter {
            it.hanzi.isBlank() || it.pinyin.isBlank() || it.english.isBlank()
        }

        assertTrue("expected a good share of examples", examples.size > WORDS.size / 2)
        assertEquals(emptyList<HskExample>(), broken)
    }

    @Test
    fun `tones are written as marks, not numbers`() {
        val numeric = WORDS.filter { entry -> entry.pinyin.any { it.isDigit() } }

        assertEquals(emptyList<HskWord>(), numeric)
    }

    companion object {
        private val JSON = Json { ignoreUnknownKeys = true }

        private lateinit var WORDS: List<HskWord>

        @BeforeClass
        @JvmStatic
        fun load() {
            val asset = File("src/main/assets/hsk_vocab.json")
            assertTrue("missing ${asset.absolutePath}", asset.exists())
            WORDS = JSON.decodeFromString<List<HskWord>>(asset.readText())
        }
    }
}