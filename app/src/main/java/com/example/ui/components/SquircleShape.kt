package com.example.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.example.core.WaterSpringConfig
import kotlin.math.abs
import kotlin.math.pow
import kotlin.math.sign

/**
 * True continuous-curvature superellipse (squircle) matching iOS continuous corners.
 * cornerFactor controls softness (0.20..0.34 is crisp app-icon squircle; exponent ~4.6..5.2).
 */
class SquircleShape(
    private val cornerFactor: Float = 0.24f
) : Shape {
    override fun createOutline(
        size: Size,
        layoutDirection: LayoutDirection,
        density: Density
    ): Outline {
        val w = size.width
        val h = size.height
        val path = Path()
        if (w <= 0f || h <= 0f) return Outline.Generic(path)

        val exponent = (6.8f - (cornerFactor.coerceIn(0.10f, 0.45f) * 9.5f)).coerceIn(2.6f, 6.0f)
        val cx = w / 2f
        val cy = h / 2f
        val rx = w / 2f
        val ry = h / 2f
        val steps = 36

        for (i in 0..steps) {
            val theta = (i.toDouble() / steps) * (Math.PI * 2.0)
            val cosT = kotlin.math.cos(theta)
            val sinT = kotlin.math.sin(theta)
            val x = cx + (rx * sign(cosT) * abs(cosT).pow(2.0 / exponent)).toFloat()
            val y = cy + (ry * sign(sinT) * abs(sinT).pow(2.0 / exponent)).toFloat()
            if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }
        path.close()
        return Outline.Generic(path)
    }
}

fun Modifier.liquidGlassSurface(
    shape: Shape,
    darkGlass: Boolean,
    opacity: Float = 0.24f,
    specularShine: Float = 0.72f,
    tintColor: Color? = null,
    borderWidth: Dp = 1.dp,
    elevation: Dp = 0.dp
): Modifier {
    val baseColor = tintColor ?: if (darkGlass) {
        Color(0xFF101824)
    } else {
        Color(0xFFFFFFFF)
    }
    val topAlpha = (opacity + if (darkGlass) 0.16f else 0.08f).coerceIn(0.08f, 0.78f)
    val bottomAlpha = (opacity * 0.78f).coerceIn(0.06f, 0.64f)

    val rimBrush = Brush.linearGradient(
        colors = listOf(
            Color.White.copy(alpha = (0.72f * specularShine).coerceIn(0.1f, 0.92f)),
            Color.White.copy(alpha = (0.20f * specularShine).coerceIn(0.04f, 0.4f)),
            Color.White.copy(alpha = (0.12f * specularShine).coerceIn(0.03f, 0.3f)),
            Color.White.copy(alpha = (0.48f * specularShine).coerceIn(0.08f, 0.7f))
        ),
        start = Offset(0f, 0f),
        end = Offset(Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY)
    )

    val fillBrush = Brush.verticalGradient(
        colors = listOf(
            baseColor.copy(alpha = topAlpha),
            baseColor.copy(alpha = bottomAlpha)
        )
    )

    return this
        .then(
            if (elevation > 0.dp) {
                Modifier.shadow(
                    elevation = elevation,
                    shape = shape,
                    ambientColor = Color.Black.copy(alpha = 0.24f),
                    spotColor = Color.Black.copy(alpha = 0.28f)
                )
            } else Modifier
        )
        .clip(shape)
        .background(brush = fillBrush, shape = shape)
        .then(
            if (specularShine > 0.12f) {
                Modifier.drawWithContent {
                    drawContent()
                    drawRect(
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                Color.White.copy(alpha = (0.16f * specularShine).coerceIn(0f, 0.28f)),
                                Color.Transparent
                            ),
                            startY = 0f,
                            endY = size.height * 0.32f
                        )
                    )
                }
            } else Modifier
        )
        .border(width = borderWidth, brush = rimBrush, shape = shape)
}

@Composable
fun Modifier.waterSpringPress(
    interactionSource: MutableInteractionSource,
    springConfig: WaterSpringConfig,
    pressedScale: Float = 0.91f
): Modifier {
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) pressedScale else 1f,
        animationSpec = springConfig.tactileFloatSpec(),
        label = "waterSpringPress"
    )
    return this.graphicsLayer {
        scaleX = scale
        scaleY = scale
    }
}
