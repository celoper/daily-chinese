package com.dailychineseword.settings

import android.annotation.SuppressLint
import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.dailychineseword.data.HskWord
import com.dailychineseword.data.WidgetArt
import com.dailychineseword.data.WordSelection
import com.dailychineseword.data.artFor
import java.io.IOException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.settingsDataStore: DataStore<Preferences> by preferencesDataStore(name = "settings")

/**
 * One preference file for both the app and the widget.
 *
 * The widget also keeps its small amount of state here: which slot the Next button was
 * last used in and how far it walked. Everything else the widget shows is derived, so a
 * change to any preference is enough to redraw it.
 */
class SettingsRepository private constructor(private val context: Context) {

    private val store: DataStore<Preferences> get() = context.settingsDataStore

    private val readablePreferences: Flow<Preferences> = store.data.catch { error ->
        if (error is IOException) emit(emptyPreferences()) else throw error
    }

    val settings: Flow<AppSettings> = readablePreferences.map { preferences ->
        preferences.toSettings()
    }

    suspend fun current(): AppSettings = settings.first()

    /**
     * What the widget draws, as a flow the composition observes.
     *
     * The word is a pure function of the clock, the slot and the user's choices, so a composition
     * that collects this repaints on every settings change; nothing has to be written back.
     */
    fun snapshots(words: List<HskWord>): Flow<WidgetSnapshot> =
        readablePreferences.map { preferences -> snapshot(words, preferences) }

    /** The same snapshot taken once, for the composition's first frame. */
    suspend fun snapshot(words: List<HskWord>): WidgetSnapshot =
        snapshot(words, readablePreferences.first())

    private fun snapshot(words: List<HskWord>, preferences: Preferences): WidgetSnapshot {
        val settings = preferences.toSettings()
        val slot = System.currentTimeMillis() / settings.intervalMs
        val offset = if (preferences[WIDGET_SLOT] == slot) preferences[WIDGET_OFFSET] ?: 0 else 0
        // The word the previous slot drew, computed rather than remembered, so the widget never
        // writes state that its own observation would then have to swallow.
        val previous = WordSelection.select(words, settings.levels, slot - 1)
        return WidgetSnapshot(
            settings = settings,
            word = WordSelection.select(words, settings.levels, slot, offset, previous),
            // The painting turns over with the word: same slot, same offset, so the two cannot
            // disagree about which card this is.
            art = artFor(slot, offset),
        )
    }

    private fun Preferences.toSettings(): AppSettings = AppSettings(
        levels = this[LEVELS]
            ?.mapNotNull { it.toIntOrNull() }
            ?.toSet()
            ?.takeIf { it.isNotEmpty() }
            ?: AppSettings.DEFAULT_LEVELS,
        intervalMinutes = this[INTERVAL_MINUTES]
            ?.takeIf { it in AppSettings.INTERVALS }
            ?: AppSettings.DEFAULT_INTERVAL_MINUTES,
        showExample = this[SHOW_EXAMPLE] ?: true,
    )

    suspend fun setLevels(levels: Set<Int>) {
        if (levels.isEmpty()) return
        store.edit { preferences ->
            preferences[LEVELS] = levels.map(Int::toString).toSet()
            preferences.forgetWidgetState()
        }
    }

    suspend fun setIntervalMinutes(minutes: Int) {
        if (minutes !in AppSettings.INTERVALS) return
        store.edit { preferences ->
            preferences[INTERVAL_MINUTES] = minutes
            preferences.forgetWidgetState()
        }
    }

    suspend fun setShowExample(enabled: Boolean) {
        store.edit { preferences -> preferences[SHOW_EXAMPLE] = enabled }
    }

    /** Called by the Next action: one step forward inside the slot that is on screen. */
    suspend fun advance(slot: Long) {
        store.edit { preferences ->
            val base = if (preferences[WIDGET_SLOT] == slot) preferences[WIDGET_OFFSET] ?: 0 else 0
            preferences[WIDGET_SLOT] = slot
            preferences[WIDGET_OFFSET] = base + 1
        }
    }

    private fun androidx.datastore.preferences.core.MutablePreferences.forgetWidgetState() {
        remove(WIDGET_SLOT)
        remove(WIDGET_OFFSET)
    }

    companion object {
        private val LEVELS = stringSetPreferencesKey("levels")
        private val INTERVAL_MINUTES = intPreferencesKey("interval_minutes")
        private val SHOW_EXAMPLE = booleanPreferencesKey("show_example")

        private val WIDGET_SLOT = longPreferencesKey("widget_slot")
        private val WIDGET_OFFSET = intPreferencesKey("widget_offset")

        // Application context only; the annotation is for lint, which cannot see that.
        @field:SuppressLint("StaticFieldLeak")
        @Volatile
        private var instance: SettingsRepository? = null

        fun get(context: Context): SettingsRepository =
            instance ?: synchronized(this) {
                instance ?: SettingsRepository(context.applicationContext).also { instance = it }
            }
    }
}

/** One render's worth of widget data. */
data class WidgetSnapshot(
    val settings: AppSettings,
    val word: HskWord?,
    val art: WidgetArt = WidgetArt.Sun,
)