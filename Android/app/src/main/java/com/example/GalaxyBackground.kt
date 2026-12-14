package com.example

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import com.example.ui.theme.CosmicPalettes
import kotlinx.coroutines.delay
import kotlin.math.abs
import kotlin.math.sin
import kotlin.random.Random

@Immutable
private data class StarSpec(
    val nx: Float,
    val ny: Float,
    val radius: Float,
    val phase: Float,
    val speed: Float,
    val tintIdx: Int
)

/**
 * Ultra-smooth native Compose Galaxy Background.
 * Uses drawWithCache so radial nebula brushes are allocated ONCE per size/accent change
 * instead of every frame -> zero GC pauses, 60-120fps scrolling on low-end phones.
 */
@Composable
fun GalaxyBackground(
    accentId: String = "cyan",
    enabled: Boolean = true,
    modifier: Modifier = Modifier
) {
    val accent = remember(accentId) { CosmicPalettes.byId(accentId) }
    val stars = remember {
        val rng = Random(1337)
        List(36) {
            val u = rng.nextFloat()
            StarSpec(
                nx = rng.nextFloat(),
                ny = rng.nextFloat(),
                radius = u * u * 2.0f + 0.9f,
                phase = rng.nextFloat() * 6.283f,
                speed = 0.50f + rng.nextFloat() * 1.25f,
                tintIdx = rng.nextInt(3)
            )
        }
    }

    var timeSec by remember { mutableFloatStateOf(0f) }
    LaunchedEffect(enabled) {
        if (!enabled) return@LaunchedEffect
        while (true) {
            delay(80L) // ~12.5 FPS gentle twinkle: ultra-low GPU/battery
            timeSec += 0.080f
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF01040A))
            .drawWithCache {
                val w = size.width
                val h = size.height
                val neb1Center = Offset(w * 0.16f, h * 0.18f)
                val neb2Center = Offset(w * 0.85f, h * 0.82f)
                val neb1Radius = (w * 0.85f).coerceAtLeast(1f)
                val neb2Radius = (w * 0.90f).coerceAtLeast(1f)
                val neb1Brush = Brush.radialGradient(
                    colors = listOf(accent.secondary.copy(alpha = 0.20f), Color.Transparent),
                    center = neb1Center,
                    radius = neb1Radius
                )
                val neb2Brush = Brush.radialGradient(
                    colors = listOf(accent.primary.copy(alpha = 0.18f), Color.Transparent),
                    center = neb2Center,
                    radius = neb2Radius
                )
                onDrawBehind {
                    if (w <= 0f || h <= 0f) return@onDrawBehind
                    drawCircle(brush = neb1Brush, radius = neb1Radius, center = neb1Center)
                    drawCircle(brush = neb2Brush, radius = neb2Radius, center = neb2Center)
                    if (!enabled) return@onDrawBehind

                    val t = timeSec
                    for (i in stars.indices) {
                        val s = stars[i]
                        val a = 0.30f + 0.70f * abs(sin(s.phase + t * s.speed))
                        val col = when (s.tintIdx) {
                            0 -> Color.White.copy(alpha = a)
                            1 -> accent.primary.copy(alpha = a * 0.90f)
                            else -> accent.secondary.copy(alpha = a * 0.86f)
                        }
                        drawCircle(color = col, radius = s.radius, center = Offset(s.nx * w, s.ny * h))
                    }
                }
            }
    )
}
