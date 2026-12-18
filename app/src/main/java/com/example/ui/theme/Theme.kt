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
    onPrimary = Color.White,
    primaryContainer = SoftEmeraldTint,
    onPrimaryContainer = MatteDarkGreen,
    secondary = WarmGold,
    onSecondary = MatteDarkGreen,
    secondaryContainer = PaleGoldTint,
    onSecondaryContainer = DeepGold,
    tertiary = ForestEmerald,
    onTertiary = Color.White,
    background = CreamWhite,
    onBackground = TextPrimaryLight,
    surface = CardCream,
    onSurface = TextPrimaryLight,
    surfaceVariant = WarmSand,
    onSurfaceVariant = TextSecondaryLight,
    outline = Color(0xFFD5DFDA),
    outlineVariant = Color(0xFFE7EDE9),
    error = ErrorCrimson,
    onError = Color.White
)

private val NoorDarkColorScheme = darkColorScheme(
    primary = SoftGold,
    onPrimary = MatteDarkGreen,
    primaryContainer = ForestEmerald,
    onPrimaryContainer = CreamWhite,
    secondary = WarmGold,
    onSecondary = MatteDarkGreen,
    secondaryContainer = Color(0xFF2B2613),
    onSecondaryContainer = SoftGold,
    tertiary = Color(0xFF63B896),
    onTertiary = ObsidianGreen,
    background = ObsidianGreen,
    onBackground = TextPrimaryDark,
    surface = DarkSurfaceGreen,
    onSurface = TextPrimaryDark,
    surfaceVariant = DarkCardGreen,
    onSurfaceVariant = TextSecondaryDark,
    outline = DarkBorderGreen,
    outlineVariant = Color(0xFF18382E),
    error = Color(0xFFF2B8B5),
    onError = Color(0xFF601410)
)

val NoorShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp)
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
                WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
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
