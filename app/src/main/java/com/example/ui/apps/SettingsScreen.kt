package com.example.ui.apps

import android.hardware.display.DisplayManager
import android.os.Build
import android.view.Display
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material.icons.rounded.Waves
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.core.HapticEngine
import com.example.core.HapticIntensity
import com.example.core.SpringPreset
import com.example.core.WaterSpringConfig
import com.example.model.DoubleTapMode
import com.example.model.LauncherSettings
import com.example.model.MovingWallpaperEffect
import com.example.model.PerformanceMode
import com.example.model.WallpaperPreset
import com.example.system.SystemCapabilityBridge
import com.example.ui.components.CreatorNeonBadge
import com.example.ui.components.FloatingGlassTabBar
import com.example.ui.components.liquidGlassSurface
import com.example.ui.theme.BodyFontFamily
import com.example.ui.theme.DisplayFontFamily
import com.example.ui.theme.SystemBlue
import com.example.ui.theme.SystemCyan
import com.example.ui.theme.SystemGreen

@Composable
fun SettingsScreen(
    settings: LauncherSettings,
    springConfig: WaterSpringConfig,
    haptics: HapticEngine,
    onUpdateSettings: (LauncherSettings) -> Unit,
    onOpenEngine: () -> Unit,
    onOpenMorphLab: () -> Unit,
    onOpenWidgetGallery: () -> Unit,
    onReplayIntro: () -> Unit,
    onClearUsageData: () -> Unit,
    onClose: () -> Unit
) {
    val context = LocalContext.current
    val view = LocalView.current
    val peakRefreshHz = remember(context) {
        runCatching {
            val dm = context.getSystemService(DisplayManager::class.java)
            val disp = dm?.getDisplay(Display.DEFAULT_DISPLAY)
            disp?.supportedModes?.maxOfOrNull { it.refreshRate }?.toInt() ?: 60
        }.getOrDefault(60)
    }
    val accessibilityLockActive = remember(context) {
        SystemCapabilityBridge.isScreenOffAccessibilityEnabled(context)
    }
    var testBounceToggle by remember { mutableStateOf(false) }
    val bounceScale by animateFloatAsState(
        targetValue = if (testBounceToggle) 1.12f else 0.96f,
        animationSpec = springConfig.floatSpec(),
        label = "springTestPad"
    )

    BackHandler(onBack = onClose)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(listOf(Color(0xFF0C121D), Color(0xFF141D2D), Color(0xFF0A0F18)))
            )
            .testTag("settings_screen")
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.statusBars)
                .navigationBarsPadding()
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onClose, modifier = Modifier.testTag("settings_back_btn")) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = Color.White)
                }
                Text(
                    text = "MLS Settings",
                    fontFamily = DisplayFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 22.sp,
                    color = Color.White
                )
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Neon Creator Signature Badge (Muhammad Laraib)
                CreatorNeonBadge(
                    onReplayIntro = {
                        haptics.springPop(view)
                        onReplayIntro()
                    }
                )

                // OS Engine & Cloud Sync entry card
                SettingsCard(settings) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                haptics.springPop(view)
                                onOpenEngine()
                            }
                            .padding(vertical = 4.dp)
                            .testTag("open_os_engine_card"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "OS Engine & Cloud Sync",
                                fontFamily = DisplayFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.5.sp,
                                color = Color.White
                            )
                            Text(
                                text = "Google Sign-In backup · Daemons · RAM Guard · 3D Physics",
                                fontFamily = BodyFontFamily,
                                fontSize = 12.sp,
                                color = SystemCyan
                            )
                        }
                        Icon(
                            Icons.Rounded.CheckCircle,
                            contentDescription = "Open OS Engine",
                            tint = SystemCyan,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                // Offline 3D Morphing Shapes & Spring-Coupled Haptic Lab entry card
                SettingsCard(settings) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                haptics.springPop(view)
                                onOpenMorphLab()
                            }
                            .padding(vertical = 4.dp)
                            .testTag("open_morph_lab_card"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "3D Morph & Haptic Lab (Offline)",
                                fontFamily = DisplayFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.5.sp,
                                color = Color.White
                            )
                            Text(
                                text = "Morphing 3D shapes · Real-time spring vibrations · Zero internet",
                                fontFamily = BodyFontFamily,
                                fontSize = 12.sp,
                                color = SystemGreen
                            )
                        }
                        Icon(
                            Icons.Rounded.Vibration,
                            contentDescription = "Open 3D Morph Lab",
                            tint = SystemGreen,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                // Add / Customize Home Screen Widgets card
                SettingsCard(settings) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                haptics.springPop(view)
                                onOpenWidgetGallery()
                            }
                            .padding(vertical = 4.dp)
                            .testTag("open_widget_gallery_card"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "+ Add / Customize Widgets",
                                fontFamily = DisplayFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.5.sp,
                                color = Color.White
                            )
                            Text(
                                text = "Left: ${settings.topLeftWidget.label} · Right: ${settings.topRightWidget.label}",
                                fontFamily = BodyFontFamily,
                                fontSize = 12.sp,
                                color = SystemCyan
                            )
                        }
                        Icon(
                            Icons.Rounded.CheckCircle,
                            contentDescription = "Add Widget",
                            tint = SystemCyan,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                // Performance & Samsung One UI Compatibility Optimizer
                SettingsSectionHeader("SAMSUNG ONE UI & PERFORMANCE")
                SettingsCard(settings) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        PerformanceMode.entries.forEach { mode ->
                            val active = settings.performanceMode == mode
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(if (active) SystemBlue else Color.White.copy(alpha = 0.10f))
                                    .clickable {
                                        haptics.springPop(view)
                                        onUpdateSettings(settings.copy(performanceMode = mode))
                                    }
                                    .testTag("perf_mode_${mode.name.lowercase()}"),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = mode.label.substringBefore(" "),
                                    fontFamily = BodyFontFamily,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 12.sp,
                                    color = Color.White,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                    Text(
                        text = settings.performanceMode.subtitle,
                        fontFamily = BodyFontFamily,
                        fontSize = 11.5.sp,
                        color = SystemCyan
                    )
                    ToggleRow("Max Refresh Rate ($peakRefreshHz Hz peak)", settings.maxRefreshRateEnabled) {
                        haptics.tapTick(view)
                        onUpdateSettings(settings.copy(maxRefreshRateEnabled = it))
                    }
                    ToggleRow("One UI Safe In-Screen Gestures", settings.oneUiGesturesEnabled) {
                        haptics.tapTick(view)
                        onUpdateSettings(settings.copy(oneUiGesturesEnabled = it))
                    }
                    Text(
                        text = "Double-Tap Home Action",
                        fontFamily = BodyFontFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = 13.sp,
                        color = Color.White.copy(alpha = 0.85f)
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        DoubleTapMode.entries.forEach { mode ->
                            val active = settings.doubleTapMode == mode
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(if (active) SystemBlue else Color.White.copy(alpha = 0.10f))
                                    .clickable {
                                        haptics.springPop(view)
                                        onUpdateSettings(
                                            settings.copy(
                                                doubleTapMode = mode,
                                                doubleTapActionEnabled = mode != DoubleTapMode.OFF
                                            )
                                        )
                                    }
                                    .testTag("double_tap_mode_${mode.name.lowercase()}"),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = mode.label.substringBefore(" "),
                                    fontFamily = BodyFontFamily,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 12.sp,
                                    color = Color.White,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                    Text(
                        text = if (settings.doubleTapMode == DoubleTapMode.SCREEN_OFF) {
                            when {
                                Build.VERSION.SDK_INT < Build.VERSION_CODES.P ->
                                    "Android 7–8 detected: uses OLED Sleep / Wake Curtain (double-tap wakes instantly)."
                                accessibilityLockActive ->
                                    "System screen-off active — double-tap locks safely without breaking fingerprint unlock."
                                else ->
                                    "Uses OLED Sleep/Wake Curtain by default. Enable below for full hardware screen-off."
                            }
                        } else settings.doubleTapMode.subtitle,
                        fontFamily = BodyFontFamily,
                        fontSize = 11.5.sp,
                        color = SystemCyan
                    )
                    if (settings.doubleTapMode == DoubleTapMode.SCREEN_OFF && Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(if (accessibilityLockActive) SystemGreen.copy(alpha = 0.24f) else Color.White.copy(alpha = 0.12f))
                                .clickable {
                                    haptics.springPop(view)
                                    SystemCapabilityBridge.openAccessibilitySettings(context)
                                }
                                .testTag("open_accessibility_lock_btn"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = if (accessibilityLockActive) "System Screen-Off Active (Settings)" else "Enable System Screen-Off Access",
                                fontFamily = BodyFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 12.5.sp,
                                color = if (accessibilityLockActive) SystemGreen else Color.White
                            )
                        }
                    }
                    ToggleRow("Show Neon Intro on App Launch", settings.showCreatorSplash) {
                        haptics.tapTick(view)
                        onUpdateSettings(settings.copy(showCreatorSplash = it))
                    }
                }

                // Built-in User Privacy Settings
                SettingsSectionHeader("PRIVACY & DATA CONTROLS")
                SettingsCard(settings) {
                    ToggleRow("Hide Notification Previews in Island", settings.privacyHideNotifPreviews) {
                        haptics.tapTick(view)
                        onUpdateSettings(settings.copy(privacyHideNotifPreviews = it))
                    }
                    ToggleRow("Pause App Usage Tracking (ML)", settings.privacyDisableUsageTracking) {
                        haptics.tapTick(view)
                        onUpdateSettings(settings.copy(privacyDisableUsageTracking = it))
                    }
                    ToggleRow("Local-Only Mode (Pause Cloud Sync)", settings.privacyLocalOnlyMode) {
                        haptics.tapTick(view)
                        onUpdateSettings(settings.copy(privacyLocalOnlyMode = it))
                    }
                    ToggleRow("Gyroscope Parallax Sensor", settings.privacyGyroEnabled) {
                        haptics.tapTick(view)
                        onUpdateSettings(settings.copy(privacyGyroEnabled = it))
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(Color(0xFF3A1E28))
                            .clickable {
                                haptics.toggleOff(view)
                                onClearUsageData()
                            }
                            .testTag("clear_usage_privacy_btn"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Clear Local App Usage History",
                            fontFamily = BodyFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.sp,
                            color = Color(0xFFFF8A9B)
                        )
                    }
                }

                // Wallpaper Picker
                SettingsSectionHeader("WALLPAPER")
                SettingsCard(settings) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        WallpaperPreset.entries.forEach { wp ->
                            val selected = wp == settings.wallpaper
                            val previewPainter = if (LocalInspectionMode.current) {
                                painterResource(wp.drawableRes)
                            } else null
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable {
                                        haptics.springPop(view)
                                        onUpdateSettings(settings.copy(wallpaper = wp))
                                    }
                                    .testTag("wallpaper_${wp.id}")
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .aspectRatio(0.58f)
                                        .clip(RoundedCornerShape(14.dp))
                                        .border(
                                            width = if (selected) 2.5.dp else 0.8.dp,
                                            color = if (selected) SystemCyan else Color.White.copy(alpha = 0.25f),
                                            shape = RoundedCornerShape(14.dp)
                                        )
                                ) {
                                    AsyncImage(
                                        model = wp.drawableRes,
                                        contentDescription = wp.label,
                                        placeholder = previewPainter,
                                        error = previewPainter,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                    if (selected) {
                                        Icon(
                                            Icons.Rounded.CheckCircle,
                                            contentDescription = null,
                                            tint = SystemCyan,
                                            modifier = Modifier
                                                .align(Alignment.TopEnd)
                                                .padding(4.dp)
                                                .size(18.dp)
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(5.dp))
                                Text(
                                    text = wp.label,
                                    fontFamily = BodyFontFamily,
                                    fontSize = 10.5.sp,
                                    color = if (selected) SystemCyan else Color.White.copy(alpha = 0.82f),
                                    maxLines = 1
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Moving Wallpaper Effect",
                        fontFamily = BodyFontFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = 13.sp,
                        color = Color.White.copy(alpha = 0.85f)
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        MovingWallpaperEffect.entries.forEach { effect ->
                            val active = settings.movingWallpaperEffect == effect
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(if (active) SystemCyan.copy(alpha = 0.34f) else Color.White.copy(alpha = 0.10f))
                                    .border(
                                        width = if (active) 1.4.dp else 0.dp,
                                        color = if (active) SystemCyan else Color.Transparent,
                                        shape = RoundedCornerShape(14.dp)
                                    )
                                    .clickable {
                                        haptics.springPop(view)
                                        onUpdateSettings(settings.copy(movingWallpaperEffect = effect))
                                    }
                                    .testTag("moving_wp_${effect.name.lowercase()}"),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = effect.label.substringBefore(" "),
                                    fontFamily = BodyFontFamily,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 11.5.sp,
                                    color = Color.White,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                    Text(
                        text = settings.movingWallpaperEffect.subtitle,
                        fontFamily = BodyFontFamily,
                        fontSize = 11.5.sp,
                        color = SystemCyan
                    )
                }

                // Liquid Glass Appearance + live Refraction slider matching Photo 5 aesthetic!
                SettingsSectionHeader("LIQUID GLASS & APPEARANCE")
                SettingsCard(settings) {
                    SliderRow(
                        label = "Glass Opacity",
                        valueText = "${(settings.glassOpacity * 100).toInt()}%",
                        value = settings.glassOpacity,
                        range = 0.10f..0.60f,
                        onValueChange = { onUpdateSettings(settings.copy(glassOpacity = it)) }
                    )
                    SliderRow(
                        label = "Specular Rim Shine",
                        valueText = "${(settings.specularShine * 100).toInt()}%",
                        value = settings.specularShine,
                        range = 0.15f..1.0f,
                        onValueChange = { onUpdateSettings(settings.copy(specularShine = it)) }
                    )
                    SliderRow(
                        label = "Squircle Roundness",
                        valueText = "${(settings.iconRoundness * 100).toInt()}%",
                        value = settings.iconRoundness,
                        range = 0.14f..0.38f,
                        onValueChange = { onUpdateSettings(settings.copy(iconRoundness = it)) }
                    )
                    ToggleRow("Dark Glass Mode", settings.darkGlassMode) {
                        haptics.tapTick(view)
                        onUpdateSettings(settings.copy(darkGlassMode = it))
                    }
                    ToggleRow("Notification Badges", settings.showBadges) {
                        haptics.tapTick(view)
                        onUpdateSettings(settings.copy(showBadges = it))
                    }
                    ToggleRow("App Icon Labels", settings.showLabels) {
                        haptics.tapTick(view)
                        onUpdateSettings(settings.copy(showLabels = it))
                    }
                    ToggleRow("Floating Liquid Tab Bar", settings.showFloatingTabBar) {
                        haptics.tapTick(view)
                        onUpdateSettings(settings.copy(showFloatingTabBar = it))
                    }
                }

                // Live Preview of Photo 5 Floating Liquid Glass Tab Bar
                FloatingGlassTabBar(
                    selected = com.example.model.ControlTabDestination.HOME,
                    onSelect = { haptics.springPop(view) },
                    darkGlass = settings.darkGlassMode,
                    opacity = settings.glassOpacity,
                    specularShine = settings.specularShine,
                    springConfig = springConfig
                )

                // Water Spring Physics
                SettingsSectionHeader("WATER SPRING PHYSICS")
                SettingsCard(settings) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        SpringPreset.entries.forEach { preset ->
                            val active = settings.springPreset == preset
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(44.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(if (active) SystemBlue else Color.White.copy(alpha = 0.10f))
                                    .clickable {
                                        haptics.springPop(view)
                                        onUpdateSettings(
                                            settings.copy(
                                                springPreset = preset,
                                                springStiffness = preset.stiffness,
                                                springDamping = preset.dampingRatio
                                            )
                                        )
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = preset.displayName.substringBefore(" "),
                                    fontFamily = BodyFontFamily,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 11.5.sp,
                                    color = Color.White,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    SliderRow(
                        label = "Stiffness",
                        valueText = settings.springStiffness.toInt().toString(),
                        value = settings.springStiffness,
                        range = 160f..850f,
                        onValueChange = { onUpdateSettings(settings.copy(springStiffness = it)) }
                    )
                    SliderRow(
                        label = "Damping Ratio",
                        valueText = "%.2f".format(settings.springDamping),
                        value = settings.springDamping,
                        range = 0.40f..0.98f,
                        onValueChange = { onUpdateSettings(settings.copy(springDamping = it)) }
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .graphicsLayer {
                                scaleX = bounceScale
                                scaleY = bounceScale
                            }
                            .clip(CircleShape)
                            .background(Brush.linearGradient(listOf(SystemBlue, SystemCyan)))
                            .clickable {
                                testBounceToggle = !testBounceToggle
                                haptics.springPop(view)
                            }
                            .testTag("spring_test_pad"),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.Waves, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Tap to Feel Water Spring Bounce", fontFamily = BodyFontFamily, fontWeight = FontWeight.SemiBold, color = Color.White)
                        }
                    }
                }

                // Haptics & Taptic Feedback
                SettingsSectionHeader("REAL-TIME HAPTICS")
                SettingsCard(settings) {
                    ToggleRow("Haptic Feedback", settings.hapticsEnabled) {
                        onUpdateSettings(settings.copy(hapticsEnabled = it))
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        HapticIntensity.entries.forEach { level ->
                            val active = settings.hapticIntensity == level
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(42.dp)
                                    .clip(CircleShape)
                                    .background(if (active) SystemGreen.copy(alpha = 0.85f) else Color.White.copy(alpha = 0.10f))
                                    .clickable {
                                        onUpdateSettings(settings.copy(hapticIntensity = level))
                                        haptics.intensity = level
                                        haptics.springPop(view)
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(level.label, fontFamily = BodyFontFamily, fontWeight = FontWeight.SemiBold, fontSize = 13.sp, color = Color.White)
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        listOf(
                            "Tick" to { haptics.tapTick(view) },
                            "Toggle" to { haptics.toggleOn(view) },
                            "Detent" to { haptics.controlCenterDetent(view) },
                            "Folder" to { haptics.folderOpen(view) }
                        ).forEach { (label, action) ->
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(42.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(Color.White.copy(alpha = 0.10f))
                                    .clickable { action() },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(label, fontFamily = BodyFontFamily, fontSize = 12.sp, color = Color.White)
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(28.dp))
            }
        }
    }
}

@Composable
private fun SettingsSectionHeader(text: String) {
    Text(
        text = text,
        fontFamily = BodyFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 11.5.sp,
        letterSpacing = 0.8.sp,
        color = Color.White.copy(alpha = 0.56f),
        modifier = Modifier.padding(start = 8.dp)
    )
}

@Composable
private fun SettingsCard(
    settings: LauncherSettings,
    content: @Composable () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .liquidGlassSurface(
                shape = RoundedCornerShape(26.dp),
                darkGlass = true,
                opacity = 0.30f,
                specularShine = settings.specularShine,
                tintColor = Color(0xFF192436)
            )
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        content()
    }
}

@Composable
private fun SliderRow(
    label: String,
    valueText: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    onValueChange: (Float) -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(label, fontFamily = BodyFontFamily, fontSize = 14.sp, color = Color.White)
            Text(valueText, fontFamily = BodyFontFamily, fontWeight = FontWeight.SemiBold, fontSize = 13.sp, color = SystemCyan)
        }
        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = range,
            colors = SliderDefaults.colors(
                thumbColor = Color.White,
                activeTrackColor = SystemCyan,
                inactiveTrackColor = Color.White.copy(alpha = 0.18f)
            )
        )
    }
}

@Composable
private fun ToggleRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, fontFamily = BodyFontFamily, fontSize = 14.5.sp, color = Color.White)
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = SystemGreen,
                uncheckedThumbColor = Color.White,
                uncheckedTrackColor = Color.White.copy(alpha = 0.22f)
            )
        )
    }
}
