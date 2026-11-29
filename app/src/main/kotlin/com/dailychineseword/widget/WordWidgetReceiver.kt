package com.dailychineseword.widget

import android.content.Context
import android.content.Intent
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.updateAll
import com.dailychineseword.settings.SettingsRepository
import com.dailychineseword.work.WordSchedule
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class WordWidgetReceiver : GlanceAppWidgetReceiver() {

    override val glanceAppWidget: GlanceAppWidget = DailyChineseWordWidget()

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    override fun onEnabled(context: Context) {
        super.onEnabled(context)
        scope.launch {
            val settings = SettingsRepository.get(context).current()
            WordSchedule.schedule(context, settings.intervalMinutes)
        }
    }

    override fun onDisabled(context: Context) {
        super.onDisabled(context)
        WordSchedule.cancel(context)
    }

    /**
     * An update can leave an already placed widget on its loading layout: the host rebinds it,
     * and if the fresh process dies before provideGlance finishes nothing asks again until the
     * next scheduled slot. Repainting here gives that widget a second chance straight away.
     */
    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        if (intent.action == Intent.ACTION_MY_PACKAGE_REPLACED) {
            val pending = goAsync()
            scope.launch {
                try {
                    glanceAppWidget.updateAll(context)
                } finally {
                    pending.finish()
                }
            }
        }
    }
}