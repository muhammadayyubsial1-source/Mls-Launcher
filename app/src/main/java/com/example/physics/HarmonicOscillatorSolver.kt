package com.example.physics

import kotlin.math.abs
import kotlin.math.sqrt

/**
 * True damped harmonic oscillator solver for m*x'' + c*x' + k*(x - target) = 0.
 * Uses semi-implicit symplectic Euler integration with clamped sub-stepping for
 * interruptible velocity hand-off at 60/90/120 Hz.
 */
class HarmonicOscillatorSolver(
    initialPosition: Float = 0f,
    var mass: Float = 1.0f,
    var stiffness: Float = 380f,
    dampingRatio: Float = 0.72f
) {
    var position: Float = initialPosition
        private set
    var velocity: Float = 0f
        private set
    var target: Float = initialPosition
        private set

    private var zeta: Float = dampingRatio.coerceIn(0.15f, 1.5f)

    var dampingRatio: Float
        get() = zeta
        set(value) {
            zeta = value.coerceIn(0.15f, 1.5f)
        }

    val dampingCoefficient: Float
        get() = 2f * zeta * sqrt(stiffness.coerceAtLeast(1f) * mass.coerceAtLeast(0.1f))

    val isSettled: Boolean
        get() = abs(position - target) < 0.001f && abs(velocity) < 0.005f

    fun retarget(newTarget: Float, injectVelocity: Float? = null) {
        target = newTarget
        if (injectVelocity != null) {
            velocity = injectVelocity
        }
    }

    fun impulse(deltaVelocity: Float) {
        velocity += deltaVelocity
    }

    fun snapTo(value: Float) {
        position = value
        target = value
        velocity = 0f
    }

    fun step(deltaSeconds: Float): Float {
        val dtTotal = deltaSeconds.coerceIn(0f, 0.05f)
        val subSteps = 4
        val dt = dtTotal / subSteps
        val m = mass.coerceAtLeast(0.1f)
        val k = stiffness.coerceAtLeast(10f)
        val c = dampingCoefficient

        repeat(subSteps) {
            val displacement = position - target
            val force = -k * displacement - c * velocity
            val accel = force / m
            velocity += accel * dt
            position += velocity * dt
        }

        if (isSettled) {
            position = target
            velocity = 0f
        }
        return position
    }
}
