package com.smartservicehub.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Composable
fun EarningsChart(
    data: List<Float>,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.fillMaxWidth().height(200.dp)) {
        val spacing = size.width / (data.size + 1)
        val maxVal = data.maxOrNull() ?: 1f
        
        data.forEachIndexed { index, valFloat ->
            val x = spacing * (index + 1)
            val barHeight = (valFloat / maxVal) * size.height * 0.8f
            
            drawRect(
                brush = Brush.verticalGradient(
                    listOf(Color(0xFF4D5BF0), Color(0xFF4D5BF0).copy(alpha = 0.3f))
                ),
                topLeft = Offset(x - 15f, size.height - barHeight),
                size = Size(30f, barHeight)
            )
        }
        
        // Baseline
        drawLine(
            color = Color.LightGray,
            start = Offset(0f, size.height),
            end = Offset(size.width, size.height),
            strokeWidth = 2f
        )
    }
}
