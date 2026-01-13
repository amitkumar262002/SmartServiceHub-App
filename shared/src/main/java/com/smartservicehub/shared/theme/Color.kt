package com.smartservicehub.shared.theme

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

val CyberYellow = Color(0xFFD4AF37) // Metallic Gold
val CyberBlack = Color(0xFF0A0A0A) // Deep Black
val CyberDarkGrey = Color(0xFF16161D) // Rich Grey
val CyberGreen = Color(0xFF00C853) // Professional Success Green
val CyberRed = Color(0xFFD50000) // Professional Error Red

// Premium Professional Palette
val PremiumBackground = Color(0xFF050508) // Almost Black Blue
val PremiumSurface = Color(0xFF121216) // Dark Grey Surface
val PremiumAccent = Color(0xFFD4AF37) // Gold
val PremiumSecondary = Color(0xFFC0C0C0) // Silver
val PremiumGradientStart = Color(0xFF0F2027)
val PremiumGradientEnd = Color(0xFF203A43)

// Map existing names for compatibility
val PrimaryOrange = CyberYellow
val ScreenBG = PremiumBackground
val DarkCardBG = PremiumSurface
val TextDark = Color(0xFFEEEEEE)
val TextLight = Color(0xFFAAAAAA)
val DangerRed = CyberRed
val SuccessGreen = CyberGreen

// Shared App Colors
val AppYellow = CyberYellow
val AppGreen = CyberGreen // Kept for logic compatibility but should be used sparingly

val OrangeGradient = Brush.verticalGradient(colors = listOf(Color(0xFFD4AF37), Color(0xFFC5A028)))
val PremiumGradient = Brush.verticalGradient(colors = listOf(PremiumGradientStart, PremiumGradientEnd))

// Provider specific colors
val ProviderGreen = Color(0xFF00C853)
val ProviderYellow = Color(0xFFFFD700)
val ProviderRed = Color(0xFFFF5252)
val ProviderDarkBg = Color(0xFF121212)
