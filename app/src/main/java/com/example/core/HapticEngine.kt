package com.example.core

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.view.HapticFeedbackConstants
import android.view.View

enum class HapticIntensity(val label: String, val scale: Float) {
    LIGHT("Light", 0.55f),
    MEDIUM("Medium", 0.85f),
    CRISP("Crisp", 1.0f)
}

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

    @Volatile
    var enabled: Boolean = true

    @Volatile
    var intensity: HapticIntensity = HapticIntensity.CRISP

    private fun amp(base: Int): Int =
        (base * intensity.scale).toInt().coerceIn(1, 255)

    fun tapTick(view: View? = null) {
        if (!enabled) return
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R && vibrator?.hasVibrator() == true) {
            try {
                vibrator.vibrate(
                    VibrationEffect.startComposition()
                        .addPrimitive(VibrationEffect.Composition.PRIMITIVE_TICK, 0.55f * intensity.scale)
                        .compose()
                )
                return
            } catch (_: Exception) {
            }
        }
        pulse(10L, 95, view, HapticFeedbackConstants.CLOCK_TICK)
    }

    fun toggleOn(view: View? = null) {
        if (!enabled) return
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R && vibrator?.hasVibrator() == true) {
            try {
                vibrator.vibrate(
                    VibrationEffect.startComposition()
                        .addPrimitive(VibrationEffect.Composition.PRIMITIVE_QUICK_RISE, 0.7f * intensity.scale)
                        .addPrimitive(VibrationEffect.Composition.PRIMITIVE_CLICK, 0.9f * intensity.scale, 18)
                        .compose()
                )
                return
            } catch (_: Exception) {
            }
        }
        waveform(longArrayOf(0, 12, 22, 18), intArrayOf(0, amp(120), 0, amp(220)), view)
    }

    fun toggleOff(view: View? = null) {
        if (!enabled) return
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R && vibrator?.hasVibrator() == true) {
            try {
                vibrator.vibrate(
                    VibrationEffect.startComposition()
                        .addPrimitive(VibrationEffect.Composition.PRIMITIVE_CLICK, 0.65f * intensity.scale)
                        .addPrimitive(VibrationEffect.Composition.PRIMITIVE_LOW_TICK, 0.5f * intensity.scale, 14)
                        .compose()
                )
                return
            } catch (_: Exception) {
            }
        }
        waveform(longArrayOf(0, 14, 16, 10), intArrayOf(0, amp(160), 0, amp(85)), view)
    }

    fun springPop(view: View? = null) {
        if (!enabled) return
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R && vibrator?.hasVibrator() == true) {
            try {
                vibrator.vibrate(
                    VibrationEffect.startComposition()
                        .addPrimitive(VibrationEffect.Composition.PRIMITIVE_CLICK, 0.85f * intensity.scale)
                        .compose()
                )
                return
            } catch (_: Exception) {
            }
        }
        pulse(14L, 175, view, HapticFeedbackConstants.VIRTUAL_KEY)
    }

    fun folderOpen(view: View? = null) {
        if (!enabled) return
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R && vibrator?.hasVibrator() == true) {
            try {
                vibrator.vibrate(
                    VibrationEffect.startComposition()
                        .addPrimitive(VibrationEffect.Composition.PRIMITIVE_SLOW_RISE, 0.55f * intensity.scale)
                        .addPrimitive(VibrationEffect.Composition.PRIMITIVE_TICK, 0.75f * intensity.scale, 28)
                        .compose()
                )
                return
            } catch (_: Exception) {
            }
        }
        waveform(longArrayOf(0, 16, 20, 12), intArrayOf(0, amp(110), 0, amp(185)), view)
    }

    fun folderClose(view: View? = null) {
        if (!enabled) return
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R && vibrator?.hasVibrator() == true) {
            try {
                vibrator.vibrate(
                    VibrationEffect.startComposition()
                        .addPrimitive(VibrationEffect.Composition.PRIMITIVE_LOW_TICK, 0.65f * intensity.scale)
                        .compose()
                )
                return
            } catch (_: Exception) {
            }
        }
        pulse(11L, 120, view, HapticFeedbackConstants.CONTEXT_CLICK)
    }

    fun controlCenterDetent(view: View? = null) {
        if (!enabled) return
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R && vibrator?.hasVibrator() == true) {
            try {
                vibrator.vibrate(
                    VibrationEffect.startComposition()
                        .addPrimitive(VibrationEffect.Composition.PRIMITIVE_QUICK_RISE, 0.6f * intensity.scale)
                        .addPrimitive(VibrationEffect.Composition.PRIMITIVE_CLICK, 1.0f * intensity.scale, 20)
                        .compose()
                )
                return
            } catch (_: Exception) {
            }
        }
        waveform(longArrayOf(0, 14, 18, 20), intArrayOf(0, amp(135), 0, amp(230)), view)
    }

    fun sliderBoundary(view: View? = null) {
        if (!enabled) return
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R && vibrator?.hasVibrator() == true) {
            try {
                vibrator.vibrate(
                    VibrationEffect.startComposition()
                        .addPrimitive(VibrationEffect.Composition.PRIMITIVE_THUD, 0.85f * intensity.scale)
                        .compose()
                )
                return
            } catch (_: Exception) {
            }
        }
        pulse(18L, 210, view, HapticFeedbackConstants.LONG_PRESS)
    }

    fun jiggleStart(view: View? = null) {
        if (!enabled) return
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R && vibrator?.hasVibrator() == true) {
            try {
                vibrator.vibrate(
                    VibrationEffect.startComposition()
                        .addPrimitive(VibrationEffect.Composition.PRIMITIVE_CLICK, 0.9f * intensity.scale)
                        .addPrimitive(VibrationEffect.Composition.PRIMITIVE_TICK, 0.45f * intensity.scale, 35)
                        .compose()
                )
                return
            } catch (_: Exception) {
            }
        }
        waveform(longArrayOf(0, 22, 30, 12), intArrayOf(0, amp(200), 0, amp(110)), view)
    }

    fun pageSnap(view: View? = null) {
        if (!enabled) return
        tapTick(view)
    }

    fun successChime(view: View? = null) {
        if (!enabled) return
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R && vibrator?.hasVibrator() == true) {
            try {
                vibrator.vibrate(
                    VibrationEffect.startComposition()
                        .addPrimitive(VibrationEffect.Composition.PRIMITIVE_TICK, 0.6f * intensity.scale)
                        .addPrimitive(VibrationEffect.Composition.PRIMITIVE_CLICK, 0.9f * intensity.scale, 42)
                        .compose()
                )
                return
            } catch (_: Exception) {
            }
        }
        waveform(longArrayOf(0, 12, 38, 18), intArrayOf(0, amp(140), 0, amp(220)), view)
    }

    fun errorPulse(view: View? = null) {
        if (!enabled) return
        waveform(longArrayOf(0, 20, 40, 20, 40, 26), intArrayOf(0, amp(210), 0, amp(190), 0, amp(240)), view)
    }

    private fun pulse(ms: Long, amplitude: Int, view: View?, fallbackConstant: Int) {
        try {
            if (vibrator?.hasVibrator() == true) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    vibrator.vibrate(VibrationEffect.createOneShot(ms, amp(amplitude)))
                } else {
                    @Suppress("DEPRECATION")
                    vibrator.vibrate(ms)
                }
                return
            }
        } catch (_: Exception) {
        }
        view?.performHapticFeedback(fallbackConstant)
    }

    private fun waveform(timings: LongArray, amplitudes: IntArray, view: View?) {
        try {
            if (vibrator?.hasVibrator() == true) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    vibrator.vibrate(VibrationEffect.createWaveform(timings, amplitudes, -1))
                } else {
                    @Suppress("DEPRECATION")
                    vibrator.vibrate(timings, -1)
                }
                return
            }
        } catch (_: Exception) {
        }
        view?.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY)
    }
}
