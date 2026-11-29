package com.dailychineseword.ui

import android.content.Context
import com.dailychineseword.data.HskWord
import com.dailychineseword.data.VocabularyRepository
import com.dailychineseword.settings.SettingsRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

/**
 * Loads the word the panel is about to show, while the panel window is still being created.
 *
 * A tap starts a cold process, and the panel cannot draw until it knows its word: measured on
 * the AVD that wait landed after the fade had already finished, so the launcher dimmed and then
 * the panel appeared late. Starting the same work in [WordPanelLauncher] buys the ~500 ms of
 * first composition, which is enough for the panel to draw its word on its very first frame.
 */
internal object PanelPrewarm {

    /** The vocabulary and the state the widget was showing, ready to be drawn without a wait. */
    class Warm(val words: List<HskWord>, val word: HskWord?, val showExample: Boolean)

    @Volatile
    private var warm: Warm? = null

    @Volatile
    private var loading = false

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    /** Already loaded, or null while the load is still running. Never blocks. */
    fun peek(): Warm? = warm

    fun start(context: Context) {
        if (warm != null || loading) return
        loading = true
        val app = context.applicationContext
        scope.launch {
            runCatching {
                val words = VocabularyRepository.get(app).words()
                val snapshot = SettingsRepository.get(app).snapshot(words)
                Warm(words, snapshot.word, snapshot.settings.showExample)
            }.onSuccess { warm = it }
            loading = false
        }
    }
}
