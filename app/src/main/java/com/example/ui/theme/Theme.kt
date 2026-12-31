package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val DarkColors = darkColorScheme(
    primary = SystemBlue,
    onPrimary = GlassWhite,
    secondary = SystemCyan,
    onSecondary = ObsidianBg,
    tertiary = SystemMint,
    background = ObsidianBg,
    onBackground = TextPrimaryLight,
    surface = ObsidianCard,
    onSurface = TextPrimaryLight,
    surfaceVariant = ObsidianElevated,
    onSurfaceVariant = TextSecondaryLight,
    error = SystemCoral,
    onError = GlassWhite
)

private val LightColors = lightColorScheme(
    primary = SystemBlue,
    onPrimary = GlassWhite,
    secondary = SystemTeal,
    onSecondary = GlassWhite,
    tertiary = SystemGreen,
    background = PearlBg,
    onBackground = TextPrimaryDark,
    surface = PearlCard,
    onSurface = TextPrimaryDark,
    surfaceVariant = GlassWhite,
    onSurfaceVariant = TextSecondaryDark,
    error = SystemRed,
    onError = GlassWhite
)

val LauncherShapes = Shapes(
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(22.dp),
    large = RoundedCornerShape(30.dp),
    extraLarge = RoundedCornerShape(38.dp)
)

@Composable
fun MLSLauncherTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = Typography,
        shapes = LauncherShapes,
        content = content
    )
}
