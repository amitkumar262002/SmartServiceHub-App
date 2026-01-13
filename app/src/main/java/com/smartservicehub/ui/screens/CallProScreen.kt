package com.smartservicehub.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.smartservicehub.ui.components.StandardBackground

@Composable
fun CallProScreen(
    bookingId: String?,
    onBack: () -> Unit
) {
    val infiniteTransition = rememberInfiniteTransition(label = "calling")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.2f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse"
    )

    StandardBackground(starCount = 40) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                "SECURE LINE",
                color = Color(0xFF00C9FF),
                fontWeight = FontWeight.Black,
                letterSpacing = 2.sp,
                fontSize = 12.sp
            )
            
            Spacer(Modifier.height(40.dp))

            // Pro Avatar with Pulse
            Box(contentAlignment = Alignment.Center) {
                Box(
                    modifier = Modifier
                        .size(160.dp)
                        .scale(pulseScale)
                        .background(Color(0xFF4CAF50).copy(alpha = 0.1f), CircleShape)
                )
                Surface(
                    modifier = Modifier.size(130.dp),
                    shape = CircleShape,
                    border = androidx.compose.foundation.BorderStroke(4.dp, Color(0xFF4CAF50)),
                    color = Color.DarkGray
                ) {
                    AsyncImage(
                        model = "https://i.pravatar.cc/300?u=pro_rahul",
                        contentDescription = null,
                        contentScale = ContentScale.Crop
                    )
                }
            }

            Spacer(Modifier.height(32.dp))

            Text(
                "Rahul Sharma",
                color = Color.White,
                fontWeight = FontWeight.Black,
                fontSize = 28.sp
            )
            Text(
                "Connecting via Secure Proxy...",
                color = Color.Gray,
                fontSize = 14.sp,
                modifier = Modifier.padding(top = 8.dp)
            )

            Spacer(Modifier.height(80.dp))

            // Action Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                ActionBubble(Icons.Default.MicNone, "Mute", Color.White.copy(alpha = 0.1f))
                ActionBubble(Icons.Default.CallEnd, "End", Color.Red) { onBack() }
                ActionBubble(Icons.Default.VolumeUp, "Speaker", Color.White.copy(alpha = 0.1f))
            }

            Spacer(Modifier.height(60.dp))
            
            Surface(
                color = Color.White.copy(alpha = 0.05f),
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier.padding(horizontal = 40.dp)
            ) {
                Row(
                    Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.Shield, null, tint = Color(0xFF4CAF50), modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(12.dp))
                    Text(
                        "Your number is hidden for privacy",
                        color = Color.LightGray,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }
    }
}

@Composable
fun ActionBubble(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String, color: Color, onClick: () -> Unit = {}) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Surface(
            onClick = onClick,
            modifier = Modifier.size(70.dp),
            shape = CircleShape,
            color = color,
            contentColor = if (color == Color.Red) Color.White else Color.White
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(icon, null, modifier = Modifier.size(28.dp))
            }
        }
        Text(label, color = Color.Gray, fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 12.dp))
    }
}
