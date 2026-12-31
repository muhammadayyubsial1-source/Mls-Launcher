package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleOut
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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.BodyFontFamily
import com.example.ui.theme.DisplayFontFamily
import com.example.ui.theme.MonoFontFamily
import kotlinx.coroutines.delay

/**
 * Water-spring launch intro displaying the creator's exact portrait photo,
 * neon "Muhammad Laraib" signature, and "All Rights Reserved" reveal.
 * GPU-only transforms so even low-RAM phones animate at locked 60fps.
 */
@Composable
fun CreatorSplashOverlay(
    visible: Boolean,
    onFinished: () -> Unit
) {
    var revealed by remember { mutableStateOf(false) }

    LaunchedEffect(visible) {
        if (visible) {
            revealed = false
            delay(60L)
            revealed = true
            delay(2500L)
            onFinished()
        }
    }

    val photoScale by animateFloatAsState(
        targetValue = if (revealed) 1f else 0.72f,
        animationSpec = spring(dampingRatio = 0.62f, stiffness = 260f),
        label = "creatorPhotoScale"
    )
    val photoAlpha by animateFloatAsState(
        targetValue = if (revealed) 1f else 0f,
        animationSpec = tween(durationMillis = 480),
        label = "creatorPhotoAlpha"
    )
    val titleOffsetY by animateFloatAsState(
        targetValue = if (revealed) 0f else 34f,
        animationSpec = spring(dampingRatio = 0.68f, stiffness = 240f),
        label = "creatorTitleY"
    )
    val glowPulse by animateFloatAsState(
        targetValue = if (revealed) 1f else 0.25f,
        animationSpec = tween(durationMillis = 900),
        label = "neonGlowPulse"
    )

    AnimatedVisibility(
        visible = visible,
        enter = androidx.compose.animation.fadeIn(animationSpec = tween(120)),
        exit = fadeOut(animationSpec = tween(420)) + scaleOut(
            targetScale = 1.08f,
            animationSpec = spring(dampingRatio = 0.85f, stiffness = Spring.StiffnessMediumLow)
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(Color(0xFF040812), Color(0xFF071324), Color(0xFF040914))
                    )
                )
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onFinished
                )
                .testTag("creator_splash_overlay"),
            contentAlignment = Alignment.Center
        ) {
            // Soft radial neon aura behind portrait
            Box(
                modifier = Modifier
                    .size(290.dp)
                    .graphicsLayer {
                        scaleX = 0.9f + glowPulse * 0.22f
                        scaleY = 0.9f + glowPulse * 0.22f
                        alpha = glowPulse * 0.55f
                    }
                    .background(
                        Brush.radialGradient(
                            colors = listOf(
                                Color(0xFF00E5FF).copy(alpha = 0.42f),
                                Color(0xFF007AFF).copy(alpha = 0.18f),
                                Color.Transparent
                            )
                        ),
                        shape = CircleShape
                    )
            )

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier.padding(horizontal = 28.dp)
            ) {
                // Creator Portrait in Neon Liquid Rim
                Box(
                    modifier = Modifier
                        .size(152.dp)
                        .graphicsLayer {
                            scaleX = photoScale
                            scaleY = photoScale
                            alpha = photoAlpha
                        }
                        .clip(CircleShape)
                        .border(
                            width = 3.dp,
                            brush = Brush.linearGradient(
                                listOf(
                                    Color(0xFF00F0FF),
                                    Color(0xFF38BDF8),
                                    Color(0xFF6366F1),
                                    Color(0xFF00F0FF)
                                )
                            ),
                            shape = CircleShape
                        )
                        .padding(5.dp)
                        .clip(CircleShape)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_creator_laraib),
                        contentDescription = "Muhammad Laraib portrait",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }

                Spacer(modifier = Modifier.height(26.dp))

                // Bright Neon Creator Name
                Text(
                    text = "Muhammad Laraib",
                    style = TextStyle(
                        fontFamily = DisplayFontFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 31.sp,
                        letterSpacing = 0.6.sp,
                        color = Color(0xFFE8FEFF),
                        shadow = Shadow(
                            color = Color(0xFF00E5FF),
                            offset = Offset.Zero,
                            blurRadius = 28f * glowPulse
                        )
                    ),
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .graphicsLayer {
                            translationY = titleOffsetY
                            alpha = photoAlpha
                        }
                        .testTag("splash_creator_name")
                )

                Spacer(modifier = Modifier.height(10.dp))

                // Neon accent underline
                Box(
                    modifier = Modifier
                        .width(120.dp)
                        .height(2.5.dp)
                        .graphicsLayer {
                            scaleX = glowPulse
                            alpha = photoAlpha
                        }
                        .clip(CircleShape)
                        .background(
                            Brush.horizontalGradient(
                                listOf(Color.Transparent, Color(0xFF00F0FF), Color(0xFF60A5FA), Color.Transparent)
                            )
                        )
                )

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "MLS LAUNCHER",
                    fontFamily = MonoFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 13.sp,
                    letterSpacing = 3.2.sp,
                    color = Color(0xFF64D2FF),
                    modifier = Modifier.graphicsLayer {
                        translationY = titleOffsetY * 0.7f
                        alpha = photoAlpha
                    }
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "© All Rights Reserved · Muhammad Laraib",
                    fontFamily = BodyFontFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = 12.5.sp,
                    color = Color.White.copy(alpha = 0.78f),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.graphicsLayer {
                        translationY = titleOffsetY * 0.5f
                        alpha = photoAlpha
                    }
                )

                Spacer(modifier = Modifier.height(34.dp))

                Text(
                    text = "Tap anywhere to enter",
                    fontFamily = BodyFontFamily,
                    fontSize = 11.sp,
                    color = Color.White.copy(alpha = 0.42f),
                    modifier = Modifier.graphicsLayer { alpha = glowPulse }
                )
            }
        }
    }
}

/**
 * Compact persistent neon creator badge shown inside Settings and OS Engine.
 */
@Composable
fun CreatorNeonBadge(
    onReplayIntro: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .liquidGlassSurface(
                shape = RoundedCornerShape(24.dp),
                darkGlass = true,
                opacity = 0.34f,
                specularShine = 0.85f,
                tintColor = Color(0xFF0A1D36),
                borderWidth = 1.dp
            )
            .clickable(onClick = onReplayIntro)
            .padding(14.dp)
            .testTag("creator_neon_badge"),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(56.dp)
                .clip(CircleShape)
                .border(
                    width = 2.dp,
                    brush = Brush.linearGradient(listOf(Color(0xFF00F0FF), Color(0xFF3B82F6))),
                    shape = CircleShape
                )
                .padding(2.dp)
                .clip(CircleShape)
        ) {
            Image(
                painter = painterResource(id = R.drawable.img_creator_laraib),
                contentDescription = "Muhammad Laraib",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }
        Spacer(modifier = Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "Muhammad Laraib",
                style = TextStyle(
                    fontFamily = DisplayFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = Color(0xFFE6FEFF),
                    shadow = Shadow(color = Color(0xFF00E5FF), offset = Offset.Zero, blurRadius = 16f)
                )
            )
            Text(
                text = "© All Rights Reserved · Tap to replay intro",
                fontFamily = BodyFontFamily,
                fontSize = 11.5.sp,
                color = Color(0xFF7DD3FC)
            )
        }
    }
}
