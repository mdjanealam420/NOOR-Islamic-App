package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

private val NoorLightColorScheme = lightColorScheme(
    primary = DeepEmerald,
    onPrimary = SoftIvory,
    primaryContainer = SoftEmeraldTint,
    onPrimaryContainer = DarkForestGreen,
    secondary = WarmGold,
    onSecondary = MatteBlack,
    secondaryContainer = PaleGoldTint,
    onSecondaryContainer = DeepGold,
    tertiary = ForestEmerald,
    onTertiary = SoftIvory,
    background = SoftIvory,
    onBackground = TextPrimaryLight,
    surface = CardCream,
    onSurface = TextPrimaryLight,
    surfaceVariant = WarmSand,
    onSurfaceVariant = TextSecondaryLight,
    outline = IvoryBorder,
    outlineVariant = Color(0xFFEBE4D6),
    error = ErrorCrimson,
    onError = Color.White
)

private val NoorDarkColorScheme = darkColorScheme(
    primary = ChampagneGold,
    onPrimary = MatteBlack,
    primaryContainer = DeepEmerald,
    onPrimaryContainer = SoftIvory,
    secondary = WarmGold,
    onSecondary = MatteBlack,
    secondaryContainer = Color(0xFF262013),
    onSecondaryContainer = ChampagneHighlight,
    tertiary = Color(0xFF5BB290),
    onTertiary = MatteBlack,
    background = MatteBlack,
    onBackground = TextPrimaryDark,
    surface = ObsidianSurface,
    onSurface = TextPrimaryDark,
    surfaceVariant = DarkCardGreen,
    onSurfaceVariant = TextSecondaryDark,
    outline = ObsidianBorder,
    outlineVariant = Color(0xFF1A2A24),
    error = Color(0xFFF2B8B5),
    onError = Color(0xFF601410)
)

val NoorShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(26.dp),
    extraLarge = RoundedCornerShape(34.dp)
)

@Composable
fun NoorTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) NoorDarkColorScheme else NoorLightColorScheme
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                WindowCompat.getInsetsController(window, view).apply {
                    isAppearanceLightStatusBars = !darkTheme
                    isAppearanceLightNavigationBars = !darkTheme
                }
            }
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = NoorTypography,
        shapes = NoorShapes,
        content = content
    )
}
