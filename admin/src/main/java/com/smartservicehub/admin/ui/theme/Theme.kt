package com.smartservicehub.admin.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val Purple80 = Color(0xFF6200EE)
private val PurpleGrey80 = Color(0xFF3700B3)
private val PurpleGrey30 = Color(0xFF6200EE)
private val PurpleGrey20 = Color(0xFFBB86FC)
private val PurpleGrey60 = Color(0xFF6200EE)
private val PurpleGrey10 = Color(0xFF21005D)
private val PurpleGrey00 = Color(0xFF000000)
private val Purple40 = Color(0xFF7A288A)
private val PurpleGrey40 = Color(0xFF625B71)

private val DarkColorScheme = darkColorScheme(
    primary = Purple80,
    onPrimary = PurpleGrey80,
    primaryContainer = PurpleGrey30,
    onPrimaryContainer = PurpleGrey20,
    secondary = PurpleGrey80,
    onSecondary = PurpleGrey20,
    secondaryContainer = PurpleGrey30,
    onSecondaryContainer = PurpleGrey80,
    tertiary = PurpleGrey80,
    onTertiary = PurpleGrey20,
    tertiaryContainer = PurpleGrey30,
    onTertiaryContainer = PurpleGrey60,
    error = Color(0xFFBA1A1A),
    errorContainer = Color(0xFFFFDAD6),
    onError = Color(0xFFFFFFFF),
    onErrorContainer = Color(0xFF410002),
    background = Color(0xFFFFFBFE),
    onBackground = Color(0xFF1C1B1F),
    surface = Color(0xFFFFFBFE),
    onSurface = Color(0xFF1C1B1F),
    surfaceVariant = Color(0xFFE7E0EC),
    onSurfaceVariant = Color(0xFF1C1B1F),
    outline = Color(0xFF79747E),
    inverseOnSurface = Color(0xFF1C1B1F),
    inverseSurface = Color(0xFF313033),
    inversePrimary = Color(0xFF6200EE),
    surfaceTint = Purple40,
    outlineVariant = Color(0xFFCAC4D0),
    scrim = Color(0xFF000000)
)

private val LightColorScheme = lightColorScheme(
    primary = Purple40,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFD0BCFF),
    onPrimaryContainer = Color(0xFF3F1949),
    secondary = PurpleGrey40,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFC9C3E6),
    onSecondaryContainer = Color(0xFF452B66),
    tertiary = PurpleGrey40,
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFD0BCFF),
    onTertiaryContainer = Color(0xFF3F1949),
    error = Color(0xFFBA1A1A),
    errorContainer = Color(0xFFFFDAD6),
    onError = Color(0xFFFFFFFF),
    onErrorContainer = Color(0xFF410002),
    background = Color(0xFFFFFBFE),
    onBackground = Color(0xFF1C1B1F),
    surface = Color(0xFFFFFBFE),
    onSurface = Color(0xFF1C1B1F),
    surfaceVariant = Color(0xFFE7E0EC),
    onSurfaceVariant = Color(0xFF1C1B1F),
    outline = Color(0xFF79747E),
    inverseOnSurface = Color(0xFFF4EFF4),
    inverseSurface = Color(0xFF313033),
    inversePrimary = Purple40,
    surfaceTint = Purple40,
    outlineVariant = Color(0xFFCAC4D0),
    scrim = Color(0xFF000000)
)

@Composable
fun SmartServiceHubAdminTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // Dynamic color is available on Android 12+
    dynamicColor: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }

        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = colorScheme.primary.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = darkTheme
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
