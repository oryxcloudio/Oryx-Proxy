package com.example.ui.theme

import androidx.compose.runtime.Immutable

import androidx.compose.ui.graphics.Color

val LightPrimary = Color(0xFF005FB0)
val LightSecondary = Color(0xFF001D35)
val LightTertiary = Color(0xFFE1E2EC)
val LightBackground = Color(0xFFFDFBFF)
val LightSurface = Color(0xFFFFFFFF)
val LightOnSurface = Color(0xFF1B1B1F)

val DarkPrimary = Color(0xFF27C8FF)
val DarkSecondary = Color(0xFF19E6D2)
val DarkTertiary = Color(0xFF2E3D52)
val DarkBackground = Color(0xFF040B16)
val DarkSurface = Color(0xFF0A1424)
val DarkOnSurface = Color(0xFFF8FAFC)

@Immutable
data class CosmicPalette(
    val id: String,
    val primary: Color,
    val secondary: Color,
    val borderGlow: Color
)

object CosmicPalettes {
    val Cyan = CosmicPalette("cyan", Color(0xFF27C8FF), Color(0xFF19E6D2), Color(0xFF27C8FF))
    val Violet = CosmicPalette("violet", Color(0xFFA855F7), Color(0xFF7A5CFF), Color(0xFFA855F7))
    val Emerald = CosmicPalette("emerald", Color(0xFF34D399), Color(0xFF10B981), Color(0xFF34D399))
    val Crimson = CosmicPalette("crimson", Color(0xFFFB7185), Color(0xFFF43F5E), Color(0xFFFB7185))

    fun byId(id: String): CosmicPalette = when (id) {
        "violet" -> Violet
        "emerald" -> Emerald
        "crimson" -> Crimson
        else -> Cyan
    }
}
