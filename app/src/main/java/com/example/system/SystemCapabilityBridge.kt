package com.example.system

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.PowerManager
import android.provider.Settings

data class SystemCapabilityStatus(
    val isDefaultHome: Boolean,
    val notificationAccessEnabled: Boolean,
    val isIgnoringBatteryOptimizations: Boolean,
    val shizukuInstalled: Boolean,
    val daemonRunning: Boolean,
    val agslShadersSupported: Boolean
)

/**
 * Inspects real Android OS capabilities and opens official system settings screens.
 * Never fabricates root or privileged IPC access.
 */
object SystemCapabilityBridge {
    private const val SHIZUKU_PACKAGE = "moe.shizuku.privileged.api"

    fun inspect(context: Context): SystemCapabilityStatus {
        val pm = context.packageManager
        val homeIntent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME)
        val resolvedHome = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            pm.resolveActivity(homeIntent, PackageManager.ResolveInfoFlags.of(PackageManager.MATCH_DEFAULT_ONLY.toLong()))
        } else {
            @Suppress("DEPRECATION")
            pm.resolveActivity(homeIntent, PackageManager.MATCH_DEFAULT_ONLY)
        }
        val isDefaultHome = resolvedHome?.activityInfo?.packageName == context.packageName

        val enabledListeners = Settings.Secure.getString(
            context.contentResolver,
            "enabled_notification_listeners"
        ).orEmpty()
        val expectedComponent = ComponentName(context, MlsNotificationListenerService::class.java).flattenToString()
        val notificationAccess = enabledListeners.contains(expectedComponent) ||
            MlsNotificationListenerService.isConnected.value

        val powerManager = context.getSystemService(PowerManager::class.java)
        val ignoringBattery = powerManager?.isIgnoringBatteryOptimizations(context.packageName) ?: false

        val shizukuInstalled = runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                pm.getPackageInfo(SHIZUKU_PACKAGE, PackageManager.PackageInfoFlags.of(0))
            } else {
                @Suppress("DEPRECATION")
                pm.getPackageInfo(SHIZUKU_PACKAGE, 0)
            }
            true
        }.getOrDefault(false)

        return SystemCapabilityStatus(
            isDefaultHome = isDefaultHome,
            notificationAccessEnabled = notificationAccess,
            isIgnoringBatteryOptimizations = ignoringBattery,
            shizukuInstalled = shizukuInstalled,
            daemonRunning = MlsOverlayDaemonService.isRunning.value,
            agslShadersSupported = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
        )
    }

    fun openNotificationListenerSettings(context: Context) {
        val intent = Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        runCatching { context.startActivity(intent) }
    }

    fun openHomeRoleSettings(context: Context) {
        val intent = Intent(Settings.ACTION_HOME_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        runCatching { context.startActivity(intent) }
    }

    fun openBatteryOptimizationSettings(context: Context) {
        val intent = Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        runCatching { context.startActivity(intent) }
    }

    fun openShizukuIfInstalled(context: Context): Boolean {
        val launch = context.packageManager.getLaunchIntentForPackage(SHIZUKU_PACKAGE) ?: return false
        launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        return runCatching {
            context.startActivity(launch)
            true
        }.getOrDefault(false)
    }

    fun openAccessibilitySettings(context: Context) {
        val intent = Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        runCatching { context.startActivity(intent) }
    }

    fun isScreenOffAccessibilityEnabled(context: Context): Boolean {
        if (MlsAccessibilityService.isEnabled.value) return true
        val expected = ComponentName(context, MlsAccessibilityService::class.java).flattenToString()
        val enabled = Settings.Secure.getString(
            context.contentResolver,
            Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES
        ).orEmpty()
        return enabled.contains(expected, ignoreCase = true)
    }
}
