package com.dailychineseword.widget

import android.content.Context
import androidx.glance.GlanceId
import androidx.glance.action.ActionParameters
import androidx.glance.appwidget.action.ActionCallback
import androidx.glance.appwidget.updateAll
import com.dailychineseword.settings.SettingsRepository

/**
 * One step forward inside the slot that is on screen, shared by every surface that asks.
 *
 * The big view calls [step] from its own composition; the Glance callback stays so a card tap
 * can still ask for the same word without the panel in the way.
 */
class NextWordAction : ActionCallback {

    override suspend fun onAction(
        context: Context,
        glanceId: GlanceId,
        parameters: ActionParameters,
    ) {
        step(context)
    }

    companion object {

        /** Advances the current slot and repaints every widget. */
        suspend fun step(context: Context) {
            val settings = SettingsRepository.get(context)
            val slot = System.currentTimeMillis() / settings.current().intervalMs
            settings.advance(slot)
            DailyChineseWordWidget().updateAll(context)
        }
    }
}