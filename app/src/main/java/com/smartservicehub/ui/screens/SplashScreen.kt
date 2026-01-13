package com.smartservicehub.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random
import com.smartservicehub.ui.components.StandardBackground

@Composable
fun SplashScreen(onNavigate: (String) -> Unit) {
    val scaleAnim = remember { Animatable(0f) }
    val alphaAnim = remember { Animatable(0f) }
    
    // Blast Animation States
    val blastProgress = remember { Animatable(0f) }
    
    LaunchedEffect(key1 = true) {
        // Sequence: 
        // 1. Stars twinkle (background running automatically)
        // 2. Blast!
        launch {
            blastProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 1200, easing = EaseOutExpo)
            )
        }

        delay(400) // Wait slightly for blast to expand before showing logo
        
        // 3. Logo Reveal (Bounce in)
        launch {
            scaleAnim.animateTo(
                targetValue = 1f, 
                animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow)
            )
        }
        alphaAnim.animateTo(1f, tween(500))
        
        delay(2000)
        onNavigate("auth")
    }

    StandardBackground(starCount = 150) {
        // 2. The BLAST Effect (Volcano/Bomb style)
        ExplosionEffect(blastProgress.value)

        // 3. Logo & Branding (Centered)
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .graphicsLayer(
                        scaleX = scaleAnim.value,
                        scaleY = scaleAnim.value,
                        alpha = alphaAnim.value
                    )
            ) {
                // Logo Icon
                Text(
                    "⚡", 
                    fontSize = 100.sp
                )
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "SmartServiceHub",
                    color = Color.White,
                    fontSize = 36.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 1.sp
                )
                Text(
                    text = "Premium Services, Instant Solutions",
                    color = Color(0xFF00C9FF),
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}

@Composable
fun ExplosionEffect(progress: Float) {
    if (progress >= 1f) return // Hide when done

    Canvas(modifier = Modifier.fillMaxSize()) {
        val centerX = size.width / 2
        val centerY = size.height / 2
        val maxRadius = size.width

        // 1. Shockwave Ring (Orange/Red - "Jwalamukhi")
        if (progress > 0) {
            val ringRadius = maxRadius * progress
            val ringAlpha = (1f - progress).coerceIn(0f, 1f)
            
            drawCircle(
                color = Color(0xFFFF512F).copy(alpha = ringAlpha),
                radius = ringRadius,
                center = Offset(centerX, centerY),
                style = Stroke(width = 50f * (1f - progress))
            )
            
            drawCircle(
                color = Color(0xFFDD2476).copy(alpha = ringAlpha),
                radius = ringRadius * 0.8f,
                center = Offset(centerX, centerY),
                style = Stroke(width = 30f * (1f - progress))
            )
        }

        // 2. Flying Particles
        val particleCount = 40
        
        repeat(particleCount) { i ->
            val angle = (2 * Math.PI / particleCount) * i
            
            // Randomize spread
            val randomSpread = Random(i).nextFloat() * 0.5f + 0.5f
            val distance = maxRadius * progress * 1.2f * randomSpread
            
            val pX = centerX + (cos(angle) * distance).toFloat()
            val pY = centerY + (sin(angle) * distance).toFloat()
            
            val particleAlpha = (1f - progress * 1.2f).coerceIn(0f, 1f)
            val particleSize = 10f * (1f - progress)

            if (particleAlpha > 0) {
                drawCircle(
                    color = if (i % 2 == 0) Color(0xFFFFD700) else Color(0xFFFF512F),
                    radius = particleSize,
                    center = Offset(pX, pY),
                    alpha = particleAlpha
                )
            }
        }
    }
}
