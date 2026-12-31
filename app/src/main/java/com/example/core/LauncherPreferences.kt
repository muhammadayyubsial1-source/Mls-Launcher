package com.example.core

import android.app.ActivityManager
import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.DoubleTapMode
import com.example.model.FocusMode
import com.example.model.HomeWidgetType
import com.example.model.LauncherSettings
import com.example.model.MovingWallpaperEffect
import com.example.model.PerformanceMode
import com.example.model.WallpaperPreset
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.launcherDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "mls_launcher_prefs"
)

class LauncherPreferences(private val context: Context) {
    private val defaultPerfMode: PerformanceMode by lazy {
        val am = context.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager
        val info = ActivityManager.MemoryInfo()
        runCatching { am?.getMemoryInfo(info) }
        val totalGb = info.totalMem / (1024.0 * 1024.0 * 1024.0)
        when {
            am?.isLowRamDevice == true || (totalGb > 0.0 && totalGb < 4.5) -> PerformanceMode.LITE
            else -> PerformanceMode.BALANCED
        }
    }

    private object Keys {
        val WALLPAPER = stringPreferencesKey("wallpaper")
        val DARK_GLASS = booleanPreferencesKey("dark_glass")
        val GLASS_OPACITY = floatPreferencesKey("glass_opacity")
        val BLUR_RADIUS = floatPreferencesKey("blur_radius")
        val SPECULAR_SHINE = floatPreferencesKey("specular_shine")
        val ICON_ROUNDNESS = floatPreferencesKey("icon_roundness")
        val SHOW_BADGES = booleanPreferencesKey("show_badges")
        val SHOW_LABELS = booleanPreferencesKey("show_labels")
        val SPRING_PRESET = stringPreferencesKey("spring_preset")
        val SPRING_STIFFNESS = floatPreferencesKey("spring_stiffness")
        val SPRING_DAMPING = floatPreferencesKey("spring_damping")
        val HAPTICS_ENABLED = booleanPreferencesKey("haptics_enabled")
        val HAPTIC_INTENSITY = stringPreferencesKey("haptic_intensity")
        val ACTIVE_FOCUS = stringPreferencesKey("active_focus")
        val LOW_POWER_MODE = booleanPreferencesKey("low_power_mode")
        val SHOW_FLOATING_TAB_BAR = booleanPreferencesKey("show_floating_tab_bar")
        val PERFORMANCE_MODE = stringPreferencesKey("performance_mode")
        val ONE_UI_GESTURES = booleanPreferencesKey("one_ui_gestures")
        val DOUBLE_TAP_ACTION = booleanPreferencesKey("double_tap_action")
        val PRIVACY_HIDE_NOTIF = booleanPreferencesKey("privacy_hide_notif")
        val PRIVACY_NO_USAGE = booleanPreferencesKey("privacy_no_usage")
        val PRIVACY_LOCAL_ONLY = booleanPreferencesKey("privacy_local_only")
        val PRIVACY_GYRO = booleanPreferencesKey("privacy_gyro")
        val SHOW_CREATOR_SPLASH = booleanPreferencesKey("show_creator_splash")
        val TOP_LEFT_WIDGET = stringPreferencesKey("top_left_widget")
        val TOP_RIGHT_WIDGET = stringPreferencesKey("top_right_widget")
        val MOVING_WALLPAPER_EFFECT = stringPreferencesKey("moving_wallpaper_effect")
        val MAX_REFRESH_RATE = booleanPreferencesKey("max_refresh_rate")
        val DOUBLE_TAP_MODE = stringPreferencesKey("double_tap_mode")
    }

    val settingsFlow: Flow<LauncherSettings> = context.launcherDataStore.data.map { prefs ->
        val wallpaperId = prefs[Keys.WALLPAPER]
        val presetName = prefs[Keys.SPRING_PRESET]
        val preset = SpringPreset.entries.find { it.name == presetName } ?: SpringPreset.LIQUID_GLASS
        val hapticName = prefs[Keys.HAPTIC_INTENSITY]
        val focusName = prefs[Keys.ACTIVE_FOCUS]
        val perfName = prefs[Keys.PERFORMANCE_MODE]

        LauncherSettings(
            wallpaper = WallpaperPreset.entries.find { it.id == wallpaperId } ?: WallpaperPreset.TITANIUM,
            darkGlassMode = prefs[Keys.DARK_GLASS] ?: false,
            glassOpacity = prefs[Keys.GLASS_OPACITY] ?: 0.24f,
            blurRadiusDp = prefs[Keys.BLUR_RADIUS] ?: 26f,
            specularShine = prefs[Keys.SPECULAR_SHINE] ?: 0.72f,
            iconRoundness = prefs[Keys.ICON_ROUNDNESS] ?: 0.24f,
            showBadges = prefs[Keys.SHOW_BADGES] ?: true,
            showLabels = prefs[Keys.SHOW_LABELS] ?: true,
            springPreset = preset,
            springStiffness = prefs[Keys.SPRING_STIFFNESS] ?: preset.stiffness,
            springDamping = prefs[Keys.SPRING_DAMPING] ?: preset.dampingRatio,
            hapticsEnabled = prefs[Keys.HAPTICS_ENABLED] ?: true,
            hapticIntensity = HapticIntensity.entries.find { it.name == hapticName } ?: HapticIntensity.CRISP,
            activeFocus = FocusMode.entries.find { it.name == focusName } ?: FocusMode.PERSONAL,
            lowPowerMode = prefs[Keys.LOW_POWER_MODE] ?: false,
            showFloatingTabBar = prefs[Keys.SHOW_FLOATING_TAB_BAR] ?: false,
            performanceMode = PerformanceMode.entries.find { it.name == perfName } ?: defaultPerfMode,
            oneUiGesturesEnabled = prefs[Keys.ONE_UI_GESTURES] ?: true,
            doubleTapActionEnabled = prefs[Keys.DOUBLE_TAP_ACTION] ?: true,
            privacyHideNotifPreviews = prefs[Keys.PRIVACY_HIDE_NOTIF] ?: false,
            privacyDisableUsageTracking = prefs[Keys.PRIVACY_NO_USAGE] ?: false,
            privacyLocalOnlyMode = prefs[Keys.PRIVACY_LOCAL_ONLY] ?: false,
            privacyGyroEnabled = prefs[Keys.PRIVACY_GYRO] ?: false,
            showCreatorSplash = prefs[Keys.SHOW_CREATOR_SPLASH] ?: true,
            topLeftWidget = HomeWidgetType.entries.find { it.name == prefs[Keys.TOP_LEFT_WIDGET] } ?: HomeWidgetType.WEATHER,
            topRightWidget = HomeWidgetType.entries.find { it.name == prefs[Keys.TOP_RIGHT_WIDGET] } ?: HomeWidgetType.FIND_MY,
            movingWallpaperEffect = MovingWallpaperEffect.entries.find { it.name == prefs[Keys.MOVING_WALLPAPER_EFFECT] } ?: MovingWallpaperEffect.AURORA,
            maxRefreshRateEnabled = prefs[Keys.MAX_REFRESH_RATE] ?: true,
            doubleTapMode = DoubleTapMode.entries.find { it.name == prefs[Keys.DOUBLE_TAP_MODE] } ?: DoubleTapMode.SCREEN_OFF
        )
    }

    suspend fun saveSettings(settings: LauncherSettings) {
        context.launcherDataStore.edit { prefs ->
            prefs[Keys.WALLPAPER] = settings.wallpaper.id
            prefs[Keys.DARK_GLASS] = settings.darkGlassMode
            prefs[Keys.GLASS_OPACITY] = settings.glassOpacity
            prefs[Keys.BLUR_RADIUS] = settings.blurRadiusDp
            prefs[Keys.SPECULAR_SHINE] = settings.specularShine
            prefs[Keys.ICON_ROUNDNESS] = settings.iconRoundness
            prefs[Keys.SHOW_BADGES] = settings.showBadges
            prefs[Keys.SHOW_LABELS] = settings.showLabels
            prefs[Keys.SPRING_PRESET] = settings.springPreset.name
            prefs[Keys.SPRING_STIFFNESS] = settings.springStiffness
            prefs[Keys.SPRING_DAMPING] = settings.springDamping
            prefs[Keys.HAPTICS_ENABLED] = settings.hapticsEnabled
            prefs[Keys.HAPTIC_INTENSITY] = settings.hapticIntensity.name
            prefs[Keys.ACTIVE_FOCUS] = settings.activeFocus.name
            prefs[Keys.LOW_POWER_MODE] = settings.lowPowerMode
            prefs[Keys.SHOW_FLOATING_TAB_BAR] = settings.showFloatingTabBar
            prefs[Keys.PERFORMANCE_MODE] = settings.performanceMode.name
            prefs[Keys.ONE_UI_GESTURES] = settings.oneUiGesturesEnabled
            prefs[Keys.DOUBLE_TAP_ACTION] = settings.doubleTapActionEnabled
            prefs[Keys.PRIVACY_HIDE_NOTIF] = settings.privacyHideNotifPreviews
            prefs[Keys.PRIVACY_NO_USAGE] = settings.privacyDisableUsageTracking
            prefs[Keys.PRIVACY_LOCAL_ONLY] = settings.privacyLocalOnlyMode
            prefs[Keys.PRIVACY_GYRO] = settings.privacyGyroEnabled
            prefs[Keys.SHOW_CREATOR_SPLASH] = settings.showCreatorSplash
            prefs[Keys.TOP_LEFT_WIDGET] = settings.topLeftWidget.name
            prefs[Keys.TOP_RIGHT_WIDGET] = settings.topRightWidget.name
            prefs[Keys.MOVING_WALLPAPER_EFFECT] = settings.movingWallpaperEffect.name
            prefs[Keys.MAX_REFRESH_RATE] = settings.maxRefreshRateEnabled
            prefs[Keys.DOUBLE_TAP_MODE] = settings.doubleTapMode.name
        }
    }
}
