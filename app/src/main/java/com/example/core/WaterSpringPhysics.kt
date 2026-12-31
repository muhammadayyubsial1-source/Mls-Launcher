package com.example.core

import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.runtime.Immutable
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset

enum class SpringPreset(
    val displayName: String,
    val description: String,
    val stiffness: Float,
    val dampingRatio: Float
) {
    LIQUID_GLASS(
        displayName = "Liquid Glass",
        description = "Balanced fluid bounce with silky overshoot",
        stiffness = 380f,
        dampingRatio = 0.72f
    ),
    SNAPPY_PRO(
        displayName = "Snappy Pro",
        description = "Crisp instant response with tight settle",
        stiffness = 620f,
        dampingRatio = 0.84f
    ),
    ULTRA_FLUID(
        displayName = "Water Spring",
        description = "Buoyant water-surface wobble and carry",
        stiffness = 280f,
        dampingRatio = 0.56f
    ),
    VELVET(
        displayName = "Velvet Glide",
        description = "Graceful critically-damped glide",
        stiffness = 240f,
        dampingRatio = 0.92f
    )
}

@Immutable
data class WaterSpringConfig(
    val stiffness: Float = SpringPreset.LIQUID_GLASS.stiffness,
    val dampingRatio: Float = SpringPreset.LIQUID_GLASS.dampingRatio
) {
    fun floatSpec(): FiniteAnimationSpec<Float> = spring(
        dampingRatio = dampingRatio.coerceIn(0.35f, 1.0f),
        stiffness = stiffness.coerceIn(140f, 1000f)
    )

    fun dpSpec(): FiniteAnimationSpec<Dp> = spring(
        dampingRatio = dampingRatio.coerceIn(0.35f, 1.0f),
        stiffness = stiffness.coerceIn(140f, 1000f)
    )

    fun offsetSpec(): FiniteAnimationSpec<IntOffset> = spring(
        dampingRatio = dampingRatio.coerceIn(0.35f, 1.0f),
        stiffness = stiffness.coerceIn(140f, 1000f)
    )

    /** Slightly tighter spring for micro press-down & toggle snaps. */
    fun tactileFloatSpec(): FiniteAnimationSpec<Float> = spring(
        dampingRatio = (dampingRatio * 0.92f).coerceIn(0.42f, 0.95f),
        stiffness = (stiffness * 1.45f).coerceIn(320f, 1400f)
    )

    /** Buoyant liquid spring for folder & Control Center sheet expansion. */
    fun sheetFloatSpec(): FiniteAnimationSpec<Float> = spring(
        dampingRatio = (dampingRatio * 1.04f).coerceIn(0.62f, 0.96f),
        stiffness = (stiffness * 0.9f).coerceIn(180f, 700f)
    )

    /** Very responsive spring for slider liquid tracking. */
    fun sliderSpec(): FiniteAnimationSpec<Float> = spring(
        dampingRatio = Spring.DampingRatioNoBouncy,
        stiffness = Spring.StiffnessHigh
    )

    /** Rubber-band overscroll formula modeled after fluid scroll deceleration. */
    fun rubberBand(offset: Float, dimension: Float, constant: Float = 0.55f): Float {
        if (dimension <= 0f) return 0f
        val absOffset = kotlin.math.abs(offset)
        val sign = if (offset < 0f) -1f else 1f
        return sign * (1f - (1f / ((absOffset * constant / dimension) + 1f))) * dimension
    }
}
