package com.dailychineseword.data

import kotlin.random.Random

/**
 * Which word is on the widget, as a pure function of the clock and the user's levels.
 *
 * The word is derived, never stored: slot = time / interval, and the index inside the
 * slot comes from a seeded draw, so the same slot always yields the same word and a
 * process death changes nothing. [offset] is the only stored nudge, and it exists so
 * the Next button can walk forward from the drawn word without inventing a history.
 *
 * [previous] lets a caller suppress an instant repeat: pass the word that was on screen
 * for the *previous* slot, never the one for this slot, or coming back to the widget
 * would keep shuffling it.
 */
object WordSelection {

    fun candidates(words: List<HskWord>, levels: Set<Int>): List<HskWord> =
        if (levels.isEmpty()) emptyList() else words.filter { it.level in levels }

    fun select(
        words: List<HskWord>,
        levels: Set<Int>,
        slot: Long,
        offset: Int = 0,
        previous: HskWord? = null,
    ): HskWord? {
        val pool = candidates(words, levels)
        if (pool.isEmpty()) return null

        val size = pool.size
        var index = Math.floorMod(Random(slot).nextInt(size) + offset, size)
        if (size > 1 && previous != null && pool[index] == previous) {
            index = (index + 1) % size
        }
        return pool[index]
    }
}