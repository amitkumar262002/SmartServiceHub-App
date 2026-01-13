package com.smartservicehub.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlin.math.sin
import kotlin.random.Random
import com.smartservicehub.ui.components.StandardBackground

@Composable
fun PaymentSuccessScreen(
    onDone: () -> Unit
) {
    var checkVisible by remember { mutableStateOf(false) }
    var summaryVisible by remember { mutableStateOf(false) }
    
    LaunchedEffect(Unit) {
        delay(300)
        checkVisible = true
        delay(600)
        summaryVisible = true
    }

    StandardBackground(starCount = 100) {
        ConfettiEffect()

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(60.dp))
            
            // Animated Checkmark
            Box(
                modifier = Modifier
                    .size(100.dp)
                    .graphicsLayer {
                        scaleX = if (checkVisible) 1.1f else 0f
                        scaleY = if (checkVisible) 1.1f else 0f
                    },
                contentAlignment = Alignment.Center
            ) {
                Surface(
                    shape = CircleShape,
                    color = Color(0xFF4CAF50),
                    modifier = Modifier.fillMaxSize(),
                    shadowElevation = 10.dp
                ) {}
                Icon(
                    Icons.Default.Check, 
                    contentDescription = null, 
                    tint = Color.White, 
                    modifier = Modifier.size(60.dp)
                )
            }
            
            Spacer(modifier = Modifier.height(32.dp))
            
            Text(
                "Order Placed!",
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.Black,
                color = Color.White
            )
            
            Text(
                "Thank you for choosing SmartServiceHub",
                style = MaterialTheme.typography.bodyMedium,
                color = Color.Gray,
                modifier = Modifier.padding(top = 8.dp)
            )

            Spacer(modifier = Modifier.height(40.dp))

            // Order Summary Card (Amazon Style)
            AnimatedVisibility(
                visible = summaryVisible,
                enter = fadeIn() + expandVertically()
            ) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF161922).copy(alpha = 0.8f)),
                    shape = RoundedCornerShape(24.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.05f))
                ) {
                    Column(modifier = Modifier.padding(24.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text("SERVICE DATE", color = Color.Gray, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                Text("Today, 2:00 PM", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text("TOTAL PAID", color = Color.Gray, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                Text("₹1,249", color = Color(0xFF4CAF50), fontWeight = FontWeight.Black, fontSize = 18.sp)
                            }
                        }
                        
                        Spacer(modifier = Modifier.height(24.dp))
                        HorizontalDivider(color = Color.White.copy(alpha = 0.05f))
                        Spacer(modifier = Modifier.height(20.dp))
                        
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Surface(
                                modifier = Modifier.size(40.dp),
                                shape = RoundedCornerShape(8.dp),
                                color = Color.White.copy(alpha = 0.05f)
                            ) {
                                Icon(Icons.Default.Info, null, tint = Color.Gray, modifier = Modifier.padding(8.dp))
                            }
                            Spacer(modifier = Modifier.width(16.dp))
                            Text(
                                "Your professional Rahul will arrive at your home address in 15 mins.",
                                color = Color.LightGray,
                                fontSize = 13.sp,
                                lineHeight = 18.sp
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            // Actions
            Button(
                onClick = onDone,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
            ) {
                Text("Track My Order", fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
            }
            
            TextButton(
                onClick = onDone,
                modifier = Modifier.padding(top = 16.dp)
            ) {
                Text("Continue Shopping", color = Color.Gray, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun ConfettiEffect() {
    val infiniteTransition = rememberInfiniteTransition(label = "confetti")
    val time by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(3000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "time"
    )
    
    val particles = remember {
        List(60) {
            ConfettiParticle(
                x = Random.nextFloat(),
                y = Random.nextFloat() * -1f, 
                color = randomConfettiColor(),
                speed = Random.nextFloat() * 0.4f + 0.15f
            )
        }
    }

    Canvas(modifier = Modifier.fillMaxSize()) {
        val width = size.width
        val height = size.height
        
        particles.forEach { p ->
            val yPos = (p.y + (time * p.speed * 3)) % 1.5f 
            val xPos = p.x + (sin(time * 8f + p.y * 12) * 0.03f) 
            
            if (yPos < 1.1f) {
                drawRect(
                    color = p.color,
                    topLeft = Offset(xPos * width, yPos * height),
                    size = androidx.compose.ui.geometry.Size(6.dp.toPx(), 4.dp.toPx())
                )
            }
        }
    }
}

data class ConfettiParticle(
    val x: Float, 
    val y: Float, 
    val color: Color,
    val speed: Float
)

fun randomConfettiColor(): Color {
    return listOf(
        Color(0xFFFFD700), Color(0xFFFF4D4D), Color(0xFF4CAF50), 
        Color(0xFF2196F3), Color(0xFFFF00FF), Color(0xFF00FFFF)
    ).random()
}
