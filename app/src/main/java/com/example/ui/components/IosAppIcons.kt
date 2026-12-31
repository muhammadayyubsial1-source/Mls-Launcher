package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.ChatBubble
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Mail
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material.icons.rounded.RocketLaunch
import androidx.compose.material.icons.rounded.SettingsRemote
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.AppId
import com.example.model.FolderData
import com.example.ui.theme.BodyFontFamily
import com.example.ui.theme.DisplayFontFamily
import java.util.Calendar

@Composable
fun SquircleAppIcon(
    appId: AppId,
    size: Dp,
    cornerFactor: Float = 0.24f,
    badgeCount: Int = 0,
    showBadge: Boolean = true,
    darkTint: Boolean = false,
    modifier: Modifier = Modifier
) {
    val shape = remember(cornerFactor) { SquircleShape(cornerFactor) }
    val scale = size.value / 60f

    Box(modifier = modifier.size(size)) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .shadow(
                    elevation = (4f * scale).coerceAtLeast(1.5f).dp,
                    shape = shape,
                    ambientColor = Color.Black.copy(alpha = 0.26f),
                    spotColor = Color.Black.copy(alpha = 0.30f)
                )
                .clip(shape)
                .border(
                    width = 0.55.dp,
                    brush = Brush.verticalGradient(
                        listOf(
                            Color.White.copy(alpha = 0.42f),
                            Color.White.copy(alpha = 0.08f)
                        )
                    ),
                    shape = shape
                ),
            contentAlignment = Alignment.Center
        ) {
            when (appId) {
                AppId.PHONE -> SolidGradientIcon(
                    colors = listOf(Color(0xFF5EE875), Color(0xFF28B946)),
                    icon = Icons.Rounded.Call,
                    iconTint = Color.White,
                    iconScale = scale
                )
                AppId.MESSAGES -> SolidGradientIcon(
                    colors = listOf(Color(0xFF5EEA77), Color(0xFF24B545)),
                    icon = Icons.Rounded.ChatBubble,
                    iconTint = Color.White,
                    iconScale = scale
                )
                AppId.FACETIME -> SolidGradientIcon(
                    colors = listOf(Color(0xFF60E874), Color(0xFF2AB84A)),
                    icon = Icons.Rounded.Videocam,
                    iconTint = Color.White,
                    iconScale = scale
                )
                AppId.MAIL -> SolidGradientIcon(
                    colors = listOf(Color(0xFF51C2FF), Color(0xFF0F6EF0)),
                    icon = Icons.Rounded.Mail,
                    iconTint = Color.White,
                    iconScale = scale
                )
                AppId.MUSIC -> SolidGradientIcon(
                    colors = listOf(Color(0xFFFF6B7A), Color(0xFFFA233B)),
                    icon = Icons.Rounded.MusicNote,
                    iconTint = Color.White,
                    iconScale = scale
                )
                AppId.GAMES -> SolidGradientIcon(
                    colors = listOf(Color(0xFFFF6B57), Color(0xFFE02B2B)),
                    icon = Icons.Rounded.RocketLaunch,
                    iconTint = Color.White,
                    iconScale = scale
                )
                AppId.HEALTH -> Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.White)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Favorite,
                        contentDescription = null,
                        tint = Color(0xFFFF2D55),
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(top = (9f * scale).dp, end = (9f * scale).dp)
                            .size((24f * scale).dp)
                    )
                }
                AppId.COPILOT -> Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.linearGradient(
                                listOf(Color(0xFF1A2A6C), Color(0xFF4B6CB7), Color(0xFF25C2E3), Color(0xFFA855F7))
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size((30f * scale).dp)
                    )
                }
                AppId.FOCUS_TIMER -> SolidGradientIcon(
                    colors = listOf(Color(0xFF7B78FF), Color(0xFF4536C8)),
                    icon = Icons.Rounded.NightsStay,
                    iconTint = Color.White,
                    iconScale = scale
                )
                AppId.REMOTE -> SolidGradientIcon(
                    colors = listOf(Color(0xFF49505C), Color(0xFF1C1F26)),
                    icon = Icons.Rounded.SettingsRemote,
                    iconTint = Color.White,
                    iconScale = scale
                )
                AppId.SYSTEM_ENGINE -> SolidGradientIcon(
                    colors = listOf(Color(0xFF0A84FF), Color(0xFF0E2A47)),
                    icon = Icons.Rounded.AutoAwesome,
                    iconTint = Color(0xFF64D2FF),
                    iconScale = scale
                )
                AppId.MORPH_LAB -> SolidGradientIcon(
                    colors = listOf(Color(0xFF00E5FF), Color(0xFF4F46E5)),
                    icon = Icons.Rounded.AutoAwesome,
                    iconTint = Color.White,
                    iconScale = scale
                )
                AppId.CALENDAR -> LiveCalendarIcon(scale)
                AppId.CLOCK -> LiveClockIcon(scale)
                AppId.PHOTOS -> PhotosPinwheelIcon()
                AppId.CAMERA -> CameraLensIcon()
                AppId.BROWSER -> SafariCompassIcon()
                AppId.NOTES -> NotesIcon(scale)
                AppId.REMINDERS -> RemindersIcon(scale)
                AppId.NEWS -> NewsIcon(scale)
                AppId.TV -> TvIcon(scale)
                AppId.APP_STORE -> AppStoreIcon()
                AppId.MAPS -> MapsMiniIcon()
                AppId.WALLET -> WalletIcon()
                AppId.SETTINGS -> SettingsGearIcon()
                // Utilities icons modeled faithfully after reference photo 4
                AppId.VOICE_MEMOS -> VoiceMemosIcon()
                AppId.COMPASS -> CompassDialIcon(scale)
                AppId.MEASURE -> MeasureRulerIcon()
                AppId.MAGNIFIER -> MagnifierLensIcon()
                AppId.CALCULATOR -> CalculatorIcon()
                AppId.SHORTCUTS -> ShortcutsIcon()
                AppId.PASSWORDS -> PasswordsKeysIcon()
                AppId.FILES -> FilesFolderIcon()
                AppId.WEATHER -> WeatherMiniIcon()
            }

            // Subtle dark glass overlay when dark mode icon tint is toggled
            if (darkTint) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.20f))
                )
            }
        }

        if (showBadge && badgeCount > 0) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .offset(x = (5f * scale).dp, y = (-4f * scale).dp)
                    .height((20f * scale).coerceAtLeast(16f).dp)
                    .clip(CircleShape)
                    .background(Color(0xFFFF3B30))
                    .padding(horizontal = if (badgeCount >= 10) 6.dp else 5.5.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = if (badgeCount > 99) "99+" else badgeCount.toString(),
                    fontFamily = BodyFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = (11f * scale).coerceAtLeast(9f).sp,
                    color = Color.White,
                    lineHeight = 12.sp
                )
            }
        }
    }
}

@Composable
fun FolderMiniPreviewIcon(
    folder: FolderData,
    size: Dp,
    cornerFactor: Float,
    darkGlass: Boolean,
    glassOpacity: Float,
    specularShine: Float,
    modifier: Modifier = Modifier
) {
    val shape = remember(cornerFactor) { SquircleShape(cornerFactor) }
    val innerApps = remember(folder.apps) { folder.apps.take(9) }
    val cellSize = size * 0.23f

    Box(
        modifier = modifier
            .size(size)
            .liquidGlassSurface(
                shape = shape,
                darkGlass = darkGlass,
                opacity = (glassOpacity + 0.08f).coerceIn(0.18f, 0.56f),
                specularShine = specularShine,
                borderWidth = 0.9.dp,
                elevation = 4.dp
            )
            .padding(size * 0.11f),
        contentAlignment = Alignment.Center
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(size * 0.055f)) {
            for (r in 0..2) {
                Row(horizontalArrangement = Arrangement.spacedBy(size * 0.055f)) {
                    for (c in 0..2) {
                        val idx = r * 3 + c
                        val appId = innerApps.getOrNull(idx)
                        if (appId != null) {
                            SquircleAppIcon(
                                appId = appId,
                                size = cellSize,
                                cornerFactor = cornerFactor,
                                showBadge = false
                            )
                        } else {
                            Box(modifier = Modifier.size(cellSize))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SolidGradientIcon(
    colors: List<Color>,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    iconTint: Color,
    iconScale: Float
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(colors)),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = iconTint,
            modifier = Modifier.size((32f * iconScale).dp)
        )
    }
}

@Composable
private fun LiveCalendarIcon(scale: Float) {
    val cal = remember { Calendar.getInstance() }
    val dayOfWeek = remember {
        when (cal.get(Calendar.DAY_OF_WEEK)) {
            Calendar.SUNDAY -> "Sun"
            Calendar.MONDAY -> "Mon"
            Calendar.TUESDAY -> "Tue"
            Calendar.WEDNESDAY -> "Wed"
            Calendar.THURSDAY -> "Thu"
            Calendar.FRIDAY -> "Fri"
            else -> "Sat"
        }
    }
    val dayOfMonth = remember { cal.get(Calendar.DAY_OF_MONTH).toString() }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = dayOfWeek,
            fontFamily = BodyFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = (11f * scale).coerceAtLeast(6f).sp,
            color = Color(0xFFFF3B30),
            lineHeight = (12f * scale).coerceAtLeast(7f).sp
        )
        Text(
            text = dayOfMonth,
            fontFamily = DisplayFontFamily,
            fontWeight = FontWeight.Light,
            fontSize = (28f * scale).coerceAtLeast(11f).sp,
            color = Color(0xFF14171D),
            lineHeight = (29f * scale).coerceAtLeast(12f).sp
        )
    }
}

@Composable
private fun LiveClockIcon(scale: Float) {
    val cal = remember { Calendar.getInstance() }
    val hour = cal.get(Calendar.HOUR)
    val minute = cal.get(Calendar.MINUTE)
    val hourAngle = (hour + minute / 60f) * 30f
    val minAngle = minute * 6f

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF14161B)),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize().padding((4f * scale).dp)) {
            val r = size.minDimension / 2f
            drawCircle(color = Color.White, radius = r)
            for (i in 0 until 12) {
                rotate(degrees = i * 30f, pivot = center) {
                    drawLine(
                        color = Color(0xFF20242B),
                        start = Offset(center.x, center.y - r * 0.88f),
                        end = Offset(center.x, center.y - r * 0.72f),
                        strokeWidth = (1.6f * scale).coerceAtLeast(0.8f).dp.toPx(),
                        cap = StrokeCap.Round
                    )
                }
            }
            rotate(degrees = hourAngle, pivot = center) {
                drawLine(
                    color = Color(0xFF111419),
                    start = center,
                    end = Offset(center.x, center.y - r * 0.48f),
                    strokeWidth = (2.4f * scale).coerceAtLeast(1f).dp.toPx(),
                    cap = StrokeCap.Round
                )
            }
            rotate(degrees = minAngle, pivot = center) {
                drawLine(
                    color = Color(0xFF111419),
                    start = center,
                    end = Offset(center.x, center.y - r * 0.72f),
                    strokeWidth = (1.8f * scale).coerceAtLeast(0.9f).dp.toPx(),
                    cap = StrokeCap.Round
                )
            }
            drawCircle(color = Color(0xFFFF9500), radius = (2.2f * scale).coerceAtLeast(1f).dp.toPx())
        }
    }
}

@Composable
private fun PhotosPinwheelIcon() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val petalColors = listOf(
                Color(0xFFFF9500), Color(0xFFFFCC00), Color(0xFF7ED321),
                Color(0xFF34C759), Color(0xFF00C7BE), Color(0xFF007AFF),
                Color(0xFFAF52DE), Color(0xFFFF2D55)
            )
            val rx = size.width * 0.145f
            val ry = size.height * 0.245f
            petalColors.forEachIndexed { idx, col ->
                rotate(degrees = idx * 45f, pivot = center) {
                    drawOval(
                        color = col.copy(alpha = 0.82f),
                        topLeft = Offset(center.x - rx, center.y - ry * 1.48f),
                        size = Size(rx * 2f, ry * 1.62f)
                    )
                }
            }
        }
    }
}

@Composable
private fun SafariCompassIcon() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        Canvas(modifier = Modifier.fillMaxSize().padding(3.dp)) {
            val r = size.minDimension / 2f
            drawCircle(
                brush = Brush.verticalGradient(listOf(Color(0xFF42C4FF), Color(0xFF0A67F2))),
                radius = r
            )
            for (i in 0 until 24) {
                rotate(degrees = i * 15f, pivot = center) {
                    val tickLen = if (i % 2 == 0) r * 0.16f else r * 0.09f
                    drawLine(
                        color = Color.White.copy(alpha = 0.88f),
                        start = Offset(center.x, center.y - r * 0.90f),
                        end = Offset(center.x, center.y - r * 0.90f + tickLen),
                        strokeWidth = 1.dp.toPx()
                    )
                }
            }
            rotate(degrees = 42f, pivot = center) {
                val redNeedle = Path().apply {
                    moveTo(center.x, center.y - r * 0.72f)
                    lineTo(center.x - r * 0.14f, center.y)
                    lineTo(center.x + r * 0.14f, center.y)
                    close()
                }
                val whiteNeedle = Path().apply {
                    moveTo(center.x, center.y + r * 0.72f)
                    lineTo(center.x - r * 0.14f, center.y)
                    lineTo(center.x + r * 0.14f, center.y)
                    close()
                }
                drawPath(redNeedle, Color(0xFFFF3B30))
                drawPath(whiteNeedle, Color.White)
            }
        }
    }
}

@Composable
private fun CameraLensIcon() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color(0xFFE7E9EE), Color(0xFFB7BDC7))))
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            drawRoundRect(
                color = Color(0xFF3A3F47),
                topLeft = Offset(w * 0.12f, h * 0.24f),
                size = Size(w * 0.76f, h * 0.56f),
                cornerRadius = CornerRadius(w * 0.10f, w * 0.10f)
            )
            drawRoundRect(
                color = Color(0xFF525862),
                topLeft = Offset(w * 0.34f, h * 0.16f),
                size = Size(w * 0.32f, h * 0.12f),
                cornerRadius = CornerRadius(w * 0.05f, w * 0.05f)
            )
            drawCircle(color = Color(0xFF141820), radius = w * 0.22f, center = Offset(w * 0.5f, h * 0.52f))
            drawCircle(color = Color(0xFF233A63), radius = w * 0.16f, center = Offset(w * 0.5f, h * 0.52f))
            drawCircle(color = Color(0xFF0A111F), radius = w * 0.10f, center = Offset(w * 0.5f, h * 0.52f))
            drawCircle(color = Color(0xFF7CD4FF).copy(alpha = 0.75f), radius = w * 0.045f, center = Offset(w * 0.45f, h * 0.46f))
            drawCircle(color = Color(0xFFFFB800), radius = w * 0.035f, center = Offset(w * 0.74f, h * 0.33f))
        }
    }
}

@Composable
private fun NotesIcon(scale: Float) {
    Column(modifier = Modifier.fillMaxSize().background(Color.White)) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height((16f * scale).dp)
                .background(Brush.verticalGradient(listOf(Color(0xFFFFDC55), Color(0xFFF6BE23))))
        )
        Box(modifier = Modifier.fillMaxSize()) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                for (i in 1..3) {
                    val y = size.height * (i * 0.25f)
                    drawLine(
                        color = Color(0xFFE1E4EA),
                        start = Offset(0f, y),
                        end = Offset(size.width, y),
                        strokeWidth = 1.dp.toPx()
                    )
                }
            }
        }
    }
}

@Composable
private fun RemindersIcon(scale: Float) {
    Box(modifier = Modifier.fillMaxSize().background(Color.White)) {
        Canvas(modifier = Modifier.fillMaxSize().padding((10f * scale).dp)) {
            val colors = listOf(Color(0xFF0A84FF), Color(0xFFFF3B30), Color(0xFFFF9500))
            colors.forEachIndexed { idx, col ->
                val y = size.height * (0.20f + idx * 0.30f)
                drawCircle(color = col, radius = size.minDimension * 0.095f, center = Offset(size.width * 0.14f, y))
                drawLine(
                    color = Color(0xFFD5D9E2),
                    start = Offset(size.width * 0.32f, y),
                    end = Offset(size.width * 0.94f, y),
                    strokeWidth = (2.2f * scale).coerceAtLeast(1f).dp.toPx(),
                    cap = StrokeCap.Round
                )
            }
        }
    }
}

@Composable
private fun NewsIcon(scale: Float) {
    Box(
        modifier = Modifier.fillMaxSize().background(Color.White),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "N",
            fontFamily = DisplayFontFamily,
            fontWeight = FontWeight.Black,
            fontSize = (36f * scale).coerceAtLeast(12f).sp,
            color = Color(0xFFFA2D48)
        )
    }
}

@Composable
private fun TvIcon(scale: Float) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color(0xFF282B32), Color(0xFF0B0C0F)))),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "tv",
            fontFamily = DisplayFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = (24f * scale).coerceAtLeast(9f).sp,
            color = Color.White,
            letterSpacing = (-1).sp
        )
    }
}

@Composable
private fun AppStoreIcon() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color(0xFF39C1FF), Color(0xFF0A66EE))))
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val s = size.minDimension
            val stroke = Stroke(width = s * 0.085f, cap = StrokeCap.Round)
            drawLine(Color.White, Offset(s * 0.50f, s * 0.22f), Offset(s * 0.24f, s * 0.76f), stroke.width, StrokeCap.Round)
            drawLine(Color.White, Offset(s * 0.50f, s * 0.22f), Offset(s * 0.76f, s * 0.76f), stroke.width, StrokeCap.Round)
            drawLine(Color.White, Offset(s * 0.22f, s * 0.60f), Offset(s * 0.78f, s * 0.60f), stroke.width, StrokeCap.Round)
        }
    }
}

@Composable
private fun MapsMiniIcon() {
    Canvas(modifier = Modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        drawRect(color = Color(0xFFE9F0EA))
        drawRect(color = Color(0xFF7CE284), topLeft = Offset(0f, h * 0.54f), size = Size(w * 0.42f, h * 0.46f))
        drawRect(color = Color(0xFF33B5FF), topLeft = Offset(w * 0.68f, 0f), size = Size(w * 0.32f, h * 0.5f))
        drawLine(Color(0xFFFFD036), Offset(0f, h * 0.38f), Offset(w, h * 0.26f), strokeWidth = w * 0.14f)
        drawLine(Color(0xFF4285F4), Offset(w * 0.42f, 0f), Offset(w * 0.42f, h), strokeWidth = w * 0.14f)
        drawCircle(color = Color(0xFFFF3B6A), radius = w * 0.13f, center = Offset(w * 0.66f, h * 0.58f))
        drawCircle(color = Color.White, radius = w * 0.055f, center = Offset(w * 0.66f, h * 0.58f))
    }
}

@Composable
private fun WalletIcon() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF1D1E22))
            .padding(6.dp)
    ) {
        Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Box(Modifier.fillMaxWidth().weight(1f).clip(RoundedCornerShape(4.dp)).background(Color(0xFF28A7F0)))
            Box(Modifier.fillMaxWidth().weight(1f).clip(RoundedCornerShape(4.dp)).background(Color(0xFFFFC107)))
            Box(Modifier.fillMaxWidth().weight(1f).clip(RoundedCornerShape(4.dp)).background(Color(0xFF34C759)))
            Box(Modifier.fillMaxWidth().weight(1.4f).clip(RoundedCornerShape(4.dp)).background(Color(0xFFEBEBF0)))
        }
    }
}

@Composable
private fun SettingsGearIcon() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color(0xFFBDC3CD), Color(0xFF7D8591))))
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val r = size.minDimension * 0.36f
            drawCircle(color = Color(0xFF2C313A), radius = r * 1.12f)
            for (i in 0 until 12) {
                rotate(degrees = i * 30f, pivot = center) {
                    drawRoundRect(
                        color = Color(0xFFE3E7EE),
                        topLeft = Offset(center.x - r * 0.12f, center.y - r * 1.04f),
                        size = Size(r * 0.24f, r * 0.34f),
                        cornerRadius = CornerRadius(4f, 4f)
                    )
                }
            }
            drawCircle(color = Color(0xFFD5DAE2), radius = r * 0.72f, style = Stroke(width = r * 0.18f))
            drawCircle(color = Color(0xFF383E48), radius = r * 0.24f)
        }
    }
}
