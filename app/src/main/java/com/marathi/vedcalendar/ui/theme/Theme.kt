package com.marathi.vedcalendar.ui.theme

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
    // कॅलेंडरच्या फिक्स लेआउटमध्ये युजरच्या सिस्टीम फॉन्ट स्केलमुळे मजकूर तुटू नये म्हणून फॉन्ट स्केल १.०५ ते कमाल १.१५ पर्यंत सुरक्षित ठेवणे
    val currentDensity = androidx.compose.ui.platform.LocalDensity.current
    val safeFontScale = currentDensity.fontScale.coerceIn(0.9f, 1.15f)
    val clampedDensity = androidx.compose.ui.unit.Density(
        density = currentDensity.density,
        fontScale = safeFontScale
    )

    androidx.compose.runtime.CompositionLocalProvider(
        androidx.compose.ui.platform.LocalDensity provides clampedDensity
    ) {
        MaterialTheme(
            colorScheme = VedLightColorScheme,
            typography = androidx.compose.material3.Typography(),
            content = content
        )
    }
}
