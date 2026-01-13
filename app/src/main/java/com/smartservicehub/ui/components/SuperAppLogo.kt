package com.smartservicehub.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.smartservicehub.ui.theme.BrandGradient

@Composable
fun SuperAppLogo(
    modifier: Modifier = Modifier,
    size: Dp = 100.dp,
    showText: Boolean = true
) {
    val infiniteTransition = rememberInfiniteTransition(label = "logo_anim")
    
    // Core Pulse
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.05f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse"
    )
    
    // Holographic Shift
    val holoOffset by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1000f,
        animationSpec = infiniteRepeatable(
            animation = tween(3000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "holo"
    )

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
    ) {
        Box(contentAlignment = Alignment.Center) {
            // Sparkle Stars around logo
            LogoSparkles(size)

            // Luminous Glow
            Box(
                modifier = Modifier
                    .size(size * 1.3f)
                    .background(
                        Brush.radialGradient(
                            colors = listOf(Color(0xFF00C9FF).copy(alpha = 0.2f), Color.Transparent)
                        ),
                        CircleShape
                    )
            )
            
            // Geometric Hexagon Hub
            Box(
                modifier = Modifier
                    .size(size)
                    .scale(pulseScale)
                    .graphicsLayer { shadowElevation = 20f; shape = CircleShape; clip = true }
                    .background(
                        Brush.linearGradient(
                            colors = listOf(Color(0xFF00C9FF), Color(0xFF92FE9D), Color(0xFF00C9FF)),
                            start = Offset(holoOffset, 0f),
                            end = Offset(holoOffset + 500f, 500f)
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                // Inner Glass Layer
                Box(
                    modifier = Modifier
                        .fillMaxSize(0.85f)
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.7f))
                        .padding(size / 10),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "⚡",
                        fontSize = (size.value * 0.5f).sp,
                        modifier = Modifier.graphicsLayer { 
                            rotationZ = holoOffset / 50f
                        }
                    )
                }
            }
        }
        
        if (showText) {
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "SmartServiceHub",
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontWeight = FontWeight.Black,
                    letterSpacing = (-0.5).sp,
                    brush = Brush.horizontalGradient(listOf(Color(0xFF00C9FF), Color(0xFF92FE9D)))
                )
            )
            Surface(
                color = Color.White.copy(alpha = 0.1f),
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier.padding(top = 4.dp)
            ) {
                Text(
                    text = "NEXT-GEN ECOSYSTEM",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color(0xFF00C9FF),
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                )
            }
        }
    }
}

@Composable
fun LogoSparkles(size: Dp) {
    val infiniteTransition = rememberInfiniteTransition(label = "sparkles")
    val sparkleAlpha by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "alpha"
    )

    Canvas(modifier = Modifier.size(size * 1.5f)) {
        val width = size.toPx()
        val random = java.util.Random(42)
        repeat(8) {
            val x = random.nextFloat() * width * 1.2f
            val y = random.nextFloat() * width * 1.2f
            
            drawCircle(
                color = Color.White.copy(alpha = sparkleAlpha * 0.5f),
                radius = 2.dp.toPx(),
                center = Offset(x, y)
            )
        }
    }
}
