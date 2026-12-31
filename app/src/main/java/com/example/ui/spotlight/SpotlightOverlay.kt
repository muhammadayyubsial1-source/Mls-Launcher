package com.example.ui.spotlight

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.HapticEngine
import com.example.core.WaterSpringConfig
import com.example.model.AppCatalog
import com.example.model.AppId
import com.example.model.LauncherSettings
import com.example.ui.components.SquircleAppIcon
import com.example.ui.components.liquidGlassSurface
import com.example.ui.theme.BodyFontFamily
import com.example.ui.theme.DisplayFontFamily
import com.example.ui.theme.SystemBlue
import com.example.ui.theme.SystemCoral
import com.example.ui.theme.SystemCyan

sealed interface SpotlightAiState {
    data object Idle : SpotlightAiState
    data object Loading : SpotlightAiState
    data class Streaming(val text: String) : SpotlightAiState
    data class Success(val text: String) : SpotlightAiState
    data class Error(val message: String) : SpotlightAiState
}

@Composable
fun SpotlightOverlay(
    visible: Boolean,
    settings: LauncherSettings,
    springConfig: WaterSpringConfig,
    haptics: HapticEngine,
    aiState: SpotlightAiState,
    usageFrequency: Map<AppId, Int> = emptyMap(),
    predictedTop: List<AppId> = emptyList(),
    onAskQuickAi: (String) -> Unit,
    onClearAi: () -> Unit,
    onOpenApp: (AppId) -> Unit,
    onDismiss: () -> Unit
) {
    val view = LocalView.current
    var query by remember { mutableStateOf("") }

    BackHandler(enabled = visible) {
        onClearAi()
        onDismiss()
    }

    AnimatedVisibility(
        visible = visible,
        enter = fadeIn() + slideInVertically(initialOffsetY = { -it / 6 }),
        exit = fadeOut() + slideOutVertically(targetOffsetY = { -it / 6 })
    ) {
        val matchingApps = remember(query, usageFrequency, predictedTop) {
            com.example.ml.SpotlightIntentRanker.rank(
                rawQuery = query,
                usageFrequency = usageFrequency,
                predictedTop = predictedTop,
                limit = 12
            )
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(Color(0xD80D1622), Color(0xCC0D1826), Color(0xE0090E16))
                    )
                )
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null
                ) { onDismiss() }
                .testTag("spotlight_overlay")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.statusBars)
                    .navigationBarsPadding()
                    .imePadding()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 14.dp)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) { /* prevent dismissing inside */ }
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp)
                            .liquidGlassSurface(
                                shape = CircleShape,
                                darkGlass = true,
                                opacity = 0.34f,
                                specularShine = settings.specularShine,
                                tintColor = Color(0xFF283446)
                            )
                            .padding(horizontal = 16.dp),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(
                                Icons.Rounded.Search,
                                contentDescription = null,
                                tint = Color.White.copy(alpha = 0.72f),
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Box(modifier = Modifier.weight(1f)) {
                                if (query.isEmpty()) {
                                    Text(
                                        text = "Search apps or ask Gemini...",
                                        fontFamily = BodyFontFamily,
                                        fontSize = 15.sp,
                                        color = Color.White.copy(alpha = 0.56f)
                                    )
                                }
                                BasicTextField(
                                    value = query,
                                    onValueChange = {
                                        query = it
                                        if (it.isBlank()) onClearAi()
                                    },
                                    singleLine = true,
                                    cursorBrush = SolidColor(SystemCyan),
                                    textStyle = TextStyle(
                                        fontFamily = BodyFontFamily,
                                        fontSize = 15.sp,
                                        color = Color.White
                                    ),
                                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                                    keyboardActions = KeyboardActions(
                                        onSearch = {
                                            if (query.isNotBlank()) {
                                                haptics.springPop(view)
                                                onAskQuickAi(query.trim())
                                            }
                                        }
                                    ),
                                    modifier = Modifier.fillMaxWidth().testTag("spotlight_input")
                                )
                            }
                            if (query.isNotEmpty()) {
                                IconButton(
                                    onClick = {
                                        query = ""
                                        onClearAi()
                                    }
                                ) {
                                    Icon(
                                        Icons.Rounded.Close,
                                        contentDescription = "Clear search",
                                        tint = Color.White.copy(alpha = 0.76f),
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "Cancel",
                        fontFamily = BodyFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 15.sp,
                        color = Color.White,
                        modifier = Modifier
                            .clip(CircleShape)
                            .clickable {
                                haptics.tapTick(view)
                                onDismiss()
                            }
                            .padding(horizontal = 8.dp, vertical = 12.dp)
                            .testTag("spotlight_cancel")
                    )
                }

                Spacer(modifier = Modifier.height(18.dp))

                // Instant Ask Gemini Quick Answer Action & Result Card (powered by gemini-3.5-flash-lite)
                if (query.isNotBlank()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .liquidGlassSurface(
                                shape = RoundedCornerShape(24.dp),
                                darkGlass = true,
                                opacity = 0.34f,
                                specularShine = settings.specularShine,
                                tintColor = Color(0xFF1A3154)
                            )
                            .clickable {
                                if (aiState is SpotlightAiState.Idle) {
                                    haptics.springPop(view)
                                    onAskQuickAi(query.trim())
                                }
                            }
                            .padding(16.dp)
                            .testTag("spotlight_ai_card")
                    ) {
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    Icons.Rounded.AutoAwesome,
                                    contentDescription = null,
                                    tint = SystemCyan,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Instant Answer · Flash-Lite",
                                    fontFamily = DisplayFontFamily,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 13.5.sp,
                                    color = SystemCyan
                                )
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            when (aiState) {
                                SpotlightAiState.Idle -> {
                                    Text(
                                        text = "Tap to ask \"$query\"",
                                        fontFamily = BodyFontFamily,
                                        fontSize = 14.sp,
                                        color = Color.White.copy(alpha = 0.9f)
                                    )
                                }
                                SpotlightAiState.Loading -> {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        CircularProgressIndicator(
                                            color = SystemCyan,
                                            strokeWidth = 2.dp,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Text(
                                            text = "Thinking instantly...",
                                            fontFamily = BodyFontFamily,
                                            fontSize = 14.sp,
                                            color = Color.White.copy(alpha = 0.85f)
                                        )
                                    }
                                }
                                is SpotlightAiState.Streaming -> {
                                    Text(
                                        text = aiState.text,
                                        fontFamily = BodyFontFamily,
                                        fontSize = 14.sp,
                                        lineHeight = 20.sp,
                                        color = Color.White
                                    )
                                }
                                is SpotlightAiState.Success -> {
                                    Text(
                                        text = aiState.text,
                                        fontFamily = BodyFontFamily,
                                        fontSize = 14.sp,
                                        lineHeight = 20.sp,
                                        color = Color.White
                                    )
                                }
                                is SpotlightAiState.Error -> {
                                    Text(
                                        text = aiState.message,
                                        fontFamily = BodyFontFamily,
                                        fontSize = 13.5.sp,
                                        color = SystemCoral
                                    )
                                }
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(18.dp))
                }

                // Suggestions / Matches card
                Text(
                    text = if (query.isBlank()) "Suggestions" else "Top Hits",
                    fontFamily = DisplayFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp,
                    color = Color.White.copy(alpha = 0.72f),
                    modifier = Modifier.padding(start = 6.dp, bottom = 10.dp)
                )

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .liquidGlassSurface(
                            shape = RoundedCornerShape(28.dp),
                            darkGlass = true,
                            opacity = 0.28f,
                            specularShine = settings.specularShine,
                            tintColor = Color(0xFF1A2534)
                        )
                        .padding(16.dp)
                ) {
                    if (matchingApps.isEmpty()) {
                        Text(
                            text = "No matching apps. Press Search for an AI Quick Answer.",
                            fontFamily = BodyFontFamily,
                            fontSize = 14.sp,
                            color = Color.White.copy(alpha = 0.75f)
                        )
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(18.dp)) {
                            matchingApps.chunked(4).forEach { rowIds ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    for (i in 0..3) {
                                        val id = rowIds.getOrNull(i)
                                        if (id != null) {
                                            val app = AppCatalog.allApps[id]
                                            Column(
                                                horizontalAlignment = Alignment.CenterHorizontally,
                                                modifier = Modifier
                                                    .width(68.dp)
                                                    .clickable {
                                                        haptics.springPop(view)
                                                        onOpenApp(id)
                                                    }
                                                    .testTag("spotlight_app_${id.name.lowercase()}")
                                            ) {
                                                SquircleAppIcon(
                                                    appId = id,
                                                    size = 54.dp,
                                                    cornerFactor = settings.iconRoundness,
                                                    showBadge = false,
                                                    darkTint = settings.darkGlassMode
                                                )
                                                Spacer(modifier = Modifier.height(5.dp))
                                                Text(
                                                    text = app?.label.orEmpty(),
                                                    fontFamily = BodyFontFamily,
                                                    fontSize = 11.5.sp,
                                                    color = Color.White,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                        } else {
                                            Spacer(modifier = Modifier.width(68.dp))
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
