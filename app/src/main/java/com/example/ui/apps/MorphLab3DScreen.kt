package com.example.ui.apps

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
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
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.HapticEngine
import com.example.model.LauncherSettings
import com.example.physics.GyroParallaxState
import com.example.physics.HarmonicOscillatorSolver
import com.example.physics.SpringHapticBridge
import com.example.ui.components.liquidGlassSurface
import com.example.ui.theme.BodyFontFamily
import com.example.ui.theme.DisplayFontFamily
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.SystemBlue
import com.example.ui.theme.SystemCyan
import com.example.ui.theme.SystemGreen
import com.example.ui.theme.SystemOrange
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sign
import kotlin.math.sin

enum class MorphShapePreset(
    val label: String,
    val exponent: Float,
    val lobes: Int,
    val waveDepth: Float,
    val accent: Color
) {
    SQUIRCLE("Squircle", 4.4f, 0, 0f, Color(0xFF38BDF8)),
    CIRCLE("Orb", 2.0f, 0, 0f, Color(0xFF60A5FA)),
    DIAMOND("Prism", 1.15f, 0, 0f, Color(0xFF818CF8)),
    LIQUID("Blob", 2.2f, 5, 0.14f, Color(0xFF00E5FF)),
    HEX("Hex", 2.6f, 6, 0.08f, Color(0xFF34D399)),
    STAR("Pulse", 1.6f, 8, 0.18f, Color(0xFFF59E0B))
}

/**
 * 100% offline GPU-lightweight 3D Morphing Shapes & Spring-Coupled Haptic Lab.
 * Uses real damped harmonic oscillators (m*x'' + c*x' + k*x = 0) driving superellipse
 * morphing, 3D tilt projection, rubber-band drag fling, and synchronized hardware haptics.
 */
@Composable
fun MorphLab3DScreen(
    settings: LauncherSettings,
    gyroState: GyroParallaxState,
    haptics: HapticEngine,
    onClose: () -> Unit
) {
    val view = LocalView.current
    val hapticBridge = remember(haptics) { SpringHapticBridge(haptics) }

    var activePresetIndex by remember { mutableIntStateOf(0) }
    val activePreset = MorphShapePreset.entries[activePresetIndex]

    var stiffness by remember { mutableFloatStateOf(settings.springStiffness.coerceIn(140f, 900f)) }
    var damping by remember { mutableFloatStateOf(settings.springDamping.coerceIn(0.32f, 0.96f)) }
    var dragSpinX by remember { mutableFloatStateOf(0f) }
    var dragSpinY by remember { mutableFloatStateOf(0f) }

    val expSolver = remember { HarmonicOscillatorSolver(activePreset.exponent, 1f, stiffness, damping) }
    val waveSolver = remember { HarmonicOscillatorSolver(activePreset.waveDepth, 1f, stiffness, damping) }
    val dragXSolver = remember { HarmonicOscillatorSolver(0f, 1f, stiffness, damping) }
    val dragYSolver = remember { HarmonicOscillatorSolver(0f, 1f, stiffness, damping) }
    val scaleSolver = remember { HarmonicOscillatorSolver(1f, 1f, stiffness * 1.1f, damping * 0.9f) }

    var currentExponent by remember { mutableFloatStateOf(activePreset.exponent) }
    var currentWaveDepth by remember { mutableFloatStateOf(activePreset.waveDepth) }
    var currentLobes by remember { mutableIntStateOf(activePreset.lobes) }
    var offsetX by remember { mutableFloatStateOf(0f) }
    var offsetY by remember { mutableFloatStateOf(0f) }
    var shapeScale by remember { mutableFloatStateOf(1f) }
    var phaseTime by remember { mutableFloatStateOf(0f) }
    var isDragging by remember { mutableStateOf(false) }

    var telemetryVel by remember { mutableFloatStateOf(0f) }
    var pulseTrigger by remember { mutableIntStateOf(0) }

    LaunchedEffect(stiffness, damping) {
        expSolver.stiffness = stiffness
        expSolver.dampingRatio = damping
        waveSolver.stiffness = stiffness
        waveSolver.dampingRatio = damping
        dragXSolver.stiffness = stiffness
        dragXSolver.dampingRatio = damping
        dragYSolver.stiffness = stiffness
        dragYSolver.dampingRatio = damping
        scaleSolver.stiffness = stiffness * 1.1f
        scaleSolver.dampingRatio = (damping * 0.9f).coerceIn(0.30f, 1f)
    }

    LaunchedEffect(activePresetIndex) {
        val target = MorphShapePreset.entries[activePresetIndex]
        currentLobes = target.lobes
        expSolver.retarget(target.exponent)
        waveSolver.retarget(target.waveDepth)
        scaleSolver.impulse(2.8f)
        hapticBridge.onShapeMorphSnap(view)
        pulseTrigger++
    }

    LaunchedEffect(Unit) {
        var lastNs = 0L
        while (true) {
            withFrameNanos { ns ->
                if (lastNs == 0L) lastNs = ns
                val dt = ((ns - lastNs) / 1_000_000_000f).coerceIn(0f, 0.04f)
                lastNs = ns
                phaseTime += dt

                currentExponent = expSolver.step(dt)
                currentWaveDepth = waveSolver.step(dt)
                shapeScale = scaleSolver.step(dt).coerceIn(0.65f, 1.38f)

                if (!isDragging) {
                    offsetX = dragXSolver.step(dt)
                    offsetY = dragYSolver.step(dt)
                    hapticBridge.onOscillatorFrame(
                        displacement = offsetX / 160f,
                        velocity = dragXSolver.velocity / 160f,
                        view = view
                    )
                    telemetryVel = abs(dragXSolver.velocity) + abs(dragYSolver.velocity)
                }
            }
        }
    }

    BackHandler(onBack = onClose)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(listOf(Color(0xFF050B16), Color(0xFF0B192C), Color(0xFF040911)))
            )
            .testTag("morph_lab_3d_screen")
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.statusBars)
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onClose, modifier = Modifier.testTag("morph_lab_back")) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = Color.White)
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "3D Morph & Haptic Lab",
                        fontFamily = DisplayFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp,
                        color = Color.White
                    )
                    Text(
                        text = "100% Offline · Spring Physics · Real-Time Vibrations",
                        fontFamily = BodyFontFamily,
                        fontSize = 11.5.sp,
                        color = SystemCyan
                    )
                }
            }

            // Interactive 3D Liquid Morphing Shape Stage
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(290.dp)
                    .padding(horizontal = 18.dp, vertical = 8.dp)
                    .liquidGlassSurface(
                        shape = RoundedCornerShape(34.dp),
                        darkGlass = true,
                        opacity = 0.28f,
                        specularShine = 0.85f,
                        tintColor = Color(0xFF0C1D33),
                        borderWidth = 1.dp
                    )
                    .pointerInput(Unit) {
                        detectDragGestures(
                            onDragStart = {
                                isDragging = true
                                scaleSolver.retarget(1.14f)
                                hapticBridge.onFlingImpulse(1.2f, view)
                            },
                            onDragEnd = {
                                isDragging = false
                                dragXSolver.snapTo(offsetX)
                                dragYSolver.snapTo(offsetY)
                                dragXSolver.retarget(0f, injectVelocity = -offsetX * 5.2f)
                                dragYSolver.retarget(0f, injectVelocity = -offsetY * 5.2f)
                                scaleSolver.retarget(1f, injectVelocity = 2.4f)
                                hapticBridge.onFlingImpulse((abs(offsetX) + abs(offsetY)) / 90f, view)
                            },
                            onDragCancel = {
                                isDragging = false
                                dragXSolver.retarget(0f)
                                dragYSolver.retarget(0f)
                                scaleSolver.retarget(1f)
                            },
                            onDrag = { change, dragAmount ->
                                change.consume()
                                val nextX = (offsetX + dragAmount.x * 0.72f).coerceIn(-170f, 170f)
                                val nextY = (offsetY + dragAmount.y * 0.72f).coerceIn(-130f, 130f)
                                if ((abs(nextX) >= 168f && abs(offsetX) < 168f) ||
                                    (abs(nextY) >= 128f && abs(offsetY) < 128f)
                                ) {
                                    hapticBridge.onElasticBoundaryHit(view)
                                }
                                offsetX = nextX
                                offsetY = nextY
                                dragSpinY = (nextX / 170f) * 28f
                                dragSpinX = (-nextY / 130f) * 24f
                            }
                        )
                    }
                    .testTag("morph_3d_stage"),
                contentAlignment = Alignment.Center
            ) {
                Canvas(
                    modifier = Modifier
                        .size(210.dp)
                        .graphicsLayer {
                            cameraDistance = 14f * density
                            translationX = offsetX
                            translationY = offsetY
                            scaleX = shapeScale
                            scaleY = shapeScale
                            rotationY = dragSpinY + gyroState.tiltX * 18f
                            rotationX = dragSpinX - gyroState.tiltY * 14f
                            rotationZ = sin(phaseTime * 0.9f) * 4f
                        }
                ) {
                    val cx = size.width / 2f
                    val cy = size.height / 2f
                    val baseR = size.minDimension * 0.42f
                    val exp = currentExponent.coerceIn(0.85f, 6.0f)
                    val path = Path()
                    val steps = 72

                    for (i in 0..steps) {
                        val theta = (i.toDouble() / steps) * (Math.PI * 2.0)
                        val cosT = cos(theta)
                        val sinT = sin(theta)
                        val ripple = if (currentLobes > 0) {
                            1.0 + currentWaveDepth * sin(theta * currentLobes + phaseTime * 2.6)
                        } else {
                            1.0
                        }
                        val rx = (baseR * ripple).toFloat()
                        val ry = (baseR * ripple).toFloat()
                        val x = cx + (rx * sign(cosT) * abs(cosT).pow(2.0 / exp)).toFloat()
                        val y = cy + (ry * sign(sinT) * abs(sinT).pow(2.0 / exp)).toFloat()
                        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
                    }
                    path.close()

                    // Inner glow fill
                    drawPath(
                        path = path,
                        brush = Brush.radialGradient(
                            colors = listOf(
                                Color.White.copy(alpha = 0.85f),
                                activePreset.accent.copy(alpha = 0.92f),
                                Color(0xFF0A2447).copy(alpha = 0.88f)
                            ),
                            center = Offset(cx - baseR * 0.25f, cy - baseR * 0.25f),
                            radius = baseR * 1.35f
                        )
                    )
                    // Outer neon rim
                    drawPath(
                        path = path,
                        brush = Brush.linearGradient(
                            listOf(Color.White.copy(alpha = 0.95f), activePreset.accent, Color(0xFF6366F1))
                        ),
                        style = Stroke(width = 4.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                    )
                }

                Column(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Drag & fling shape to feel spring-coupled haptics",
                        fontFamily = BodyFontFamily,
                        fontSize = 11.5.sp,
                        color = Color.White.copy(alpha = 0.72f)
                    )
                    Text(
                        text = "${activePreset.label} · v=%.0f px/s · pulses: $pulseTrigger".format(telemetryVel),
                        fontFamily = MonoFontFamily,
                        fontSize = 10.5.sp,
                        color = SystemCyan
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Shape Preset Pills
            Column(
                modifier = Modifier.padding(horizontal = 18.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "MORPH SHAPE PRESETS",
                    fontFamily = BodyFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 11.5.sp,
                    letterSpacing = 0.8.sp,
                    color = Color.White.copy(alpha = 0.56f)
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    MorphShapePreset.entries.take(3).forEachIndexed { idx, preset ->
                        ShapeChip(preset, activePresetIndex == idx, Modifier.weight(1f)) {
                            activePresetIndex = idx
                        }
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    MorphShapePreset.entries.drop(3).forEachIndexed { idx, preset ->
                        val actual = idx + 3
                        ShapeChip(preset, activePresetIndex == actual, Modifier.weight(1f)) {
                            activePresetIndex = actual
                        }
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                // Real-time Harmonic Physics Sliders
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .liquidGlassSurface(
                            shape = RoundedCornerShape(24.dp),
                            darkGlass = true,
                            opacity = 0.30f,
                            specularShine = settings.specularShine,
                            tintColor = Color(0xFF132238)
                        )
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Spring Stiffness (k)", fontFamily = BodyFontFamily, fontSize = 13.5.sp, color = Color.White)
                        Text("${stiffness.toInt()}", fontFamily = MonoFontFamily, fontSize = 12.5.sp, color = SystemCyan)
                    }
                    Slider(
                        value = stiffness,
                        onValueChange = { stiffness = it },
                        valueRange = 140f..900f,
                        colors = SliderDefaults.colors(thumbColor = Color.White, activeTrackColor = SystemCyan)
                    )
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Damping Ratio (ζ)", fontFamily = BodyFontFamily, fontSize = 13.5.sp, color = Color.White)
                        Text("%.2f".format(damping), fontFamily = MonoFontFamily, fontSize = 12.5.sp, color = SystemCyan)
                    }
                    Slider(
                        value = damping,
                        onValueChange = { damping = it },
                        valueRange = 0.32f..0.96f,
                        colors = SliderDefaults.colors(thumbColor = Color.White, activeTrackColor = SystemCyan)
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(SystemBlue)
                                .clickable {
                                    dragXSolver.impulse(1900f)
                                    dragYSolver.impulse(-1200f)
                                    scaleSolver.impulse(3.5f)
                                    hapticBridge.onFlingImpulse(3.2f, view)
                                    pulseTrigger++
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.Vibration, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Shock Impulse", color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 12.5.sp)
                            }
                        }
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(SystemGreen.copy(alpha = 0.85f))
                                .clickable {
                                    activePresetIndex = (activePresetIndex + 1) % MorphShapePreset.entries.size
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Next Shape", color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 12.5.sp)
                            }
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(34.dp))
        }
    }
}

@Composable
private fun ShapeChip(
    preset: MorphShapePreset,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Box(
        modifier = modifier
            .height(48.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(if (selected) preset.accent.copy(alpha = 0.28f) else Color.White.copy(alpha = 0.08f))
            .border(
                width = if (selected) 1.5.dp else 0.8.dp,
                color = if (selected) preset.accent else Color.White.copy(alpha = 0.16f),
                shape = RoundedCornerShape(14.dp)
            )
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = preset.label,
            fontFamily = BodyFontFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 12.5.sp,
            color = if (selected) Color.White else Color.White.copy(alpha = 0.78f)
        )
    }
}
