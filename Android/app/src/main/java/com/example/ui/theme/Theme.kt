package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

val LocalCosmicPalette = staticCompositionLocalOf { CosmicPalettes.Cyan }
val LocalIsDarkCosmic = staticCompositionLocalOf { true }
val LocalOledMode = staticCompositionLocalOf { false }

private fun buildDarkScheme(accent: CosmicPalette, oledMode: Boolean) = darkColorScheme(
    primary = accent.primary,
    secondary = accent.secondary,
    tertiary = DarkTertiary,
    background = if (oledMode) Color.Black else DarkBackground,
    surface = if (oledMode) Color(0xFF06080D) else DarkSurface,
    onBackground = DarkOnSurface,
    onSurface = DarkOnSurface,
    primaryContainer = accent.primary.copy(alpha = 0.22f),
    onPrimaryContainer = DarkOnSurface,
    surfaceVariant = (if (oledMode) Color(0xFF0B0E14) else DarkSurface).copy(alpha = 0.85f),
    onSurfaceVariant = DarkOnSurface.copy(alpha = 0.88f)
)

private val LightColorScheme = lightColorScheme(
    primary = LightPrimary,
    secondary = LightSecondary,
    tertiary = LightTertiary,
    background = LightBackground,
    surface = LightSurface,
    onBackground = LightOnSurface,
    onSurface = LightOnSurface,
    primaryContainer = LightTertiary.copy(alpha = 0.25f),
    onPrimaryContainer = LightOnSurface,
    surfaceVariant = LightSurface,
    onSurfaceVariant = LightOnSurface
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    accentId: String = "cyan",
    oledMode: Boolean = false,
    content: @Composable () -> Unit
) {
    val accent = CosmicPalettes.byId(accentId)
    val colorScheme = if (darkTheme) buildDarkScheme(accent, oledMode) else LightColorScheme

    CompositionLocalProvider(
        LocalCosmicPalette provides accent,
        LocalIsDarkCosmic provides darkTheme,
        LocalOledMode provides oledMode
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            content = content
        )
    }
}

@Composable
fun isAppDarkTheme(): Boolean = LocalIsDarkCosmic.current
