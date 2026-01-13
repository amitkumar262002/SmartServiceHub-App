package com.smartservicehub.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

@Composable
fun ExplosionEffect(
    trigger: Boolean,
    onFinished: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val progress = remember { Animatable(0f) }
    
    LaunchedEffect(trigger) {
        if (trigger) {
            progress.snapTo(0f)
            progress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 1000, easing = CubicBezierEasing(0.2f, 0.8f, 0.2f, 1f))
            )
            onFinished()
        }
    }

    if (trigger && progress.value < 1f) {
        Canvas(modifier = modifier) {
            val centerX = size.width / 2
            val centerY = size.height / 2
            val maxRadius = maxOf(size.width, size.height) * 2.5f

            val alpha = (1f - progress.value).coerceIn(0f, 1f)
            
            // Star Particles
            val particleCount = 24
            repeat(particleCount) { i ->
                val angle = (2 * Math.PI / particleCount) * i
                val randomSeed = java.util.Random(i.toLong())
                val spread = randomSeed.nextFloat() * 0.4f + 0.9f
                val distance = maxRadius * progress.value * spread
                
                val pX = centerX + (kotlin.math.cos(angle) * distance).toFloat()
                val pY = centerY + (kotlin.math.sin(angle) * distance).toFloat()
                
                val starSize = 10.dp.toPx() * (1f - progress.value)
                val rotation = progress.value * 360f * spread
                
                if (starSize > 1f) {
                    drawStar(
                        center = androidx.compose.ui.geometry.Offset(pX, pY),
                        radius = starSize,
                        color = when(i % 3) {
                            0 -> Color(0xFFFFD700)
                            1 -> Color(0xFF00C9FF)
                            else -> Color(0xFFFF512F)
                        },
                        alpha = alpha,
                        rotation = rotation
                    )
                }
            }
        }
    }
}

fun androidx.compose.ui.graphics.drawscope.DrawScope.drawStar(
    center: androidx.compose.ui.geometry.Offset,
    radius: Float,
    color: Color,
    alpha: Float,
    rotation: Float
) {
    val path = androidx.compose.ui.graphics.Path().apply {
        val outerRadius = radius
        val innerRadius = radius / 2.5f
        val startAngle = -90f + rotation
        
        for (i in 0 until 10) {
            val r = if (i % 2 == 0) outerRadius else innerRadius
            val angleRad = Math.toRadians((startAngle + i * 36f).toDouble())
            val x = center.x + (r * kotlin.math.cos(angleRad)).toFloat()
            val y = center.y + (r * kotlin.math.sin(angleRad)).toFloat()
            if (i == 0) moveTo(x, y) else lineTo(x, y)
        }
        close()
    }
    drawPath(path = path, color = color, alpha = alpha)
}

