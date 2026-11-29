package com.dailychineseword.widget

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * How the tall card is set: a word block at the top, the example along the bottom.
 *
 * [hanzi], [pinyin] and [english] are the word's three lines, [meaningLines] how many lines
 * the meaning may take, [sentenceScale] the ceiling its example is sized against and
 * [exampleRoom] the height that example has to live in.
 */
internal data class TallMetrics(
    val hanzi: TextUnit,
    val pinyin: TextUnit,
    val english: TextUnit,
    val meaningLines: Int,
    val sentenceScale: BandScale,
    val exampleRoom: Dp,
)

/** One rung of the tall ladder: type sizes and the example's ceiling together. */
private data class TallStep(
    val hanzi: Int,
    val pinyin: Int,
    val english: Int,
    val scale: BandScale,
)

/**
 * The tall card's type for a card measured at [width] by [height], holding a word of
 * [hanziLength] characters.
 *
 * The card is the only one that grows in both directions without changing composition, so
 * its type is read from the height it is given: three rows set the character at 44 sp, four
 * rows at 52, five at 60, and the example climbs the same ladder three steps behind so it
 * stays quieter than the word. The example is also sized per sentence — see
 * [bandSentenceType] — because a full width block still runs out of room for a thirty
 * character sentence, and a fixed 13 sp footnote is what made the taller cards look empty.
 *
 * The character is capped by the width before the ladder: a four character word at 60 sp
 * would need 228 dp of a card that may be only 240 dp wide.
 */
internal fun tallMetrics(width: Dp, height: Dp, hanziLength: Int): TallMetrics {
    val contentWidth = (width - 28.dp).coerceAtLeast(120.dp)
    val room = (height - 28.dp).coerceAtLeast(120.dp)
    val step = when {
        // Five rows and up: 520 dp on the measured device, 492 dp of content.
        room >= 460.dp -> TallStep(60, 18, 16, BandScale.Tallest)
        // Four rows: 420 dp, 392 dp of content.
        room >= 340.dp -> TallStep(52, 17, 15, BandScale.Taller)
        // Three rows: 310 dp, 282 dp of content.
        room >= 260.dp -> TallStep(44, 15, 14, BandScale.Tall)
        // Just above the two row band: the card has height for a sentence, not for scale.
        else -> TallStep(36, 14, 13, BandScale.TallSmall)
    }
    val widest = (contentWidth.value / (hanziLength * CJK_EM_TALL)).toInt()
    val hanzi = minOf(step.hanzi, widest).coerceAtLeast(20)

    // What the word block above the example already spends: the chip, its gap, and three
    // lines of text at the line heights the widget's other tiers are measured with.
    val wordBlock = CHIP_ROW_HEIGHT + 4f + 1.32f * hanzi + 2f + 1.25f * step.pinyin + 3f +
        1.25f * step.english * MEANING_LINES
    val exampleRoom = (room.value - wordBlock - EXAMPLE_GAP).coerceAtLeast(48f).dp

    return TallMetrics(
        hanzi = hanzi.sp,
        pinyin = step.pinyin.sp,
        english = step.english.sp,
        meaningLines = MEANING_LINES,
        sentenceScale = step.scale,
        exampleRoom = exampleRoom,
    )
}

/** A hanzi advances about one em, as on the band: the same estimate, one card later. */
private const val CJK_EM_TALL = 0.95f

/** The chip's own line plus its padding, which the example's room is measured from. */
private const val CHIP_ROW_HEIGHT = 22f

/** A tall card is the one size that can afford two lines of meaning under the character. */
private const val MEANING_LINES = 2

/** The hairline and the air around it, kept out of the example's budget. */
private const val EXAMPLE_GAP = 12f
