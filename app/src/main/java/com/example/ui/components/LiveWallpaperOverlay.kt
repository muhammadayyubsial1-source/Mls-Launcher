package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.model.MovingWallpaperEffect
import com.example.model.PerformanceMode
import com.example.physics.GyroParallaxState
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private data class StarSeed(val nx: Float, val ny: Float, val radius: Float, val phase: Float)

/**
 * Flagship-grade live moving wallpaper effect layer (Aurora Flow, Liquid Orbs, Starlight).
 * Runs smoothly at 60/90/120/144 Hz on Android 7.0+ (API 24+) using pure hardware-accelerated
 * radial gradients with zero heavy blur passes, automatically softening in LITE performance mode.
 */
@Composable
fun LiveWallpaperOverlay(
    effect: MovingWallpaperEffect,
    performanceMode: PerformanceMode,
    gyroState: GyroParallaxState,
    useGyro: Boolean,
    modifier: Modifier = Modifier
) {
    if (effect == MovingWallpaperEffect.OFF) return

    val infinite = rememberInfiniteTransition(label = "liveWallpaper")
    val durationMs = if (performanceMode == PerformanceMode.LITE) 16_000 else 11_000
    val phase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = (PI * 2.0).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = durationMs, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "wallpaperPhase"
    )
    val stars = remember {
        List(28) { idx ->
            val f = (idx * 73 + 19) % 100
            val g = (idx * 41 + 37) % 100
            StarSeed(
                nx = (f / 100f).coerceIn(0.05f, 0.95f),
                ny = (g / 100f).coerceIn(0.05f, 0.95f),
                radius = 1.6f + (idx % 4) * 1.1f,
                phase = idx * 0.85f
            )
        }
    }

    val intensity = when (performanceMode) {
        PerformanceMode.LITE -> 0.22f
        PerformanceMode.BALANCED -> 0.34f
        PerformanceMode.ULTRA -> 0.44f
    }
    val gx = if (useGyro) gyroState.tiltX * 42f else 0f
    val gy = if (useGyro) gyroState.tiltY * 42f else 0f

    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        val minDim = size.minDimension

        when (effect) {
            MovingWallpaperEffect.AURORA -> {
                val c1 = Offset(
                    w * (0.30f + 0.22f * sin(phase)) + gx,
                    h * (0.28f + 0.14f * cos(phase * 0.8f)) + gy
                )
                val c2 = Offset(
                    w * (0.74f + 0.20f * cos(phase + 1.2f)) - gx * 0.7f,
                    h * (0.58f + 0.18f * sin(phase * 0.9f)) - gy * 0.7f
                )
                val c3 = Offset(
                    w * (0.48f + 0.24f * sin(phase * 1.1f + 2.4f)),
                    h * (0.82f + 0.08f * cos(phase))
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        listOf(Color(0xFF00E5FF).copy(alpha = intensity), Color.Transparent),
                        center = c1,
                        radius = minDim * 0.85f
                    ),
                    radius = minDim * 0.85f,
                    center = c1
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        listOf(Color(0xFF6366F1).copy(alpha = intensity * 0.92f), Color.Transparent),
                        center = c2,
                        radius = minDim * 0.90f
                    ),
                    radius = minDim * 0.90f,
                    center = c2
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        listOf(Color(0xFF10B981).copy(alpha = intensity * 0.58f), Color.Transparent),
                        center = c3,
                        radius = minDim * 0.72f
                    ),
                    radius = minDim * 0.72f,
                    center = c3
                )
            }

            MovingWallpaperEffect.LIQUID_ORBS -> {
                val orbDefs = listOf(
                    Triple(0.22f, 0.24f, Color(0xFF38BDF8)),
                    Triple(0.78f, 0.34f, Color(0xFFA855F7)),
                    Triple(0.32f, 0.72f, Color(0xFF22D3EE)),
                    Triple(0.76f, 0.78f, Color(0xFFF472B6))
                )
                orbDefs.forEachIndexed { idx, (bx, by, col) ->
                    val cx = w * (bx + 0.09f * sin(phase + idx * 1.6f)) + gx * (0.4f + idx * 0.15f)
                    val cy = h * (by + 0.07f * cos(phase * 1.1f + idx * 1.3f)) + gy * (0.4f + idx * 0.15f)
                    val r = minDim * (0.28f + 0.04f * sin(phase * 1.5f + idx))
                    drawCircle(
                        brush = Brush.radialGradient(
                            listOf(Color.White.copy(alpha = intensity * 0.55f), col.copy(alpha = intensity * 0.85f), Color.Transparent),
                            center = Offset(cx - r * 0.2f, cy - r * 0.2f),
                            radius = r
                        ),
                        radius = r,
                        center = Offset(cx, cy)
                    )
                }
            }

            MovingWallpaperEffect.STARLIGHT -> {
                stars.forEach { s ->
                    val twinkle = (0.35f + 0.65f * ((sin(phase * 2f + s.phase) + 1f) * 0.5f))
                    val cx = w * s.nx + gx * (s.radius * 0.12f)
                    val cy = h * s.ny + gy * (s.radius * 0.12f)
                    drawCircle(
                        color = Color(0xFFE0F2FE).copy(alpha = (intensity * 1.6f * twinkle).coerceIn(0.08f, 0.9f)),
                        radius = s.radius.dp.toPx() * (0.75f + twinkle * 0.35f),
                        center = Offset(cx, cy)
                    )
                }
                val glowCenter = Offset(w * (0.5f + 0.18f * sin(phase)), h * 0.24f)
                drawCircle(
                    brush = Brush.radialGradient(
                        listOf(Color(0xFF38BDF8).copy(alpha = intensity * 0.45f), Color.Transparent),
                        center = glowCenter,
                        radius = minDim * 0.72f
                    ),
                    radius = minDim * 0.72f,
                    center = glowCenter
                )
            }

            MovingWallpaperEffect.OFF -> Unit
        }
    }
}
