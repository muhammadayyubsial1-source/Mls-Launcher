package com.example.ui.apps

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.HapticEngine
import com.example.core.WaterSpringConfig
import com.example.ui.components.liquidGlassSurface
import com.example.ui.components.waterSpringPress
import com.example.ui.theme.DisplayFontFamily
import com.example.ui.theme.SystemOrange
import java.text.DecimalFormat

@Composable
fun GlassCalculatorScreen(
    springConfig: WaterSpringConfig,
    haptics: HapticEngine,
    onClose: () -> Unit
) {
    val view = LocalView.current
    var display by remember { mutableStateOf("0") }
    var operand by remember { mutableStateOf<Double?>(null) }
    var pendingOp by remember { mutableStateOf<String?>(null) }
    var resetOnNextDigit by remember { mutableStateOf(false) }

    BackHandler(onBack = onClose)

    val fmt = remember { DecimalFormat("#.########") }

    fun formatValue(v: Double): String = if (v.isNaN() || v.isInfinite()) "Error" else fmt.format(v)

    fun compute(a: Double, b: Double, op: String): Double = when (op) {
        "+" -> a + b
        "−" -> a - b
        "×" -> a * b
        "÷" -> if (b == 0.0) Double.NaN else a / b
        else -> b
    }

    fun onKey(key: String) {
        when (key) {
            "AC" -> {
                haptics.toggleOff(view)
                display = "0"
                operand = null
                pendingOp = null
                resetOnNextDigit = false
            }
            "±" -> {
                haptics.tapTick(view)
                val v = display.toDoubleOrNull() ?: return
                display = formatValue(-v)
            }
            "%" -> {
                haptics.tapTick(view)
                val v = display.toDoubleOrNull() ?: return
                display = formatValue(v / 100.0)
            }
            "+", "−", "×", "÷" -> {
                haptics.springPop(view)
                val current = display.toDoubleOrNull() ?: 0.0
                operand = if (operand != null && pendingOp != null && !resetOnNextDigit) {
                    compute(operand!!, current, pendingOp!!)
                } else {
                    current
                }
                display = formatValue(operand!!)
                pendingOp = key
                resetOnNextDigit = true
            }
            "=" -> {
                haptics.successChime(view)
                val current = display.toDoubleOrNull() ?: return
                if (operand != null && pendingOp != null) {
                    val result = compute(operand!!, current, pendingOp!!)
                    display = formatValue(result)
                    operand = null
                    pendingOp = null
                    resetOnNextDigit = true
                }
            }
            "." -> {
                haptics.tapTick(view)
                if (resetOnNextDigit) {
                    display = "0."
                    resetOnNextDigit = false
                } else if (!display.contains(".")) {
                    display += "."
                }
            }
            else -> {
                haptics.tapTick(view)
                display = if (display == "0" || resetOnNextDigit || display == "Error") {
                    resetOnNextDigit = false
                    key
                } else {
                    if (display.length < 12) display + key else display
                }
            }
        }
    }

    val rows = listOf(
        listOf("AC", "±", "%", "÷"),
        listOf("7", "8", "9", "×"),
        listOf("4", "5", "6", "−"),
        listOf("1", "2", "3", "+"),
        listOf("0", ".", "=")
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(listOf(Color(0xFF0A0D12), Color(0xFF141820)))
            )
            .testTag("calculator_screen")
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.statusBars)
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onClose, modifier = Modifier.testTag("calc_back_btn")) {
                    Icon(
                        Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Back to Home",
                        tint = Color.White
                    )
                }
                Text(
                    text = "Calculator",
                    fontFamily = DisplayFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 18.sp,
                    color = Color.White.copy(alpha = 0.85f)
                )
            }

            Column(modifier = Modifier.fillMaxWidth()) {
                if (pendingOp != null && operand != null) {
                    Text(
                        text = "${formatValue(operand!!)} $pendingOp",
                        fontFamily = DisplayFontFamily,
                        fontSize = 22.sp,
                        color = Color.White.copy(alpha = 0.45f),
                        textAlign = TextAlign.End,
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp)
                    )
                }
                Text(
                    text = display,
                    fontFamily = DisplayFontFamily,
                    fontWeight = FontWeight.Light,
                    fontSize = if (display.length > 8) 52.sp else 72.sp,
                    color = Color.White,
                    textAlign = TextAlign.End,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 16.dp)
                )

                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    rows.forEach { row ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            row.forEach { key ->
                                val isWide = key == "0"
                                val isOp = key in listOf("÷", "×", "−", "+", "=")
                                val isFn = key in listOf("AC", "±", "%")
                                val interaction = remember { MutableInteractionSource() }
                                val bgColor = when {
                                    isOp && pendingOp == key -> Color.White
                                    isOp -> SystemOrange
                                    isFn -> Color(0xFF9EA5B1)
                                    else -> Color(0xFF2B303A)
                                }
                                val fgColor = when {
                                    isOp && pendingOp == key -> SystemOrange
                                    isFn -> Color(0xFF0E1117)
                                    else -> Color.White
                                }
                                Box(
                                    modifier = Modifier
                                        .weight(if (isWide) 2.1f else 1f)
                                        .height(74.dp)
                                        .waterSpringPress(interaction, springConfig, 0.90f)
                                        .liquidGlassSurface(
                                            shape = CircleShape,
                                            darkGlass = !isFn && !isOp,
                                            opacity = if (isOp || isFn) 0.90f else 0.72f,
                                            specularShine = 0.55f,
                                            tintColor = bgColor,
                                            borderWidth = 0.8.dp
                                        )
                                        .clickable(interactionSource = interaction, indication = null) {
                                            onKey(key)
                                        }
                                        .testTag("calc_key_$key"),
                                    contentAlignment = if (isWide) Alignment.CenterStart else Alignment.Center
                                ) {
                                    Text(
                                        text = key,
                                        fontFamily = DisplayFontFamily,
                                        fontWeight = if (isOp || isFn) FontWeight.SemiBold else FontWeight.Normal,
                                        fontSize = 28.sp,
                                        color = fgColor,
                                        modifier = if (isWide) Modifier.padding(start = 28.dp) else Modifier
                                    )
                                }
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
            }
        }
    }
}
