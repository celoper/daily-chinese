package com.dailychineseword.work

import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import androidx.glance.appwidget.updateAll
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.dailychineseword.settings.SettingsRepository
import com.dailychineseword.widget.DailyChineseWordWidget
import com.dailychineseword.widget.WordWidgetReceiver

/** Repaints the widget for the new slot, then schedules the following one. */
class WordRefreshWorker(
    context: Context,
    parameters: WorkerParameters,
) : CoroutineWorker(context, parameters) {

    override suspend fun doWork(): Result {
        val context = applicationContext
        if (!widgetsExist(context)) return Result.success()

        return try {
            DailyChineseWordWidget().updateAll(context)
            reschedule(context)
            Result.success()
        } catch (error: Exception) {
            // The chain must survive a failed repaint, otherwise the widget freezes for good.
            reschedule(context)
            Result.retry()
        }
    }

    private suspend fun reschedule(context: Context) {
        WordSchedule.schedule(context, SettingsRepository.get(context).current().intervalMinutes)
    }

    /** Removing the last widget cancels the chain; this also stops a run already in flight. */
    private fun widgetsExist(context: Context): Boolean {
        val manager = AppWidgetManager.getInstance(context)
        val receiver = ComponentName(context, WordWidgetReceiver::class.java)
        return manager.getAppWidgetIds(receiver).isNotEmpty()
    }
}