package com.example.ui.apps

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.hardware.display.DisplayManager
import android.view.Display
import android.view.Surface
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.HapticEngine
import com.example.model.AppCatalog
import com.example.model.AppId
import com.example.model.NoteEntry
import com.example.model.ReminderEntry
import com.example.ui.components.SquircleAppIcon
import com.example.ui.components.liquidGlassSurface
import com.example.ui.theme.BodyFontFamily
import com.example.ui.theme.DisplayFontFamily
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.SystemBlue
import com.example.ui.theme.SystemGreen
import com.example.ui.theme.SystemIndigo
import com.example.ui.theme.SystemOrange
import com.example.ui.theme.SystemRed
import com.example.ui.theme.SystemYellow
import kotlin.math.roundToInt

@Composable
fun UtilityAppScaffold(
    title: String,
    accentGradient: List<Color>,
    onClose: () -> Unit,
    content: @Composable () -> Unit
) {
    BackHandler(onBack = onClose)
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(accentGradient))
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
                IconButton(onClick = onClose, modifier = Modifier.testTag("utility_back_btn")) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = Color.White)
                }
                Text(
                    text = title,
                    fontFamily = DisplayFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 20.sp,
                    color = Color.White
                )
            }
            Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                content()
            }
        }
    }
}

/** Real Android sensor-driven Compass using DisplayManager rotation remapping. */
@Composable
fun CompassAppScreen(haptics: HapticEngine, onClose: () -> Unit) {
    val context = LocalContext.current
    var azimuthDeg by remember { mutableFloatStateOf(0f) }
    var sensorAvailable by remember { mutableStateOf(true) }

    DisposableEffect(Unit) {
        val sm = context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
        val dm = context.getSystemService(DisplayManager::class.java)
        val rotSensor = sm?.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR)
        sensorAvailable = rotSensor != null

        val listener = object : SensorEventListener {
            private val rotationMatrix = FloatArray(9)
            private val remappedMatrix = FloatArray(9)
            private val orientation = FloatArray(3)
            override fun onSensorChanged(event: SensorEvent) {
                SensorManager.getRotationMatrixFromVector(rotationMatrix, event.values)
                val rotation = dm?.getDisplay(Display.DEFAULT_DISPLAY)?.rotation ?: Surface.ROTATION_0
                when (rotation) {
                    Surface.ROTATION_90 -> SensorManager.remapCoordinateSystem(rotationMatrix, SensorManager.AXIS_Y, SensorManager.AXIS_MINUS_X, remappedMatrix)
                    Surface.ROTATION_180 -> SensorManager.remapCoordinateSystem(rotationMatrix, SensorManager.AXIS_MINUS_X, SensorManager.AXIS_MINUS_Y, remappedMatrix)
                    Surface.ROTATION_270 -> SensorManager.remapCoordinateSystem(rotationMatrix, SensorManager.AXIS_MINUS_Y, SensorManager.AXIS_X, remappedMatrix)
                    else -> System.arraycopy(rotationMatrix, 0, remappedMatrix, 0, 9)
                }
                SensorManager.getOrientation(remappedMatrix, orientation)
                val deg = (Math.toDegrees(orientation[0].toDouble()).toFloat() + 360f) % 360f
                azimuthDeg = deg
            }
            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
        }
        if (rotSensor != null) {
            sm.registerListener(listener, rotSensor, SensorManager.SENSOR_DELAY_UI)
        }
        onDispose { sm?.unregisterListener(listener) }
    }

    val cardinal = remember(azimuthDeg) {
        when (((azimuthDeg + 22.5f) / 45f).toInt() % 8) {
            0 -> "N"; 1 -> "NE"; 2 -> "E"; 3 -> "SE"
            4 -> "S"; 5 -> "SW"; 6 -> "W"; else -> "NW"
        }
    }

    UtilityAppScaffold("Compass", listOf(Color(0xFF0A0C10), Color(0xFF171B24)), onClose) {
        Column(
            modifier = Modifier.fillMaxSize().padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Canvas(modifier = Modifier.size(260.dp)) {
                val r = size.minDimension / 2f
                drawCircle(color = Color.White.copy(alpha = 0.08f), radius = r)
                rotate(-azimuthDeg, pivot = center) {
                    for (i in 0 until 72) {
                        rotate(i * 5f, pivot = center) {
                            val major = i % 6 == 0
                            drawLine(
                                color = if (i == 0) SystemRed else if (major) Color.White else Color.White.copy(alpha = 0.42f),
                                start = Offset(center.x, center.y - r + 10f),
                                end = Offset(center.x, center.y - r + if (major) 34f else 22f),
                                strokeWidth = if (major) 3.5f else 1.5f,
                                cap = StrokeCap.Round
                            )
                        }
                    }
                }
                drawLine(
                    color = SystemRed,
                    start = Offset(center.x, center.y - r - 8f),
                    end = Offset(center.x, center.y - r + 26f),
                    strokeWidth = 6f,
                    cap = StrokeCap.Round
                )
                drawLine(color = Color.White.copy(alpha = 0.35f), Offset(center.x - 24f, center.y), Offset(center.x + 24f, center.y), 2f)
                drawLine(color = Color.White.copy(alpha = 0.35f), Offset(center.x, center.y - 24f), Offset(center.x, center.y + 24f), 2f)
            }
            Spacer(modifier = Modifier.height(28.dp))
            Text(
                text = "${azimuthDeg.roundToInt()}° $cardinal",
                fontFamily = DisplayFontFamily,
                fontWeight = FontWeight.Light,
                fontSize = 52.sp,
                color = Color.White
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = if (sensorAvailable) "Live rotation vector sensor" else "Magnetic compass sensor unavailable on this device",
                fontFamily = BodyFontFamily,
                fontSize = 13.sp,
                color = Color.White.copy(alpha = 0.68f)
            )
        }
    }
}

/** Real accelerometer tilt bubble level for Measure app. */
@Composable
fun MeasureLevelScreen(onClose: () -> Unit) {
    val context = LocalContext.current
    var tiltDeg by remember { mutableFloatStateOf(0f) }

    DisposableEffect(Unit) {
        val sm = context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
        val accel = sm?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) {
                val x = event.values[0]
                val y = event.values[1]
                tiltDeg = Math.toDegrees(kotlin.math.atan2(x.toDouble(), y.toDouble())).toFloat()
            }
            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
        }
        if (accel != null) sm.registerListener(listener, accel, SensorManager.SENSOR_DELAY_UI)
        onDispose { sm?.unregisterListener(listener) }
    }

    val isLevel = kotlin.math.abs(tiltDeg) < 1.5f
    UtilityAppScaffold(
        "Level",
        if (isLevel) listOf(Color(0xFF176F37), Color(0xFF0E4723)) else listOf(Color(0xFF0A0D12), Color(0xFF1A1E26)),
        onClose
    ) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Canvas(modifier = Modifier.size(220.dp)) {
                    drawCircle(color = Color.White.copy(alpha = 0.16f), radius = size.minDimension / 2f, style = Stroke(3f))
                    val offsetX = (tiltDeg.coerceIn(-35f, 35f) / 35f) * (size.minDimension * 0.34f)
                    drawCircle(color = if (isLevel) Color.White else SystemYellow, radius = 34f, center = Offset(center.x + offsetX, center.y))
                }
                Spacer(modifier = Modifier.height(24.dp))
                Text(
                    text = "${tiltDeg.roundToInt()}°",
                    fontFamily = MonoFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 60.sp,
                    color = Color.White
                )
                Text(
                    text = if (isLevel) "Perfectly Level" else "Tilt device to align bubble",
                    fontFamily = BodyFontFamily,
                    fontSize = 14.sp,
                    color = Color.White.copy(alpha = 0.78f)
                )
            }
        }
    }
}

@Composable
fun FocusTimerScreen(
    remainingSeconds: Int,
    totalSeconds: Int,
    isRunning: Boolean,
    haptics: HapticEngine,
    onToggleRun: () -> Unit,
    onReset: (Int) -> Unit,
    onClose: () -> Unit
) {
    val view = LocalView.current
    val mins = remainingSeconds / 60
    val secs = remainingSeconds % 60
    val progress = if (totalSeconds > 0) remainingSeconds.toFloat() / totalSeconds.toFloat() else 0f

    UtilityAppScaffold("Focus Timer", listOf(Color(0xFF12102B), Color(0xFF211C4A)), onClose) {
        Column(
            modifier = Modifier.fillMaxSize().padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(modifier = Modifier.size(240.dp), contentAlignment = Alignment.Center) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val stroke = 12.dp.toPx()
                    drawCircle(color = Color.White.copy(alpha = 0.14f), style = Stroke(stroke))
                    drawArc(
                        brush = Brush.linearGradient(listOf(SystemIndigo, SystemBlue)),
                        startAngle = -90f,
                        sweepAngle = 360f * progress,
                        useCenter = false,
                        topLeft = Offset(stroke / 2f, stroke / 2f),
                        size = Size(size.width - stroke, size.height - stroke),
                        style = Stroke(stroke, cap = StrokeCap.Round)
                    )
                }
                Text(
                    text = "%02d:%02d".format(mins, secs),
                    fontFamily = MonoFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 46.sp,
                    color = Color.White
                )
            }
            Spacer(modifier = Modifier.height(28.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                listOf(5, 15, 25).forEach { m ->
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.14f))
                            .clickable {
                                haptics.tapTick(view)
                                onReset(m * 60)
                            }
                            .padding(horizontal = 18.dp, vertical = 12.dp)
                    ) {
                        Text("${m}m", fontFamily = BodyFontFamily, fontWeight = FontWeight.SemiBold, color = Color.White)
                    }
                }
            }
            Spacer(modifier = Modifier.height(28.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(20.dp)) {
                IconButton(
                    onClick = {
                        haptics.toggleOff(view)
                        onReset(25 * 60)
                    },
                    modifier = Modifier.size(62.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.16f))
                ) {
                    Icon(Icons.Rounded.Refresh, contentDescription = "Reset timer", tint = Color.White)
                }
                IconButton(
                    onClick = {
                        if (!isRunning) haptics.toggleOn(view) else haptics.toggleOff(view)
                        onToggleRun()
                    },
                    modifier = Modifier
                        .size(62.dp)
                        .clip(CircleShape)
                        .background(SystemOrange)
                        .testTag("focus_timer_toggle")
                ) {
                    Icon(
                        if (isRunning) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                        contentDescription = if (isRunning) "Pause timer" else "Start timer",
                        tint = Color.White,
                        modifier = Modifier.size(30.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun NotesAppScreen(
    notes: List<NoteEntry>,
    haptics: HapticEngine,
    onAddNote: (String, String) -> Unit,
    onClose: () -> Unit
) {
    val view = LocalView.current
    var draftTitle by remember { mutableStateOf("") }
    var draftBody by remember { mutableStateOf("") }

    UtilityAppScaffold("Notes", listOf(Color(0xFF14161D), Color(0xFF1E222D)), onClose) {
        Column(modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = draftTitle,
                    onValueChange = { draftTitle = it },
                    placeholder = { Text("New note title...", color = Color.White.copy(alpha = 0.45f)) },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedBorderColor = SystemYellow,
                        unfocusedBorderColor = Color.White.copy(alpha = 0.25f)
                    ),
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(8.dp))
                IconButton(
                    onClick = {
                        if (draftTitle.isNotBlank()) {
                            haptics.springPop(view)
                            onAddNote(draftTitle.trim(), draftBody.ifBlank { "Quick memo saved in MLS Launcher." })
                            draftTitle = ""
                            draftBody = ""
                        }
                    },
                    modifier = Modifier.size(48.dp).clip(CircleShape).background(SystemYellow)
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = "Add note", tint = Color(0xFF12151C))
                }
            }
            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(notes, key = { it.id }) { note ->
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .liquidGlassSurface(RoundedCornerShape(22.dp), darkGlass = true, opacity = 0.26f)
                            .padding(16.dp)
                    ) {
                        Text(note.title, fontFamily = DisplayFontFamily, fontWeight = FontWeight.SemiBold, fontSize = 16.sp, color = Color.White)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(note.body, fontFamily = BodyFontFamily, fontSize = 13.5.sp, color = Color.White.copy(alpha = 0.78f))
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(note.timestamp, fontFamily = BodyFontFamily, fontSize = 11.5.sp, color = SystemYellow)
                    }
                }
            }
        }
    }
}

@Composable
fun RemindersAppScreen(
    reminders: List<ReminderEntry>,
    haptics: HapticEngine,
    onToggleReminder: (String) -> Unit,
    onAddReminder: (String) -> Unit,
    onClose: () -> Unit
) {
    val view = LocalView.current
    var draft by remember { mutableStateOf("") }

    UtilityAppScaffold("Reminders", listOf(Color(0xFF0E1420), Color(0xFF172133)), onClose) {
        Column(modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = draft,
                    onValueChange = { draft = it },
                    placeholder = { Text("Add reminder...", color = Color.White.copy(alpha = 0.45f)) },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedBorderColor = SystemBlue,
                        unfocusedBorderColor = Color.White.copy(alpha = 0.25f)
                    ),
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(8.dp))
                IconButton(
                    onClick = {
                        if (draft.isNotBlank()) {
                            haptics.springPop(view)
                            onAddReminder(draft.trim())
                            draft = ""
                        }
                    },
                    modifier = Modifier.size(48.dp).clip(CircleShape).background(SystemBlue)
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = "Add reminder", tint = Color.White)
                }
            }
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(reminders, key = { it.id }) { rem ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .liquidGlassSurface(RoundedCornerShape(20.dp), darkGlass = true, opacity = 0.24f)
                            .clickable {
                                if (!rem.isDone) haptics.toggleOn(view) else haptics.toggleOff(view)
                                onToggleReminder(rem.id)
                            }
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            if (rem.isDone) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                            contentDescription = null,
                            tint = if (rem.isDone) SystemGreen else SystemBlue,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = rem.title,
                            fontFamily = BodyFontFamily,
                            fontSize = 15.sp,
                            color = if (rem.isDone) Color.White.copy(alpha = 0.45f) else Color.White
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun WeatherDetailScreen(onClose: () -> Unit) {
    UtilityAppScaffold("Weather", listOf(Color(0xFF174B8F), Color(0xFF2D76C2), Color(0xFF4CA0E2)), onClose) {
        Column(
            modifier = Modifier.fillMaxSize().padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(18.dp))
            Text("San Francisco", fontFamily = DisplayFontFamily, fontWeight = FontWeight.Medium, fontSize = 28.sp, color = Color.White)
            Text("54°", fontFamily = DisplayFontFamily, fontWeight = FontWeight.Light, fontSize = 86.sp, color = Color.White)
            Text("Partly Cloudy  ·  H:57°  L:49°", fontFamily = BodyFontFamily, fontSize = 16.sp, color = Color.White.copy(alpha = 0.9f))
            Spacer(modifier = Modifier.height(28.dp))
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .liquidGlassSurface(RoundedCornerShape(28.dp), darkGlass = false, opacity = 0.18f, specularShine = 0.6f)
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text("HOURLY FORECAST", fontFamily = BodyFontFamily, fontWeight = FontWeight.SemiBold, fontSize = 11.sp, color = Color.White.copy(alpha = 0.75f))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    listOf("Now" to "54°", "1PM" to "55°", "2PM" to "57°", "3PM" to "56°", "4PM" to "53°", "5PM" to "51°").forEach { (hr, tmp) ->
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(hr, fontFamily = BodyFontFamily, fontSize = 12.sp, color = Color.White)
                            Spacer(modifier = Modifier.height(6.dp))
                            Icon(Icons.Rounded.WbSunny, contentDescription = null, tint = SystemYellow, modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(tmp, fontFamily = BodyFontFamily, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, color = Color.White)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun TvRemoteScreen(haptics: HapticEngine, onClose: () -> Unit) {
    val view = LocalView.current
    var lastAction by remember { mutableStateOf("Ready") }

    UtilityAppScaffold("Remote", listOf(Color(0xFF0E1117), Color(0xFF1E222B)), onClose) {
        Column(
            modifier = Modifier.fillMaxSize().padding(28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(220.dp)
                    .liquidGlassSurface(CircleShape, darkGlass = true, opacity = 0.34f, specularShine = 0.7f),
                contentAlignment = Alignment.Center
            ) {
                IconButton(onClick = { haptics.tapTick(view); lastAction = "Up" }, modifier = Modifier.align(Alignment.TopCenter).padding(top = 10.dp)) {
                    Icon(Icons.Rounded.KeyboardArrowUp, contentDescription = "Up", tint = Color.White, modifier = Modifier.size(32.dp))
                }
                IconButton(onClick = { haptics.tapTick(view); lastAction = "Down" }, modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 10.dp)) {
                    Icon(Icons.Rounded.KeyboardArrowDown, contentDescription = "Down", tint = Color.White, modifier = Modifier.size(32.dp))
                }
                IconButton(onClick = { haptics.tapTick(view); lastAction = "Left" }, modifier = Modifier.align(Alignment.CenterStart).padding(start = 10.dp)) {
                    Icon(Icons.Rounded.KeyboardArrowLeft, contentDescription = "Left", tint = Color.White, modifier = Modifier.size(32.dp))
                }
                IconButton(onClick = { haptics.tapTick(view); lastAction = "Right" }, modifier = Modifier.align(Alignment.CenterEnd).padding(end = 10.dp)) {
                    Icon(Icons.Rounded.KeyboardArrowRight, contentDescription = "Right", tint = Color.White, modifier = Modifier.size(32.dp))
                }
                Box(
                    modifier = Modifier
                        .size(76.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.16f))
                        .clickable { haptics.springPop(view); lastAction = "Select" },
                    contentAlignment = Alignment.Center
                ) {
                    Text("OK", fontFamily = DisplayFontFamily, fontWeight = FontWeight.Bold, color = Color.White)
                }
            }
            Spacer(modifier = Modifier.height(24.dp))
            Text("Command: $lastAction", fontFamily = BodyFontFamily, fontSize = 14.sp, color = Color.White.copy(alpha = 0.72f))
        }
    }
}

@Composable
fun QuickAppInfoScreen(
    appId: AppId,
    onSystemLaunch: (() -> Unit)?,
    onClose: () -> Unit
) {
    val app = AppCatalog.allApps[appId]
    UtilityAppScaffold(app?.label ?: "App", listOf(Color(0xFF10151F), Color(0xFF1D2738)), onClose) {
        Column(
            modifier = Modifier.fillMaxSize().padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            SquircleAppIcon(appId = appId, size = 88.dp, cornerFactor = 0.24f)
            Spacer(modifier = Modifier.height(18.dp))
            Text(app?.label.orEmpty(), fontFamily = DisplayFontFamily, fontWeight = FontWeight.Bold, fontSize = 26.sp, color = Color.White)
            Spacer(modifier = Modifier.height(6.dp))
            Text(app?.subtitle.orEmpty(), fontFamily = BodyFontFamily, fontSize = 14.sp, color = Color.White.copy(alpha = 0.75f))
            if (onSystemLaunch != null) {
                Spacer(modifier = Modifier.height(24.dp))
                Row(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(SystemBlue)
                        .clickable { onSystemLaunch() }
                        .padding(horizontal = 22.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Rounded.OpenInNew, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Open System App", fontFamily = BodyFontFamily, fontWeight = FontWeight.SemiBold, color = Color.White)
                }
            }
        }
    }
}
