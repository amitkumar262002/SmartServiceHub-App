package com.smartservicehub.app.ui.screens.orders

import androidx.compose.foundation.*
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.smartservicehub.shared.network.Order

@Composable
fun OrderTrackingScreen(order: Order, onChatClick: () -> Unit, onSupportClick: () -> Unit) {
    Box(modifier = Modifier.fillMaxSize().background(Color(0xFF0A0A0A))) {
        // Map Area (Placeholder)
        Box(modifier = Modifier.fillMaxSize().background(Color(0xFF151515))) {
            // Simulated Map Grid lines
            Canvas(modifier = Modifier.fillMaxSize()) {
                // Draw some cyberpunk lines to simulate a tech-map
            }

            // Pulse Animation Placeholder
            Box(
                    modifier =
                            Modifier.align(Alignment.Center)
                                    .size(24.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFF10D5C2))
            )
        }

        // Bottom Info Card
        Surface(
                modifier = Modifier.align(Alignment.BottomCenter).fillMaxWidth(),
                color = Color(0xFF1A1A1A).copy(alpha = 0.95f),
                shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp),
                border = BorderStroke(1.dp, Color(0xFF333333))
        ) {
            Column(modifier = Modifier.padding(24.dp)) {
                Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                                "Status: ${order.status.uppercase()}",
                                color = Color(0xFF10D5C2),
                                fontWeight = FontWeight.ExtraBold
                        )
                        Text(
                                "ETA: 15 Minutes",
                                color = Color.White,
                                style = MaterialTheme.typography.titleMedium
                        )
                    }
                    IconButton(
                            onClick = onChatClick,
                            modifier =
                                    Modifier.size(56.dp).background(Color(0xFFFFD700), CircleShape)
                    ) { Icon(Icons.Default.Chat, contentDescription = null, tint = Color.Black) }
                }

                Divider(modifier = Modifier.padding(vertical = 20.dp), color = Color.DarkGray)

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(modifier = Modifier.size(50.dp).clip(CircleShape).background(Color.Gray))
                    Spacer(modifier = Modifier.width(16.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                                "Digital Provider ID: ${order.provider_id.take(8)}",
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                    Icons.Default.Star,
                                    contentDescription = null,
                                    tint = Color(0xFFFFD700),
                                    modifier = Modifier.size(14.dp)
                            )
                            Text(
                                    " 4.9 Service Rating",
                                    color = Color.Gray,
                                    style = MaterialTheme.typography.labelSmall
                            )
                        }
                    }
                    IconButton(onClick = { /* Call */}) {
                        Icon(
                                Icons.Default.Phone,
                                contentDescription = null,
                                tint = Color(0xFF10D5C2)
                        )
                    }
                }

                Button(
                        onClick = onSupportClick,
                        modifier = Modifier.fillMaxWidth().padding(top = 24.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                        border = BorderStroke(1.dp, Color.DarkGray),
                        shape = RoundedCornerShape(12.dp)
                ) { Text("Support Hotline", color = Color.White) }
            }
        }
    }
}
