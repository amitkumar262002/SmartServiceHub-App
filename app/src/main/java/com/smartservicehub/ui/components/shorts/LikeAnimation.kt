package com.smartservicehub.ui.components.shorts

import androidx.compose.animation.core.*
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material3.Icon
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Composable
fun LikeAnimation(
    isVisible: Boolean,
    onAnimationEnd: () -> Unit
) {
    if (isVisible) {
        val scale = remember { Animatable(0f) }
        val alpha = remember { Animatable(1f) }

        LaunchedEffect(Unit) {
            scale.animateTo(
                targetValue = 1.5f,
                animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy)
            )
            alpha.animateTo(
                targetValue = 0f,
                animationSpec = tween(durationMillis = 500)
            )
            onAnimationEnd()
        }

        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = Icons.Default.Favorite,
                contentDescription = null,
                modifier = Modifier
                    .size(100.dp)
                    .scale(scale.value),
                tint = Color.Red.copy(alpha = alpha.value)
            )
        }
    }
}
