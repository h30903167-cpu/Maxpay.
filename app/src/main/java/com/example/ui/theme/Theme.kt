package com.example.ui.theme

import android.app.Activity
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

private val MaxPayDarkColorScheme = darkColorScheme(
    primary = MaxBluePrimary,
    onPrimary = Color.White,
    primaryContainer = MaxSurfaceElevated,
    onPrimaryContainer = MaxCyanAccent,
    secondary = MaxCyanAccent,
    onSecondary = MaxBgDark,
    secondaryContainer = MaxSurfaceElevated,
    onSecondaryContainer = MaxTextPrimary,
    tertiary = MaxGoldText,
    onTertiary = MaxBgDark,
    background = MaxBgDark,
    onBackground = MaxTextPrimary,
    surface = MaxSurfaceDark,
    onSurface = MaxTextPrimary,
    surfaceVariant = MaxSurfaceElevated,
    onSurfaceVariant = MaxTextSecondary,
    outline = MaxBorderDark,
    outlineVariant = MaxDividerDark,
    error = MaxPriceRed,
    onError = Color.White
)

private val MaxPayShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(18.dp),
    extraLarge = RoundedCornerShape(26.dp)
)

@Composable
fun MaxPayTheme(
    content: @Composable () -> Unit
) {
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = false
                WindowCompat.getInsetsController(window, view).isAppearanceLightNavigationBars = false
            }
        }
    }

    MaterialTheme(
        colorScheme = MaxPayDarkColorScheme,
        typography = MaxPayTypography,
        shapes = MaxPayShapes,
        content = content
    )
}
