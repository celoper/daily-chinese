package com.dailychineseword.settings

/** What the widget shows and how often it changes. */
data class AppSettings(
    val levels: Set<Int> = DEFAULT_LEVELS,
    val intervalMinutes: Int = DEFAULT_INTERVAL_MINUTES,
    val showExample: Boolean = true,
) {
    val intervalMs: Long get() = intervalMinutes * 60_000L

    companion object {
        val DEFAULT_LEVELS: Set<Int> = setOf(1, 2, 3)
        const val DEFAULT_INTERVAL_MINUTES: Int = 180

        /** The six choices offered in settings, in minutes. */
        val INTERVALS: List<Int> = listOf(30, 60, 180, 360, 720, 1440)

        const val HSK_7_9: Int = 7
    }
}