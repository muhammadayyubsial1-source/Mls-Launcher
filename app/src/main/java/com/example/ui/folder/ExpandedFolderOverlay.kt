package com.example.ui.folder

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.HapticEngine
import com.example.core.WaterSpringConfig
import com.example.model.AppCatalog
import com.example.model.AppId
import com.example.model.FolderData
import com.example.model.LauncherSettings
import com.example.ui.components.SquircleAppIcon
import com.example.ui.components.liquidGlassSurface
import com.example.ui.components.waterSpringPress
import com.example.ui.theme.BodyFontFamily
import com.example.ui.theme.DisplayFontFamily

/**
 * Expanded Liquid Glass Folder modeled faithfully after Reference Photo 4 ("Utilities"):
 * Large bold left-aligned title above an ultra-translucent rounded glass box with crisp specular rim,
 * 3x3 continuous squircle icon grid with white labels, and bottom pagination dots inside the container.
 */
@Composable
fun ExpandedFolderOverlay(
    folder: FolderData?,
    settings: LauncherSettings,
    springConfig: WaterSpringConfig,
    haptics: HapticEngine,
    onDismiss: () -> Unit,
    onOpenApp: (AppId) -> Unit
) {
    val view = LocalView.current

    BackHandler(enabled = folder != null) {
        haptics.folderClose(view)
        onDismiss()
    }

    AnimatedVisibility(
        visible = folder != null,
        enter = fadeIn() + scaleIn(initialScale = 0.78f, animationSpec = springConfig.sheetFloatSpec()),
        exit = fadeOut() + scaleOut(targetScale = 0.82f, animationSpec = springConfig.sheetFloatSpec())
    ) {
        val currentFolder = folder ?: return@AnimatedVisibility
        val pages = remember(currentFolder.apps) { currentFolder.apps.chunked(9) }
        val pagerState = rememberPagerState(pageCount = { pages.size.coerceAtLeast(1) })
        val dragOffsetY = remember { Animatable(0f) }
        val scope = rememberCoroutineScope()

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            Color(0xC212202E),
                            Color(0xCC0F1B26),
                            Color(0xD80A131C)
                        )
                    )
                )
                .pointerInput(currentFolder.id, springConfig) {
                    var tickedThreshold = false
                    detectVerticalDragGestures(
                        onDragStart = { tickedThreshold = false },
                        onDragEnd = {
                            if (dragOffsetY.value > 130f) {
                                haptics.folderClose(view)
                                onDismiss()
                            } else {
                                haptics.tapTick(view)
                                scope.launch {
                                    dragOffsetY.animateTo(0f, animationSpec = springConfig.sheetFloatSpec())
                                }
                            }
                        },
                        onDragCancel = {
                            scope.launch {
                                dragOffsetY.animateTo(0f, animationSpec = springConfig.sheetFloatSpec())
                            }
                        },
                        onVerticalDrag = { _, dragAmount ->
                            val next = (dragOffsetY.value + dragAmount).coerceIn(-60f, 360f)
                            if (next > 130f && !tickedThreshold) {
                                tickedThreshold = true
                                haptics.shadePullDetent(0.8f, view)
                            } else if (next <= 130f) {
                                tickedThreshold = false
                            }
                            scope.launch { dragOffsetY.snapTo(next) }
                        }
                    )
                }
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null
                ) {
                    haptics.folderClose(view)
                    onDismiss()
                }
                .testTag("expanded_folder_overlay"),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 36.dp)
                    .graphicsLayer {
                        val y = dragOffsetY.value
                        translationY = y * 0.72f
                        val shrink = (1f - (kotlin.math.abs(y) / 1200f).coerceIn(0f, 0.16f))
                        scaleX = shrink
                        scaleY = shrink + (y.coerceAtLeast(0f) / 4800f)
                    }
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) { /* keep open when tapping card area */ }
            ) {
                // Bold left-aligned title matching Photo 4!
                Text(
                    text = currentFolder.title,
                    fontFamily = DisplayFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 34.sp,
                    color = Color.White,
                    modifier = Modifier.padding(start = 18.dp, bottom = 26.dp)
                )

                // Translucent Liquid Glass folder box matching Photo 4 (GPU-lightweight, zero frame drops!)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .liquidGlassSurface(
                            shape = RoundedCornerShape(40.dp),
                            darkGlass = settings.darkGlassMode,
                            opacity = (settings.glassOpacity * 0.78f).coerceIn(0.16f, 0.40f),
                            specularShine = (settings.specularShine + 0.14f).coerceIn(0.28f, 0.92f),
                            tintColor = if (settings.darkGlassMode) Color(0xFF1A2838) else Color(0xFFEAF7FF),
                            borderWidth = 1.1.dp,
                            elevation = 0.dp
                        )
                        .padding(top = 24.dp, bottom = 18.dp, start = 18.dp, end = 18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    HorizontalPager(
                        state = pagerState,
                        modifier = Modifier.fillMaxWidth()
                    ) { pageIndex ->
                        val pageApps = pages.getOrNull(pageIndex).orEmpty()
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(22.dp)
                        ) {
                            for (row in 0..2) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceEvenly
                                ) {
                                    for (col in 0..2) {
                                        val appId = pageApps.getOrNull(row * 3 + col)
                                        if (appId != null) {
                                            val app = AppCatalog.allApps[appId]
                                            val interaction = remember { MutableInteractionSource() }
                                            val slotIndex = row * 3 + col
                                            val popProgress = remember(currentFolder.id, pageIndex, appId) { Animatable(0f) }
                                            LaunchedEffect(currentFolder.id, pageIndex, appId) {
                                                popProgress.snapTo(0f)
                                                delay(slotIndex * 26L)
                                                popProgress.animateTo(
                                                    targetValue = 1f,
                                                    animationSpec = springConfig.sheetFloatSpec()
                                                )
                                            }
                                            Column(
                                                horizontalAlignment = Alignment.CenterHorizontally,
                                                modifier = Modifier
                                                    .width(82.dp)
                                                    .graphicsLayer {
                                                        val p = popProgress.value
                                                        val scale = 0.62f + 0.38f * p
                                                        scaleX = scale
                                                        scaleY = scale
                                                        translationY = (1f - p) * 28f
                                                        alpha = p.coerceIn(0f, 1f)
                                                    }
                                                    .waterSpringPress(interaction, springConfig, 0.89f)
                                                    .clickable(
                                                        interactionSource = interaction,
                                                        indication = null
                                                    ) {
                                                        haptics.springPop(view)
                                                        onOpenApp(appId)
                                                    }
                                                    .testTag("folder_app_${appId.name.lowercase()}")
                                            ) {
                                                SquircleAppIcon(
                                                    appId = appId,
                                                    size = 64.dp,
                                                    cornerFactor = settings.iconRoundness,
                                                    badgeCount = app?.badgeCount ?: 0,
                                                    showBadge = settings.showBadges,
                                                    darkTint = settings.darkGlassMode
                                                )
                                                Spacer(modifier = Modifier.height(7.dp))
                                                Text(
                                                    text = app?.label.orEmpty(),
                                                    fontFamily = BodyFontFamily,
                                                    fontWeight = FontWeight.Medium,
                                                    fontSize = 12.sp,
                                                    color = Color.White,
                                                    textAlign = TextAlign.Center,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                        } else {
                                            Spacer(modifier = Modifier.width(82.dp))
                                        }
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(18.dp))

                    // Pagination dots inside folder glass card (exact Photo 4 match!)
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        repeat(pages.size.coerceAtLeast(2)) { idx ->
                            val active = idx == pagerState.currentPage
                            Box(
                                modifier = Modifier
                                    .size(if (active) 7.5.dp else 6.5.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (active) Color.White else Color.White.copy(alpha = 0.42f)
                                    )
                            )
                        }
                    }
                }
            }
        }
    }
}
