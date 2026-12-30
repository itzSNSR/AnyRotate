package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

@Immutable
data class AnyRotateColors(
    val activeGreen: Color,
    val activeGreenButton: Color,
    val selectedGreenBg: Color,
    val selectedGreenBorder: Color,
    val surfaceElevated: Color,
    val inactiveGrey: Color,
    val inactiveGreyContainer: Color,
    val warningAmber: Color,
    val warningAmberContainer: Color,
    val errorRed: Color,
    val errorRedContainer: Color,
    val divider: Color,
)

val LocalAnyRotateColors = staticCompositionLocalOf {
    AnyRotateColors(
        activeGreen = DarkGreen,
        activeGreenButton = DarkGreenButton,
        selectedGreenBg = DarkGreenSelectedBg,
        selectedGreenBorder = DarkGreenBorder,
        surfaceElevated = DarkSurfaceElevated,
        inactiveGrey = DarkInactive,
        inactiveGreyContainer = DarkInactiveContainer,
        warningAmber = DarkAmber,
        warningAmberContainer = DarkAmberContainer,
        errorRed = DarkRed,
        errorRedContainer = DarkRedContainer,
        divider = DarkDivider,
    )
}

private val AnyRotateDarkColorScheme = darkColorScheme(
    primary = DarkGreen,
    onPrimary = Color.White,
    primaryContainer = DarkGreenSelectedBg,
    onPrimaryContainer = DarkGreen,
    secondary = DarkGreen,
    onSecondary = Color.White,
    secondaryContainer = DarkGreenSelectedBg,
    onSecondaryContainer = DarkGreen,
    background = DarkBackground,
    onBackground = DarkTextPrimary,
    surface = DarkSurface,
    onSurface = DarkTextPrimary,
    surfaceVariant = DarkSurfaceElevated,
    onSurfaceVariant = DarkTextSecondary,
    outline = DarkDivider,
    outlineVariant = DarkDivider,
    error = DarkRed,
    onError = Color.White,
    errorContainer = DarkRedContainer,
    onErrorContainer = DarkRed,
)

private val AnyRotateLightColorScheme = lightColorScheme(
    primary = LightGreen,
    onPrimary = Color.White,
    primaryContainer = LightGreenSelectedBg,
    onPrimaryContainer = LightGreen,
    secondary = LightGreen,
    onSecondary = Color.White,
    secondaryContainer = LightGreenSelectedBg,
    onSecondaryContainer = LightGreen,
    background = LightBackground,
    onBackground = LightTextPrimary,
    surface = LightSurface,
    onSurface = LightTextPrimary,
    surfaceVariant = LightSurfaceElevated,
    onSurfaceVariant = LightTextSecondary,
    outline = LightDivider,
    outlineVariant = LightDivider,
    error = LightRed,
    onError = Color.White,
    errorContainer = LightRedContainer,
    onErrorContainer = LightRed,
)

private val AnyRotateShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(18.dp),
)

@Composable
fun AnyRotateTheme(
    darkTheme: Boolean,
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) AnyRotateDarkColorScheme else AnyRotateLightColorScheme
    val semantic = if (darkTheme) {
        AnyRotateColors(
            activeGreen = DarkGreen,
            activeGreenButton = DarkGreenButton,
            selectedGreenBg = DarkGreenSelectedBg,
            selectedGreenBorder = DarkGreenBorder,
            surfaceElevated = DarkSurfaceElevated,
            inactiveGrey = DarkInactive,
            inactiveGreyContainer = DarkInactiveContainer,
            warningAmber = DarkAmber,
            warningAmberContainer = DarkAmberContainer,
            errorRed = DarkRed,
            errorRedContainer = DarkRedContainer,
            divider = DarkDivider,
        )
    } else {
        AnyRotateColors(
            activeGreen = LightGreen,
            activeGreenButton = LightGreenButton,
            selectedGreenBg = LightGreenSelectedBg,
            selectedGreenBorder = LightGreenBorder,
            surfaceElevated = LightSurfaceElevated,
            inactiveGrey = LightInactive,
            inactiveGreyContainer = LightInactiveContainer,
            warningAmber = LightAmber,
            warningAmberContainer = LightAmberContainer,
            errorRed = LightRed,
            errorRedContainer = LightRedContainer,
            divider = LightDivider,
        )
    }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                val controller = WindowCompat.getInsetsController(window, view)
                controller.isAppearanceLightStatusBars = !darkTheme
                controller.isAppearanceLightNavigationBars = !darkTheme
            }
        }
    }

    CompositionLocalProvider(LocalAnyRotateColors provides semantic) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            shapes = AnyRotateShapes,
            content = content,
        )
    }
}

object AnyRotateThemeExtras {
    val colors: AnyRotateColors
        @Composable get() = LocalAnyRotateColors.current
}
