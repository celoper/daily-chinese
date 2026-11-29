package com.dailychineseword.ui

import android.appwidget.AppWidgetManager
import android.content.ComponentName
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.dailychineseword.R
import com.dailychineseword.settings.AppSettings
import com.dailychineseword.widget.WordWidgetReceiver

@Composable
fun SettingsScreen(
    settings: AppSettings,
    versionName: String,
    onLevelsChange: (Set<Int>) -> Unit,
    onIntervalChange: (Int) -> Unit,
    onShowExampleChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    var showLicenses by remember { mutableStateOf(false) }

    Scaffold(modifier = modifier.fillMaxSize()) { insets ->
        Column(
            modifier = Modifier
                .padding(insets)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 24.dp),
            verticalArrangement = Arrangement.spacedBy(28.dp),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = stringResource(R.string.app_name),
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = stringResource(R.string.settings_subtitle),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            LevelsSection(settings = settings, onLevelsChange = onLevelsChange)
            IntervalSection(settings = settings, onIntervalChange = onIntervalChange)
            ExampleSection(settings = settings, onShowExampleChange = onShowExampleChange)
            WidgetSection()
            AboutSection(versionName = versionName, onShowLicenses = { showLicenses = true })
            Spacer(Modifier.height(8.dp))
        }
    }

    if (showLicenses) {
        LicensesDialog(onDismiss = { showLicenses = false })
    }
}

@Composable
private fun LevelsSection(settings: AppSettings, onLevelsChange: (Set<Int>) -> Unit) {
    val selected = settings.levels

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        SectionHeader(
            title = stringResource(R.string.section_levels),
            hint = stringResource(R.string.section_levels_hint),
        )
        val levels = listOf(1, 2, 3, 4, 5, 6, AppSettings.HSK_7_9)
        levels.chunked(2).forEach { pair ->
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                pair.forEach { level ->
                    LevelRow(
                        level = level,
                        checked = level in selected,
                        // Unticking the last level would leave the widget with nothing to show.
                        enabled = !(level in selected && selected.size == 1),
                        onCheckedChange = { checked ->
                            onLevelsChange(if (checked) selected + level else selected - level)
                        },
                    )
                }
                if (pair.size == 1) Spacer(Modifier.weight(1f))
            }
        }
        if (selected.size == 1) {
            Text(
                text = stringResource(R.string.level_required),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun RowScope.LevelRow(
    level: Int,
    checked: Boolean,
    enabled: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    Row(
        modifier = Modifier
            .weight(1f)
            .heightIn(min = 48.dp)
            .toggleable(
                value = checked,
                enabled = enabled,
                role = Role.Checkbox,
                onValueChange = onCheckedChange,
            ),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Checkbox(checked = checked, onCheckedChange = null, enabled = enabled)
        Spacer(Modifier.width(4.dp))
        Text(
            text = stringResource(
                when (level) {
                    1 -> R.string.level_1
                    2 -> R.string.level_2
                    3 -> R.string.level_3
                    4 -> R.string.level_4
                    5 -> R.string.level_5
                    6 -> R.string.level_6
                    else -> R.string.level_7_9
                },
            ),
            style = MaterialTheme.typography.bodyLarge,
            color = if (enabled) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun IntervalSection(settings: AppSettings, onIntervalChange: (Int) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        SectionHeader(title = stringResource(R.string.section_interval), hint = null)
        AppSettings.INTERVALS.forEach { minutes ->
            val selected = settings.intervalMinutes == minutes
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .toggleable(
                        value = selected,
                        role = Role.RadioButton,
                        onValueChange = { onIntervalChange(minutes) },
                    ),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                RadioButton(selected = selected, onClick = null)
                Spacer(Modifier.width(8.dp))
                Text(
                    text = stringResource(intervalLabel(minutes)),
                    style = MaterialTheme.typography.bodyLarge,
                )
            }
        }
    }
}

@Composable
private fun ExampleSection(settings: AppSettings, onShowExampleChange: (Boolean) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        SectionHeader(title = stringResource(R.string.section_content), hint = null)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .toggleable(
                    value = settings.showExample,
                    role = Role.Switch,
                    onValueChange = onShowExampleChange,
                ),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = stringResource(R.string.toggle_example),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = stringResource(R.string.toggle_example_hint),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Spacer(Modifier.width(16.dp))
            Switch(checked = settings.showExample, onCheckedChange = onShowExampleChange)
        }
    }
}

/**
 * Android 8 and up can pin a widget on the app's behalf: the widget comes in at the size the
 * provider asks for, four cells wide and two tall, without the user having to drag it out of
 * the picker. Older launchers say no, and then the picker is the only way in, so the row is
 * hidden rather than shown as a button that does nothing.
 */
@Composable
private fun WidgetSection() {
    val context = LocalContext.current
    val manager = remember { AppWidgetManager.getInstance(context) }
    if (!manager.isRequestPinAppWidgetSupported) return

    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        SectionHeader(
            title = stringResource(R.string.section_widget),
            hint = stringResource(R.string.section_widget_hint),
        )
        TextButton(
            onClick = {
                manager.requestPinAppWidget(
                    ComponentName(context, WordWidgetReceiver::class.java),
                    null,
                    null,
                )
            },
            modifier = Modifier.heightIn(min = 48.dp),
        ) {
            Text(stringResource(R.string.add_widget_action))
        }
    }
}

@Composable
private fun AboutSection(versionName: String, onShowLicenses: () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        SectionHeader(title = stringResource(R.string.section_about), hint = null)
        Text(
            text = stringResource(R.string.credits),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        TextButton(
            onClick = onShowLicenses,
            modifier = Modifier.heightIn(min = 48.dp),
        ) {
            Text(stringResource(R.string.licenses_action))
        }
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        Text(
            text = stringResource(R.string.version_label, versionName),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Start,
        )
    }
}

@Composable
private fun SectionHeader(title: String, hint: String?) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
        )
        if (hint != null) {
            Text(
                text = hint,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun LicensesDialog(onDismiss: () -> Unit) {
    val context = LocalContext.current
    val text = remember {
        context.assets.open("data_licenses.txt").bufferedReader().use { it.readText() }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.licenses_close)) }
        },
        title = { Text(stringResource(R.string.licenses_action)) },
        text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                Text(text = text, style = MaterialTheme.typography.bodySmall)
            }
        },
    )
}

private fun intervalLabel(minutes: Int): Int = when (minutes) {
    30 -> R.string.interval_30m
    60 -> R.string.interval_1h
    180 -> R.string.interval_3h
    360 -> R.string.interval_6h
    720 -> R.string.interval_12h
    else -> R.string.interval_24h
}