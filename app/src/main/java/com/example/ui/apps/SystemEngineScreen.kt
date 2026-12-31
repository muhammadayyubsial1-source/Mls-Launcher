package com.example.ui.apps

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CleaningServices
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.CloudUpload
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Sensors
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Waves
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.core.HapticEngine
import com.example.ml.SmartStackRecommendation
import com.example.model.AppCatalog
import com.example.model.AppId
import com.example.model.LauncherSettings
import com.example.physics.GyroParallaxState
import com.example.physics.HarmonicOscillatorSolver
import com.example.physics.liquidGlassRefraction
import com.example.system.HardwareEnvironmentState
import com.example.system.MlsNotificationListenerService
import com.example.system.MlsOverlayDaemonService
import com.example.system.PackageWatcherReceiver
import com.example.system.ResourceMetrics
import com.example.system.SystemCapabilityBridge
import com.example.ui.components.SquircleAppIcon
import com.example.ui.components.liquidGlassSurface
import com.example.ui.theme.BodyFontFamily
import com.example.ui.theme.DisplayFontFamily
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.SystemBlue
import com.example.ui.theme.SystemCoral
import com.example.ui.theme.SystemCyan
import com.example.ui.theme.SystemGreen
import com.example.ui.theme.SystemOrange
import com.example.ui.theme.SystemYellow

data class CloudSyncUiState(
    val signedInEmail: String? = null,
    val signedInName: String? = null,
    val isBusy: Boolean = false,
    val statusMessage: String = "Sign in with Google to back up launcher settings, notes, reminders, and ML usage."
)

@Composable
fun SystemEngineScreen(
    settings: LauncherSettings,
    cloudState: CloudSyncUiState,
    hardwareState: HardwareEnvironmentState,
    resourceMetrics: ResourceMetrics,
    predictedApps: List<AppId>,
    smartStack: SmartStackRecommendation,
    gyroState: GyroParallaxState,
    haptics: HapticEngine,
    onGoogleSignIn: () -> Unit,
    onSignOut: () -> Unit,
    onBackupNow: () -> Unit,
    onRestoreNow: () -> Unit,
    onTrimCaches: () -> Unit,
    onOpenApp: (AppId) -> Unit,
    onClose: () -> Unit
) {
    val context = LocalContext.current
    val view = LocalView.current

    var capabilityRefresh by remember { mutableIntStateOf(0) }
    val capabilities = remember(capabilityRefresh) { SystemCapabilityBridge.inspect(context) }

    val notifConnected by MlsNotificationListenerService.isConnected.collectAsStateWithLifecycle()
    val unreadNotifs by MlsNotificationListenerService.unreadCount.collectAsStateWithLifecycle()
    val promoFiltered by MlsNotificationListenerService.promoFilteredCount.collectAsStateWithLifecycle()
    val daemonRunning by MlsOverlayDaemonService.isRunning.collectAsStateWithLifecycle()
    val packageEvents by PackageWatcherReceiver.events.collectAsStateWithLifecycle()

    val notifPermLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            MlsOverlayDaemonService.start(context)
        }
        capabilityRefresh++
    }

    // Section 18: Interactive true damped harmonic oscillator sandbox
    val solver = remember(settings.springStiffness, settings.springDamping) {
        HarmonicOscillatorSolver(
            initialPosition = 0f,
            mass = 1.0f,
            stiffness = settings.springStiffness,
            dampingRatio = settings.springDamping
        )
    }
    var oscillatorOffset by remember { mutableFloatStateOf(0f) }
    var oscillatorVelocity by remember { mutableFloatStateOf(0f) }
    var targetExpanded by remember { mutableStateOf(false) }

    LaunchedEffect(solver, targetExpanded) {
        solver.retarget(if (targetExpanded) 1f else 0f)
        var lastNs = 0L
        while (!solver.isSettled) {
            withFrameNanos { frameNs ->
                if (lastNs == 0L) lastNs = frameNs
                val dt = ((frameNs - lastNs) / 1_000_000_000f).coerceIn(0f, 0.04f)
                lastNs = frameNs
                oscillatorOffset = solver.step(dt)
                oscillatorVelocity = solver.velocity
            }
        }
        oscillatorOffset = solver.position
        oscillatorVelocity = 0f
    }

    BackHandler(onBack = onClose)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(listOf(Color(0xFF0A111D), Color(0xFF101B2E), Color(0xFF080D16)))
            )
            .testTag("system_engine_screen")
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.statusBars)
                .navigationBarsPadding()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onClose, modifier = Modifier.testTag("engine_back_btn")) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = Color.White)
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "OS Engine & Cloud",
                        fontFamily = DisplayFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp,
                        color = Color.White
                    )
                    Text(
                        text = "Daemons · Optimizer · On-Device ML · 3D Physics",
                        fontFamily = BodyFontFamily,
                        fontSize = 11.5.sp,
                        color = SystemCyan
                    )
                }
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // 1. Firebase Cloud Sync & Google Sign-In
                EngineHeader("CLOUD SYNC (FIRESTORE + AUTH)")
                EngineCard(settings.specularShine) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = if (cloudState.signedInEmail != null) Icons.Rounded.CloudDone else Icons.Rounded.CloudUpload,
                            contentDescription = null,
                            tint = if (cloudState.signedInEmail != null) SystemGreen else SystemCyan,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = cloudState.signedInName ?: "Not Signed In",
                                fontFamily = DisplayFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 15.sp,
                                color = Color.White
                            )
                            Text(
                                text = cloudState.signedInEmail ?: "Local-only mode active",
                                fontFamily = BodyFontFamily,
                                fontSize = 12.sp,
                                color = Color.White.copy(alpha = 0.68f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        if (cloudState.isBusy) {
                            CircularProgressIndicator(
                                color = SystemCyan,
                                strokeWidth = 2.dp,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    Text(
                        text = cloudState.statusMessage,
                        fontFamily = BodyFontFamily,
                        fontSize = 12.5.sp,
                        color = Color.White.copy(alpha = 0.80f),
                        lineHeight = 17.sp
                    )

                    if (cloudState.signedInEmail == null) {
                        Button(
                            onClick = {
                                haptics.springPop(view)
                                onGoogleSignIn()
                            },
                            enabled = !cloudState.isBusy,
                            colors = ButtonDefaults.buttonColors(containerColor = SystemBlue),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("google_sign_in_btn")
                        ) {
                            Text("Sign In with Google", fontFamily = BodyFontFamily, fontWeight = FontWeight.SemiBold)
                        }
                    } else {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = {
                                    haptics.springPop(view)
                                    onBackupNow()
                                },
                                enabled = !cloudState.isBusy,
                                colors = ButtonDefaults.buttonColors(containerColor = SystemBlue),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("cloud_backup_btn")
                            ) {
                                Text("Backup", fontSize = 13.sp, maxLines = 1)
                            }
                            OutlinedButton(
                                onClick = {
                                    haptics.tapTick(view)
                                    onRestoreNow()
                                },
                                enabled = !cloudState.isBusy,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("cloud_restore_btn")
                            ) {
                                Text("Restore", color = Color.White, fontSize = 13.sp, maxLines = 1)
                            }
                            OutlinedButton(
                                onClick = {
                                    haptics.tapTick(view)
                                    onSignOut()
                                },
                                enabled = !cloudState.isBusy,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("cloud_sign_out_btn")
                            ) {
                                Text("Exit", color = SystemCoral, fontSize = 12.5.sp)
                            }
                        }
                    }
                }

                // 2. Section 18: 3D Physics, Gyroscope & AGSL Shader Lab
                EngineHeader("3D HARMONIC PHYSICS & AGSL SHADERS")
                EngineCard(settings.specularShine) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.Waves, contentDescription = null, tint = SystemCyan, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = if (capabilities.agslShadersSupported) "AGSL RuntimeShader Active" else "Compose Glass Fallback",
                                fontFamily = DisplayFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 13.5.sp,
                                color = Color.White
                            )
                        }
                        Text(
                            text = "ζ=%.2f".format(settings.springDamping),
                            fontFamily = MonoFontFamily,
                            fontSize = 11.5.sp,
                            color = SystemCyan
                        )
                    }

                    // 3D Tilt + Oscillator Interactive Liquid Orb
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(104.dp)
                            .graphicsLayer {
                                cameraDistance = 12f * density
                                rotationY = gyroState.tiltX * 14f
                                rotationX = -gyroState.tiltY * 10f
                            }
                            .liquidGlassRefraction(
                                tiltX = gyroState.tiltX,
                                tiltY = gyroState.tiltY,
                                strength = if (capabilities.agslShadersSupported && settings.performanceMode == com.example.model.PerformanceMode.ULTRA) 0.9f else 0f,
                                enabled = capabilities.agslShadersSupported && settings.performanceMode == com.example.model.PerformanceMode.ULTRA
                            )
                            .clip(RoundedCornerShape(22.dp))
                            .background(
                                Brush.linearGradient(
                                    listOf(
                                        Color(0xFF1F4E79).copy(alpha = 0.72f),
                                        Color(0xFF13243B).copy(alpha = 0.85f),
                                        Color(0xFF2B6F8C).copy(alpha = 0.65f)
                                    )
                                )
                            )
                            .border(1.dp, Color.White.copy(alpha = 0.28f), RoundedCornerShape(22.dp))
                            .clickable {
                                haptics.springPop(view)
                                targetExpanded = !targetExpanded
                                solver.impulse(if (targetExpanded) 5.5f else -5.5f)
                            }
                            .padding(horizontal = 16.dp)
                            .testTag("harmonic_sandbox_pad"),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        val travelPx = oscillatorOffset * 130f
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(56.dp)
                                    .graphicsLayer {
                                        translationX = travelPx
                                        scaleX = 1f + (oscillatorVelocity.coerceIn(-4f, 4f) * 0.04f)
                                        scaleY = 1f - (oscillatorVelocity.coerceIn(-4f, 4f) * 0.03f)
                                    }
                                    .clip(CircleShape)
                                    .background(Brush.radialGradient(listOf(Color.White, SystemCyan, SystemBlue)))
                            )
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = "Tap to Impulse",
                                    fontFamily = DisplayFontFamily,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 13.sp,
                                    color = Color.White
                                )
                                Text(
                                    text = "x=%.2f v=%.2f".format(oscillatorOffset, oscillatorVelocity),
                                    fontFamily = MonoFontFamily,
                                    fontSize = 11.sp,
                                    color = SystemCyan
                                )
                                Text(
                                    text = "tilt %.1f°, %.1f°".format(gyroState.tiltX * 25f, gyroState.tiltY * 25f),
                                    fontFamily = MonoFontFamily,
                                    fontSize = 10.5.sp,
                                    color = Color.White.copy(alpha = 0.7f)
                                )
                            }
                        }
                    }
                }

                // 3. Section 16: Built-in Resource Optimization & Thermal Guard
                EngineHeader("RESOURCE OPTIMIZER & THERMAL GUARD")
                EngineCard(settings.specularShine) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.Memory, contentDescription = null, tint = SystemCyan, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "RAM ${resourceMetrics.usedRamPercent}% used",
                                fontFamily = DisplayFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 14.sp,
                                color = Color.White
                            )
                        }
                        Text(
                            text = "${resourceMetrics.availableRamMb} / ${resourceMetrics.totalRamMb} MB free",
                            fontFamily = MonoFontFamily,
                            fontSize = 11.sp,
                            color = Color.White.copy(alpha = 0.72f)
                        )
                    }
                    LinearProgressIndicator(
                        progress = { (resourceMetrics.usedRamPercent / 100f).coerceIn(0f, 1f) },
                        color = if (resourceMetrics.usedRamPercent > 85) SystemOrange else SystemCyan,
                        trackColor = Color.White.copy(alpha = 0.14f),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(CircleShape)
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        val tierColor = when (resourceMetrics.thermalTier.name) {
                            "THROTTLED" -> SystemCoral
                            "WARM" -> SystemYellow
                            else -> SystemGreen
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.Speed, contentDescription = null, tint = tierColor, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = "${resourceMetrics.thermalTier.label} · ${resourceMetrics.thermalTier.refreshLabel}",
                                fontFamily = BodyFontFamily,
                                fontSize = 12.5.sp,
                                color = tierColor
                            )
                        }
                        Text(
                            text = "%.1f°C".format(resourceMetrics.batteryTempCelsius),
                            fontFamily = MonoFontFamily,
                            fontSize = 12.sp,
                            color = Color.White.copy(alpha = 0.85f)
                        )
                    }
                    Button(
                        onClick = {
                            haptics.springPop(view)
                            onTrimCaches()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color.White.copy(alpha = 0.14f)),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("trim_cache_btn")
                    ) {
                        Icon(Icons.Rounded.CleaningServices, contentDescription = null, tint = SystemCyan, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = if (resourceMetrics.trimCount > 0)
                                "Trim Caches (trimmed ${resourceMetrics.trimCount}x, +${resourceMetrics.lastTrimReclaimedMb} MB)"
                            else "Trim Bitmap & Image Caches",
                            fontSize = 12.5.sp,
                            color = Color.White
                        )
                    }
                }

                // 4. Section 17: On-Device ML Predictions & Smart Stack
                EngineHeader("ON-DEVICE ML & HARDWARE CONTEXT")
                EngineCard(settings.specularShine) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = SystemCyan, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Column {
                            Text(smartStack.headline, fontFamily = DisplayFontFamily, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, color = Color.White)
                            Text(smartStack.subtitle, fontFamily = BodyFontFamily, fontSize = 11.5.sp, color = Color.White.copy(alpha = 0.68f))
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        predictedApps.take(4).forEach { id ->
                            val app = AppCatalog.allApps[id]
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier
                                    .width(68.dp)
                                    .clickable {
                                        haptics.springPop(view)
                                        onOpenApp(id)
                                    }
                            ) {
                                SquircleAppIcon(
                                    appId = id,
                                    size = 50.dp,
                                    cornerFactor = settings.iconRoundness,
                                    showBadge = false,
                                    darkTint = settings.darkGlassMode
                                )
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = app?.label.orEmpty(),
                                    fontSize = 10.5.sp,
                                    color = Color.White,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.Sensors, contentDescription = null, tint = SystemCyan, modifier = Modifier.size(15.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = "Lux: ${hardwareState.ambientLux?.toInt()?.toString() ?: "N/A"} · ${hardwareState.audioRouteLabel}",
                                fontFamily = MonoFontFamily,
                                fontSize = 11.sp,
                                color = Color.White.copy(alpha = 0.78f)
                            )
                        }
                        Text(
                            text = if (hardwareState.isPocketNear) "Pocket Near" else "Clear",
                            fontFamily = MonoFontFamily,
                            fontSize = 11.sp,
                            color = if (hardwareState.isPocketNear) SystemOrange else SystemGreen
                        )
                    }
                }

                // 5. Section 15: Background Daemons & OS Capability Bridge
                EngineHeader("BACKGROUND DAEMONS & OS BRIDGE")
                EngineCard(settings.specularShine) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Silent Keep-Alive Daemon", fontFamily = BodyFontFamily, fontWeight = FontWeight.Medium, fontSize = 14.sp, color = Color.White)
                            Text("Optional low-priority foreground indicator", fontFamily = BodyFontFamily, fontSize = 11.5.sp, color = Color.White.copy(alpha = 0.65f))
                        }
                        Switch(
                            checked = daemonRunning,
                            onCheckedChange = { enable ->
                                haptics.tapTick(view)
                                if (enable) {
                                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                                        ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
                                    ) {
                                        notifPermLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                    } else {
                                        MlsOverlayDaemonService.start(context)
                                    }
                                } else {
                                    MlsOverlayDaemonService.stop(context)
                                }
                                capabilityRefresh++
                            },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.White,
                                checkedTrackColor = SystemGreen,
                                uncheckedThumbColor = Color.White,
                                uncheckedTrackColor = Color.White.copy(alpha = 0.22f)
                            )
                        )
                    }

                    CapabilityRow(
                        icon = Icons.Rounded.NotificationsActive,
                        title = "Notification Listener",
                        subtitle = if (notifConnected || capabilities.notificationAccessEnabled)
                            "Active · $unreadNotifs unread ($promoFiltered promo filtered)"
                        else "Tap to enable Dynamic Island live feed",
                        active = notifConnected || capabilities.notificationAccessEnabled,
                        onClick = { SystemCapabilityBridge.openNotificationListenerSettings(context) }
                    )

                    CapabilityRow(
                        icon = Icons.Rounded.Security,
                        title = "Default Home Launcher",
                        subtitle = if (capabilities.isDefaultHome) "MLS Launcher is set as Home" else "Tap to set as default launcher",
                        active = capabilities.isDefaultHome,
                        onClick = { SystemCapabilityBridge.openHomeRoleSettings(context) }
                    )

                    CapabilityRow(
                        icon = Icons.Rounded.Speed,
                        title = "Battery Doze Exemption",
                        subtitle = if (capabilities.isIgnoringBatteryOptimizations) "Unrestricted background allowed" else "Tap to manage battery optimization",
                        active = capabilities.isIgnoringBatteryOptimizations,
                        onClick = { SystemCapabilityBridge.openBatteryOptimizationSettings(context) }
                    )

                    CapabilityRow(
                        icon = Icons.Rounded.Security,
                        title = "Shizuku Privileged Bridge",
                        subtitle = if (capabilities.shizukuInstalled) "Shizuku installed — tap to open" else "Not installed (optional external tool)",
                        active = capabilities.shizukuInstalled,
                        onClick = { SystemCapabilityBridge.openShizukuIfInstalled(context) }
                    )

                    if (packageEvents.isNotEmpty()) {
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "Recent Package Events: ${packageEvents.take(3).joinToString { "${it.appLabel} (${it.actionType} → ${it.suggestedCategory.title})" }}",
                            fontFamily = MonoFontFamily,
                            fontSize = 10.5.sp,
                            color = SystemCyan
                        )
                    }
                }

                Spacer(Modifier.height(28.dp))
            }
        }
    }
}

@Composable
private fun EngineHeader(text: String) {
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
private fun EngineCard(
    specularShine: Float,
    content: @Composable () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .liquidGlassSurface(
                shape = RoundedCornerShape(24.dp),
                darkGlass = true,
                opacity = 0.30f,
                specularShine = specularShine,
                tintColor = Color(0xFF172233)
            )
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        content()
    }
}

@Composable
private fun CapabilityRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
    active: Boolean,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(Color.White.copy(alpha = 0.06f))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (active) SystemGreen else SystemCyan,
            modifier = Modifier.size(18.dp)
        )
        Spacer(Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, fontFamily = BodyFontFamily, fontWeight = FontWeight.Medium, fontSize = 13.5.sp, color = Color.White)
            Text(subtitle, fontFamily = BodyFontFamily, fontSize = 11.5.sp, color = Color.White.copy(alpha = 0.68f))
        }
        Box(
            modifier = Modifier
                .size(9.dp)
                .clip(CircleShape)
                .background(if (active) SystemGreen else Color.White.copy(alpha = 0.30f))
        )
    }
}
