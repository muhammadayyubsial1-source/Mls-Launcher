package com.example.ui.components

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.WaterSpringConfig
import com.example.model.ControlTabDestination
import com.example.ui.theme.BodyFontFamily
import com.example.ui.theme.SystemBlue

/**
 * Floating translucent Liquid Glass pill tab bar modeled directly after the user's reference photo
 * with a refracting lens capsule that slides smoothly via water-spring physics.
 */
@Composable
fun FloatingGlassTabBar(
    selected: ControlTabDestination,
    onSelect: (ControlTabDestination) -> Unit,
    darkGlass: Boolean,
    opacity: Float,
    specularShine: Float,
    springConfig: WaterSpringConfig,
    modifier: Modifier = Modifier
) {
    val destinations = ControlTabDestination.entries
    val selectedIndex = destinations.indexOf(selected).coerceAtLeast(0)

    val outerShape = CircleShape
    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .height(64.dp)
            .liquidGlassSurface(
                shape = outerShape,
                darkGlass = darkGlass,
                opacity = (opacity + 0.14f).coerceIn(0.22f, 0.72f),
                specularShine = specularShine,
                borderWidth = 1.2.dp,
                elevation = 14.dp
            )
            .padding(5.dp)
    ) {
        val segmentWidth = maxWidth / destinations.size
        val indicatorOffset by animateDpAsState(
            targetValue = segmentWidth * selectedIndex,
            animationSpec = springConfig.dpSpec(),
            label = "glassTabOffset"
        )

        // Refracting liquid-glass sliding capsule lens
        Box(
            modifier = Modifier
                .offset(x = indicatorOffset)
                .width(segmentWidth)
                .fillMaxHeight()
                .shadow(4.dp, CircleShape, ambientColor = Color.Black.copy(alpha = 0.18f))
                .clip(CircleShape)
                .background(
                    Brush.verticalGradient(
                        if (darkGlass) {
                            listOf(
                                Color.White.copy(alpha = 0.24f),
                                Color.White.copy(alpha = 0.12f)
                            )
                        } else {
                            listOf(
                                Color.White.copy(alpha = 0.78f),
                                Color.White.copy(alpha = 0.48f)
                            )
                        }
                    )
                )
                .border(
                    width = 1.dp,
                    brush = Brush.verticalGradient(
                        listOf(
                            Color.White.copy(alpha = 0.85f),
                            Color.White.copy(alpha = 0.22f)
                        )
                    ),
                    shape = CircleShape
                )
        )

        Row(modifier = Modifier.fillMaxSize()) {
            destinations.forEach { dest ->
                val isSelected = dest == selected
                val interaction = remember { MutableInteractionSource() }
                val icon: ImageVector = when (dest) {
                    ControlTabDestination.HOME -> Icons.Rounded.Home
                    ControlTabDestination.LIBRARY -> Icons.Rounded.Apps
                    ControlTabDestination.SEARCH -> Icons.Rounded.Search
                    ControlTabDestination.CONTROLS -> Icons.Rounded.Tune
                }
                val iconScale by animateFloatAsState(
                    targetValue = if (isSelected) 1.08f else 0.96f,
                    animationSpec = springConfig.tactileFloatSpec(),
                    label = "tabScale"
                )
                val tint = when {
                    isSelected && darkGlass -> Color.White
                    isSelected -> SystemBlue
                    darkGlass -> Color.White.copy(alpha = 0.74f)
                    else -> Color(0xFF1A2230).copy(alpha = 0.82f)
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clip(CircleShape)
                        .clickable(
                            interactionSource = interaction,
                            indication = null
                        ) { onSelect(dest) }
                        .testTag("glass_tab_${dest.name.lowercase()}")
                        .semantics { contentDescription = dest.label },
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                        modifier = Modifier.graphicsLayer {
                            scaleX = iconScale
                            scaleY = iconScale
                        }
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = tint,
                            modifier = Modifier.size(21.dp)
                        )
                        Spacer(modifier = Modifier.height(1.dp))
                        Text(
                            text = dest.label,
                            fontFamily = BodyFontFamily,
                            fontSize = 10.5.sp,
                            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                            color = tint,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}
