package com.dailychineseword.work

import android.content.Context
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import java.time.Instant
import java.time.ZoneId
import java.util.concurrent.TimeUnit

/**
 * The widget changes on a fixed grid: every [intervalMinutes] from the epoch, except the
 * daily option, which lands on local midnight so the word turns over with the day.
 *
 * One one-time request is used instead of a periodic one because it lets the next run be
 * placed exactly on the grid and re-placed whenever settings change; the worker reschedules
 * itself, and WorkManager keeps the chain alive across reboots.
 */
object WordSchedule {

    private const val UNIQUE_WORK = "daily_chinese_word_refresh"
    private const val DAILY_MINUTES = 1440

    fun nextDelayMillis(intervalMinutes: Int, nowMillis: Long = System.currentTimeMillis()): Long {
        val delay = if (intervalMinutes == DAILY_MINUTES) {
            val zone = ZoneId.systemDefault()
            val today = Instant.ofEpochMilli(nowMillis).atZone(zone)
            val midnight = today.toLocalDate().plusDays(1).atStartOfDay(zone).toInstant().toEpochMilli()
            midnight - nowMillis
        } else {
            val intervalMs = intervalMinutes * 60_000L
            intervalMs - (nowMillis % intervalMs)
        }
        return delay.coerceAtLeast(1_000L)
    }

    fun schedule(context: Context, intervalMinutes: Int) {
        val request = OneTimeWorkRequestBuilder<WordRefreshWorker>()
            .setInitialDelay(nextDelayMillis(intervalMinutes), TimeUnit.MILLISECONDS)
            .build()

        WorkManager.getInstance(context)
            .enqueueUniqueWork(UNIQUE_WORK, ExistingWorkPolicy.REPLACE, request)
    }

    fun cancel(context: Context) {
        WorkManager.getInstance(context).cancelUniqueWork(UNIQUE_WORK)
    }
}