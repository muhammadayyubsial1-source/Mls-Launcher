package com.example.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.WbCloudy
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.WaterSpringConfig
import com.example.ui.theme.BodyFontFamily
import com.example.ui.theme.DisplayFontFamily
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.SystemBlue
import com.example.ui.theme.SystemCyan
import com.example.ui.theme.SystemGreen
import com.example.ui.theme.SystemMint
import com.example.ui.theme.SystemOrange
import com.example.ui.theme.SystemPink
import com.example.ui.theme.SystemRed
import com.example.ui.theme.SystemYellow

@Composable
fun WeatherWidgetCard(
    city: String = "San Francisco",
    tempF: Int = 54,
    condition: String = "Partly Cloudy",
    highF: Int = 57,
    lowF: Int = 49,
    springConfig: WaterSpringConfig,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = remember { SquircleShape(0.20f) }
    val interaction = remember { MutableInteractionSource() }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
                .waterSpringPress(interaction, springConfig, 0.95f)
                .clip(shape)
                .background(
                    Brush.verticalGradient(
                        listOf(
                            Color(0xFF1A4F96),
                            Color(0xFF2E79C9),
                            Color(0xFF4D9DE0)
                        )
                    )
                )
                .border(
                    width = 0.8.dp,
                    brush = Brush.verticalGradient(
                        listOf(Color.White.copy(alpha = 0.48f), Color.White.copy(alpha = 0.12f))
                    ),
                    shape = shape
                )
                .clickable(interactionSource = interaction, indication = null, onClick = onClick)
                .testTag("widget_weather")
                .semantics { contentDescription = "Weather widget, $city $tempF degrees, $condition" }
                .padding(14.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = city,
                        fontFamily = BodyFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp,
                        color = Color.White,
                        maxLines = 1
                    )
                    Text(
                        text = "$tempF°",
                        fontFamily = DisplayFontFamily,
                        fontWeight = FontWeight.Light,
                        fontSize = 44.sp,
                        lineHeight = 46.sp,
                        color = Color.White
                    )
                }

                Column {
                    Box(modifier = Modifier.size(22.dp)) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            drawCircle(
                                color = SystemYellow,
                                radius = size.minDimension * 0.28f,
                                center = Offset(size.width * 0.62f, size.height * 0.34f)
                            )
                        }
                        Icon(
                            imageVector = Icons.Rounded.WbCloudy,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier
                                .size(17.dp)
                                .align(Alignment.BottomStart)
                        )
                    }
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = condition,
                        fontFamily = BodyFontFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = 12.sp,
                        color = Color.White
                    )
                    Text(
                        text = "H:$highF°  L:$lowF°",
                        fontFamily = BodyFontFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = 11.5.sp,
                        color = Color.White.copy(alpha = 0.88f)
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(5.dp))
        Text(
            text = "Weather",
            fontFamily = BodyFontFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 11.5.sp,
            color = Color.White
        )
    }
}

@Composable
fun LocationMapWidgetCard(
    street: String = "Channel St",
    city: String = "San Francisco, CA",
    springConfig: WaterSpringConfig,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = remember { SquircleShape(0.20f) }
    val interaction = remember { MutableInteractionSource() }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
                .waterSpringPress(interaction, springConfig, 0.95f)
                .clip(shape)
                .background(Color(0xFFE7F5EC))
                .border(
                    width = 0.8.dp,
                    brush = Brush.verticalGradient(
                        listOf(Color.White.copy(alpha = 0.65f), Color.White.copy(alpha = 0.18f))
                    ),
                    shape = shape
                )
                .clickable(interactionSource = interaction, indication = null, onClick = onClick)
                .testTag("widget_find_my")
                .semantics { contentDescription = "Location map widget, $street $city" }
        ) {
            // Vector minimalist map matching reference photo 2
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height

                // Water channel
                val water = Path().apply {
                    moveTo(0f, h * 0.14f)
                    cubicTo(w * 0.35f, h * 0.08f, w * 0.6f, h * 0.44f, w, h * 0.25f)
                    lineTo(w, 0f)
                    lineTo(0f, 0f)
                    close()
                }
                drawPath(water, color = Color(0xFFB5E9FC))

                // Green parks
                drawRoundRect(
                    color = Color(0xFFC1EFC8),
                    topLeft = Offset(w * 0.56f, h * 0.36f),
                    size = Size(w * 0.34f, h * 0.26f),
                    cornerRadius = CornerRadius(18f, 18f)
                )
                drawRoundRect(
                    color = Color(0xFFC9F2D0),
                    topLeft = Offset(w * 0.08f, h * 0.52f),
                    size = Size(w * 0.30f, h * 0.24f),
                    cornerRadius = CornerRadius(16f, 16f)
                )

                // Soft roads
                val roadColor = Color.White.copy(alpha = 0.92f)
                drawLine(roadColor, Offset(w * 0.12f, 0f), Offset(w * 0.48f, h), strokeWidth = 10f)
                drawLine(roadColor, Offset(0f, h * 0.44f), Offset(w, h * 0.28f), strokeWidth = 9f)
                drawLine(roadColor, Offset(0f, h * 0.68f), Offset(w, h * 0.54f), strokeWidth = 8f)
                drawLine(roadColor, Offset(w * 0.64f, 0f), Offset(w * 0.92f, h), strokeWidth = 11f)
            }

            // Location ring + circular avatar pin
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 18.dp, end = 22.dp)
                    .size(56.dp),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(54.dp)
                        .clip(CircleShape)
                        .background(SystemGreen.copy(alpha = 0.22f))
                )
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(Color.White)
                        .padding(3.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(CircleShape)
                            .background(
                                Brush.verticalGradient(listOf(Color(0xFF39A0FF), Color(0xFF1C62E2)))
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "ML",
                            fontFamily = DisplayFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = Color.White
                        )
                    }
                }
            }

            // Frosted bottom info label
            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                Color.Transparent,
                                Color(0xFFF3F8F5).copy(alpha = 0.88f),
                                Color(0xFFF3F8F5).copy(alpha = 0.96f)
                            )
                        )
                    )
                    .padding(horizontal = 12.dp, vertical = 10.dp)
            ) {
                Text(
                    text = "Now",
                    fontFamily = BodyFontFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = 10.5.sp,
                    color = Color(0xFF5A6B78)
                )
                Text(
                    text = street,
                    fontFamily = BodyFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    color = Color(0xFF111A24),
                    maxLines = 1
                )
                Text(
                    text = city,
                    fontFamily = BodyFontFamily,
                    fontWeight = FontWeight.Normal,
                    fontSize = 11.sp,
                    color = Color(0xFF425264),
                    maxLines = 1
                )
            }
        }
        Spacer(modifier = Modifier.height(5.dp))
        Text(
            text = "Find My",
            fontFamily = BodyFontFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 11.5.sp,
            color = Color.White
        )
    }
}

/**
 * 4x2 Fitness / Activity Rings widget modeled directly after reference photo 1!
 */
@Composable
fun ActivityRingsWidgetCard(
    moveKcal: Int = 371,
    moveGoal: Int = 660,
    exerciseMin: Int = 18,
    exerciseGoal: Int = 30,
    standHours: Int = 8,
    standGoal: Int = 12,
    springConfig: WaterSpringConfig,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = remember { SquircleShape(0.18f) }
    val interaction = remember { MutableInteractionSource() }
    val moveSweep by animateFloatAsState(
        targetValue = (moveKcal.toFloat() / moveGoal.toFloat()).coerceIn(0.08f, 1f) * 360f,
        animationSpec = springConfig.sheetFloatSpec(),
        label = "moveRing"
    )
    val exSweep by animateFloatAsState(
        targetValue = (exerciseMin.toFloat() / exerciseGoal.toFloat()).coerceIn(0.08f, 1f) * 360f,
        animationSpec = springConfig.sheetFloatSpec(),
        label = "exRing"
    )
    val standSweep by animateFloatAsState(
        targetValue = (standHours.toFloat() / standGoal.toFloat()).coerceIn(0.08f, 1f) * 360f,
        animationSpec = springConfig.sheetFloatSpec(),
        label = "standRing"
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(148.dp)
            .waterSpringPress(interaction, springConfig, 0.97f)
            .clip(shape)
            .background(
                Brush.linearGradient(
                    listOf(
                        Color(0xD8111318),
                        Color(0xE60B0D12)
                    )
                )
            )
            .border(
                width = 0.8.dp,
                color = Color.White.copy(alpha = 0.16f),
                shape = shape
            )
            .clickable(interactionSource = interaction, indication = null, onClick = onClick)
            .testTag("widget_activity")
            .semantics { contentDescription = "Activity rings widget, Move $moveKcal kcal" }
            .padding(horizontal = 16.dp, vertical = 14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxSize(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier
                    .weight(0.42f)
                    .fillMaxHeight(),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Canvas(modifier = Modifier.size(56.dp)) {
                    val stroke = 7.dp.toPx()
                    val r1 = size.minDimension / 2f - stroke / 2f
                    val r2 = r1 - stroke - 2.dp.toPx()
                    val r3 = r2 - stroke - 2.dp.toPx()
                    val c = center

                    drawCircle(color = SystemPink.copy(alpha = 0.22f), radius = r1, style = Stroke(stroke))
                    drawArc(
                        color = SystemPink,
                        startAngle = -90f,
                        sweepAngle = moveSweep,
                        useCenter = false,
                        topLeft = Offset(c.x - r1, c.y - r1),
                        size = Size(r1 * 2f, r1 * 2f),
                        style = Stroke(stroke, cap = StrokeCap.Round)
                    )

                    drawCircle(color = SystemMint.copy(alpha = 0.22f), radius = r2, style = Stroke(stroke))
                    drawArc(
                        color = SystemMint,
                        startAngle = -90f,
                        sweepAngle = exSweep,
                        useCenter = false,
                        topLeft = Offset(c.x - r2, c.y - r2),
                        size = Size(r2 * 2f, r2 * 2f),
                        style = Stroke(stroke, cap = StrokeCap.Round)
                    )

                    drawCircle(color = SystemCyan.copy(alpha = 0.22f), radius = r3, style = Stroke(stroke))
                    drawArc(
                        color = SystemCyan,
                        startAngle = -90f,
                        sweepAngle = standSweep,
                        useCenter = false,
                        topLeft = Offset(c.x - r3, c.y - r3),
                        size = Size(r3 * 2f, r3 * 2f),
                        style = Stroke(stroke, cap = StrokeCap.Round)
                    )
                }

                Column {
                    Text(
                        text = "$moveKcal/$moveGoal KCAL",
                        fontFamily = MonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.5.sp,
                        color = SystemPink
                    )
                    Text(
                        text = "$exerciseMin/$exerciseGoal MIN",
                        fontFamily = MonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.5.sp,
                        color = SystemMint
                    )
                    Text(
                        text = "$standHours/$standGoal HRS",
                        fontFamily = MonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.5.sp,
                        color = SystemCyan
                    )
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(
                modifier = Modifier
                    .weight(0.58f)
                    .fillMaxHeight(),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                ActivityBarRow("MOVE", SystemPink, listOf(0.2f, 0.5f, 0.3f, 0.9f, 0.65f, 0.8f, 0.45f, 0.95f, 0.6f, 0.35f, 0.7f, 0.4f))
                ActivityBarRow("EXERCISE", SystemMint, listOf(0.15f, 0.1f, 0.6f, 0.85f, 0.2f, 0.7f, 0.3f, 0.4f, 0.1f, 0.6f, 0.25f, 0.15f))
                ActivityBarRow("STAND", SystemCyan, listOf(0.8f, 0.8f, 0.3f, 0.8f, 0.8f, 0.8f, 0.3f, 0.8f, 0.8f, 0.8f, 0.3f, 0.3f))
            }
        }
    }
}

@Composable
private fun ActivityBarRow(
    label: String,
    accent: Color,
    values: List<Float>
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = label,
            fontFamily = BodyFontFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 9.5.sp,
            color = Color.White.copy(alpha = 0.72f),
            letterSpacing = 0.5.sp
        )
        Spacer(modifier = Modifier.height(3.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(20.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.Bottom
        ) {
            values.forEach { v ->
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(v.coerceIn(0.14f, 1f))
                        .clip(CircleShape)
                        .background(if (v > 0.35f) accent else accent.copy(alpha = 0.32f))
                )
            }
        }
    }
}
