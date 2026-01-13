package com.smartservicehub.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import kotlin.random.Random

data class StarData(
    val x: Float,
    val y: Float,
    val radius: Float,
    val alphaOffset: Float
)

@Composable
fun StarField(
    modifier: Modifier = Modifier,
    starCount: Int = 100,
    maxAlpha: Float = 0.7f,
    minAlpha: Float = 0.1f,
    durationMillis: Int = 2500
) {
    val infiniteTransition = rememberInfiniteTransition(label = "stars_anim")
    val starAlpha by infiniteTransition.animateFloat(
        initialValue = minAlpha,
        targetValue = maxAlpha,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "starAlpha"
    )

    val stars = remember {
        List(starCount) {
            StarData(
                x = Random.nextFloat(),
                y = Random.nextFloat(),
                radius = Random.nextFloat() * 2.5f + 0.5f,
                alphaOffset = Random.nextFloat()
            )
        }
    }

    Canvas(modifier = modifier.fillMaxSize()) {
        val width = size.width
        val height = size.height
        stars.forEach { star ->
            val currentAlpha = (starAlpha + star.alphaOffset).coerceIn(0.05f, 1f)
            drawCircle(
                color = Color.White.copy(alpha = currentAlpha.coerceIn(0f, 1f)),
                radius = star.radius,
                center = Offset(star.x * width, star.y * height)
            )
        }
    }
}

@Composable
fun StandardBackground(
    starCount: Int = 120,
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF0b0e11), // Midnight Black
                        Color(0xFF1c1f26), // Deep Charcoal
                        Color(0xFF0b0e11)  // Bottom back to Black
                    )
                )
            )
    ) {
        // High-end subtle radial glow for depth
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.radialGradient(
                        colors = listOf(Color(0xFF6C63FF).copy(alpha = 0.03f), Color.Transparent),
                        radius = 1500f
                    )
                )
        )
        
        // StarField with subtle gold stars for enterprise look
        StarField(starCount = starCount, maxAlpha = 0.25f)
        content()
    }
}
@Composable
fun shimmerBrush(showShimmer: Boolean = true, targetValue: Float = 1000f): Brush {
    return if (showShimmer) {
        val shimmerColors = listOf(
            Color.White.copy(alpha = 0.05f),
            Color.White.copy(alpha = 0.2f),
            Color.White.copy(alpha = 0.05f),
        )

        val transition = rememberInfiniteTransition(label = "shimmer")
        val translateAnimation = transition.animateFloat(
            initialValue = 0f,
            targetValue = targetValue,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 1000, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "shimmerTranslation"
        )

        Brush.linearGradient(
            colors = shimmerColors,
            start = Offset.Zero,
            end = Offset(x = translateAnimation.value, y = translateAnimation.value)
        )
    } else {
        Brush.linearGradient(
            colors = listOf(Color.Transparent, Color.Transparent),
            start = Offset.Zero,
            end = Offset.Zero
        )
    }
}
