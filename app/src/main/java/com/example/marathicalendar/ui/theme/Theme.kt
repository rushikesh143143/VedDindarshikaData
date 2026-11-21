package com.example.marathicalendar.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

/**
 * वेद दिनदर्शिका - Material 3 Theme (Royal Maroon & Golden Palette)
 */
private val VedLightColorScheme = lightColorScheme(
    primary = VedPrimaryMaroon,
    onPrimary = Color.White,
    primaryContainer = VedPrimaryRed,
    onPrimaryContainer = Color.White,
    secondary = VedAccentGold,
    onSecondary = VedPrimaryMaroon,
    secondaryContainer = VedMonthYellow,
    onSecondaryContainer = VedPrimaryMaroon,
    tertiary = VedGoldWarm,
    onTertiary = Color.White,
    background = VedScreenBg,
    onBackground = Color(0xFF1E293B),
    surface = Color.White,
    onSurface = Color(0xFF0F172A),
    surfaceVariant = VedMonthYellow,
    onSurfaceVariant = VedPrimaryMaroon,
    outline = VedGridLine
)

@Composable
fun MarathiCalendarTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = VedLightColorScheme,
        typography = androidx.compose.material3.Typography(),
        content = content
    )
}
