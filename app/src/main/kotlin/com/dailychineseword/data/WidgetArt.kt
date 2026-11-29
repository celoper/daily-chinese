package com.dailychineseword.data

/** The two paintings the card can put behind the word. */
enum class WidgetArt { Sun, Mist }

/**
 * Which painting a given card carries.
 *
 * The backdrop turns over with the word, not with the repaint: the slot moves once per
 * interval and the offset once per Next, so their parity changes exactly when the word does,
 * while a settings change — which repaints without touching either — keeps the picture it had.
 * A card that flickered between two paintings every time a switch moved would read as a bug.
 *
 * [Math.floorMod] rather than `%`, so a slot before the epoch cannot flip the parity around
 * zero and break the alternation at the boundary.
 */
fun artFor(slot: Long, offset: Int): WidgetArt =
    if (Math.floorMod(slot + offset, 2L) == 0L) WidgetArt.Sun else WidgetArt.Mist
