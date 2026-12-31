package com.example.physics

import android.view.View
import com.example.core.HapticEngine
import kotlin.math.abs

/**
 * Couples a real-time damped harmonic oscillator directly to Android hardware haptic primitives.
 * Fires subtle velocity-proportional ticks on overshoot zero-crossings, spring snap detents,
 * and impact thuds when dragging/flinging reaches elastic limits.
 */
class SpringHapticBridge(
    private val haptics: HapticEngine
) {
    private var prevVelocity: Float = 0f
    private var prevDisplacement: Float = 0f
    private var lastTickTimeMs: Long = 0L

    fun reset(initialDisplacement: Float = 0f) {
        prevVelocity = 0f
        prevDisplacement = initialDisplacement
        lastTickTimeMs = 0L
    }

    /**
     * Call each animation frame from withFrameNanos with the oscillator's displacement from target
     * and instantaneous velocity. Automatically rate-limits pulses to avoid motor buzz saturation.
     */
    fun onOscillatorFrame(
        displacement: Float,
        velocity: Float,
        view: View? = null,
        nowMs: Long = System.currentTimeMillis()
    ) {
        val dtMs = nowMs - lastTickTimeMs

        // Crisp tick when spring crosses equilibrium at meaningful speed (watery bounce feel)
        val crossedCenter = (prevDisplacement < -0.02f && displacement >= 0f) ||
            (prevDisplacement > 0.02f && displacement <= 0f)
        if (crossedCenter && abs(velocity) > 0.8f && dtMs > 48L) {
            lastTickTimeMs = nowMs
            haptics.tapTick(view)
        }

        // Soft detent when spring reverses direction at peak overshoot
        val reversed = (prevVelocity > 0.6f && velocity <= 0f) ||
            (prevVelocity < -0.6f && velocity >= 0f)
        if (reversed && abs(displacement) > 0.06f && dtMs > 75L) {
            lastTickTimeMs = nowMs
            haptics.folderClose(view)
        }

        prevDisplacement = displacement
        prevVelocity = velocity
    }

    fun onShapeMorphSnap(view: View? = null) {
        lastTickTimeMs = System.currentTimeMillis()
        haptics.toggleOn(view)
    }

    fun onElasticBoundaryHit(view: View? = null) {
        val now = System.currentTimeMillis()
        if (now - lastTickTimeMs > 120L) {
            lastTickTimeMs = now
            haptics.sliderBoundary(view)
        }
    }

    fun onFlingImpulse(speed: Float, view: View? = null) {
        val now = System.currentTimeMillis()
        if (now - lastTickTimeMs > 60L) {
            lastTickTimeMs = now
            if (speed > 2.2f) {
                haptics.controlCenterDetent(view)
            } else {
                haptics.springPop(view)
            }
        }
    }
}
