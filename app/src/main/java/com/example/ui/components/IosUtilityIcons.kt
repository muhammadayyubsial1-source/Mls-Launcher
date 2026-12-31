package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.unit.dp

/**
 * Custom Canvas artwork for the Utilities folder icons matching reference photo 4:
 * Voice Memos, Compass, Measure, Magnifier, Calculator, Shortcuts, Passwords, Files, Weather.
 */
@Composable
fun VoiceMemosIcon() {
    Box(modifier = Modifier.fillMaxSize().background(Color(0xFF141519))) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val heights = listOf(0.10f, 0.28f, 0.18f, 0.42f, 0.52f, 0.30f, 0.48f, 0.22f, 0.36f, 0.16f, 0.24f, 0.12f, 0.18f, 0.08f)
            heights.forEachIndexed { idx, frac ->
                val x = w * (0.11f + idx * 0.06f)
                val barH = h * frac
                val col = if (idx < 7) Color(0xFFFF3B30) else Color(0xFFE5E7EB)
                drawLine(
                    color = col,
                    start = Offset(x, center.y - barH / 2f),
                    end = Offset(x, center.y + barH / 2f),
                    strokeWidth = (w * 0.028f).coerceAtLeast(1.2f),
                    cap = StrokeCap.Round
                )
            }
            val scrubX = w * 0.52f
            drawLine(
                color = Color(0xFF0A84FF),
                start = Offset(scrubX, h * 0.14f),
                end = Offset(scrubX, h * 0.86f),
                strokeWidth = (w * 0.03f).coerceAtLeast(1.4f),
                cap = StrokeCap.Round
            )
            drawCircle(color = Color(0xFF0A84FF), radius = w * 0.048f, center = Offset(scrubX, h * 0.86f))
        }
    }
}

@Composable
fun CompassDialIcon(scale: Float) {
    Box(modifier = Modifier.fillMaxSize().background(Color(0xFF16181D))) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val r = size.minDimension * 0.42f
            for (i in 0 until 36) {
                rotate(degrees = i * 10f, pivot = center) {
                    val isMajor = i % 9 == 0
                    drawLine(
                        color = if (isMajor) Color.White else Color.White.copy(alpha = 0.52f),
                        start = Offset(center.x, center.y - r),
                        end = Offset(center.x, center.y - r * if (isMajor) 0.72f else 0.84f),
                        strokeWidth = (if (isMajor) 1.8f else 0.9f) * scale.coerceAtLeast(0.5f)
                    )
                }
            }
            // Red North marker triangle
            val tri = Path().apply {
                moveTo(center.x + r * 0.58f, center.y - r * 0.86f)
                lineTo(center.x + r * 0.44f, center.y - r * 0.62f)
                lineTo(center.x + r * 0.70f, center.y - r * 0.62f)
                close()
            }
            drawPath(tri, Color(0xFFFF3B30))
            // Crosshair
            drawLine(Color.White.copy(alpha = 0.7f), Offset(center.x, center.y - r * 0.48f), Offset(center.x, center.y + r * 0.48f), 1.4f * scale.coerceAtLeast(0.5f))
            drawLine(Color.White.copy(alpha = 0.7f), Offset(center.x - r * 0.48f, center.y), Offset(center.x + r * 0.48f, center.y), 1.4f * scale.coerceAtLeast(0.5f))
        }
    }
}

@Composable
fun MeasureRulerIcon() {
    Box(modifier = Modifier.fillMaxSize().background(Color(0xFF17181C))) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            for (i in 0..14) {
                val x = w * (0.08f + i * 0.06f)
                val topLen = if (i % 4 == 0) h * 0.24f else h * 0.14f
                drawLine(Color.White.copy(alpha = 0.8f), Offset(x, h * 0.10f), Offset(x, h * 0.10f + topLen), strokeWidth = 1.5f)
                drawLine(Color.White.copy(alpha = 0.8f), Offset(x, h * 0.90f - topLen), Offset(x, h * 0.90f), strokeWidth = 1.5f)
            }
            drawLine(
                color = Color(0xFFFFD60A),
                start = Offset(w * 0.14f, center.y),
                end = Offset(w * 0.86f, center.y),
                strokeWidth = 2.6f,
                cap = StrokeCap.Round
            )
            drawCircle(color = Color(0xFFFFD60A), radius = w * 0.048f, center = Offset(w * 0.14f, center.y))
            drawCircle(color = Color(0xFFFFD60A), radius = w * 0.048f, center = Offset(w * 0.86f, center.y))
        }
    }
}

@Composable
fun MagnifierLensIcon() {
    Box(modifier = Modifier.fillMaxSize().background(Color(0xFF15171C))) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val lc = Offset(w * 0.44f, h * 0.44f)
            val lr = w * 0.26f
            drawCircle(color = Color(0xFF2B2E36), radius = lr, center = lc)
            drawCircle(color = Color(0xFFD5DBE4), radius = lr, center = lc, style = Stroke(width = w * 0.06f))
            drawLine(
                color = Color(0xFFD5DBE4),
                start = Offset(lc.x + lr * 0.72f, lc.y + lr * 0.72f),
                end = Offset(w * 0.80f, h * 0.80f),
                strokeWidth = w * 0.075f,
                cap = StrokeCap.Round
            )
            // Yellow crosshair inside lens
            drawLine(Color(0xFFFFD60A), Offset(lc.x - lr * 0.48f, lc.y), Offset(lc.x + lr * 0.48f, lc.y), strokeWidth = 2.2f, cap = StrokeCap.Round)
            drawLine(Color(0xFFFFD60A), Offset(lc.x, lc.y - lr * 0.48f), Offset(lc.x, lc.y + lr * 0.48f), strokeWidth = 2.2f, cap = StrokeCap.Round)
        }
    }
}

@Composable
fun CalculatorIcon() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color(0xFFE7E9EE), Color(0xFFBFC4CE))))
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            drawRoundRect(
                color = Color(0xFF2A2C31),
                topLeft = Offset(w * 0.20f, h * 0.12f),
                size = Size(w * 0.60f, h * 0.76f),
                cornerRadius = CornerRadius(w * 0.12f, w * 0.12f)
            )
            drawRoundRect(
                color = Color(0xFF474B52),
                topLeft = Offset(w * 0.27f, h * 0.20f),
                size = Size(w * 0.46f, h * 0.18f),
                cornerRadius = CornerRadius(w * 0.05f, w * 0.05f)
            )
            val cols = listOf(0.35f, 0.50f, 0.65f)
            val rows = listOf(0.49f, 0.62f, 0.75f)
            rows.forEachIndexed { r, ry ->
                cols.forEachIndexed { c, cx ->
                    val col = if (c == 2) Color(0xFFFF9F0A) else Color(0xFF9A9FA8)
                    drawCircle(
                        color = col,
                        radius = w * 0.052f,
                        center = Offset(w * cx, h * ry)
                    )
                }
            }
        }
    }
}

@Composable
fun ShortcutsIcon() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color(0xFF452E91), Color(0xFF281D5E))))
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val diamond1 = Path().apply {
                moveTo(w * 0.5f, h * 0.14f)
                lineTo(w * 0.80f, h * 0.40f)
                lineTo(w * 0.5f, h * 0.66f)
                lineTo(w * 0.20f, h * 0.40f)
                close()
            }
            val diamond2 = Path().apply {
                moveTo(w * 0.5f, h * 0.34f)
                lineTo(w * 0.80f, h * 0.60f)
                lineTo(w * 0.5f, h * 0.86f)
                lineTo(w * 0.20f, h * 0.60f)
                close()
            }
            drawPath(diamond2, Brush.linearGradient(listOf(Color(0xFF6B8BFF), Color(0xFFDA5CF7))))
            drawPath(diamond1, Brush.linearGradient(listOf(Color(0xFFFF6E7F), Color(0xFFE93E94))))
        }
    }
}

@Composable
fun PasswordsKeysIcon() {
    Box(modifier = Modifier.fillMaxSize().background(Color(0xFF15181C))) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val keys = listOf(
                Triple(0.28f, Color(0xFFFFD60A), 0.30f),
                Triple(0.50f, Color(0xFF34C759), 0.26f),
                Triple(0.72f, Color(0xFF0A84FF), 0.32f)
            )
            keys.forEach { (xf, col, yf) ->
                val x = w * xf
                val y = h * yf
                drawCircle(color = col, radius = w * 0.125f, center = Offset(x, y))
                drawCircle(color = Color(0xFF15181C), radius = w * 0.045f, center = Offset(x, y))
                drawLine(col, Offset(x, y + w * 0.10f), Offset(x, h * 0.82f), strokeWidth = w * 0.07f, cap = StrokeCap.Round)
                drawLine(col, Offset(x, h * 0.68f), Offset(x + w * 0.08f, h * 0.68f), strokeWidth = w * 0.055f, cap = StrokeCap.Round)
            }
        }
    }
}

@Composable
fun FilesFolderIcon() {
    Box(modifier = Modifier.fillMaxSize().background(Color.White)) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            drawRoundRect(
                color = Color(0xFF0D7EF5),
                topLeft = Offset(w * 0.14f, h * 0.22f),
                size = Size(w * 0.34f, h * 0.20f),
                cornerRadius = CornerRadius(w * 0.06f, w * 0.06f)
            )
            drawRoundRect(
                brush = Brush.verticalGradient(listOf(Color(0xFF63D0FF), Color(0xFF1B88FF))),
                topLeft = Offset(w * 0.14f, h * 0.30f),
                size = Size(w * 0.72f, h * 0.48f),
                cornerRadius = CornerRadius(w * 0.09f, w * 0.09f)
            )
        }
    }
}

@Composable
fun WeatherMiniIcon() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color(0xFF1E6DF0), Color(0xFF56B7FF))))
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            drawCircle(
                brush = Brush.radialGradient(listOf(Color(0xFFFFE566), Color(0xFFFFB400))),
                radius = w * 0.20f,
                center = Offset(w * 0.64f, h * 0.36f)
            )
            drawCircle(color = Color.White, radius = w * 0.18f, center = Offset(w * 0.36f, h * 0.54f))
            drawCircle(color = Color.White, radius = w * 0.22f, center = Offset(w * 0.52f, h * 0.48f))
            drawRoundRect(
                color = Color.White,
                topLeft = Offset(w * 0.18f, h * 0.50f),
                size = Size(w * 0.60f, h * 0.24f),
                cornerRadius = CornerRadius(w * 0.14f, w * 0.14f)
            )
        }
    }
}
