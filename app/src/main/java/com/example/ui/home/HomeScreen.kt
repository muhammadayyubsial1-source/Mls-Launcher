package com.example.ui.home

import android.app.Activity
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.core.WaterSpringConfig
import com.example.model.ActiveOverlay
import com.example.model.AppCatalog
import com.example.model.AppId
import com.example.model.ControlTabDestination
import com.example.model.FolderData
import com.example.model.HomeGridItem
import com.example.model.HomeWidgetType
import com.example.ui.apps.CompassAppScreen
import com.example.ui.apps.CopilotChatScreen
import com.example.ui.apps.FocusTimerScreen
import com.example.ui.apps.GlassCalculatorScreen
import com.example.ui.apps.MeasureLevelScreen
import com.example.ui.apps.MorphLab3DScreen
import com.example.ui.apps.NotesAppScreen
import com.example.ui.apps.QuickAppInfoScreen
import com.example.ui.apps.RemindersAppScreen
import com.example.ui.apps.SettingsScreen
import com.example.ui.apps.SystemEngineScreen
import com.example.ui.apps.TvRemoteScreen
import com.example.ui.apps.WeatherDetailScreen
import com.example.model.DoubleTapMode
import com.example.model.PerformanceMode
import com.example.system.MlsAccessibilityService
import com.example.ui.components.ActivityRingsWidgetCard
import com.example.ui.components.BatteryStatusWidgetCard
import com.example.ui.components.CreatorSplashOverlay
import com.example.ui.components.DigitalClockWidgetCard
import com.example.ui.components.FloatingGlassTabBar
import com.example.ui.components.FocusNoteWidgetCard
import com.example.ui.components.FolderMiniPreviewIcon
import com.example.ui.components.LiveWallpaperOverlay
import com.example.ui.components.LocationMapWidgetCard
import com.example.ui.components.MorphShortcutWidgetCard
import com.example.ui.components.SquircleAppIcon
import com.example.ui.components.WeatherWidgetCard
import com.example.ui.components.WidgetGallerySheet
import com.example.ui.components.liquidGlassSurface
import com.example.ui.components.waterSpringPress
import com.example.ui.controlcenter.ControlCenterOverlay
import com.example.ui.folder.ExpandedFolderOverlay
import com.example.ui.notifications.NotificationCenterOverlay
import com.example.ui.spotlight.SpotlightOverlay
import com.example.ui.theme.BodyFontFamily
import com.example.ui.theme.DisplayFontFamily
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.SystemCyan
import com.example.ui.theme.SystemGreen
import com.example.ui.theme.SystemOrange
import com.example.ui.theme.SystemYellow
import com.example.viewmodel.LauncherViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun MLSLauncherRoot(viewModel: LauncherViewModel) {
    val context = LocalContext.current
    val activity = context as? Activity
    val view = LocalView.current
    val scope = rememberCoroutineScope()

    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val telemetry by viewModel.telemetry.collectAsStateWithLifecycle()
    val overlay by viewModel.overlay.collectAsStateWithLifecycle()
    val jiggleMode by viewModel.jiggleMode.collectAsStateWithLifecycle()
    val islandExpanded by viewModel.islandExpanded.collectAsStateWithLifecycle()
    val isPlayingMusic by viewModel.isPlayingMusic.collectAsStateWithLifecycle()
    val timerTotal by viewModel.timerTotal.collectAsStateWithLifecycle()
    val timerRemaining by viewModel.timerRemaining.collectAsStateWithLifecycle()
    val timerRunning by viewModel.timerRunning.collectAsStateWithLifecycle()
    val notes by viewModel.notes.collectAsStateWithLifecycle()
    val reminders by viewModel.reminders.collectAsStateWithLifecycle()
    val spotlightAiState by viewModel.spotlightAiState.collectAsStateWithLifecycle()
    val chatMessages by viewModel.chatMessages.collectAsStateWithLifecycle()
    val chatGenerating by viewModel.chatGenerating.collectAsStateWithLifecycle()
    val modelChoice by viewModel.modelChoice.collectAsStateWithLifecycle()
    val rolePreset by viewModel.rolePreset.collectAsStateWithLifecycle()
    val cloudState by viewModel.cloudState.collectAsStateWithLifecycle()
    val hardwareState by viewModel.hardwareState.collectAsStateWithLifecycle()
    val resourceMetrics by viewModel.resourceMetrics.collectAsStateWithLifecycle()
    val gyroState by viewModel.gyroState.collectAsStateWithLifecycle()
    val predictedApps by viewModel.predictedApps.collectAsStateWithLifecycle()
    val smartStack by viewModel.smartStack.collectAsStateWithLifecycle()
    val usageSnapshot by viewModel.predictionEngine.usageSnapshot.collectAsStateWithLifecycle()
    val usageFreq = remember(usageSnapshot) { usageSnapshot.mapValues { it.value.launchCount } }
    val liveNotifCount by com.example.system.MlsNotificationListenerService.unreadCount.collectAsStateWithLifecycle()
    val liveNotifications by com.example.system.MlsNotificationListenerService.notifications.collectAsStateWithLifecycle()
    val isNotifListenerConnected by com.example.system.MlsNotificationListenerService.isConnected.collectAsStateWithLifecycle()
    val promoFilteredCount by com.example.system.MlsNotificationListenerService.promoFilteredCount.collectAsStateWithLifecycle()
    val splashVisible by viewModel.splashVisible.collectAsStateWithLifecycle()

    val springConfig = remember(settings.springStiffness, settings.springDamping) {
        WaterSpringConfig(settings.springStiffness, settings.springDamping)
    }

    val pagerState = rememberPagerState(initialPage = 0, pageCount = { 3 })
    LaunchedEffect(pagerState) {
        snapshotFlow { pagerState.currentPage }
            .distinctUntilChanged()
            .collect {
                viewModel.haptics.pageSnap(view)
            }
    }

    // Live clock time
    var clockText by remember { mutableStateOf(SimpleDateFormat("h:mm", Locale.getDefault()).format(Date())) }
    var sleepCurtainVisible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        while (true) {
            clockText = SimpleDateFormat("h:mm", Locale.getDefault()).format(Date())
            delay(15_000L)
        }
    }

    BackHandler(enabled = sleepCurtainVisible) {
        viewModel.haptics.springPop(view)
        sleepCurtainVisible = false
    }

    val shouldBlurBackdrop = overlay is ActiveOverlay.ControlCenter ||
        overlay is ActiveOverlay.NotificationCenter ||
        overlay is ActiveOverlay.WidgetGallery ||
        overlay is ActiveOverlay.OpenFolder ||
        overlay is ActiveOverlay.OpenCategory ||
        overlay is ActiveOverlay.Spotlight ||
        pagerState.currentPage == 2

    val isAppOpen = overlay is ActiveOverlay.OpenApp
    val backdropScale by animateFloatAsState(
        targetValue = if (isAppOpen) 0.91f else if (shouldBlurBackdrop) 1.03f else 1.0f,
        animationSpec = springConfig.sheetFloatSpec(),
        label = "goodLockBackdropScale"
    )
    val scrimAlpha by animateFloatAsState(
        targetValue = if (shouldBlurBackdrop) 0.36f else 0f,
        animationSpec = springConfig.floatSpec(),
        label = "backdropScrimAlpha"
    )

    // Only run full GPU Modifier.blur in Ultra mode to prevent frame drops on budget Samsung phones!
    val useRealGpuBlur = settings.performanceMode == PerformanceMode.ULTRA
    val effectiveBlurTarget = remember(settings.blurRadiusDp, resourceMetrics.thermalTier, useRealGpuBlur) {
        if (useRealGpuBlur) viewModel.resourceOptimizer.effectiveBlurRadius(settings.blurRadiusDp) else 0f
    }
    val backdropBlur by animateDpAsState(
        targetValue = if (shouldBlurBackdrop && useRealGpuBlur) effectiveBlurTarget.dp else 0.dp,
        animationSpec = springConfig.dpSpec(),
        label = "wallpaperBlur"
    )

    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(settings.wallpaper.drawableRes)
    } else null

    Box(modifier = Modifier.fillMaxSize().background(Color(0xFF0A0D14))) {
        // Full-bleed Wallpaper with GPU-friendly frosted scrim & optional gyro parallax
        AsyncImage(
            model = settings.wallpaper.drawableRes,
            contentDescription = "Launcher Wallpaper",
            placeholder = previewPainter,
            error = previewPainter,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    val baseScale = if (settings.privacyGyroEnabled && settings.performanceMode != PerformanceMode.LITE) 1.06f else 1.0f
                    scaleX = baseScale * backdropScale
                    scaleY = baseScale * backdropScale
                    if (settings.privacyGyroEnabled && settings.performanceMode != PerformanceMode.LITE) {
                        translationX = gyroState.tiltX * 14f
                        translationY = gyroState.tiltY * 14f
                    }
                }
                .then(if (useRealGpuBlur && backdropBlur > 0.5.dp) Modifier.blur(backdropBlur) else Modifier)
        )

        // Flagship moving wallpaper effect (Aurora Flow, Liquid Orbs, Starlight)
        LiveWallpaperOverlay(
            effect = settings.movingWallpaperEffect,
            performanceMode = settings.performanceMode,
            gyroState = gyroState,
            useGyro = settings.privacyGyroEnabled && settings.performanceMode != PerformanceMode.LITE
        )

        // Ultra-fast GPU frosted depth scrim (60/120fps locked on all hardware)
        if (scrimAlpha > 0.01f) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xFF060E18).copy(alpha = scrimAlpha))
            )
        }

        // Subtle scrim for crisp icon label contrast over light pearl wallpaper
        if (settings.wallpaper.isLightBackdrop) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.22f))
            )
        }

        // Main Home Pager + Status Bar + Search Pill + Dock (with Good Lock depth scale!)
        Column(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    scaleX = backdropScale
                    scaleY = backdropScale
                    alpha = if (isAppOpen) 0.42f else 1f
                }
                .windowInsetsPadding(WindowInsets.statusBars)
                .navigationBarsPadding()
                .pointerInput(settings.doubleTapMode, overlay) {
                    if (settings.doubleTapMode != DoubleTapMode.OFF) {
                        detectTapGestures(
                            onDoubleTap = {
                                if (overlay == ActiveOverlay.None) {
                                    when (settings.doubleTapMode) {
                                        DoubleTapMode.SCREEN_OFF -> {
                                            viewModel.haptics.controlCenterDetent(view)
                                            val lockedByOs = MlsAccessibilityService.lockScreen()
                                            if (!lockedByOs) {
                                                sleepCurtainVisible = true
                                            }
                                        }
                                        DoubleTapMode.CONTROL_CENTER -> {
                                            viewModel.haptics.controlCenterDetent(view)
                                            viewModel.setOverlay(ActiveOverlay.ControlCenter)
                                        }
                                        DoubleTapMode.OFF -> Unit
                                    }
                                }
                            }
                        )
                    }
                }
                .pointerInput(settings.oneUiGesturesEnabled) {
                    if (!settings.oneUiGesturesEnabled) return@pointerInput
                    var totalDrag = 0f
                    var startedOnRight = false
                    detectVerticalDragGestures(
                        onDragStart = { offset ->
                            totalDrag = 0f
                            startedOnRight = offset.x > size.width * 0.55f
                        },
                        onVerticalDrag = { _, dragAmount ->
                            totalDrag += dragAmount
                            if (totalDrag > 78f && overlay == ActiveOverlay.None) {
                                totalDrag = 0f
                                if (startedOnRight) {
                                    viewModel.haptics.controlCenterDetent(view)
                                    viewModel.setOverlay(ActiveOverlay.ControlCenter)
                                } else {
                                    viewModel.haptics.shadePullDetent(0.85f, view)
                                    viewModel.setOverlay(ActiveOverlay.NotificationCenter)
                                }
                            } else if (totalDrag < -110f && overlay == ActiveOverlay.None && pagerState.currentPage < 2) {
                                totalDrag = 0f
                                viewModel.haptics.folderOpen(view)
                                scope.launch { pagerState.animateScrollToPage(2) }
                            }
                        }
                    )
                }
        ) {
            // Dynamic Status Bar + Interactive Dynamic Island
            LauncherStatusBar(
                clockText = clockText,
                networkLabel = if (settings.airplaneMode) "Airplane" else telemetry.networkLabel,
                batteryPercent = telemetry.batteryPercent,
                isCharging = telemetry.isCharging,
                wifiEnabled = settings.wifiEnabled && !settings.airplaneMode,
                focusActive = settings.activeFocus.name != "OFF",
                isPlayingMusic = isPlayingMusic,
                timerRunning = timerRunning,
                timerRemaining = timerRemaining,
                unreadNotifCount = if (settings.privacyHideNotifPreviews) 0 else liveNotifCount,
                islandExpanded = islandExpanded,
                jiggleMode = jiggleMode,
                springConfig = springConfig,
                onIslandTap = {
                    viewModel.haptics.springPop(view)
                    viewModel.toggleIslandExpanded()
                },
                onClockTap = {
                    viewModel.haptics.shadePullDetent(0.8f, view)
                    viewModel.setOverlay(ActiveOverlay.NotificationCenter)
                },
                onControlCenterTap = {
                    viewModel.haptics.controlCenterDetent(view)
                    viewModel.setOverlay(ActiveOverlay.ControlCenter)
                },
                onDoneJiggle = {
                    viewModel.haptics.toggleOff(view)
                    viewModel.setJiggleMode(false)
                },
                onAddWidgetTap = {
                    viewModel.haptics.springPop(view)
                    viewModel.setJiggleMode(false)
                    viewModel.setOverlay(ActiveOverlay.WidgetGallery)
                }
            )

            // 3-page HorizontalPager: Page 0 (Widgets + Icons, Photo 2), Page 1 (Activity + Apps, Photo 1), Page 2 (App Library, Photo 6)
            HorizontalPager(
                state = pagerState,
                modifier = Modifier.weight(1f).fillMaxWidth()
            ) { page ->
                when (page) {
                    0 -> HomePagePrimary(
                        settings = settings,
                        clockText = clockText,
                        batteryPercent = telemetry.batteryPercent,
                        isCharging = telemetry.isCharging,
                        topNoteTitle = notes.firstOrNull()?.title ?: "Quick Note",
                        springConfig = springConfig,
                        jiggleMode = jiggleMode,
                        onOpenApp = { id ->
                            viewModel.haptics.springPop(view)
                            viewModel.openApp(id)
                        },
                        onOpenFolder = { folder ->
                            viewModel.haptics.folderOpen(view)
                            viewModel.openFolder(folder)
                        },
                        onEnterJiggle = {
                            viewModel.haptics.jiggleStart(view)
                            viewModel.setJiggleMode(true)
                        }
                    )
                    1 -> HomePageActivity(
                        settings = settings,
                        springConfig = springConfig,
                        jiggleMode = jiggleMode,
                        onOpenApp = { id ->
                            viewModel.haptics.springPop(view)
                            viewModel.openApp(id)
                        },
                        onEnterJiggle = {
                            viewModel.haptics.jiggleStart(view)
                            viewModel.setJiggleMode(true)
                        }
                    )
                    2 -> AppLibraryPage(
                        settings = settings,
                        springConfig = springConfig,
                        haptics = viewModel.haptics,
                        onSearchTap = { viewModel.setOverlay(ActiveOverlay.Spotlight) },
                        onOpenApp = { id -> viewModel.openApp(id) },
                        onOpenCategory = { cat, apps -> viewModel.openCategory(cat, apps) }
                    )
                }
            }

            // Bottom area: Search Pill + Dock (hidden on App Library page just like Photo 6)
            if (pagerState.currentPage < 2) {
                if (settings.showFloatingTabBar) {
                    Spacer(modifier = Modifier.height(6.dp))
                    FloatingGlassTabBar(
                        selected = when (pagerState.currentPage) {
                            2 -> ControlTabDestination.LIBRARY
                            else -> ControlTabDestination.HOME
                        },
                        onSelect = { dest ->
                            viewModel.haptics.springPop(view)
                            when (dest) {
                                ControlTabDestination.HOME -> scope.launch { pagerState.animateScrollToPage(0) }
                                ControlTabDestination.LIBRARY -> scope.launch { pagerState.animateScrollToPage(2) }
                                ControlTabDestination.SEARCH -> viewModel.setOverlay(ActiveOverlay.Spotlight)
                                ControlTabDestination.CONTROLS -> viewModel.setOverlay(ActiveOverlay.ControlCenter)
                            }
                        },
                        darkGlass = settings.darkGlassMode,
                        opacity = settings.glassOpacity,
                        specularShine = settings.specularShine,
                        springConfig = springConfig
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                } else {
                    // Translucent Search Pill matching Photos 1 & 2 verbatim!
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val searchInteraction = remember { MutableInteractionSource() }
                        Box(
                            modifier = Modifier
                                .height(34.dp)
                                .waterSpringPress(searchInteraction, springConfig, 0.92f)
                                .liquidGlassSurface(
                                    shape = CircleShape,
                                    darkGlass = settings.darkGlassMode,
                                    opacity = (settings.glassOpacity + 0.04f).coerceIn(0.18f, 0.56f),
                                    specularShine = settings.specularShine,
                                    borderWidth = 0.8.dp
                                )
                                .clickable(interactionSource = searchInteraction, indication = null) {
                                    viewModel.haptics.springPop(view)
                                    viewModel.setOverlay(ActiveOverlay.Spotlight)
                                }
                                .padding(horizontal = 14.dp)
                                .testTag("home_search_pill"),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Icon(
                                    Icons.Rounded.Search,
                                    contentDescription = "Search Spotlight",
                                    tint = Color.White,
                                    modifier = Modifier.size(13.5.dp)
                                )
                                Text(
                                    text = "Search",
                                    fontFamily = BodyFontFamily,
                                    fontWeight = FontWeight.Medium,
                                    fontSize = 12.sp,
                                    color = Color.White
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Liquid Glass Floating Dock matching Photos 1 & 2 verbatim!
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 6.dp)
                            .liquidGlassSurface(
                                shape = RoundedCornerShape(34.dp),
                                darkGlass = settings.darkGlassMode,
                                opacity = (settings.glassOpacity + 0.06f).coerceIn(0.18f, 0.58f),
                                specularShine = settings.specularShine,
                                borderWidth = 1.dp,
                                elevation = 10.dp
                            )
                            .padding(horizontal = 14.dp, vertical = 12.dp)
                            .testTag("home_dock")
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            AppCatalog.dockApps.forEach { appId ->
                                val app = AppCatalog.allApps[appId]
                                val interaction = remember { MutableInteractionSource() }
                                Box(
                                    modifier = Modifier
                                        .waterSpringPress(interaction, springConfig, 0.88f)
                                        .clickable(interactionSource = interaction, indication = null) {
                                            viewModel.haptics.springPop(view)
                                            viewModel.openApp(appId)
                                        }
                                        .testTag("dock_app_${appId.name.lowercase()}")
                                        .semantics { contentDescription = app?.label.orEmpty() }
                                ) {
                                    SquircleAppIcon(
                                        appId = appId,
                                        size = 62.dp,
                                        cornerFactor = settings.iconRoundness,
                                        badgeCount = app?.badgeCount ?: 0,
                                        showBadge = settings.showBadges,
                                        darkTint = settings.darkGlassMode
                                    )
                                }
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                }
            }
        }

        // Control Center Overlay (exact Photo 3 match!)
        ControlCenterOverlay(
            visible = overlay is ActiveOverlay.ControlCenter,
            settings = settings,
            telemetry = telemetry,
            springConfig = springConfig,
            haptics = viewModel.haptics,
            isPlayingMusic = isPlayingMusic,
            onDismiss = { viewModel.closeOverlay() },
            onToggleAirplane = viewModel::toggleAirplane,
            onToggleCellular = viewModel::toggleCellular,
            onToggleWifi = viewModel::toggleWifi,
            onToggleBluetooth = viewModel::toggleBluetooth,
            onCycleAirDrop = viewModel::cycleAirDrop,
            onCycleFocus = viewModel::cycleFocus,
            onToggleTorch = viewModel::toggleTorch,
            onToggleMirroring = viewModel::toggleMirroring,
            onToggleDarkMode = viewModel::toggleDarkMode,
            onToggleRotationLock = { viewModel.toggleRotationLock(activity) },
            onToggleLowPower = viewModel::toggleLowPower,
            onToggleMusicPlay = viewModel::toggleMusicPlay,
            onBrightnessChange = { viewModel.setBrightness(activity, it) },
            onVolumeChange = { viewModel.setVolume(it) },
            onOpenApp = { viewModel.openApp(it) }
        )

        // iOS 27 Liquid Glass Notification Center / Cover Sheet (top-left pull-down!)
        NotificationCenterOverlay(
            visible = overlay is ActiveOverlay.NotificationCenter,
            settings = settings,
            telemetry = telemetry,
            springConfig = springConfig,
            haptics = viewModel.haptics,
            notifications = liveNotifications,
            isListenerConnected = isNotifListenerConnected,
            promoFilteredCount = promoFilteredCount,
            reminders = reminders,
            timerRunning = timerRunning,
            timerRemaining = timerRemaining,
            onDismiss = { viewModel.closeOverlay() },
            onToggleTorch = viewModel::toggleTorch,
            onOpenCamera = {
                val opened = runCatching {
                    val camIntent = android.content.Intent(android.provider.MediaStore.INTENT_ACTION_STILL_IMAGE_CAMERA)
                        .addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK)
                    context.startActivity(camIntent)
                    true
                }.getOrDefault(false)
                if (!opened) viewModel.openApp(AppId.CAMERA)
            },
            onOpenSpotlight = { viewModel.setOverlay(ActiveOverlay.Spotlight) },
            onOpenApp = { viewModel.openApp(it) }
        )

        // Expanded Folder Overlay (exact Photo 4 "Utilities" match!)
        val folderOverlay = when (val ov = overlay) {
            is ActiveOverlay.OpenFolder -> ov.folder
            is ActiveOverlay.OpenCategory -> FolderData(ov.category.name, ov.category.title, ov.apps)
            else -> null
        }
        ExpandedFolderOverlay(
            folder = folderOverlay,
            settings = settings,
            springConfig = springConfig,
            haptics = viewModel.haptics,
            onDismiss = { viewModel.closeOverlay() },
            onOpenApp = { viewModel.openApp(it) }
        )

        // iOS 27 Liquid Glass "Add Widget" Gallery Sheet
        WidgetGallerySheet(
            visible = overlay is ActiveOverlay.WidgetGallery,
            settings = settings,
            springConfig = springConfig,
            haptics = viewModel.haptics,
            onSelectWidget = { slot, widget ->
                val updated = if (slot == 0) {
                    settings.copy(topLeftWidget = widget)
                } else {
                    settings.copy(topRightWidget = widget)
                }
                viewModel.updateSettings(updated)
            },
            onDismiss = { viewModel.closeOverlay() }
        )

        // Spotlight Overlay with streaming Gemini Flash-Lite quick answers + ML intent ranking
        SpotlightOverlay(
            visible = overlay is ActiveOverlay.Spotlight,
            settings = settings,
            springConfig = springConfig,
            haptics = viewModel.haptics,
            aiState = spotlightAiState,
            usageFrequency = usageFreq,
            predictedTop = predictedApps,
            onAskQuickAi = viewModel::askSpotlightAi,
            onClearAi = viewModel::clearSpotlightAi,
            onOpenApp = { viewModel.openApp(it) },
            onDismiss = { viewModel.closeOverlay() }
        )

        // Opened built-in mini-apps with Good Lock-style water-spring zoom morph + One UI bottom home bar swipe-up dismiss!
        val openAppId = (overlay as? ActiveOverlay.OpenApp)?.appId
        AnimatedVisibility(
            visible = openAppId != null,
            enter = fadeIn(animationSpec = tween(160)) + scaleIn(
                initialScale = 0.84f,
                animationSpec = springConfig.sheetFloatSpec()
            ),
            exit = fadeOut(animationSpec = tween(160)) + scaleOut(
                targetScale = 0.86f,
                animationSpec = springConfig.sheetFloatSpec()
            )
        ) {
            val id = openAppId ?: return@AnimatedVisibility
            Box(modifier = Modifier.fillMaxSize()) {
                when (id) {
                    AppId.CALCULATOR -> GlassCalculatorScreen(
                        springConfig = springConfig,
                        haptics = viewModel.haptics,
                        onClose = viewModel::closeOverlay
                    )
                    AppId.COPILOT -> CopilotChatScreen(
                        messages = chatMessages,
                        isGenerating = chatGenerating,
                        modelChoice = modelChoice,
                        rolePreset = rolePreset,
                        haptics = viewModel.haptics,
                        onSelectModel = viewModel::selectCopilotModel,
                        onSelectRole = viewModel::selectCopilotRole,
                        onSendMessage = viewModel::sendCopilotMessage,
                        onClearChat = viewModel::clearCopilotChat,
                        onClose = viewModel::closeOverlay
                    )
                    AppId.SETTINGS -> SettingsScreen(
                        settings = settings,
                        springConfig = springConfig,
                        haptics = viewModel.haptics,
                        onUpdateSettings = viewModel::updateSettings,
                        onOpenEngine = { viewModel.openApp(AppId.SYSTEM_ENGINE) },
                        onOpenMorphLab = { viewModel.openApp(AppId.MORPH_LAB) },
                        onOpenWidgetGallery = { viewModel.setOverlay(ActiveOverlay.WidgetGallery) },
                        onReplayIntro = viewModel::replayCreatorSplash,
                        onClearUsageData = viewModel::clearUsageHistory,
                        onClose = viewModel::closeOverlay
                    )
                    AppId.MORPH_LAB -> MorphLab3DScreen(
                        settings = settings,
                        gyroState = gyroState,
                        haptics = viewModel.haptics,
                        onClose = viewModel::closeOverlay
                    )
                    AppId.SYSTEM_ENGINE -> SystemEngineScreen(
                        settings = settings,
                        cloudState = cloudState,
                        hardwareState = hardwareState,
                        resourceMetrics = resourceMetrics,
                        predictedApps = predictedApps,
                        smartStack = smartStack,
                        gyroState = gyroState,
                        haptics = viewModel.haptics,
                        onGoogleSignIn = { viewModel.signInWithGoogle(context) },
                        onSignOut = { viewModel.signOut(context) },
                        onBackupNow = viewModel::backupToCloud,
                        onRestoreNow = viewModel::restoreFromCloud,
                        onTrimCaches = viewModel::trimCaches,
                        onOpenApp = viewModel::openApp,
                        onClose = viewModel::closeOverlay
                    )
                    AppId.COMPASS -> CompassAppScreen(
                        haptics = viewModel.haptics,
                        onClose = viewModel::closeOverlay
                    )
                    AppId.MEASURE -> MeasureLevelScreen(onClose = viewModel::closeOverlay)
                    AppId.FOCUS_TIMER -> FocusTimerScreen(
                        remainingSeconds = timerRemaining,
                        totalSeconds = timerTotal,
                        isRunning = timerRunning,
                        haptics = viewModel.haptics,
                        onToggleRun = viewModel::toggleTimer,
                        onReset = viewModel::resetTimer,
                        onClose = viewModel::closeOverlay
                    )
                    AppId.NOTES -> NotesAppScreen(
                        notes = notes,
                        haptics = viewModel.haptics,
                        onAddNote = viewModel::addNote,
                        onClose = viewModel::closeOverlay
                    )
                    AppId.REMINDERS -> RemindersAppScreen(
                        reminders = reminders,
                        haptics = viewModel.haptics,
                        onToggleReminder = viewModel::toggleReminder,
                        onAddReminder = viewModel::addReminder,
                        onClose = viewModel::closeOverlay
                    )
                    AppId.WEATHER -> WeatherDetailScreen(onClose = viewModel::closeOverlay)
                    AppId.REMOTE -> TvRemoteScreen(
                        haptics = viewModel.haptics,
                        onClose = viewModel::closeOverlay
                    )
                    AppId.PHONE -> QuickAppInfoScreen(id, { viewModel.systemController.openDialer() }, viewModel::closeOverlay)
                    AppId.BROWSER -> QuickAppInfoScreen(id, { viewModel.systemController.openBrowser() }, viewModel::closeOverlay)
                    else -> QuickAppInfoScreen(id, { viewModel.systemController.openSystemSettings() }, viewModel::closeOverlay)
                }

                // One UI / iOS safe bottom swipe-up home bar to spring-close opened mini-app
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .navigationBarsPadding()
                        .padding(bottom = 6.dp)
                        .width(148.dp)
                        .height(22.dp)
                        .pointerInput(id) {
                            var dragUp = 0f
                            detectVerticalDragGestures(
                                onDragStart = { dragUp = 0f },
                                onVerticalDrag = { _, dy ->
                                    dragUp += dy
                                    if (dragUp < -42f) {
                                        dragUp = 0f
                                        viewModel.haptics.folderClose(view)
                                        viewModel.closeOverlay()
                                    }
                                }
                            )
                        }
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ) {
                            viewModel.haptics.folderClose(view)
                            viewModel.closeOverlay()
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .width(120.dp)
                            .height(4.5.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.55f))
                    )
                }
            }
        }

        // In-app OLED Sleep / Wake Curtain (works on Android 7.0+ and any device without Accessibility lock!)
        AnimatedVisibility(
            visible = sleepCurtainVisible,
            enter = fadeIn(animationSpec = tween(220)),
            exit = fadeOut(animationSpec = tween(180))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black)
                    .pointerInput(Unit) {
                        detectTapGestures(
                            onDoubleTap = {
                                viewModel.haptics.springPop(view)
                                sleepCurtainVisible = false
                            }
                        )
                    }
                    .testTag("oled_sleep_curtain"),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = clockText,
                        fontFamily = DisplayFontFamily,
                        fontWeight = FontWeight.Light,
                        fontSize = 64.sp,
                        color = Color.White.copy(alpha = 0.24f)
                    )
                    Text(
                        text = "Double-tap to wake",
                        fontFamily = BodyFontFamily,
                        fontSize = 13.sp,
                        color = Color.White.copy(alpha = 0.22f)
                    )
                }
            }
        }

        // Neon Creator Launch Splash (Muhammad Laraib + photo + All Rights Reserved)
        CreatorSplashOverlay(
            visible = splashVisible,
            onFinished = viewModel::dismissCreatorSplash
        )
    }
}

@Composable
private fun LauncherStatusBar(
    clockText: String,
    networkLabel: String,
    batteryPercent: Int,
    isCharging: Boolean,
    wifiEnabled: Boolean,
    focusActive: Boolean,
    isPlayingMusic: Boolean,
    timerRunning: Boolean,
    timerRemaining: Int,
    unreadNotifCount: Int,
    islandExpanded: Boolean,
    jiggleMode: Boolean,
    springConfig: WaterSpringConfig,
    onIslandTap: () -> Unit,
    onClockTap: () -> Unit,
    onControlCenterTap: () -> Unit,
    onDoneJiggle: () -> Unit,
    onAddWidgetTap: () -> Unit
) {
    val islandWidth by animateDpAsState(
        targetValue = if (islandExpanded) 230.dp else if (timerRunning || isPlayingMusic) 136.dp else 108.dp,
        animationSpec = springConfig.dpSpec(),
        label = "islandWidth"
    )
    val islandHeight by animateDpAsState(
        targetValue = if (islandExpanded) 68.dp else 32.dp,
        animationSpec = springConfig.dpSpec(),
        label = "islandHeight"
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (jiggleMode) {
            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.88f))
                    .clickable(onClick = onAddWidgetTap)
                    .padding(horizontal = 10.dp, vertical = 6.dp)
                    .testTag("jiggle_add_widget_btn")
            ) {
                Text("+ Widget", fontFamily = BodyFontFamily, fontWeight = FontWeight.Bold, fontSize = 11.5.sp, color = Color(0xFF101824))
            }
        } else {
            Box(
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .width(72.dp)
                    .clip(CircleShape)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = onClockTap
                    )
                    .padding(horizontal = 6.dp)
                    .testTag("status_notification_center_trigger")
                    .semantics { contentDescription = "Open Notification Center" },
                contentAlignment = Alignment.CenterStart
            ) {
                Text(
                    text = clockText,
                    fontFamily = DisplayFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 15.sp,
                    color = Color.White
                )
            }
        }

        // Dynamic Island Glass Pill
        Box(
            modifier = Modifier
                .width(islandWidth)
                .height(islandHeight)
                .clip(RoundedCornerShape(if (islandExpanded) 28.dp else 20.dp))
                .background(Color.Black.copy(alpha = 0.90f))
                .border(0.8.dp, Color.White.copy(alpha = 0.16f), RoundedCornerShape(if (islandExpanded) 28.dp else 20.dp))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onIslandTap
                )
                .testTag("dynamic_island")
                .padding(horizontal = 12.dp),
            contentAlignment = Alignment.Center
        ) {
            if (islandExpanded) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = if (timerRunning) "Focus Timer" else if (isPlayingMusic) "Liquid Horizon" else "MLS Island",
                            fontFamily = DisplayFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 12.5.sp,
                            color = Color.White
                        )
                        Text(
                            text = if (timerRunning) "%02d:%02d left".format(timerRemaining / 60, timerRemaining % 60)
                            else if (unreadNotifCount > 0) "$unreadNotifCount live · $batteryPercent%"
                            else "$networkLabel · $batteryPercent%",
                            fontFamily = MonoFontFamily,
                            fontSize = 11.sp,
                            color = SystemCyan
                        )
                    }
                    Icon(
                        imageVector = if (timerRunning) Icons.Rounded.Timer else if (isPlayingMusic) Icons.Rounded.GraphicEq else Icons.Rounded.BatteryChargingFull,
                        contentDescription = null,
                        tint = if (isCharging) SystemGreen else SystemCyan,
                        modifier = Modifier.size(20.dp)
                    )
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (focusActive) {
                        Icon(Icons.Rounded.NightsStay, contentDescription = null, tint = Color(0xFF9E9BFF), modifier = Modifier.size(13.dp))
                    } else {
                        Spacer(Modifier.size(12.dp))
                    }
                    if (timerRunning) {
                        Text(
                            text = "%02d:%02d".format(timerRemaining / 60, timerRemaining % 60),
                            fontFamily = MonoFontFamily,
                            fontSize = 11.sp,
                            color = SystemOrange
                        )
                    } else if (isPlayingMusic) {
                        Icon(Icons.Rounded.GraphicEq, contentDescription = null, tint = SystemCyan, modifier = Modifier.size(14.dp))
                    } else {
                        Box(
                            modifier = Modifier
                                .size(9.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF1A2230))
                        )
                    }
                }
            }
        }

        // Right Status Cluster (or Done pill in jiggle mode)
        if (jiggleMode) {
            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.88f))
                    .clickable(onClick = onDoneJiggle)
                    .padding(horizontal = 12.dp, vertical = 6.dp)
                    .testTag("jiggle_done_btn")
            ) {
                Text("Done", fontFamily = BodyFontFamily, fontWeight = FontWeight.Bold, fontSize = 12.5.sp, color = Color(0xFF101824))
            }
        } else {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .clip(CircleShape)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = onControlCenterTap
                    )
                    .padding(horizontal = 10.dp)
                    .testTag("status_control_center_trigger")
                    .semantics { contentDescription = "Open Control Center" }
            ) {
                if (wifiEnabled) {
                    Icon(Icons.Rounded.Wifi, contentDescription = null, tint = Color.White, modifier = Modifier.size(15.dp))
                }
                Box(
                    modifier = Modifier
                        .width(24.dp)
                        .height(12.dp)
                        .clip(RoundedCornerShape(3.5.dp))
                        .border(1.dp, Color.White.copy(alpha = 0.72f), RoundedCornerShape(3.5.dp))
                        .padding(1.5.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .fillMaxWidth((batteryPercent / 100f).coerceIn(0.10f, 1f))
                            .clip(RoundedCornerShape(2.dp))
                            .background(if (isCharging) SystemGreen else if (batteryPercent <= 20) SystemYellow else Color.White)
                    )
                }
            }
        }
    }
}

@Composable
private fun HomePagePrimary(
    settings: com.example.model.LauncherSettings,
    clockText: String,
    batteryPercent: Int,
    isCharging: Boolean,
    topNoteTitle: String,
    springConfig: WaterSpringConfig,
    jiggleMode: Boolean,
    onOpenApp: (AppId) -> Unit,
    onOpenFolder: (FolderData) -> Unit,
    onEnterJiggle: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 18.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // Customizable top 2-widget row (default: Weather + Find My Map)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            DynamicHomeWidget(
                type = settings.topLeftWidget,
                clockText = clockText,
                batteryPercent = batteryPercent,
                isCharging = isCharging,
                focusName = settings.activeFocus.displayName,
                topNoteTitle = topNoteTitle,
                springConfig = springConfig,
                onOpenApp = onOpenApp,
                modifier = Modifier.weight(1f)
            )
            DynamicHomeWidget(
                type = settings.topRightWidget,
                clockText = clockText,
                batteryPercent = batteryPercent,
                isCharging = isCharging,
                focusName = settings.activeFocus.displayName,
                topNoteTitle = topNoteTitle,
                springConfig = springConfig,
                onOpenApp = onOpenApp,
                modifier = Modifier.weight(1f)
            )
        }

        // 4x4 Squircle Icon Grid matching Photo 2!
        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
            AppCatalog.pageOneGrid.chunked(4).forEach { rowItems ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    rowItems.forEach { item ->
                        HomeGridCell(
                            item = item,
                            settings = settings,
                            springConfig = springConfig,
                            jiggleMode = jiggleMode,
                            onOpenApp = onOpenApp,
                            onOpenFolder = onOpenFolder,
                            onEnterJiggle = onEnterJiggle
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HomePageActivity(
    settings: com.example.model.LauncherSettings,
    springConfig: WaterSpringConfig,
    jiggleMode: Boolean,
    onOpenApp: (AppId) -> Unit,
    onEnterJiggle: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 18.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        // Top 4x2 Fitness Activity Rings widget matching Photo 1!
        ActivityRingsWidgetCard(
            springConfig = springConfig,
            onClick = { onOpenApp(AppId.HEALTH) }
        )

        Column(verticalArrangement = Arrangement.spacedBy(18.dp)) {
            AppCatalog.pageTwoGrid.chunked(4).forEach { rowItems ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    rowItems.forEach { item ->
                        HomeGridCell(
                            item = item,
                            settings = settings,
                            springConfig = springConfig,
                            jiggleMode = jiggleMode,
                            onOpenApp = onOpenApp,
                            onOpenFolder = {},
                            onEnterJiggle = onEnterJiggle
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun HomeGridCell(
    item: HomeGridItem,
    settings: com.example.model.LauncherSettings,
    springConfig: WaterSpringConfig,
    jiggleMode: Boolean,
    onOpenApp: (AppId) -> Unit,
    onOpenFolder: (FolderData) -> Unit,
    onEnterJiggle: () -> Unit
) {
    val interaction = remember { MutableInteractionSource() }
    val jiggleAngle = if (jiggleMode) {
        val wobbleTransition = rememberInfiniteTransition(label = "jiggle")
        val angle by wobbleTransition.animateFloat(
            initialValue = -2.2f,
            targetValue = 2.2f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 125, easing = LinearEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "jiggleAngle"
        )
        angle
    } else 0f

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .width(74.dp)
            .graphicsLayer {
                rotationZ = jiggleAngle
            }
            .waterSpringPress(interaction, springConfig, 0.88f)
            .combinedClickable(
                interactionSource = interaction,
                indication = null,
                onClick = {
                    if (!jiggleMode) {
                        when (item) {
                            is HomeGridItem.AppItem -> onOpenApp(item.appId)
                            is HomeGridItem.FolderItem -> onOpenFolder(item.folder)
                        }
                    }
                },
                onLongClick = onEnterJiggle
            )
            .testTag("home_${item.key}")
    ) {
        Box {
            when (item) {
                is HomeGridItem.AppItem -> {
                    val app = AppCatalog.allApps[item.appId]
                    SquircleAppIcon(
                        appId = item.appId,
                        size = 62.dp,
                        cornerFactor = settings.iconRoundness,
                        badgeCount = app?.badgeCount ?: 0,
                        showBadge = settings.showBadges && !jiggleMode,
                        darkTint = settings.darkGlassMode
                    )
                }
                is HomeGridItem.FolderItem -> {
                    FolderMiniPreviewIcon(
                        folder = item.folder,
                        size = 62.dp,
                        cornerFactor = settings.iconRoundness,
                        darkGlass = settings.darkGlassMode,
                        glassOpacity = settings.glassOpacity,
                        specularShine = settings.specularShine
                    )
                }
            }
            if (jiggleMode) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .offset(x = (-4).dp, y = (-4).dp)
                        .size(20.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.88f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Rounded.Remove,
                        contentDescription = null,
                        tint = Color(0xFF1A2230),
                        modifier = Modifier.size(14.dp)
                    )
                }
            }
        }
        if (settings.showLabels) {
            Spacer(modifier = Modifier.height(5.dp))
            val label = when (item) {
                is HomeGridItem.AppItem -> AppCatalog.allApps[item.appId]?.label.orEmpty()
                is HomeGridItem.FolderItem -> item.folder.title
            }
            Text(
                text = label,
                fontFamily = BodyFontFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 11.5.sp,
                color = Color.White,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun DynamicHomeWidget(
    type: HomeWidgetType,
    clockText: String,
    batteryPercent: Int,
    isCharging: Boolean,
    focusName: String,
    topNoteTitle: String,
    springConfig: WaterSpringConfig,
    onOpenApp: (AppId) -> Unit,
    modifier: Modifier = Modifier
) {
    when (type) {
        HomeWidgetType.WEATHER -> WeatherWidgetCard(
            springConfig = springConfig,
            onClick = { onOpenApp(AppId.WEATHER) },
            modifier = modifier
        )
        HomeWidgetType.FIND_MY -> LocationMapWidgetCard(
            springConfig = springConfig,
            onClick = { onOpenApp(AppId.MAPS) },
            modifier = modifier
        )
        HomeWidgetType.BATTERY -> BatteryStatusWidgetCard(
            batteryPercent = batteryPercent,
            isCharging = isCharging,
            springConfig = springConfig,
            onClick = { onOpenApp(AppId.SYSTEM_ENGINE) },
            modifier = modifier
        )
        HomeWidgetType.CLOCK -> DigitalClockWidgetCard(
            clockText = clockText,
            springConfig = springConfig,
            onClick = { onOpenApp(AppId.CLOCK) },
            modifier = modifier
        )
        HomeWidgetType.FOCUS_NOTES -> FocusNoteWidgetCard(
            focusName = focusName,
            topNoteTitle = topNoteTitle,
            springConfig = springConfig,
            onClick = { onOpenApp(AppId.NOTES) },
            modifier = modifier
        )
        HomeWidgetType.MORPH_3D -> MorphShortcutWidgetCard(
            springConfig = springConfig,
            onClick = { onOpenApp(AppId.MORPH_LAB) },
            modifier = modifier
        )
    }
}

