package com.example.ui.notifications

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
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
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.FlashlightOn
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.NotificationsOff
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.TaskAlt
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.HapticEngine
import com.example.core.SystemTelemetry
import com.example.core.WaterSpringConfig
import com.example.model.AppId
import com.example.model.LauncherSettings
import com.example.model.ReminderEntry
import com.example.system.LiveNotificationItem
import com.example.system.SystemCapabilityBridge
import com.example.ui.components.liquidGlassSurface
import com.example.ui.components.waterSpringPress
import com.example.ui.theme.BodyFontFamily
import com.example.ui.theme.DisplayFontFamily
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.SystemBlue
import com.example.ui.theme.SystemCyan
import com.example.ui.theme.SystemGreen
import com.example.ui.theme.SystemOrange
import com.example.ui.theme.SystemYellow
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.abs

/**
 * Full-screen iOS 27 Liquid Glass Notification Center / Cover Sheet.
 * Pulled down from the top-left of the Home Screen (or by tapping the status clock).
 * Streams live Android notifications from MlsNotificationListenerService when granted,
 * respects privacy preview hiding, includes smart promo filtering, local reminder cards,
 * swipe-to-dismiss gestures with real-time spring physics & haptics, and bottom Lock Screen
 * Flashlight + Camera quick-action buttons.
 */
@Composable
fun NotificationCenterOverlay(
    visible: Boolean,
    settings: LauncherSettings,
    telemetry: SystemTelemetry,
    springConfig: WaterSpringConfig,
    haptics: HapticEngine,
    notifications: List<LiveNotificationItem>,
    isListenerConnected: Boolean,
    promoFilteredCount: Int,
    reminders: List<ReminderEntry>,
    timerRunning: Boolean,
    timerRemaining: Int,
    onDismiss: () -> Unit,
    onToggleTorch: () -> Unit,
    onOpenCamera: () -> Unit,
    onOpenSpotlight: () -> Unit,
    onOpenApp: (AppId) -> Unit
) {
    val context = LocalContext.current
    val view = LocalView.current
    val scope = rememberCoroutineScope()

    val dismissedKeys = remember { mutableStateListOf<String>() }
    var showFilteredPromos by remember { mutableStateOf(false) }

    var liveClock by remember { mutableStateOf(SimpleDateFormat("h:mm", Locale.getDefault()).format(Date())) }
    var liveDate by remember { mutableStateOf(SimpleDateFormat("EEEE, MMMM d", Locale.getDefault()).format(Date())) }

    LaunchedEffect(visible) {
        if (visible) {
            liveClock = SimpleDateFormat("h:mm", Locale.getDefault()).format(Date())
            liveDate = SimpleDateFormat("EEEE, MMMM d", Locale.getDefault()).format(Date())
            while (visible) {
                delay(15_000L)
                liveClock = SimpleDateFormat("h:mm", Locale.getDefault()).format(Date())
                liveDate = SimpleDateFormat("EEEE, MMMM d", Locale.getDefault()).format(Date())
            }
        }
    }

    BackHandler(enabled = visible) {
        haptics.folderClose(view)
        onDismiss()
    }

    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(tween(150)) + slideInVertically(
            initialOffsetY = { -it / 2 },
            animationSpec = springConfig.offsetSpec()
        ),
        exit = fadeOut(tween(140)) + slideOutVertically(
            targetOffsetY = { -it / 2 },
            animationSpec = springConfig.offsetSpec()
        )
    ) {
        val shadeDragY = remember { Animatable(0f) }
        LaunchedEffect(visible) {
            shadeDragY.snapTo(0f)
        }
        val activeNotifications = remember(notifications, dismissedKeys.size, showFilteredPromos) {
            notifications.filter { item ->
                item.key !in dismissedKeys && (showFilteredPromos || !item.isPromoFiltered)
            }
        }
        val activeReminders = remember(reminders) { reminders.filter { !it.isDone } }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            Color(0xE8091524),
                            Color(0xDF0F2438),
                            Color(0xEA06101B)
                        )
                    )
                )
                .graphicsLayer {
                    val y = shadeDragY.value
                    translationY = y * 0.65f
                    alpha = (1f - (abs(y) / 900f)).coerceIn(0.68f, 1f)
                }
                .testTag("notification_center_overlay")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.statusBars)
                    .navigationBarsPadding()
                    .padding(horizontal = 18.dp, vertical = 8.dp)
            ) {
                // Top Mini Status Row + swipe-up handle
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .pointerInput(springConfig) {
                            var crossed = false
                            detectVerticalDragGestures(
                                onDragStart = { crossed = false },
                                onDragEnd = {
                                    if (shadeDragY.value < -90f) {
                                        haptics.controlCenterDetent(view)
                                        onDismiss()
                                    } else {
                                        scope.launch {
                                            shadeDragY.animateTo(0f, springConfig.sheetFloatSpec())
                                        }
                                    }
                                },
                                onDragCancel = {
                                    scope.launch { shadeDragY.animateTo(0f, springConfig.sheetFloatSpec()) }
                                },
                                onVerticalDrag = { _, dy ->
                                    val next = (shadeDragY.value + dy).coerceIn(-280f, 100f)
                                    if (next < -90f && !crossed) {
                                        crossed = true
                                        haptics.shadePullDetent(0.85f, view)
                                    } else if (next >= -90f) {
                                        crossed = false
                                    }
                                    scope.launch { shadeDragY.snapTo(next) }
                                }
                            )
                        },
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Text(
                            text = if (settings.airplaneMode) "Airplane" else telemetry.networkLabel,
                            fontFamily = BodyFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 12.5.sp,
                            color = Color.White.copy(alpha = 0.88f)
                        )
                        if (settings.wifiEnabled && !settings.airplaneMode) {
                            Icon(Icons.Rounded.Wifi, contentDescription = null, tint = Color.White, modifier = Modifier.size(14.dp))
                        }
                    }

                    Box(
                        modifier = Modifier
                            .width(40.dp)
                            .height(5.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.45f))
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null
                            ) {
                                haptics.folderClose(view)
                                onDismiss()
                            }
                    )

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "${telemetry.batteryPercent}%",
                            fontFamily = BodyFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 12.5.sp,
                            color = Color.White.copy(alpha = 0.88f)
                        )
                        Icon(
                            Icons.Rounded.BatteryChargingFull,
                            contentDescription = null,
                            tint = if (telemetry.isCharging) SystemGreen else Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // iOS 27 Lock Screen Clock & Date Header
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Lock,
                        contentDescription = null,
                        tint = Color.White.copy(alpha = 0.72f),
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = liveDate,
                        fontFamily = DisplayFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 16.sp,
                        color = Color.White.copy(alpha = 0.88f)
                    )
                    Text(
                        text = liveClock,
                        fontFamily = DisplayFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 68.sp,
                        lineHeight = 72.sp,
                        letterSpacing = (-2).sp,
                        color = Color.White.copy(alpha = 0.94f)
                    )
                }

                // Live Focus / Timer Dynamic Status Chip
                if (settings.activeFocus.name != "OFF" || timerRunning) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Row(
                            modifier = Modifier
                                .liquidGlassSurface(
                                    shape = CircleShape,
                                    darkGlass = true,
                                    opacity = 0.34f,
                                    specularShine = settings.specularShine,
                                    tintColor = Color(0xFF1F3B5C),
                                    borderWidth = 0.8.dp
                                )
                                .padding(horizontal = 14.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = if (timerRunning) Icons.Rounded.Timer else Icons.Rounded.NightsStay,
                                contentDescription = null,
                                tint = if (timerRunning) SystemOrange else Color(0xFF9E9BFF),
                                modifier = Modifier.size(15.dp)
                            )
                            Text(
                                text = if (timerRunning) {
                                    "Focus Timer · %02d:%02d left".format(timerRemaining / 60, timerRemaining % 60)
                                } else {
                                    "${settings.activeFocus.displayName} · ${settings.activeFocus.subtitle}"
                                },
                                fontFamily = BodyFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 12.5.sp,
                                color = Color.White
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Notification Center Header Controls
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Notification Center",
                        fontFamily = DisplayFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        color = Color.White
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (promoFilteredCount > 0) {
                            Box(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(if (showFilteredPromos) SystemOrange.copy(alpha = 0.35f) else Color.White.copy(alpha = 0.14f))
                                    .clickable {
                                        haptics.tapTick(view)
                                        showFilteredPromos = !showFilteredPromos
                                    }
                                    .padding(horizontal = 10.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = if (showFilteredPromos) "Hide Spam" else "$promoFilteredCount Filtered",
                                    fontFamily = BodyFontFamily,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 11.sp,
                                    color = Color.White
                                )
                            }
                        }
                        if (activeNotifications.isNotEmpty()) {
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(CircleShape)
                                    .background(Color.White.copy(alpha = 0.18f))
                                    .clickable {
                                        haptics.toggleOff(view)
                                        dismissedKeys.addAll(activeNotifications.map { it.key })
                                    }
                                    .testTag("nc_clear_all_btn"),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Rounded.Close, contentDescription = "Clear All Notifications", tint = Color.White, modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Scrollable Liquid Glass Notification Stack
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (!isListenerConnected) {
                        LiquidSpringCascadeCard(
                            key = "notif_access_card",
                            index = 0,
                            springConfig = springConfig
                        ) {
                            NotificationGlassCard(
                                specularShine = settings.specularShine,
                                accentColor = SystemBlue,
                                icon = Icons.Rounded.NotificationsActive,
                                title = "Enable Live Notifications",
                                body = "Allow MLS Launcher Notification Access to mirror incoming alerts right here in liquid glass.",
                                meta = "Tap to Open Settings",
                                springConfig = springConfig,
                                onClick = {
                                    haptics.springPop(view)
                                    SystemCapabilityBridge.openNotificationListenerSettings(context)
                                }
                            )
                        }
                    }

                    if (settings.privacyHideNotifPreviews && activeNotifications.isNotEmpty()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(Color(0xFF1A334B).copy(alpha = 0.55f))
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Rounded.Shield, contentDescription = null, tint = SystemCyan, modifier = Modifier.size(15.dp))
                            Text(
                                text = "Privacy Shield ON — previews hidden",
                                fontFamily = BodyFontFamily,
                                fontSize = 11.5.sp,
                                color = SystemCyan
                            )
                        }
                    }

                    // Live Android notifications (swipe left/right to dismiss with liquid spring cascade!)
                    activeNotifications.forEachIndexed { index, item ->
                        LiquidSpringCascadeCard(
                            key = item.key,
                            index = index + if (isListenerConnected) 0 else 1,
                            springConfig = springConfig
                        ) {
                            SwipeableNotificationCard(
                                item = item,
                                hidePreview = settings.privacyHideNotifPreviews,
                                specularShine = settings.specularShine,
                                springConfig = springConfig,
                                haptics = haptics,
                                onDismiss = {
                                    if (item.key !in dismissedKeys) dismissedKeys.add(item.key)
                                }
                            )
                        }
                    }

                    // Built-in Live Reminders Stack (always real & useful even offline/before permission)
                    activeReminders.take(3).forEachIndexed { rIndex, rem ->
                        LiquidSpringCascadeCard(
                            key = "rem_${rem.id}",
                            index = activeNotifications.size + rIndex + if (isListenerConnected) 0 else 1,
                            springConfig = springConfig
                        ) {
                            NotificationGlassCard(
                                specularShine = settings.specularShine,
                                accentColor = SystemGreen,
                                icon = Icons.Rounded.TaskAlt,
                                title = "Reminders · Due Today",
                                body = rem.title,
                                meta = "MLS Local",
                                springConfig = springConfig,
                                onClick = {
                                    haptics.springPop(view)
                                    onOpenApp(AppId.REMINDERS)
                                }
                            )
                        }
                    }

                    if (activeNotifications.isEmpty() && activeReminders.isEmpty() && isListenerConnected) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 32.dp)
                        ) {
                            Icon(
                                Icons.Rounded.NotificationsOff,
                                contentDescription = null,
                                tint = Color.White.copy(alpha = 0.45f),
                                modifier = Modifier.size(36.dp)
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "No Older Notifications",
                                fontFamily = DisplayFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 16.sp,
                                color = Color.White.copy(alpha = 0.72f)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                }

                // Bottom iOS Lock Screen Quick Actions: Flashlight | Search Pill | Camera
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 6.dp, bottom = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val torchInteraction = remember { MutableInteractionSource() }
                    Box(
                        modifier = Modifier
                            .size(54.dp)
                            .waterSpringPress(torchInteraction, springConfig, 0.86f)
                            .then(
                                if (telemetry.isTorchOn) {
                                    Modifier
                                        .clip(CircleShape)
                                        .background(Color.White)
                                        .border(1.dp, Color.White, CircleShape)
                                } else {
                                    Modifier.liquidGlassSurface(
                                        shape = CircleShape,
                                        darkGlass = true,
                                        opacity = 0.36f,
                                        specularShine = settings.specularShine,
                                        borderWidth = 1.dp
                                    )
                                }
                            )
                            .clickable(interactionSource = torchInteraction, indication = null) {
                                if (!telemetry.isTorchOn) haptics.toggleOn(view) else haptics.toggleOff(view)
                                onToggleTorch()
                            }
                            .testTag("nc_torch_btn"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Rounded.FlashlightOn,
                            contentDescription = "Flashlight",
                            tint = if (telemetry.isTorchOn) Color(0xFF0A1320) else Color.White,
                            modifier = Modifier.size(24.dp)
                        )
                    }

                    val searchInteraction = remember { MutableInteractionSource() }
                    Box(
                        modifier = Modifier
                            .height(42.dp)
                            .waterSpringPress(searchInteraction, springConfig, 0.90f)
                            .liquidGlassSurface(
                                shape = CircleShape,
                                darkGlass = true,
                                opacity = 0.30f,
                                specularShine = settings.specularShine,
                                borderWidth = 0.9.dp
                            )
                            .clickable(interactionSource = searchInteraction, indication = null) {
                                haptics.springPop(view)
                                onOpenSpotlight()
                            }
                            .padding(horizontal = 18.dp)
                            .testTag("nc_spotlight_btn"),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(Icons.Rounded.Search, contentDescription = null, tint = Color.White, modifier = Modifier.size(15.dp))
                            Text("Search", fontFamily = BodyFontFamily, fontWeight = FontWeight.Medium, fontSize = 13.sp, color = Color.White)
                        }
                    }

                    val camInteraction = remember { MutableInteractionSource() }
                    Box(
                        modifier = Modifier
                            .size(54.dp)
                            .waterSpringPress(camInteraction, springConfig, 0.86f)
                            .liquidGlassSurface(
                                shape = CircleShape,
                                darkGlass = true,
                                opacity = 0.36f,
                                specularShine = settings.specularShine,
                                borderWidth = 1.dp
                            )
                            .clickable(interactionSource = camInteraction, indication = null) {
                                haptics.springPop(view)
                                onOpenCamera()
                            }
                            .testTag("nc_camera_btn"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Rounded.CameraAlt,
                            contentDescription = "Open Camera",
                            tint = Color.White,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }

                // Bottom Swipe-Up Home Bar to return to Home Screen
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(22.dp)
                        .pointerInput(springConfig) {
                            var up = 0f
                            detectVerticalDragGestures(
                                onDragStart = { up = 0f },
                                onVerticalDrag = { _, dy ->
                                    up += dy
                                    if (up < -44f) {
                                        up = 0f
                                        haptics.folderClose(view)
                                        onDismiss()
                                    }
                                }
                            )
                        }
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ) {
                            haptics.folderClose(view)
                            onDismiss()
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .width(126.dp)
                            .height(4.5.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.62f))
                    )
                }
            }
        }
    }
}

@Composable
private fun SwipeableNotificationCard(
    item: LiveNotificationItem,
    hidePreview: Boolean,
    specularShine: Float,
    springConfig: WaterSpringConfig,
    haptics: HapticEngine,
    onDismiss: () -> Unit
) {
    val view = LocalView.current
    val scope = rememberCoroutineScope()
    val offsetX = remember(item.key) { Animatable(0f) }

    val timeLabel = remember(item.postedAtMs) {
        val diffMin = ((System.currentTimeMillis() - item.postedAtMs) / 60_000L).coerceAtLeast(0L)
        when {
            diffMin < 1L -> "now"
            diffMin < 60L -> "${diffMin}m ago"
            else -> "${diffMin / 60L}h ago"
        }
    }
    val appShort = remember(item.packageName) {
        item.packageName.substringAfterLast('.').replaceFirstChar { it.uppercase() }
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .graphicsLayer {
                translationX = offsetX.value
                alpha = (1f - (abs(offsetX.value) / 480f)).coerceIn(0.15f, 1f)
            }
            .pointerInput(item.key) {
                var triggered = false
                detectHorizontalDragGestures(
                    onDragStart = { triggered = false },
                    onDragEnd = {
                        if (abs(offsetX.value) > 190f) {
                            haptics.toggleOff(view)
                            onDismiss()
                        } else {
                            scope.launch { offsetX.animateTo(0f, springConfig.floatSpec()) }
                        }
                    },
                    onDragCancel = {
                        scope.launch { offsetX.animateTo(0f, springConfig.floatSpec()) }
                    },
                    onHorizontalDrag = { _, dx ->
                        val next = offsetX.value + dx
                        if (abs(next) > 190f && !triggered) {
                            triggered = true
                            haptics.shadePullDetent(0.7f, view)
                        } else if (abs(next) <= 190f) {
                            triggered = false
                        }
                        scope.launch { offsetX.snapTo(next) }
                    }
                )
            }
    ) {
        NotificationGlassCard(
            specularShine = specularShine,
            accentColor = if (item.isPromoFiltered) SystemYellow else SystemCyan,
            icon = Icons.Rounded.NotificationsActive,
            title = "$appShort · ${item.title}",
            body = if (hidePreview) "Notification content hidden" else item.text.ifBlank { "New alert" },
            meta = timeLabel,
            springConfig = springConfig,
            onClick = { haptics.tapTick(view) }
        )
    }
}

@Composable
private fun LiquidSpringCascadeCard(
    key: String,
    index: Int,
    springConfig: WaterSpringConfig,
    content: @Composable () -> Unit
) {
    val progress = remember(key) { Animatable(0f) }
    LaunchedEffect(key) {
        progress.snapTo(0f)
        delay((index.coerceAtMost(8)) * 42L)
        progress.animateTo(1f, springConfig.sheetFloatSpec())
    }
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .graphicsLayer {
                val p = progress.value
                translationY = (1f - p) * -42f
                val scale = 0.90f + 0.10f * p
                scaleX = scale
                scaleY = scale
                alpha = p.coerceIn(0f, 1f)
            }
    ) {
        content()
    }
}

@Composable
private fun NotificationGlassCard(
    specularShine: Float,
    accentColor: Color,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    body: String,
    meta: String,
    springConfig: WaterSpringConfig,
    onClick: () -> Unit
) {
    val cardInteraction = remember { MutableInteractionSource() }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .waterSpringPress(cardInteraction, springConfig, 0.95f)
            .liquidGlassSurface(
                shape = RoundedCornerShape(24.dp),
                darkGlass = true,
                opacity = 0.34f,
                specularShine = specularShine,
                tintColor = Color(0xFF1A2D42),
                borderWidth = 0.9.dp
            )
            .clickable(interactionSource = cardInteraction, indication = null, onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(accentColor.copy(alpha = 0.22f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = accentColor, modifier = Modifier.size(21.dp))
        }

        Column(modifier = Modifier.weight(1f)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title,
                    fontFamily = DisplayFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 13.5.sp,
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = meta,
                    fontFamily = MonoFontFamily,
                    fontSize = 10.sp,
                    color = Color.White.copy(alpha = 0.62f)
                )
            }
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = body,
                fontFamily = BodyFontFamily,
                fontSize = 12.5.sp,
                color = Color.White.copy(alpha = 0.84f),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
