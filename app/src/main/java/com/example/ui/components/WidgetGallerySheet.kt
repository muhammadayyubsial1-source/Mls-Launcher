package com.example.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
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
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.WbCloudy
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.HapticEngine
import com.example.core.WaterSpringConfig
import com.example.model.HomeWidgetType
import com.example.model.LauncherSettings
import com.example.ui.theme.BodyFontFamily
import com.example.ui.theme.DisplayFontFamily
import com.example.ui.theme.SystemBlue
import com.example.ui.theme.SystemCyan
import com.example.ui.theme.SystemGreen
import com.example.ui.theme.SystemOrange

/**
 * iOS 27 Liquid Glass "Add Widget" Gallery Sheet.
 * Lets the user customize both top 2x2 Home Screen widget slots live with water-spring
 * transitions and real-time haptic feedback, persisted automatically to DataStore.
 */
@Composable
fun WidgetGallerySheet(
    visible: Boolean,
    settings: LauncherSettings,
    springConfig: WaterSpringConfig,
    haptics: HapticEngine,
    onSelectWidget: (slot: Int, widget: HomeWidgetType) -> Unit,
    onDismiss: () -> Unit
) {
    val view = LocalView.current
    var selectedSlot by remember { mutableIntStateOf(0) } // 0 = Top Left, 1 = Top Right

    BackHandler(enabled = visible) {
        haptics.folderClose(view)
        onDismiss()
    }

    AnimatedVisibility(
        visible = visible,
        enter = fadeIn() + slideInVertically(initialOffsetY = { it / 2 }, animationSpec = springConfig.offsetSpec()),
        exit = fadeOut() + slideOutVertically(targetOffsetY = { it / 2 }, animationSpec = springConfig.offsetSpec())
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.56f))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null
                ) {
                    haptics.folderClose(view)
                    onDismiss()
                }
                .testTag("widget_gallery_sheet"),
            contentAlignment = Alignment.BottomCenter
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .windowInsetsPadding(WindowInsets.statusBars)
                    .padding(top = 60.dp)
                    .liquidGlassSurface(
                        shape = RoundedCornerShape(topStart = 34.dp, topEnd = 34.dp),
                        darkGlass = true,
                        opacity = 0.88f,
                        specularShine = 0.85f,
                        tintColor = Color(0xFF0E1B2B),
                        borderWidth = 1.dp
                    )
                    .navigationBarsPadding()
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) { /* consume */ }
                    .padding(horizontal = 20.dp, vertical = 16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Add Widget",
                            fontFamily = DisplayFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 22.sp,
                            color = Color.White
                        )
                        Text(
                            text = "Tap any widget to place on your Home Screen",
                            fontFamily = BodyFontFamily,
                            fontSize = 12.sp,
                            color = SystemCyan
                        )
                    }
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.14f))
                            .clickable {
                                haptics.folderClose(view)
                                onDismiss()
                            }
                            .testTag("widget_gallery_close"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close Widget Gallery", tint = Color.White)
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Slot selector pills
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    listOf(
                        0 to "Left Slot (${settings.topLeftWidget.label})",
                        1 to "Right Slot (${settings.topRightWidget.label})"
                    ).forEach { (slotIdx, text) ->
                        val active = selectedSlot == slotIdx
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(46.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(if (active) SystemBlue else Color.White.copy(alpha = 0.10f))
                                .clickable {
                                    selectedSlot = slotIdx
                                    haptics.tapTick(view)
                                }
                                .testTag("widget_slot_$slotIdx"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = text,
                                fontFamily = BodyFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 12.sp,
                                color = Color.White,
                                maxLines = 1
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                val currentWidgetInSlot = if (selectedSlot == 0) settings.topLeftWidget else settings.topRightWidget

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    HomeWidgetType.entries.forEach { widget ->
                        val isSelected = widget == currentWidgetInSlot
                        val (icon, tint) = when (widget) {
                            HomeWidgetType.WEATHER -> Icons.Rounded.WbCloudy to SystemCyan
                            HomeWidgetType.FIND_MY -> Icons.Rounded.Map to SystemGreen
                            HomeWidgetType.BATTERY -> Icons.Rounded.BatteryChargingFull to SystemGreen
                            HomeWidgetType.CLOCK -> Icons.Rounded.Schedule to SystemOrange
                            HomeWidgetType.FOCUS_NOTES -> Icons.Rounded.NightsStay to Color(0xFFA78BFA)
                            HomeWidgetType.MORPH_3D -> Icons.Rounded.AutoAwesome to SystemCyan
                        }
                        val interaction = remember { MutableInteractionSource() }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .waterSpringPress(interaction, springConfig, 0.96f)
                                .clip(RoundedCornerShape(22.dp))
                                .background(
                                    if (isSelected) tint.copy(alpha = 0.22f)
                                    else Color.White.copy(alpha = 0.08f)
                                )
                                .border(
                                    width = if (isSelected) 1.4.dp else 0.8.dp,
                                    color = if (isSelected) tint else Color.White.copy(alpha = 0.14f),
                                    shape = RoundedCornerShape(22.dp)
                                )
                                .clickable(interactionSource = interaction, indication = null) {
                                    haptics.toggleOn(view)
                                    onSelectWidget(selectedSlot, widget)
                                }
                                .padding(horizontal = 14.dp, vertical = 14.dp)
                                .testTag("gallery_widget_${widget.name.lowercase()}"),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(Brush.linearGradient(listOf(tint.copy(alpha = 0.38f), tint.copy(alpha = 0.14f)))),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(22.dp))
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text(
                                        text = widget.label,
                                        fontFamily = DisplayFontFamily,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 15.sp,
                                        color = Color.White
                                    )
                                    Text(
                                        text = widget.subtitle,
                                        fontFamily = BodyFontFamily,
                                        fontSize = 12.sp,
                                        color = Color.White.copy(alpha = 0.72f)
                                    )
                                }
                            }
                            if (isSelected) {
                                Icon(Icons.Rounded.CheckCircle, contentDescription = "Active", tint = tint, modifier = Modifier.size(22.dp))
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                }
            }
        }
    }
}
