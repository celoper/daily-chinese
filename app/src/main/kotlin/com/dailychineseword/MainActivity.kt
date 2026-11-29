package com.dailychineseword

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.glance.appwidget.updateAll
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.lifecycleScope
import com.dailychineseword.settings.AppSettings
import com.dailychineseword.settings.SettingsRepository
import com.dailychineseword.ui.SettingsScreen
import com.dailychineseword.ui.theme.DailyChineseTheme
import com.dailychineseword.widget.DailyChineseWordWidget
import com.dailychineseword.work.WordSchedule
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val repository = SettingsRepository.get(this)

        // Opening the app repairs a widget that was left on its loading layout, and re-arms the
        // schedule in case the process was killed before it could be set up again.
        lifecycleScope.launch {
            val settings = repository.current()
            WordSchedule.schedule(this@MainActivity, settings.intervalMinutes)
            repaintWidget()
        }

        setContent {
            DailyChineseTheme {
                val settings by repository.settings.collectAsStateWithLifecycle(
                    initialValue = AppSettings(),
                )
                val scope = rememberCoroutineScope()

                SettingsScreen(
                    settings = settings,
                    versionName = BuildConfig.VERSION_NAME,
                    onLevelsChange = { levels ->
                        scope.launch {
                            repository.setLevels(levels)
                            repaintWidget()
                        }
                    },
                    onIntervalChange = { minutes ->
                        scope.launch {
                            repository.setIntervalMinutes(minutes)
                            WordSchedule.schedule(this@MainActivity, minutes)
                            repaintWidget()
                        }
                    },
                    onShowExampleChange = { enabled ->
                        scope.launch {
                            repository.setShowExample(enabled)
                            repaintWidget()
                        }
                    },
                )
            }
        }
    }

    private suspend fun repaintWidget() {
        DailyChineseWordWidget().updateAll(applicationContext)
    }
}