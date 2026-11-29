package com.dailychineseword.widget

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * How the sentence is set in the band.
 *
 * [hanzi] and [hanziLines] describe the sentence itself, [pinyin] its reading, [english] the
 * translation. They are not always the same size: see [bandSentenceType].
 */
internal data class BandSentenceType(
    val hanzi: TextUnit,
    val hanziLines: Int,
    val pinyin: TextUnit,
    val pinyinLines: Int,
    val english: TextUnit,
    val englishLines: Int,
)

/**
 * The ladder a card's sentence is set on.
 *
 * One row and four by two are the same band: same padding, same two to four split, same
 * hairline, same tap rules. What the taller card gained is height, so the only thing that
 * changes is this ladder — where the sentence's size search starts, how large the body may
 * get, and how many hanzi lines still leave room for a two line reading. The tall card uses
 * the same search with its own rungs, because a sentence set across the whole width of a four
 * row card has the room a band only has in its own column.
 */
internal data class BandScale(
    val maxHanzi: Int,
    val minHanzi: Int,
    val maxBody: Int,
    val minBody: Int,
    /** How many hanzi lines still leave room for a two line reading. */
    val flatHanziLines: Int,
) {
    companion object {
        /** One row: about 79 dp of content and 222 dp for the sentence. */
        val Band = BandScale(
            maxHanzi = 16,
            minHanzi = 10,
            maxBody = 11,
            minBody = 9,
            flatHanziLines = 1,
        )

        /** Four by two: about 186 dp of content, so the sentence starts four steps higher. */
        val Room = BandScale(
            maxHanzi = 24,
            minHanzi = 12,
            maxBody = 16,
            minBody = 11,
            flatHanziLines = 2,
        )

        /**
         * The tall card, which sets its sentence across the whole width instead of a column,
         * so the same height buys a larger size. Three rungs, one per height step, and each
         * ceiling stays about two thirds of the character's on that rung: 22 against 36 where
         * the card has just cleared two rows, 28 against 44 at three rows, 34 against 52 at
         * four, 38 against 60 above that.
         */
        val TallSmall = BandScale(
            maxHanzi = 22,
            minHanzi = 11,
            maxBody = 13,
            minBody = 9,
            flatHanziLines = 1,
        )

        val Tall = BandScale(
            maxHanzi = 28,
            minHanzi = 12,
            maxBody = 16,
            minBody = 10,
            flatHanziLines = 2,
        )

        val Taller = BandScale(
            maxHanzi = 34,
            minHanzi = 12,
            maxBody = 18,
            minBody = 10,
            flatHanziLines = 2,
        )

        val Tallest = BandScale(
            maxHanzi = 38,
            minHanzi = 12,
            maxBody = 20,
            minBody = 10,
            flatHanziLines = 2,
        )
    }
}

/**
 * Where a band puts its columns and how large its type is set, for a card measured at
 * [width] by [height]. Both sizes read their numbers from here, so they cannot drift into two
 * compositions that merely look alike.
 */
internal data class BandMetrics(
    val roomy: Boolean,
    val padding: Dp,
    val wordWidth: Dp,
    val sentenceWidth: Dp,
    val sentenceHeight: Dp,
    val sentenceScale: BandScale,
    /** Ceiling for a character with a sentence beside it: the height is what buys it. */
    val hanziCap: Float,
    val hanziFloor: Float,
    /**
     * What the floating badge takes off the word column. On one row the character is centred
     * under the badge, so a wide word would slide beneath it; on four by two the character
     * sits far below the corner, so almost none of the column has to be given up.
     */
    val hanziClearance: Float,
    /** A character with no sentence beside it takes the whole card, so it is set larger. */
    val lonelyHanzi: TextUnit,
    val lonelyPinyin: TextUnit,
    val lonelyEnglish: TextUnit,
    val pinyin: TextUnit,
    val english: TextUnit,
)

/**
 * One box model for both bands: 10 dp of padding, two gutters of 8 dp around a 1 dp hairline,
 * and what is left split two to four. Only the height is read for the type, because the width
 * at four cells is the same 373 dp whether the card is one row or two.
 */
internal fun bandMetrics(width: Dp, height: Dp): BandMetrics {
    val roomy = height >= 135.dp
    val content = (width - 20.dp).coerceAtLeast(120.dp)
    val split = (content - 17.dp).coerceAtLeast(90.dp)
    return BandMetrics(
        roomy = roomy,
        padding = 10.dp,
        wordWidth = split * 0.34f,
        sentenceWidth = split * 0.66f,
        sentenceHeight = (height - 20.dp).coerceAtLeast(60.dp),
        sentenceScale = if (roomy) BandScale.Room else BandScale.Band,
        // The character stays the loudest thing on the card: 40 sp against the sentence's 22
        // on the taller card, 24 against 16 on the band.
        hanziCap = if (roomy) 40f else 24f,
        // Never below 12 sp: a four character word on a narrow card has about 52 dp of column,
        // and that is already standing room only.
        hanziFloor = 12f,
        hanziClearance = if (roomy) 36f else 56f,
        // The card with no sentence is a poster of one word: two thirds of the height is spent
        // on the character, and the reading and the meaning grow with it or they read as
        // footnotes to a headline.
        lonelyHanzi = if (roomy) 52.sp else 28.sp,
        lonelyPinyin = if (roomy) 20.sp else 11.sp,
        lonelyEnglish = if (roomy) 17.sp else 10.sp,
        pinyin = if (roomy) 14.sp else 11.sp,
        english = if (roomy) 12.sp else 10.sp,
    )
}

/**
 * Chooses the sentence's type from its own length, so that a short sentence is set large and
 * a long one is set small rather than clipped.
 *
 * The band gives the sentence two thirds of the four cell card, about 222 dp wide, and 79 dp
 * of height on one row or 186 dp on four by two. One fixed size cannot serve both a five
 * character sentence and a thirty-one character one: at the ceiling the long one needs four
 * lines and gets ellipsized, at the floor the short one leaves half the band empty. So the
 * size is searched from [BandScale.maxHanzi] down, and a size is taken only if the lines it
 * needs still fit the height that is there.
 *
 * The character comes first: the sentence hanzi is never truncated by this choice, up to
 * three lines. The translation is second: it may take up to three lines at the smallest body
 * size, but is not cut. The pinyin is third: it is a reading aid, the hanzi and the translation
 * already say what the sentence means, so if it cannot be whole it is the one that ellipsizes.
 * The ceiling is a property of the band, not of the sentence, because above it the sentence
 * starts competing with the character, which must stay the loudest thing on the card.
 */
internal fun bandSentenceType(
    hanziLength: Int,
    pinyinLength: Int,
    englishLength: Int,
    width: Dp,
    height: Dp,
    scale: BandScale = BandScale.Band,
): BandSentenceType {
    // The sentence size is decided first and from the top: the largest size whose lines fit is
    // the one wanted, because the sentence is the reason the band has two columns at all. Only
    // then, within that size, does the body size get chosen, preferring one that keeps the
    // pinyin whole and settling for a cut reading when nothing else fits.
    for (size in scale.maxHanzi downTo scale.minHanzi) {
        val hanziLines = linesFor(hanziLength, perLine(width, size.toFloat(), CJK_EM))
        if (hanziLines > 3) continue
        // Three lines are only affordable four steps below the ceiling, where the pinyin and
        // the translation still have room under them.
        if (hanziLines == 3 && size > scale.maxHanzi - 4) continue
        val bodyCap = minOf(scale.maxBody, (size * 0.8f).toInt()).coerceAtLeast(scale.minBody)
        var smallestThatFits: BandSentenceType? = null
        for (body in bodyCap downTo scale.minBody) {
            val pinyinNeeded = linesFor(pinyinLength, perLine(width, body.toFloat(), PINYIN_EM))
            // A flat sentence leaves room for a two line reading; a taller one does not.
            val pinyinLines = if (hanziLines <= scale.flatHanziLines) 2 else 1
            val englishNeeded = linesFor(englishLength, perLine(width, body.toFloat(), LATIN_EM))
            if (englishNeeded > 3) continue
            val used = 1.32f * size * hanziLines + 1.25f * body * (pinyinLines + englishNeeded) + 2f
            if (used > height.value - 3f) continue
            val candidate = BandSentenceType(
                hanzi = size.sp,
                hanziLines = hanziLines,
                pinyin = body.sp,
                pinyinLines = minOf(pinyinNeeded, pinyinLines),
                english = body.sp,
                englishLines = englishNeeded,
            )
            // Body sizes are tried from the largest down, so the first one that fits is also the
            // most readable; it is kept for this sentence size only if the reading stays whole.
            if (pinyinNeeded <= pinyinLines) return candidate
            if (smallestThatFits == null) smallestThatFits = candidate
        }
        if (smallestThatFits != null) return smallestThatFits
    }
    return BandSentenceType(scale.minHanzi.sp, 2, scale.minBody.sp, 1, scale.minBody.sp, 1)
}

/** A hanzi advances about one em, and the margin keeps a trailing full stop on its line. */
private const val CJK_EM = 0.95f

/** Pinyin is latin with tone marks and spaces: about six tenths of an em per character. */
private const val PINYIN_EM = 0.62f

/** Prose, measured from the translation line of the two row layout. */
private const val LATIN_EM = 0.58f

private fun perLine(width: Dp, size: Float, emWidth: Float): Int =
    (width.value / (size * emWidth)).toInt().coerceAtLeast(1)

private fun linesFor(length: Int, perLine: Int): Int = (length + perLine - 1) / perLine
