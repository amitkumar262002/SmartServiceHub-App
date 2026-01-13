package com.smartservicehub.ui.theme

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
import com.smartservicehub.shared.theme.DangerRed
import com.smartservicehub.shared.theme.DarkCardBG
import com.smartservicehub.shared.theme.PrimaryOrange
import com.smartservicehub.shared.theme.ScreenBG
import com.smartservicehub.shared.theme.SuccessGreen
import com.smartservicehub.shared.theme.TextDark
import com.smartservicehub.shared.theme.TextLight

// We enforce Dark Mode or specific colors as per design (Amazon/Urban Company style)
// The user asked for "Dark BG: #0B0F14", "Card BG: #121821"

private val DarkColorScheme = darkColorScheme(
    primary = PrimaryOrange,
    onPrimary = Color.Black, // Orange bg -> Black text
    secondary = PrimaryOrange,
    onSecondary = Color.Black,
    tertiary = SuccessGreen,
    background = ScreenBG, // #0B0F14
    onBackground = TextDark,
    surface = DarkCardBG, // #121821
    onSurface = TextDark,
    surfaceVariant = DarkCardBG, 
    onSurfaceVariant = TextLight,
    error = DangerRed,
    onError = Color.White
)

// For light scheme, we might want to invert or just keep "Premium Dark" feel.
// The prompt implies a specific design. If the user wants "Premium designs" and "Dark modes", we can default to dark or make light compatible.
// Let's make a compatible light scheme or just map to dark if desired.
// However, standard practice is to support both or stick to one if brand guidelines say so.
// Given "Dark BG: #0B0F14", let's prioritize Dark. But I will provide a Light fallback that uses the Orange.
private val LightColorScheme = lightColorScheme(
    primary = PrimaryOrange,
    onPrimary = Color.White, 
    secondary = PrimaryOrange,
    onSecondary = Color.White,
    background = Color(0xFFF5F5F5), // Light Gray
    onBackground = Color(0xFF121212),
    surface = Color.White,
    onSurface = Color(0xFF121212)
)

@Composable
fun SmartServiceHubTheme(
    darkTheme: Boolean = isSystemInDarkTheme(), 
    dynamicColor: Boolean = false, // Disable dynamic color to enforce brand
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColorScheme
        else -> LightColorScheme // Or DarkColorScheme to enforce dark mode always if requested "Dark BG" strictly. But "Dark BG" usually implies for Dark Mode.
    }
    
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = colorScheme.background.toArgb() // Match background
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
