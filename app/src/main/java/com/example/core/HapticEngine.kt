package com.example.core

import android.content.Context
import android.media.AudioAttributes
import android.os.Build
import android.os.VibrationAttributes
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.view.HapticFeedbackConstants
import android.view.View

enum class HapticIntensity(val label: String, val scale: Float) {
    LIGHT("Light", 0.60f),
    MEDIUM("Medium", 0.85f),
    CRISP("Crisp", 1.0f)
}

/**
 * Hardware-aware tactile haptic engine optimized for Samsung One UI & all Android devices.
 * Checks vibrator.areAllPrimitivesSupported() before sending VibrationEffect.Composition so
 * devices that lack LRA primitive support never silently drop vibrations; falls back reliably
 * to USAGE_TOUCH waveforms, one-shots, and View.performHapticFeedback().
 */
class HapticEngine(context: Context) {
    private val vibrator: Vibrator? = try {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val vm = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
            vm?.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        }
    } catch (_: Exception) {
        null
    }

    private val supportsClick: Boolean =
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.R && checkPrimitive(VibrationEffect.Composition.PRIMITIVE_CLICK)
    private val supportsTick: Boolean =
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.R && checkPrimitive(VibrationEffect.Composition.PRIMITIVE_TICK)
    private val supportsQuickRise: Boolean =
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.R && checkPrimitive(VibrationEffect.Composition.PRIMITIVE_QUICK_RISE)
    private val supportsSlowRise: Boolean =
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.R && checkPrimitive(VibrationEffect.Composition.PRIMITIVE_SLOW_RISE)
    private val supportsLowTick: Boolean =
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && checkPrimitive(VibrationEffect.Composition.PRIMITIVE_LOW_TICK)
    private val supportsThud: Boolean =
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && checkPrimitive(VibrationEffect.Composition.PRIMITIVE_THUD)

    private val touchVibrationAttributes: VibrationAttributes? =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            VibrationAttributes.Builder()
                .setUsage(VibrationAttributes.USAGE_TOUCH)
                .build()
        } else null

    @Suppress("DEPRECATION")
    private val touchAudioAttributes: AudioAttributes = AudioAttributes.Builder()
        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
        .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
        .build()

    @Volatile
    var enabled: Boolean = true

    @Volatile
    var intensity: HapticIntensity = HapticIntensity.CRISP

    private fun checkPrimitive(primitiveId: Int): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.R) return false
        val vib = vibrator ?: return false
        return try {
            vib.hasVibrator() && vib.areAllPrimitivesSupported(primitiveId)
        } catch (_: Exception) {
            false
        }
    }

    private fun amp(base: Int): Int =
        (base * intensity.scale).toInt().coerceIn(25, 255)

    private fun hasRealVibrator(): Boolean = try {
        vibrator?.hasVibrator() == true
    } catch (_: Exception) {
        false
    }

    private fun dispatchEffect(effect: VibrationEffect): Boolean {
        val vib = vibrator ?: return false
        return try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && touchVibrationAttributes != null) {
                vib.vibrate(effect, touchVibrationAttributes)
            } else {
                @Suppress("DEPRECATION")
                vib.vibrate(effect, touchAudioAttributes)
            }
            true
        } catch (_: Exception) {
            false
        }
    }

    private fun viewFallback(view: View?, constant: Int) {
        try {
            view?.performHapticFeedback(constant, HapticFeedbackConstants.FLAG_IGNORE_VIEW_SETTING)
        } catch (_: Exception) {
        }
    }

    fun tapTick(view: View? = null) {
        if (!enabled) return
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R && supportsTick) {
            val comp = VibrationEffect.startComposition()
                .addPrimitive(VibrationEffect.Composition.PRIMITIVE_TICK, 0.72f * intensity.scale)
                .compose()
            if (dispatchEffect(comp)) return
        }
        pulse(14L, 145, view, HapticFeedbackConstants.CLOCK_TICK)
    }

    fun toggleOn(view: View? = null) {
        if (!enabled) return
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R && supportsQuickRise && supportsClick) {
            val comp = VibrationEffect.startComposition()
                .addPrimitive(VibrationEffect.Composition.PRIMITIVE_QUICK_RISE, 0.78f * intensity.scale)
                .addPrimitive(VibrationEffect.Composition.PRIMITIVE_CLICK, 0.96f * intensity.scale, 18)
                .compose()
            if (dispatchEffect(comp)) return
        }
        waveform(longArrayOf(0, 14, 22, 22), intArrayOf(0, amp(165), 0, amp(245)), view, HapticFeedbackConstants.CONFIRM)
    }

    fun toggleOff(view: View? = null) {
        if (!enabled) return
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R && supportsClick && supportsLowTick) {
            val comp = VibrationEffect.startComposition()
                .addPrimitive(VibrationEffect.Composition.PRIMITIVE_CLICK, 0.72f * intensity.scale)
                .addPrimitive(VibrationEffect.Composition.PRIMITIVE_LOW_TICK, 0.58f * intensity.scale, 14)
                .compose()
            if (dispatchEffect(comp)) return
        }
        waveform(longArrayOf(0, 16, 18, 12), intArrayOf(0, amp(195), 0, amp(115)), view, HapticFeedbackConstants.CONTEXT_CLICK)
    }

    fun springPop(view: View? = null) {
        if (!enabled) return
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R && supportsClick) {
            val comp = VibrationEffect.startComposition()
                .addPrimitive(VibrationEffect.Composition.PRIMITIVE_CLICK, 0.92f * intensity.scale)
                .compose()
            if (dispatchEffect(comp)) return
        }
        pulse(18L, 210, view, HapticFeedbackConstants.VIRTUAL_KEY)
    }

    fun folderOpen(view: View? = null) {
        if (!enabled) return
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R && supportsSlowRise && supportsTick) {
            val comp = VibrationEffect.startComposition()
                .addPrimitive(VibrationEffect.Composition.PRIMITIVE_SLOW_RISE, 0.65f * intensity.scale)
                .addPrimitive(VibrationEffect.Composition.PRIMITIVE_TICK, 0.84f * intensity.scale, 28)
                .compose()
            if (dispatchEffect(comp)) return
        }
        waveform(longArrayOf(0, 18, 22, 16), intArrayOf(0, amp(145), 0, amp(220)), view, HapticFeedbackConstants.VIRTUAL_KEY)
    }

    fun folderClose(view: View? = null) {
        if (!enabled) return
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && supportsLowTick) {
            val comp = VibrationEffect.startComposition()
                .addPrimitive(VibrationEffect.Composition.PRIMITIVE_LOW_TICK, 0.72f * intensity.scale)
                .compose()
            if (dispatchEffect(comp)) return
        }
        pulse(14L, 155, view, HapticFeedbackConstants.CONTEXT_CLICK)
    }

    fun controlCenterDetent(view: View? = null) {
        if (!enabled) return
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R && supportsQuickRise && supportsClick) {
            val comp = VibrationEffect.startComposition()
                .addPrimitive(VibrationEffect.Composition.PRIMITIVE_QUICK_RISE, 0.70f * intensity.scale)
                .addPrimitive(VibrationEffect.Composition.PRIMITIVE_CLICK, 1.0f * intensity.scale, 20)
                .compose()
            if (dispatchEffect(comp)) return
        }
        waveform(longArrayOf(0, 16, 20, 24), intArrayOf(0, amp(170), 0, amp(250)), view, HapticFeedbackConstants.LONG_PRESS)
    }

    fun shadePullDetent(progress: Float, view: View? = null) {
        if (!enabled) return
        val strength = (0.45f + progress.coerceIn(0f, 1f) * 0.5f) * intensity.scale
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R && supportsTick) {
            val comp = VibrationEffect.startComposition()
                .addPrimitive(VibrationEffect.Composition.PRIMITIVE_TICK, strength.coerceIn(0.25f, 1f))
                .compose()
            if (dispatchEffect(comp)) return
        }
        pulse(10L, (120 + (progress.coerceIn(0f, 1f) * 110)).toInt(), view, HapticFeedbackConstants.CLOCK_TICK)
    }

    fun sliderBoundary(view: View? = null) {
        if (!enabled) return
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && supportsThud) {
            val comp = VibrationEffect.startComposition()
                .addPrimitive(VibrationEffect.Composition.PRIMITIVE_THUD, 0.92f * intensity.scale)
                .compose()
            if (dispatchEffect(comp)) return
        }
        pulse(22L, 235, view, HapticFeedbackConstants.LONG_PRESS)
    }

    fun jiggleStart(view: View? = null) {
        if (!enabled) return
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R && supportsClick && supportsTick) {
            val comp = VibrationEffect.startComposition()
                .addPrimitive(VibrationEffect.Composition.PRIMITIVE_CLICK, 0.95f * intensity.scale)
                .addPrimitive(VibrationEffect.Composition.PRIMITIVE_TICK, 0.55f * intensity.scale, 35)
                .compose()
            if (dispatchEffect(comp)) return
        }
        waveform(longArrayOf(0, 24, 30, 14), intArrayOf(0, amp(225), 0, amp(135)), view, HapticFeedbackConstants.LONG_PRESS)
    }

    fun pageSnap(view: View? = null) {
        if (!enabled) return
        tapTick(view)
    }

    fun successChime(view: View? = null) {
        if (!enabled) return
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R && supportsTick && supportsClick) {
            val comp = VibrationEffect.startComposition()
                .addPrimitive(VibrationEffect.Composition.PRIMITIVE_TICK, 0.68f * intensity.scale)
                .addPrimitive(VibrationEffect.Composition.PRIMITIVE_CLICK, 0.96f * intensity.scale, 42)
                .compose()
            if (dispatchEffect(comp)) return
        }
        waveform(longArrayOf(0, 14, 38, 22), intArrayOf(0, amp(160), 0, amp(240)), view, HapticFeedbackConstants.CONFIRM)
    }

    fun errorPulse(view: View? = null) {
        if (!enabled) return
        waveform(longArrayOf(0, 22, 40, 22, 40, 28), intArrayOf(0, amp(225), 0, amp(205), 0, amp(250)), view, HapticFeedbackConstants.REJECT)
    }

    private fun pulse(ms: Long, amplitude: Int, view: View?, fallbackConstant: Int) {
        if (hasRealVibrator()) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                if (dispatchEffect(VibrationEffect.createOneShot(ms, amp(amplitude)))) {
                    return
                }
            } else {
                try {
                    @Suppress("DEPRECATION")
                    vibrator?.vibrate(ms)
                    return
                } catch (_: Exception) {
                }
            }
        }
        viewFallback(view, fallbackConstant)
    }

    private fun waveform(timings: LongArray, amplitudes: IntArray, view: View?, fallbackConstant: Int) {
        if (hasRealVibrator()) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                if (dispatchEffect(VibrationEffect.createWaveform(timings, amplitudes, -1))) {
                    return
                }
            } else {
                try {
                    @Suppress("DEPRECATION")
                    vibrator?.vibrate(timings, -1)
                    return
                } catch (_: Exception) {
                }
            }
        }
        viewFallback(view, fallbackConstant)
    }
}
