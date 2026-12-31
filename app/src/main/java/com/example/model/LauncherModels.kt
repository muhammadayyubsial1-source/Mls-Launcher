package com.example.model

import androidx.annotation.DrawableRes
import androidx.compose.runtime.Immutable
import com.example.R
import com.example.core.HapticIntensity
import com.example.core.SpringPreset

enum class AppId {
    FACETIME,
    CALENDAR,
    PHOTOS,
    CAMERA,
    MAIL,
    NOTES,
    REMINDERS,
    CLOCK,
    NEWS,
    TV,
    GAMES,
    APP_STORE,
    MAPS,
    HEALTH,
    WALLET,
    SETTINGS,
    PHONE,
    BROWSER,
    MESSAGES,
    MUSIC,
    VOICE_MEMOS,
    COMPASS,
    MEASURE,
    MAGNIFIER,
    CALCULATOR,
    SHORTCUTS,
    PASSWORDS,
    FILES,
    WEATHER,
    COPILOT,
    FOCUS_TIMER,
    REMOTE,
    SYSTEM_ENGINE,
    MORPH_LAB
}

enum class AppCategory(val title: String) {
    SUGGESTIONS("Suggestions"),
    RECENTLY_ADDED("Recently Added"),
    SOCIAL("Social"),
    ENTERTAINMENT("Entertainment"),
    CREATIVITY("Creativity"),
    PRODUCTIVITY("Productivity & Finance"),
    UTILITIES("Utilities"),
    AI_TOOLS("Intelligence")
}

@Immutable
data class LauncherApp(
    val id: AppId,
    val label: String,
    val badgeCount: Int = 0,
    val category: AppCategory = AppCategory.UTILITIES,
    val subtitle: String = ""
)

@Immutable
data class FolderData(
    val id: String,
    val title: String,
    val apps: List<AppId>
)

sealed interface HomeGridItem {
    val key: String

    data class AppItem(val appId: AppId) : HomeGridItem {
        override val key: String get() = "app_${appId.name}"
    }

    data class FolderItem(val folder: FolderData) : HomeGridItem {
        override val key: String get() = "folder_${folder.id}"
    }
}

enum class WallpaperPreset(
    val id: String,
    val label: String,
    @DrawableRes val drawableRes: Int,
    val isLightBackdrop: Boolean = false
) {
    TITANIUM("titanium", "Titanium Silk", R.drawable.img_wallpaper_titanium, isLightBackdrop = false),
    OCEAN("ocean", "Deep Ocean", R.drawable.img_wallpaper_ocean, isLightBackdrop = false),
    OBSIDIAN("obsidian", "Midnight", R.drawable.img_wallpaper_obsidian, isLightBackdrop = false),
    PEARL("pearl", "Iridescent Pearl", R.drawable.img_wallpaper_pearl, isLightBackdrop = true)
}

enum class FocusMode(val displayName: String, val subtitle: String) {
    OFF("Focus", "Off"),
    PERSONAL("A. Hasan", "Personal"),
    DO_NOT_DISTURB("Do Not Disturb", "Silenced"),
    WORK("Work", "Focused"),
    SLEEP("Sleep", "Winding Down")
}

enum class AirDropState(val subtitle: String) {
    OFF("Receiving Off"),
    CONTACTS("Contacts Only"),
    EVERYONE("Everyone for 10m")
}

enum class ControlTabDestination(val label: String) {
    HOME("Home"),
    LIBRARY("Library"),
    SEARCH("Search"),
    CONTROLS("Controls")
}

enum class MovingWallpaperEffect(val label: String, val subtitle: String) {
    AURORA("Aurora Flow", "Drifting flagship silk glow"),
    LIQUID_ORBS("Liquid Orbs", "Floating glass spheres"),
    STARLIGHT("Starlight", "Soft twinkling depth field"),
    OFF("Static", "Zero motion · max battery")
}

enum class DoubleTapMode(val label: String, val subtitle: String) {
    SCREEN_OFF("Sleep / Wake", "Double-tap locks screen or OLED wake curtain"),
    CONTROL_CENTER("Control Center", "Double-tap pulls down controls"),
    OFF("Off", "Disable Home double-tap")
}

enum class HomeWidgetType(val label: String, val subtitle: String) {
    WEATHER("Weather", "Forecast & H/L"),
    FIND_MY("Find My", "Location map pin"),
    BATTERY("Battery", "Live % & charge ring"),
    CLOCK("Clock", "Time & date glass card"),
    FOCUS_NOTES("Focus & Note", "Focus status & top note"),
    MORPH_3D("3D Lab", "Offline liquid morph orb")
}

sealed interface ActiveOverlay {
    data object None : ActiveOverlay
    data object ControlCenter : ActiveOverlay
    data object NotificationCenter : ActiveOverlay
    data object WidgetGallery : ActiveOverlay
    data object Spotlight : ActiveOverlay
    data class OpenFolder(val folder: FolderData) : ActiveOverlay
    data class OpenCategory(val category: AppCategory, val apps: List<AppId>) : ActiveOverlay
    data class OpenApp(val appId: AppId) : ActiveOverlay
}

@Immutable
data class NoteEntry(
    val id: String,
    val title: String,
    val body: String,
    val timestamp: String
)

@Immutable
data class ReminderEntry(
    val id: String,
    val title: String,
    val isDone: Boolean,
    val accentTag: String
)

enum class PerformanceMode(val label: String, val subtitle: String) {
    LITE("Lite Smooth", "60fps locked · zero heavy blur for budget phones"),
    BALANCED("Balanced", "Silky spring physics · safe frosted glass"),
    ULTRA("Ultra Glass", "Full blur & AGSL shaders for flagships")
}

@Immutable
data class LauncherSettings(
    val wallpaper: WallpaperPreset = WallpaperPreset.TITANIUM,
    val darkGlassMode: Boolean = false,
    val glassOpacity: Float = 0.24f,
    val blurRadiusDp: Float = 26f,
    val specularShine: Float = 0.72f,
    val iconRoundness: Float = 0.24f,
    val showBadges: Boolean = true,
    val showLabels: Boolean = true,
    val springPreset: SpringPreset = SpringPreset.LIQUID_GLASS,
    val springStiffness: Float = SpringPreset.LIQUID_GLASS.stiffness,
    val springDamping: Float = SpringPreset.LIQUID_GLASS.dampingRatio,
    val hapticsEnabled: Boolean = true,
    val hapticIntensity: HapticIntensity = HapticIntensity.CRISP,
    val activeFocus: FocusMode = FocusMode.PERSONAL,
    val airplaneMode: Boolean = false,
    val cellularEnabled: Boolean = true,
    val wifiEnabled: Boolean = true,
    val bluetoothEnabled: Boolean = false,
    val airDropState: AirDropState = AirDropState.OFF,
    val isScreenMirroring: Boolean = false,
    val lowPowerMode: Boolean = false,
    val showFloatingTabBar: Boolean = false,
    val performanceMode: PerformanceMode = PerformanceMode.BALANCED,
    val oneUiGesturesEnabled: Boolean = true,
    val doubleTapActionEnabled: Boolean = true,
    val privacyHideNotifPreviews: Boolean = false,
    val privacyDisableUsageTracking: Boolean = false,
    val privacyLocalOnlyMode: Boolean = false,
    val privacyGyroEnabled: Boolean = false,
    val showCreatorSplash: Boolean = true,
    val topLeftWidget: HomeWidgetType = HomeWidgetType.WEATHER,
    val topRightWidget: HomeWidgetType = HomeWidgetType.FIND_MY,
    val movingWallpaperEffect: MovingWallpaperEffect = MovingWallpaperEffect.AURORA,
    val maxRefreshRateEnabled: Boolean = true,
    val doubleTapMode: DoubleTapMode = DoubleTapMode.SCREEN_OFF
)

object AppCatalog {
    val allApps: Map<AppId, LauncherApp> = listOf(
        LauncherApp(AppId.FACETIME, "FaceTime", 0, AppCategory.SOCIAL, "Video & audio calls"),
        LauncherApp(AppId.CALENDAR, "Calendar", 0, AppCategory.PRODUCTIVITY, "Today's schedule"),
        LauncherApp(AppId.PHOTOS, "Photos", 0, AppCategory.CREATIVITY, "Memories & albums"),
        LauncherApp(AppId.CAMERA, "Camera", 0, AppCategory.CREATIVITY, "Capture lens"),
        LauncherApp(AppId.MAIL, "Mail", 12, AppCategory.PRODUCTIVITY, "Inbox"),
        LauncherApp(AppId.NOTES, "Notes", 0, AppCategory.PRODUCTIVITY, "Quick notes"),
        LauncherApp(AppId.REMINDERS, "Reminders", 2, AppCategory.PRODUCTIVITY, "Today's tasks"),
        LauncherApp(AppId.CLOCK, "Clock", 0, AppCategory.UTILITIES, "Live time & alarms"),
        LauncherApp(AppId.NEWS, "News", 0, AppCategory.ENTERTAINMENT, "Top stories"),
        LauncherApp(AppId.TV, "TV", 0, AppCategory.ENTERTAINMENT, "Watch now"),
        LauncherApp(AppId.GAMES, "Games", 0, AppCategory.ENTERTAINMENT, "Arcade"),
        LauncherApp(AppId.APP_STORE, "App Store", 3, AppCategory.UTILITIES, "Discover apps"),
        LauncherApp(AppId.MAPS, "Maps", 0, AppCategory.UTILITIES, "Navigation"),
        LauncherApp(AppId.HEALTH, "Health", 0, AppCategory.SUGGESTIONS, "Activity rings"),
        LauncherApp(AppId.WALLET, "Wallet", 0, AppCategory.PRODUCTIVITY, "Passes & cards"),
        LauncherApp(AppId.SETTINGS, "Settings", 1, AppCategory.UTILITIES, "Launcher preferences"),
        LauncherApp(AppId.PHONE, "Phone", 0, AppCategory.SOCIAL, "Calls"),
        LauncherApp(AppId.BROWSER, "Safari", 0, AppCategory.UTILITIES, "Web browser"),
        LauncherApp(AppId.MESSAGES, "Messages", 3, AppCategory.SOCIAL, "Chats"),
        LauncherApp(AppId.MUSIC, "Music", 0, AppCategory.ENTERTAINMENT, "Now playing"),
        LauncherApp(AppId.VOICE_MEMOS, "Voice Memos", 0, AppCategory.CREATIVITY, "Audio recordings"),
        LauncherApp(AppId.COMPASS, "Compass", 0, AppCategory.UTILITIES, "Live magnetic bearing"),
        LauncherApp(AppId.MEASURE, "Measure", 0, AppCategory.UTILITIES, "Level & tilt ruler"),
        LauncherApp(AppId.MAGNIFIER, "Magnifier", 0, AppCategory.UTILITIES, "Inspection lens"),
        LauncherApp(AppId.CALCULATOR, "Calculator", 0, AppCategory.UTILITIES, "Glass calculator"),
        LauncherApp(AppId.SHORTCUTS, "Shortcuts", 0, AppCategory.AI_TOOLS, "Quick automations"),
        LauncherApp(AppId.PASSWORDS, "Passwords", 0, AppCategory.UTILITIES, "Vault"),
        LauncherApp(AppId.FILES, "Files", 0, AppCategory.PRODUCTIVITY, "Storage browser"),
        LauncherApp(AppId.WEATHER, "Weather", 0, AppCategory.SUGGESTIONS, "Local forecast"),
        LauncherApp(AppId.COPILOT, "Copilot", 0, AppCategory.AI_TOOLS, "Gemini AI assistant"),
        LauncherApp(AppId.FOCUS_TIMER, "Focus", 0, AppCategory.SUGGESTIONS, "Deep work timer"),
        LauncherApp(AppId.REMOTE, "Remote", 0, AppCategory.ENTERTAINMENT, "Media remote"),
        LauncherApp(AppId.SYSTEM_ENGINE, "OS Engine", 0, AppCategory.UTILITIES, "Daemons, ML, Physics & Cloud Sync"),
        LauncherApp(AppId.MORPH_LAB, "3D Lab", 0, AppCategory.AI_TOOLS, "Offline 3D morph shapes & haptics")
    ).associateBy { it.id }

    val utilitiesFolder = FolderData(
        id = "utilities",
        title = "Utilities",
        apps = listOf(
            AppId.VOICE_MEMOS,
            AppId.COMPASS,
            AppId.MEASURE,
            AppId.MAGNIFIER,
            AppId.CALCULATOR,
            AppId.SHORTCUTS,
            AppId.PASSWORDS,
            AppId.FILES,
            AppId.WEATHER,
            AppId.FOCUS_TIMER,
            AppId.REMOTE,
            AppId.COPILOT
        )
    )

    val pageOneGrid: List<HomeGridItem> = listOf(
        HomeGridItem.AppItem(AppId.FACETIME),
        HomeGridItem.AppItem(AppId.CALENDAR),
        HomeGridItem.AppItem(AppId.PHOTOS),
        HomeGridItem.AppItem(AppId.CAMERA),
        HomeGridItem.AppItem(AppId.MAIL),
        HomeGridItem.AppItem(AppId.NOTES),
        HomeGridItem.AppItem(AppId.REMINDERS),
        HomeGridItem.AppItem(AppId.CLOCK),
        HomeGridItem.AppItem(AppId.NEWS),
        HomeGridItem.AppItem(AppId.TV),
        HomeGridItem.AppItem(AppId.GAMES),
        HomeGridItem.AppItem(AppId.APP_STORE),
        HomeGridItem.AppItem(AppId.MAPS),
        HomeGridItem.AppItem(AppId.HEALTH),
        HomeGridItem.FolderItem(utilitiesFolder),
        HomeGridItem.AppItem(AppId.SETTINGS)
    )

    val pageTwoGrid: List<HomeGridItem> = listOf(
        HomeGridItem.AppItem(AppId.COPILOT),
        HomeGridItem.AppItem(AppId.CALCULATOR),
        HomeGridItem.AppItem(AppId.COMPASS),
        HomeGridItem.AppItem(AppId.FOCUS_TIMER),
        HomeGridItem.AppItem(AppId.WALLET),
        HomeGridItem.AppItem(AppId.SHORTCUTS),
        HomeGridItem.AppItem(AppId.WEATHER),
        HomeGridItem.AppItem(AppId.VOICE_MEMOS),
        HomeGridItem.AppItem(AppId.MEASURE),
        HomeGridItem.AppItem(AppId.PASSWORDS),
        HomeGridItem.AppItem(AppId.FILES),
        HomeGridItem.AppItem(AppId.REMOTE)
    )

    val dockApps: List<AppId> = listOf(
        AppId.PHONE,
        AppId.BROWSER,
        AppId.MESSAGES,
        AppId.MUSIC
    )

    val libraryPods: List<Pair<AppCategory, List<AppId>>> = listOf(
        AppCategory.SUGGESTIONS to listOf(AppId.COPILOT, AppId.SHORTCUTS, AppId.FOCUS_TIMER, AppId.WEATHER, AppId.HEALTH),
        AppCategory.RECENTLY_ADDED to listOf(AppId.GAMES, AppId.REMOTE, AppId.MEASURE, AppId.VOICE_MEMOS),
        AppCategory.SOCIAL to listOf(AppId.FACETIME, AppId.PHONE, AppId.MESSAGES, AppId.MAIL),
        AppCategory.ENTERTAINMENT to listOf(AppId.MUSIC, AppId.TV, AppId.NEWS, AppId.GAMES, AppId.REMOTE),
        AppCategory.CREATIVITY to listOf(AppId.CAMERA, AppId.PHOTOS, AppId.VOICE_MEMOS, AppId.COPILOT),
        AppCategory.PRODUCTIVITY to listOf(AppId.FILES, AppId.NOTES, AppId.WALLET, AppId.CALENDAR, AppId.REMINDERS, AppId.MAIL),
        AppCategory.UTILITIES to listOf(AppId.CALCULATOR, AppId.COMPASS, AppId.SETTINGS, AppId.CLOCK, AppId.MEASURE, AppId.MAGNIFIER, AppId.PASSWORDS),
        AppCategory.AI_TOOLS to listOf(AppId.COPILOT, AppId.SHORTCUTS, AppId.FOCUS_TIMER, AppId.NOTES)
    )
}
