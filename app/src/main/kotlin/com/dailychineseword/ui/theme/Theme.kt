package com.dailychineseword.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

/**
 * Ink and jade: the app's own ground when Material You is unavailable, and the
 * source of the widget's fallback palette. Roles only, no raw hex at usage sites.
 */
internal val LightScheme = lightColorScheme(
    primary = Color(0xFF2E6A57),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFB4F1DA),
    onPrimaryContainer = Color(0xFF00201A),
    secondary = Color(0xFF4B635A),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFCDE8DC),
    onSecondaryContainer = Color(0xFF08201A),
    tertiary = Color(0xFF3F6374),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFC2E8FB),
    onTertiaryContainer = Color(0xFF001E29),
    background = Color(0xFFFBF9F6),
    onBackground = Color(0xFF1A1C1A),
    surface = Color(0xFFFBF9F6),
    onSurface = Color(0xFF1A1C1A),
    surfaceVariant = Color(0xFFDCE5DE),
    onSurfaceVariant = Color(0xFF414944),
    surfaceContainer = Color(0xFFF2F0EC),
    surfaceContainerHigh = Color(0xFFECE9E4),
    outline = Color(0xFF717973),
    outlineVariant = Color(0xFFC1C9C2),
)

internal val DarkScheme = darkColorScheme(
    primary = Color(0xFF98D5BB),
    onPrimary = Color(0xFF003829),
    primaryContainer = Color(0xFF15503F),
    onPrimaryContainer = Color(0xFFB4F1DA),
    secondary = Color(0xFFB3CCC0),
    onSecondary = Color(0xFF1E352C),
    secondaryContainer = Color(0xFF344C42),
    onSecondaryContainer = Color(0xFFCDE8DC),
    tertiary = Color(0xFFA7CCDD),
    onTertiary = Color(0xFF093544),
    tertiaryContainer = Color(0xFF26495A),
    onTertiaryContainer = Color(0xFFC2E8FB),
    background = Color(0xFF101412),
    onBackground = Color(0xFFE2E3DF),
    surface = Color(0xFF101412),
    onSurface = Color(0xFFE2E3DF),
    surfaceVariant = Color(0xFF414944),
    onSurfaceVariant = Color(0xFFC1C9C2),
    surfaceContainer = Color(0xFF1B201D),
    surfaceContainerHigh = Color(0xFF252B27),
    outline = Color(0xFF8B938D),
    outlineVariant = Color(0xFF414944),
)

@Composable
fun DailyChineseTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = true,
    content: @Composable () -> Unit,
) {
    val context = LocalContext.current
    val supportsDynamic = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
    val colorScheme = when {
        dynamicColor && supportsDynamic ->
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        darkTheme -> DarkScheme
        else -> LightScheme
    }
    MaterialTheme(colorScheme = colorScheme, content = content)
}