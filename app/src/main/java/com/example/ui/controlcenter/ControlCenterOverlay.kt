package com.example.ui.controlcenter

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AirplanemodeActive
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.Bluetooth
import androidx.compose.material.icons.rounded.BrightnessHigh
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.CastConnected
import androidx.compose.material.icons.rounded.CellTower
import androidx.compose.material.icons.rounded.Contrast
import androidx.compose.material.icons.rounded.FlashlightOn
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.PowerSettingsNew
import androidx.compose.material.icons.rounded.QrCodeScanner
import androidx.compose.material.icons.rounded.RadioButtonChecked
import androidx.compose.material.icons.rounded.ScreenLockRotation
import androidx.compose.material.icons.rounded.ScreenRotation
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SettingsRemote
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.UnfoldMore
import androidx.compose.material.icons.rounded.VolumeOff
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material.icons.rounded.WifiTethering
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import kotlinx.coroutines.launch
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.HapticEngine
import com.example.core.SystemTelemetry
import com.example.core.WaterSpringConfig
import com.example.model.AppId
import com.example.model.LauncherSettings
import com.example.ui.components.liquidGlassSurface
import com.example.ui.components.waterSpringPress
import com.example.ui.theme.BodyFontFamily
import com.example.ui.theme.DisplayFontFamily
import com.example.ui.theme.SystemBlue
import com.example.ui.theme.SystemGreen
import com.example.ui.theme.SystemOrange
import com.example.ui.theme.SystemRed
import com.example.ui.theme.SystemYellow
import kotlinx.coroutines.delay

/**
 * Control Center modeled faithfully after Reference Photo 3:
 * Top + / Power buttons, status row, 4 circular connectivity toggles,
 * 2-column capsule controls (AirDrop, Scan Code, Focus, Torch, Screen Recording,
 * Recognise Music, Screen Mirroring, Remote, Dark Mode) + two tall vertical liquid-glass
 * Brightness & Volume sliders, plus bottom-right Rotation Lock circle!
 */
@Composable
fun ControlCenterOverlay(
    visible: Boolean,
    settings: LauncherSettings,
    telemetry: SystemTelemetry,
    springConfig: WaterSpringConfig,
    haptics: HapticEngine,
    isPlayingMusic: Boolean,
    onDismiss: () -> Unit,
    onToggleAirplane: () -> Unit,
    onToggleCellular: () -> Unit,
    onToggleWifi: () -> Unit,
    onToggleBluetooth: () -> Unit,
    onCycleAirDrop: () -> Unit,
    onCycleFocus: () -> Unit,
    onToggleTorch: () -> Unit,
    onToggleMirroring: () -> Unit,
    onToggleDarkMode: () -> Unit,
    onToggleRotationLock: () -> Unit,
    onToggleLowPower: () -> Unit,
    onToggleMusicPlay: () -> Unit,
    onBrightnessChange: (Float) -> Unit,
    onVolumeChange: (Float) -> Unit,
    onOpenApp: (AppId) -> Unit
) {
    val view = LocalView.current
    var isRecording by remember { mutableStateOf(false) }
    var recordSeconds by remember { mutableStateOf(0) }
    var isListeningMusic by remember { mutableStateOf(false) }
    var showPowerSheet by remember { mutableStateOf(false) }
    var showAddHint by remember { mutableStateOf(false) }

    LaunchedEffect(isRecording) {
        if (isRecording) {
            recordSeconds = 0
            while (isRecording) {
                delay(1000L)
                recordSeconds++
            }
        }
    }

    LaunchedEffect(isListeningMusic) {
        if (isListeningMusic) {
            delay(3200L)
            isListeningMusic = false
        }
    }

    BackHandler(enabled = visible) {
        if (showPowerSheet) showPowerSheet = false else onDismiss()
    }

    AnimatedVisibility(
        visible = visible,
        enter = fadeIn() + scaleIn(initialScale = 1.06f, animationSpec = springConfig.sheetFloatSpec()),
        exit = fadeOut() + scaleOut(targetScale = 1.04f, animationSpec = springConfig.sheetFloatSpec())
    ) {
        val scrollState = rememberScrollState()
        val ccDismissDrag = remember { Animatable(0f) }
        val scope = rememberCoroutineScope()
        LaunchedEffect(visible) {
            ccDismissDrag.snapTo(0f)
        }
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            Color(0xE00C2738),
                            Color(0xD810344A),
                            Color(0xE6081B2A)
                        )
                    )
                )
                .graphicsLayer {
                    val y = ccDismissDrag.value
                    translationY = y * 0.62f
                    val stretch = (1f - (kotlin.math.abs(y) / 1400f).coerceIn(0f, 0.12f))
                    scaleX = stretch
                    scaleY = stretch + (y.coerceAtLeast(0f) / 6000f)
                    alpha = (1f - (kotlin.math.abs(y) / 720f)).coerceIn(0.65f, 1f)
                }
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = { onDismiss() }
                )
                .testTag("control_center_overlay")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.statusBars)
                    .navigationBarsPadding()
                    .verticalScroll(scrollState)
                    .padding(horizontal = 20.dp, vertical = 10.dp)
            ) {
                // Top Row: + Add Controls & Power button + swipe-up handle
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .pointerInput(springConfig) {
                            var crossed = false
                            detectVerticalDragGestures(
                                onDragStart = { crossed = false },
                                onDragEnd = {
                                    if (ccDismissDrag.value < -80f || ccDismissDrag.value > 110f) {
                                        haptics.controlCenterDetent(view)
                                        onDismiss()
                                    } else {
                                        haptics.tapTick(view)
                                        scope.launch {
                                            ccDismissDrag.animateTo(0f, springConfig.sheetFloatSpec())
                                        }
                                    }
                                },
                                onDragCancel = {
                                    scope.launch {
                                        ccDismissDrag.animateTo(0f, springConfig.sheetFloatSpec())
                                    }
                                },
                                onVerticalDrag = { _, dragAmount ->
                                    val next = (ccDismissDrag.value + dragAmount).coerceIn(-260f, 240f)
                                    if ((next < -80f || next > 110f) && !crossed) {
                                        crossed = true
                                        haptics.shadePullDetent(0.85f, view)
                                    } else if (next >= -80f && next <= 110f) {
                                        crossed = false
                                    }
                                    scope.launch { ccDismissDrag.snapTo(next) }
                                }
                            )
                        },
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    GlassCircleActionButton(
                        icon = Icons.Rounded.Add,
                        contentDescription = "Customize Controls",
                        testTag = "cc_add_button",
                        specularShine = settings.specularShine,
                        springConfig = springConfig,
                        onClick = {
                            haptics.springPop(view)
                            showAddHint = !showAddHint
                        }
                    )

                    // Drag handle indicator
                    Box(
                        modifier = Modifier
                            .width(42.dp)
                            .height(5.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.42f))
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null
                            ) { onDismiss() }
                    )

                    GlassCircleActionButton(
                        icon = Icons.Rounded.PowerSettingsNew,
                        contentDescription = "Power Options",
                        testTag = "cc_power_button",
                        specularShine = settings.specularShine,
                        springConfig = springConfig,
                        onClick = {
                            haptics.controlCenterDetent(view)
                            showPowerSheet = !showPowerSheet
                        }
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Status Row (matches Photo 3: signal + WiFi Call + wifi | battery %)
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        SignalBarsMini(active = settings.cellularEnabled && !settings.airplaneMode)
                        Text(
                            text = if (settings.airplaneMode) "Airplane Mode" else telemetry.networkLabel,
                            fontFamily = BodyFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.5.sp,
                            color = Color.White
                        )
                        if (settings.wifiEnabled && !settings.airplaneMode) {
                            Icon(
                                imageVector = Icons.Rounded.Wifi,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        if (telemetry.isRotationLocked) {
                            Icon(
                                imageVector = Icons.Rounded.ScreenLockRotation,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(15.dp)
                            )
                        }
                        Text(
                            text = "${telemetry.batteryPercent}%",
                            fontFamily = BodyFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.5.sp,
                            color = Color.White
                        )
                        BatteryPill(
                            percent = telemetry.batteryPercent,
                            isCharging = telemetry.isCharging,
                            lowPower = settings.lowPowerMode
                        )
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                // Row 1: 4 circular connectivity toggles (tap = instant spring toggle, long-press = Android OS panel!)
                val ctx = androidx.compose.ui.platform.LocalContext.current
                val openPanel = { action: String ->
                    runCatching {
                        val intent = if (action == "wifi" && android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.Q) {
                            android.content.Intent(android.provider.Settings.Panel.ACTION_INTERNET_CONNECTIVITY)
                        } else {
                            android.content.Intent(action)
                        }.addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK)
                        ctx.startActivity(intent)
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    ConnectivityCircleToggle(
                        icon = Icons.Rounded.AirplanemodeActive,
                        active = settings.airplaneMode,
                        activeIconColor = SystemOrange,
                        contentDescription = "Airplane Mode (hold for system settings)",
                        testTag = "cc_airplane_toggle",
                        specularShine = settings.specularShine,
                        springConfig = springConfig,
                        onLongClick = {
                            haptics.controlCenterDetent(view)
                            openPanel(android.provider.Settings.ACTION_AIRPLANE_MODE_SETTINGS)
                        },
                        onClick = {
                            if (!settings.airplaneMode) haptics.toggleOn(view) else haptics.toggleOff(view)
                            onToggleAirplane()
                        }
                    )
                    ConnectivityCircleToggle(
                        icon = Icons.Rounded.CellTower,
                        active = settings.cellularEnabled && !settings.airplaneMode,
                        activeIconColor = SystemGreen,
                        contentDescription = "Cellular Data (hold for mobile settings)",
                        testTag = "cc_cellular_toggle",
                        specularShine = settings.specularShine,
                        springConfig = springConfig,
                        onLongClick = {
                            haptics.controlCenterDetent(view)
                            openPanel(android.provider.Settings.ACTION_DATA_ROAMING_SETTINGS)
                        },
                        onClick = {
                            if (!settings.cellularEnabled) haptics.toggleOn(view) else haptics.toggleOff(view)
                            onToggleCellular()
                        }
                    )
                    ConnectivityCircleToggle(
                        icon = Icons.Rounded.Wifi,
                        active = settings.wifiEnabled && !settings.airplaneMode,
                        activeIconColor = SystemBlue,
                        contentDescription = "Wi-Fi (hold for system Wi-Fi panel)",
                        testTag = "cc_wifi_toggle",
                        specularShine = settings.specularShine,
                        springConfig = springConfig,
                        onLongClick = {
                            haptics.controlCenterDetent(view)
                            openPanel("wifi")
                        },
                        onClick = {
                            if (!settings.wifiEnabled) haptics.toggleOn(view) else haptics.toggleOff(view)
                            onToggleWifi()
                        }
                    )
                    ConnectivityCircleToggle(
                        icon = Icons.Rounded.Bluetooth,
                        active = settings.bluetoothEnabled && !settings.airplaneMode,
                        activeIconColor = SystemBlue,
                        contentDescription = "Bluetooth (hold for system Bluetooth settings)",
                        testTag = "cc_bluetooth_toggle",
                        specularShine = settings.specularShine,
                        springConfig = springConfig,
                        onLongClick = {
                            haptics.controlCenterDetent(view)
                            openPanel(android.provider.Settings.ACTION_BLUETOOTH_SETTINGS)
                        },
                        onClick = {
                            if (!settings.bluetoothEnabled) haptics.toggleOn(view) else haptics.toggleOff(view)
                            onToggleBluetooth()
                        }
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Row 2: AirDrop | Scan Code
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    GlassCapsuleControlTile(
                        title = "AirDrop",
                        subtitle = settings.airDropState.subtitle,
                        icon = Icons.Rounded.WifiTethering,
                        active = settings.airDropState.name != "OFF",
                        activeColor = SystemBlue,
                        specularShine = settings.specularShine,
                        springConfig = springConfig,
                        testTag = "cc_airdrop",
                        onClick = {
                            haptics.springPop(view)
                            onCycleAirDrop()
                        },
                        modifier = Modifier.weight(1f)
                    )
                    GlassCapsuleControlTile(
                        title = "Scan Code",
                        subtitle = null,
                        icon = Icons.Rounded.QrCodeScanner,
                        active = false,
                        specularShine = settings.specularShine,
                        springConfig = springConfig,
                        testTag = "cc_scan_code",
                        onClick = {
                            haptics.springPop(view)
                            val opened = runCatching {
                                val camIntent = android.content.Intent(android.provider.MediaStore.INTENT_ACTION_STILL_IMAGE_CAMERA)
                                    .addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK)
                                ctx.startActivity(camIntent)
                                true
                            }.getOrDefault(false)
                            if (!opened) onOpenApp(AppId.MAGNIFIER)
                        },
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Row 3: Focus (A. Hasan) | Torch
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    GlassCapsuleControlTile(
                        title = settings.activeFocus.displayName,
                        subtitle = null,
                        icon = Icons.Rounded.Contrast,
                        active = settings.activeFocus.name != "OFF",
                        activeAccentPill = true,
                        activeColor = SystemGreen,
                        showChevron = true,
                        specularShine = settings.specularShine,
                        springConfig = springConfig,
                        testTag = "cc_focus",
                        onClick = {
                            haptics.controlCenterDetent(view)
                            onCycleFocus()
                        },
                        modifier = Modifier.weight(1f)
                    )
                    GlassCapsuleControlTile(
                        title = "Torch",
                        subtitle = if (telemetry.isTorchOn) "On" else "Off",
                        icon = Icons.Rounded.FlashlightOn,
                        active = telemetry.isTorchOn,
                        activeColor = SystemBlue,
                        specularShine = settings.specularShine,
                        springConfig = springConfig,
                        testTag = "cc_torch",
                        onClick = {
                            if (!telemetry.isTorchOn) haptics.toggleOn(view) else haptics.toggleOff(view)
                            onToggleTorch()
                        },
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Rows 4-5: Left stacked capsules (Screen Recording + Recognise Music) | Right tall liquid sliders (Brightness + Volume)
                Row(
                    modifier = Modifier.fillMaxWidth().height(166.dp),
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Column(
                        modifier = Modifier.weight(1f).fillMaxHeight(),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        GlassCapsuleControlTile(
                            title = if (isRecording) "Recording" else "Screen\nRecording",
                            subtitle = if (isRecording) "${recordSeconds}s" else null,
                            icon = Icons.Rounded.RadioButtonChecked,
                            active = isRecording,
                            activeColor = SystemRed,
                            specularShine = settings.specularShine,
                            springConfig = springConfig,
                            testTag = "cc_screen_record",
                            onClick = {
                                isRecording = !isRecording
                                if (isRecording) haptics.toggleOn(view) else haptics.toggleOff(view)
                            },
                            modifier = Modifier.fillMaxWidth().height(76.dp)
                        )
                        GlassCapsuleControlTile(
                            title = if (isListeningMusic) "Listening..." else "Recognise\nMusic",
                            subtitle = null,
                            icon = Icons.Rounded.GraphicEq,
                            active = isListeningMusic,
                            activeColor = SystemBlue,
                            specularShine = settings.specularShine,
                            springConfig = springConfig,
                            testTag = "cc_recognise_music",
                            onClick = {
                                isListeningMusic = !isListeningMusic
                                haptics.springPop(view)
                            },
                            modifier = Modifier.fillMaxWidth().height(76.dp)
                        )
                    }

                    Row(
                        modifier = Modifier.weight(1f).fillMaxHeight(),
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        VerticalLiquidSlider(
                            value = telemetry.brightness,
                            onValueChange = onBrightnessChange,
                            onBoundaryHit = { haptics.sliderBoundary(view) },
                            icon = Icons.Rounded.BrightnessHigh,
                            iconTint = SystemYellow,
                            contentDescription = "Display Brightness",
                            testTag = "cc_brightness_slider",
                            modifier = Modifier.weight(1f).fillMaxHeight()
                        )
                        VerticalLiquidSlider(
                            value = telemetry.volume,
                            onValueChange = onVolumeChange,
                            onBoundaryHit = { haptics.sliderBoundary(view) },
                            icon = if (telemetry.volume <= 0.02f) Icons.Rounded.VolumeOff else Icons.Rounded.VolumeUp,
                            iconTint = SystemBlue,
                            contentDescription = "Media Volume",
                            testTag = "cc_volume_slider",
                            modifier = Modifier.weight(1f).fillMaxHeight()
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Row 6: Screen Mirroring | Dark Mode
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    GlassCapsuleControlTile(
                        title = "Screen\nMirroring",
                        subtitle = if (settings.isScreenMirroring) "Active" else "Off",
                        icon = Icons.Rounded.CastConnected,
                        active = settings.isScreenMirroring,
                        activeColor = SystemBlue,
                        showChevron = true,
                        specularShine = settings.specularShine,
                        springConfig = springConfig,
                        testTag = "cc_mirroring",
                        onClick = {
                            haptics.springPop(view)
                            onToggleMirroring()
                            openPanel(android.provider.Settings.ACTION_CAST_SETTINGS)
                        },
                        modifier = Modifier.weight(1f)
                    )
                    GlassCapsuleControlTile(
                        title = "Dark Mode",
                        subtitle = if (settings.darkGlassMode) "On" else "Off",
                        icon = Icons.Rounded.Contrast,
                        active = settings.darkGlassMode,
                        activeColor = Color(0xFF282C36),
                        specularShine = settings.specularShine,
                        springConfig = springConfig,
                        testTag = "cc_dark_mode",
                        onClick = {
                            if (!settings.darkGlassMode) haptics.toggleOn(view) else haptics.toggleOff(view)
                            onToggleDarkMode()
                        },
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Row 7: Remote | Quick Settings & Timer row (matches Photo 3 bottom section!)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    GlassCapsuleControlTile(
                        title = "Remote",
                        subtitle = null,
                        icon = Icons.Rounded.SettingsRemote,
                        active = false,
                        specularShine = settings.specularShine,
                        springConfig = springConfig,
                        testTag = "cc_remote",
                        onClick = {
                            haptics.springPop(view)
                            onOpenApp(AppId.REMOTE)
                        },
                        modifier = Modifier.weight(1f)
                    )
                    Row(
                        modifier = Modifier.weight(1f),
                        horizontalArrangement = Arrangement.End,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        GlassCircleSmallButton(
                            icon = Icons.Rounded.Calculate,
                            contentDescription = "Open Calculator",
                            testTag = "cc_calc_btn",
                            specularShine = settings.specularShine,
                            springConfig = springConfig,
                            onClick = {
                                haptics.springPop(view)
                                onOpenApp(AppId.CALCULATOR)
                            }
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        // Rotation Lock circular white button matching exact bottom-right of Photo 3!
                        ConnectivityCircleToggle(
                            icon = if (telemetry.isRotationLocked) Icons.Rounded.ScreenLockRotation else Icons.Rounded.ScreenRotation,
                            active = telemetry.isRotationLocked,
                            activeIconColor = SystemRed,
                            contentDescription = "Rotation Lock",
                            testTag = "cc_rotation_lock",
                            specularShine = settings.specularShine,
                            springConfig = springConfig,
                            onClick = {
                                haptics.toggleOn(view)
                                onToggleRotationLock()
                            }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                // Now Playing Media Pill + Quick Actions
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .liquidGlassSurface(
                            shape = RoundedCornerShape(30.dp),
                            darkGlass = true,
                            opacity = 0.24f,
                            specularShine = settings.specularShine,
                            tintColor = Color(0xFF1F4C6F),
                            borderWidth = 1.dp
                        )
                        .padding(horizontal = 16.dp, vertical = 14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(42.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(
                                        Brush.linearGradient(
                                            listOf(Color(0xFFFF6B7A), Color(0xFF5E5CE6))
                                        )
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.MusicNote,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = if (isPlayingMusic) "Liquid Horizon" else "Not Playing",
                                    fontFamily = BodyFontFamily,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 14.sp,
                                    color = Color.White
                                )
                                Text(
                                    text = if (isPlayingMusic) "Ambient Focus Mix" else "Tap play to resume",
                                    fontFamily = BodyFontFamily,
                                    fontSize = 12.sp,
                                    color = Color.White.copy(alpha = 0.72f)
                                )
                            }
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(
                                onClick = { haptics.tapTick(view) },
                                modifier = Modifier.testTag("cc_prev_track")
                            ) {
                                Icon(Icons.Rounded.SkipPrevious, contentDescription = "Previous track", tint = Color.White)
                            }
                            IconButton(
                                onClick = {
                                    haptics.springPop(view)
                                    onToggleMusicPlay()
                                },
                                modifier = Modifier.testTag("cc_play_pause")
                            ) {
                                Icon(
                                    if (isPlayingMusic) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                    contentDescription = if (isPlayingMusic) "Pause" else "Play",
                                    tint = Color.White,
                                    modifier = Modifier.size(28.dp)
                                )
                            }
                            IconButton(
                                onClick = { haptics.tapTick(view) },
                                modifier = Modifier.testTag("cc_next_track")
                            ) {
                                Icon(Icons.Rounded.SkipNext, contentDescription = "Next track", tint = Color.White)
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    GlassCapsuleControlTile(
                        title = "Timer",
                        subtitle = "Focus",
                        icon = Icons.Rounded.Timer,
                        active = false,
                        specularShine = settings.specularShine,
                        springConfig = springConfig,
                        testTag = "cc_timer",
                        onClick = {
                            haptics.springPop(view)
                            onOpenApp(AppId.FOCUS_TIMER)
                        },
                        modifier = Modifier.weight(1f)
                    )
                    GlassCapsuleControlTile(
                        title = "Low Power",
                        subtitle = if (settings.lowPowerMode) "On" else "Off",
                        icon = Icons.Rounded.BatteryChargingFull,
                        active = settings.lowPowerMode,
                        activeColor = SystemYellow,
                        specularShine = settings.specularShine,
                        springConfig = springConfig,
                        testTag = "cc_low_power",
                        onClick = {
                            if (!settings.lowPowerMode) haptics.toggleOn(view) else haptics.toggleOff(view)
                            onToggleLowPower()
                        },
                        modifier = Modifier.weight(1f)
                    )
                }

                if (showAddHint) {
                    Spacer(modifier = Modifier.height(14.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .liquidGlassSurface(
                                shape = RoundedCornerShape(22.dp),
                                darkGlass = true,
                                opacity = 0.28f,
                                specularShine = settings.specularShine
                            )
                            .clickable {
                                showAddHint = false
                                onOpenApp(AppId.SETTINGS)
                            }
                            .padding(14.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.Settings, contentDescription = null, tint = Color.White)
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = "Open Launcher Settings to customize Glass & Spring physics",
                                fontFamily = BodyFontFamily,
                                fontSize = 13.sp,
                                color = Color.White
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))
            }

            // Quick Power / Lock confirmation overlay wired to real MlsAccessibilityService lock!
            if (showPowerSheet) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.56f))
                        .clickable { showPowerSheet = false },
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .padding(32.dp)
                            .liquidGlassSurface(
                                shape = RoundedCornerShape(32.dp),
                                darkGlass = true,
                                opacity = 0.34f,
                                specularShine = 0.85f
                            )
                            .padding(24.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Lock,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(34.dp)
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "Lock Screen",
                            fontFamily = DisplayFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 20.sp,
                            color = Color.White
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Tap Lock Now to turn off the display safely (keeps fingerprint unlock working). Hold connectivity icons for system panels.",
                            fontFamily = BodyFontFamily,
                            fontSize = 13.sp,
                            color = Color.White.copy(alpha = 0.8f)
                        )
                        Spacer(modifier = Modifier.height(18.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .clip(CircleShape)
                                .background(Color.White)
                                .clickable {
                                    haptics.controlCenterDetent(view)
                                    val locked = com.example.system.MlsAccessibilityService.lockScreen()
                                    showPowerSheet = false
                                    if (!locked) {
                                        onOpenApp(AppId.SETTINGS)
                                    } else {
                                        onDismiss()
                                    }
                                }
                                .testTag("cc_power_cancel"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "Lock Now",
                                fontFamily = BodyFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 15.sp,
                                color = Color(0xFF101824)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun GlassCircleActionButton(
    icon: ImageVector,
    contentDescription: String,
    testTag: String,
    specularShine: Float,
    springConfig: WaterSpringConfig,
    onClick: () -> Unit
) {
    val interaction = remember { MutableInteractionSource() }
    Box(
        modifier = Modifier
            .size(48.dp)
            .waterSpringPress(interaction, springConfig, 0.88f)
            .liquidGlassSurface(
                shape = CircleShape,
                darkGlass = false,
                opacity = 0.22f,
                specularShine = specularShine,
                tintColor = Color(0xFF7CA4BA),
                borderWidth = 0.9.dp
            )
            .clickable(interactionSource = interaction, indication = null, onClick = onClick)
            .testTag(testTag)
            .semantics { this.contentDescription = contentDescription },
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(22.dp))
    }
}

@Composable
private fun GlassCircleSmallButton(
    icon: ImageVector,
    contentDescription: String,
    testTag: String,
    specularShine: Float,
    springConfig: WaterSpringConfig,
    onClick: () -> Unit
) {
    GlassCircleActionButton(
        icon = icon,
        contentDescription = contentDescription,
        testTag = testTag,
        specularShine = specularShine,
        springConfig = springConfig,
        onClick = onClick
    )
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun ConnectivityCircleToggle(
    icon: ImageVector,
    active: Boolean,
    activeIconColor: Color,
    contentDescription: String,
    testTag: String,
    specularShine: Float,
    springConfig: WaterSpringConfig,
    onLongClick: (() -> Unit)? = null,
    onClick: () -> Unit
) {
    val interaction = remember { MutableInteractionSource() }
    val scale by animateFloatAsState(
        targetValue = if (active) 1.04f else 1.0f,
        animationSpec = springConfig.tactileFloatSpec(),
        label = "connScale"
    )

    Box(
        modifier = Modifier
            .size(70.dp)
            .waterSpringPress(interaction, springConfig, 0.89f)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .then(
                if (active) {
                    Modifier
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.94f))
                        .border(1.dp, Color.White, CircleShape)
                } else {
                    Modifier.liquidGlassSurface(
                        shape = CircleShape,
                        darkGlass = true,
                        opacity = 0.34f,
                        specularShine = specularShine,
                        tintColor = Color(0xFF286382),
                        borderWidth = 1.dp
                    )
                }
            )
            .combinedClickable(
                interactionSource = interaction,
                indication = null,
                onClick = onClick,
                onLongClick = onLongClick
            )
            .testTag(testTag)
            .semantics { this.contentDescription = contentDescription },
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (active) activeIconColor else Color.White,
            modifier = Modifier.size(30.dp)
        )
    }
}

@Composable
private fun GlassCapsuleControlTile(
    title: String,
    subtitle: String?,
    icon: ImageVector,
    active: Boolean,
    activeColor: Color = SystemBlue,
    activeAccentPill: Boolean = false,
    showChevron: Boolean = false,
    specularShine: Float,
    springConfig: WaterSpringConfig,
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val interaction = remember { MutableInteractionSource() }
    val bgTint = if (active && !activeAccentPill) activeColor.copy(alpha = 0.55f) else Color(0xFF24597E)

    Box(
        modifier = modifier
            .height(74.dp)
            .waterSpringPress(interaction, springConfig, 0.94f)
            .liquidGlassSurface(
                shape = CircleShape,
                darkGlass = !active || activeAccentPill,
                opacity = if (active && !activeAccentPill) 0.72f else 0.34f,
                specularShine = specularShine,
                tintColor = bgTint,
                borderWidth = 1.dp
            )
            .clickable(interactionSource = interaction, indication = null, onClick = onClick)
            .testTag(testTag)
            .padding(horizontal = 12.dp),
        contentAlignment = Alignment.CenterStart
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(CircleShape)
                    .background(
                        if (activeAccentPill && active) Color.White.copy(alpha = 0.92f)
                        else if (active) Color.White.copy(alpha = 0.24f)
                        else Color.White.copy(alpha = 0.14f)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (activeAccentPill && active) activeColor else Color.White,
                    modifier = Modifier.size(23.dp)
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = title,
                        fontFamily = BodyFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.5.sp,
                        lineHeight = 15.5.sp,
                        color = Color.White,
                        maxLines = 2
                    )
                    if (showChevron && subtitle == null) {
                        Spacer(modifier = Modifier.width(2.dp))
                        Icon(
                            Icons.Rounded.UnfoldMore,
                            contentDescription = null,
                            tint = Color.White.copy(alpha = 0.72f),
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
                if (subtitle != null) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = subtitle,
                            fontFamily = BodyFontFamily,
                            fontWeight = FontWeight.Medium,
                            fontSize = 11.5.sp,
                            color = Color.White.copy(alpha = 0.74f),
                            maxLines = 1
                        )
                        if (showChevron) {
                            Icon(
                                Icons.Rounded.UnfoldMore,
                                contentDescription = null,
                                tint = Color.White.copy(alpha = 0.68f),
                                modifier = Modifier.size(13.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun VerticalLiquidSlider(
    value: Float,
    onValueChange: (Float) -> Unit,
    onBoundaryHit: () -> Unit,
    icon: ImageVector,
    iconTint: Color,
    contentDescription: String,
    testTag: String,
    modifier: Modifier = Modifier
) {
    var localValue by remember { mutableFloatStateOf(value) }
    var wasDragging by remember { mutableStateOf(false) }
    var hitBoundary by remember { mutableStateOf(false) }

    LaunchedEffect(value, wasDragging) {
        if (!wasDragging) localValue = value
    }

    val smoothFill by animateFloatAsState(
        targetValue = localValue.coerceIn(0f, 1f),
        label = "liquidSliderFill"
    )
    // Track 1:1 with zero latency while dragging; smoothly settle on tap/release!
    val displayedFill = if (wasDragging) localValue.coerceIn(0f, 1f) else smoothFill
    val scale by animateFloatAsState(
        targetValue = if (wasDragging) 1.045f else 1f,
        label = "liquidSliderScale"
    )

    Box(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(RoundedCornerShape(36.dp))
            .background(Color(0x88204B7A))
            .border(
                width = 1.dp,
                brush = Brush.verticalGradient(
                    listOf(Color.White.copy(alpha = 0.45f), Color.White.copy(alpha = 0.16f))
                ),
                shape = RoundedCornerShape(36.dp)
            )
            .pointerInput(Unit) {
                detectTapGestures { offset ->
                    val next = (1f - (offset.y / size.height.toFloat())).coerceIn(0f, 1f)
                    localValue = next
                    onValueChange(next)
                }
            }
            .pointerInput(Unit) {
                detectVerticalDragGestures(
                    onDragStart = { wasDragging = true },
                    onDragEnd = {
                        wasDragging = false
                        hitBoundary = false
                    },
                    onDragCancel = {
                        wasDragging = false
                        hitBoundary = false
                    },
                    onVerticalDrag = { change, dragAmount ->
                        change.consume()
                        val delta = -dragAmount / size.height.toFloat()
                        val next = (localValue + delta).coerceIn(0f, 1f)
                        if ((next == 0f || next == 1f) && !hitBoundary) {
                            hitBoundary = true
                            onBoundaryHit()
                        } else if (next in 0.05f..0.95f) {
                            hitBoundary = false
                        }
                        localValue = next
                        onValueChange(next)
                    }
                )
            }
            .testTag(testTag)
            .semantics { this.contentDescription = contentDescription }
    ) {
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .fillMaxHeight(displayedFill)
                .background(Color.White.copy(alpha = 0.94f))
        )
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (displayedFill > 0.25f) iconTint else Color.White.copy(alpha = 0.9f),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 18.dp)
                .size(28.dp)
        )
    }
}

@Composable
private fun SignalBarsMini(active: Boolean) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(2.dp),
        verticalAlignment = Alignment.Bottom,
        modifier = Modifier.height(12.dp)
    ) {
        listOf(4.dp, 6.5.dp, 9.dp, 11.5.dp).forEachIndexed { idx, h ->
            Box(
                modifier = Modifier
                    .width(2.5.dp)
                    .height(h)
                    .clip(RoundedCornerShape(1.dp))
                    .background(if (active && idx < 4) Color.White else Color.White.copy(alpha = 0.35f))
            )
        }
    }
}

@Composable
private fun BatteryPill(percent: Int, isCharging: Boolean, lowPower: Boolean) {
    val fillCol = when {
        lowPower || percent <= 20 -> SystemYellow
        isCharging -> SystemGreen
        else -> Color.White
    }
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .width(26.dp)
                .height(13.dp)
                .clip(RoundedCornerShape(4.dp))
                .border(1.dp, Color.White.copy(alpha = 0.65f), RoundedCornerShape(4.dp))
                .padding(2.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth((percent / 100f).coerceIn(0.08f, 1f))
                    .clip(RoundedCornerShape(2.dp))
                    .background(fillCol)
            )
        }
        Spacer(modifier = Modifier.width(1.5.dp))
        Box(
            modifier = Modifier
                .width(2.dp)
                .height(5.dp)
                .clip(RoundedCornerShape(1.dp))
                .background(Color.White.copy(alpha = 0.65f))
        )
    }
}
