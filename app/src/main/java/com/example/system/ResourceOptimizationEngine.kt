package com.example.system

import android.app.ActivityManager
import android.content.Context
import android.os.Build
import coil.Coil
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

enum class ThermalGuardTier(val label: String, val blurScale: Float, val refreshLabel: String) {
    NORMAL("Optimal", 1.0f, "120 Hz Target"),
    WARM("Warm", 0.72f, "90 Hz Guard"),
    THROTTLED("Thermal Guard", 0.40f, "60 Hz Saver")
}

data class ResourceMetrics(
    val totalRamMb: Long = 0L,
    val availableRamMb: Long = 0L,
    val usedRamPercent: Int = 0,
    val batteryTempCelsius: Float = 0f,
    val thermalTier: ThermalGuardTier = ThermalGuardTier.NORMAL,
    val lastTrimReclaimedMb: Long = 0L,
    val trimCount: Int = 0
)

/**
 * Monitors real device RAM via ActivityManager and thermal state via battery temperature
 * to dynamically scale Liquid Glass blur/shader cost and trim image/bitmap caches.
 */
class ResourceOptimizationEngine(context: Context) {
    private val appContext = context.applicationContext
    private val activityManager = appContext.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager

    private val _metrics = MutableStateFlow(ResourceMetrics())
    val metrics: StateFlow<ResourceMetrics> = _metrics.asStateFlow()

    fun refresh(batteryTempCelsius: Float, lowPowerMode: Boolean) {
        val memInfo = ActivityManager.MemoryInfo()
        activityManager?.getMemoryInfo(memInfo)

        val totalMb = (memInfo.totalMem / (1024L * 1024L)).coerceAtLeast(1L)
        val availMb = (memInfo.availMem / (1024L * 1024L)).coerceAtLeast(0L)
        val usedPercent = (((totalMb - availMb) * 100f) / totalMb).toInt().coerceIn(0, 100)

        val tier = when {
            lowPowerMode || batteryTempCelsius >= 41.0f || memInfo.lowMemory -> ThermalGuardTier.THROTTLED
            batteryTempCelsius >= 37.5f || usedPercent >= 88 -> ThermalGuardTier.WARM
            else -> ThermalGuardTier.NORMAL
        }

        _metrics.value = _metrics.value.copy(
            totalRamMb = totalMb,
            availableRamMb = availMb,
            usedRamPercent = usedPercent,
            batteryTempCelsius = batteryTempCelsius,
            thermalTier = tier
        )
    }

    fun effectiveBlurRadius(requestedDp: Float): Float {
        val tierScale = _metrics.value.thermalTier.blurScale
        val osBonus = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) 1.0f else 0.75f
        return (requestedDp * tierScale * osBonus).coerceIn(0f, 48f)
    }

    fun trimCaches(): Long {
        val beforeAvail = _metrics.value.availableRamMb
        runCatching {
            val loader = Coil.imageLoader(appContext)
            loader.memoryCache?.clear()
        }
        System.gc()
        val memInfo = ActivityManager.MemoryInfo()
        activityManager?.getMemoryInfo(memInfo)
        val afterAvail = (memInfo.availMem / (1024L * 1024L)).coerceAtLeast(0L)
        val reclaimed = (afterAvail - beforeAvail).coerceAtLeast(0L)
        _metrics.value = _metrics.value.copy(
            availableRamMb = afterAvail,
            lastTrimReclaimedMb = reclaimed,
            trimCount = _metrics.value.trimCount + 1
        )
        return reclaimed
    }
}
