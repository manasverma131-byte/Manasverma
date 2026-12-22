package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

private val UltimateFitnessDarkColorScheme = darkColorScheme(
    primary = GoldPrimary,
    onPrimary = Color(0xFF141108),
    primaryContainer = GoldContainer,
    onPrimaryContainer = GoldChampagne,
    secondary = GoldChampagne,
    onSecondary = Color(0xFF1A1508),
    secondaryContainer = Color(0xFF262013),
    onSecondaryContainer = GoldChampagne,
    tertiary = SuccessEmerald,
    onTertiary = Color(0xFF041A0C),
    tertiaryContainer = SuccessContainer,
    onTertiaryContainer = Color(0xFF86EFAC),
    background = ObsidianBlack,
    onBackground = TextPrimary,
    surface = CharcoalSurface,
    onSurface = TextPrimary,
    surfaceVariant = SlateSurface,
    onSurfaceVariant = TextSecondary,
    surfaceContainerLowest = Color(0xFF060608),
    surfaceContainerLow = CharcoalSurface,
    surfaceContainer = SlateSurface,
    surfaceContainerHigh = ElevatedCard,
    surfaceContainerHighest = CardHighlight,
    outline = GoldBorderSubtle,
    outlineVariant = Color(0xFF2A2824),
    error = ErrorCrimson,
    onError = Color.White,
    errorContainer = ErrorContainer,
    onErrorContainer = Color(0xFFFCA5A5)
)

val AppShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun UltimateFitnessTheme(
    content: @Composable () -> Unit
) {
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            val insetsController = WindowCompat.getInsetsController(window, view)
            insetsController.isAppearanceLightStatusBars = false
            insetsController.isAppearanceLightNavigationBars = false
        }
    }

    MaterialTheme(
        colorScheme = UltimateFitnessDarkColorScheme,
        typography = Typography,
        shapes = AppShapes,
        content = content
    )
}
