package com.example.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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
import com.example.model.AppCatalog
import com.example.model.AppCategory
import com.example.model.AppId
import com.example.model.LauncherSettings
import com.example.ui.components.SquircleAppIcon
import com.example.ui.components.liquidGlassSurface
import com.example.ui.components.waterSpringPress
import com.example.ui.theme.BodyFontFamily

/**
 * App Library screen modeled faithfully after Reference Photo 6:
 * Top full-width frosted glass "App Library" search pill, followed by a 2-column grid of
 * translucent category pods each showing 3 big squircle icons + 1 bottom-right 2x2 mini icon cluster!
 */
@Composable
fun AppLibraryPage(
    settings: LauncherSettings,
    springConfig: WaterSpringConfig,
    haptics: HapticEngine,
    onSearchTap: () -> Unit,
    onOpenApp: (AppId) -> Unit,
    onOpenCategory: (AppCategory, List<AppId>) -> Unit,
    modifier: Modifier = Modifier
) {
    val view = LocalView.current

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 18.dp)
    ) {
        Spacer(modifier = Modifier.height(10.dp))

        // Frosted Glass Search Pill
        val searchInteraction = remember { MutableInteractionSource() }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .waterSpringPress(searchInteraction, springConfig, 0.97f)
                .liquidGlassSurface(
                    shape = CircleShape,
                    darkGlass = settings.darkGlassMode,
                    opacity = (settings.glassOpacity + 0.08f).coerceIn(0.18f, 0.56f),
                    specularShine = settings.specularShine,
                    tintColor = if (settings.darkGlassMode) Color(0xFF1A2230) else Color(0xFFDDE2E8),
                    borderWidth = 0.9.dp
                )
                .clickable(interactionSource = searchInteraction, indication = null) {
                    haptics.tapTick(view)
                    onSearchTap()
                }
                .testTag("app_library_search_pill"),
            contentAlignment = Alignment.Center
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Rounded.Search,
                    contentDescription = null,
                    tint = Color.White.copy(alpha = 0.88f),
                    modifier = Modifier.size(19.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "App Library",
                    fontFamily = BodyFontFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = 16.sp,
                    color = Color.White.copy(alpha = 0.90f)
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // 2-column grid of glass category pods
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp),
            contentPadding = PaddingValues(bottom = 110.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            items(AppCatalog.libraryPods, key = { it.first.name }) { (category, apps) ->
                AppLibraryCategoryPod(
                    category = category,
                    apps = apps,
                    settings = settings,
                    springConfig = springConfig,
                    onAppTap = { id ->
                        haptics.springPop(view)
                        onOpenApp(id)
                    },
                    onPodTap = {
                        haptics.folderOpen(view)
                        onOpenCategory(category, apps)
                    }
                )
            }
        }
    }
}

@Composable
private fun AppLibraryCategoryPod(
    category: AppCategory,
    apps: List<AppId>,
    settings: LauncherSettings,
    springConfig: WaterSpringConfig,
    onAppTap: (AppId) -> Unit,
    onPodTap: () -> Unit
) {
    val bigThree = remember(apps) { apps.take(3) }
    val clusterApps = remember(apps) { apps.drop(3).take(4) }
    val podInteraction = remember { MutableInteractionSource() }

    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
                .waterSpringPress(podInteraction, springConfig, 0.94f)
                .liquidGlassSurface(
                    shape = RoundedCornerShape(32.dp),
                    darkGlass = settings.darkGlassMode,
                    opacity = (settings.glassOpacity + 0.06f).coerceIn(0.18f, 0.50f),
                    specularShine = settings.specularShine,
                    tintColor = if (settings.darkGlassMode) Color(0xFF1A222E) else Color(0xFFEAE6E2),
                    borderWidth = 0.9.dp,
                    elevation = 0.dp
                )
                .clickable(interactionSource = podInteraction, indication = null, onClick = onPodTap)
                .testTag("library_pod_${category.name.lowercase()}")
                .padding(14.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    bigThree.getOrNull(0)?.let { id ->
                        val iSrc = remember { MutableInteractionSource() }
                        SquircleAppIcon(
                            appId = id,
                            size = 62.dp,
                            cornerFactor = settings.iconRoundness,
                            showBadge = false,
                            darkTint = settings.darkGlassMode,
                            modifier = Modifier
                                .waterSpringPress(iSrc, springConfig, 0.88f)
                                .clickable(interactionSource = iSrc, indication = null) { onAppTap(id) }
                        )
                    }
                    bigThree.getOrNull(1)?.let { id ->
                        val iSrc = remember { MutableInteractionSource() }
                        SquircleAppIcon(
                            appId = id,
                            size = 62.dp,
                            cornerFactor = settings.iconRoundness,
                            showBadge = false,
                            darkTint = settings.darkGlassMode,
                            modifier = Modifier
                                .waterSpringPress(iSrc, springConfig, 0.88f)
                                .clickable(interactionSource = iSrc, indication = null) { onAppTap(id) }
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    bigThree.getOrNull(2)?.let { id ->
                        val iSrc = remember { MutableInteractionSource() }
                        SquircleAppIcon(
                            appId = id,
                            size = 62.dp,
                            cornerFactor = settings.iconRoundness,
                            showBadge = false,
                            darkTint = settings.darkGlassMode,
                            modifier = Modifier
                                .waterSpringPress(iSrc, springConfig, 0.88f)
                                .clickable(interactionSource = iSrc, indication = null) { onAppTap(id) }
                        )
                    }

                    // Bottom-right 2x2 mini cluster matching Photo 6!
                    Box(
                        modifier = Modifier
                            .size(62.dp)
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null,
                                onClick = onPodTap
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        if (clusterApps.isNotEmpty()) {
                            Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                                Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                                    clusterApps.getOrNull(0)?.let {
                                        SquircleAppIcon(it, 27.dp, settings.iconRoundness, showBadge = false, darkTint = settings.darkGlassMode)
                                    } ?: Spacer(Modifier.size(27.dp))
                                    clusterApps.getOrNull(1)?.let {
                                        SquircleAppIcon(it, 27.dp, settings.iconRoundness, showBadge = false, darkTint = settings.darkGlassMode)
                                    } ?: Spacer(Modifier.size(27.dp))
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                                    clusterApps.getOrNull(2)?.let {
                                        SquircleAppIcon(it, 27.dp, settings.iconRoundness, showBadge = false, darkTint = settings.darkGlassMode)
                                    } ?: Spacer(Modifier.size(27.dp))
                                    clusterApps.getOrNull(3)?.let {
                                        SquircleAppIcon(it, 27.dp, settings.iconRoundness, showBadge = false, darkTint = settings.darkGlassMode)
                                    } ?: Spacer(Modifier.size(27.dp))
                                }
                            }
                        }
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = category.title,
            fontFamily = BodyFontFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 12.5.sp,
            color = Color.White,
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
