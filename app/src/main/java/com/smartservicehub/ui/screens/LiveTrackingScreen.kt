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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.smartservicehub.ui.components.LeafletTrackingView
import com.smartservicehub.ui.components.StandardBackground

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LiveTrackingScreen(
    bookingId: String,
    onBack: () -> Unit,
    onChatClick: () -> Unit
) {
    var showContactSheet by remember { mutableStateOf(false) }

    StandardBackground(starCount = 50) {
        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                CenterAlignedTopAppBar(
                    title = { 
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("Live Tracking", fontWeight = FontWeight.Black, color = Color.White)
                            Text("ID: #$bookingId", fontSize = 12.sp, color = Color.Gray)
                        }
                    },
                    navigationIcon = {
                        IconButton(onClick = onBack) {
                            Icon(Icons.Default.ArrowBackIosNew, null, tint = Color.White, modifier = Modifier.size(20.dp))
                        }
                    },
                    colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = Color.Transparent)
                )
            }
        ) { padding ->
            Box(Modifier.fillMaxSize()) {
                // Full Screen Leaflet Map
                LeafletTrackingView(
                    driverLat = 19.0760,
                    driverLng = 72.8777,
                    customerLat = 19.1000,
                    customerLng = 72.9000,
                    modifier = Modifier.fillMaxSize()
                )

                // Top Floating Info
                Surface(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(top = padding.calculateTopPadding() + 20.dp)
                        .padding(horizontal = 20.dp),
                    shape = RoundedCornerShape(20.dp),
                    color = Color(0xFF161922).copy(alpha = 0.95f),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.1f))
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(color = Color(0xFF27ae60), shape = CircleShape, modifier = Modifier.size(10.dp)) {}
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text("Arriving in 12 mins", color = Color.White, fontWeight = FontWeight.Black, fontSize = 16.sp)
                            Text("Pro is 2.4 km away from you", color = Color.Gray, fontSize = 12.sp)
                        }
                    }
                }

                // Bottom Floating Sheet-like UI
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp))
                        .background(Color(0xFF161922))
                        .padding(24.dp)
                ) {
                    // Professional Info
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            modifier = Modifier.size(60.dp),
                            shape = CircleShape,
                            color = Color.White.copy(alpha = 0.1f)
                        ) {
                            AsyncImage(
                                model = "https://images.unsplash.com/photo-1540560339329-e1b0a9c0cea4",
                                contentDescription = null,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.clip(CircleShape)
                            )
                        }
                        Spacer(Modifier.width(16.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Rahul Sharma", color = Color.White, fontWeight = FontWeight.Black, fontSize = 18.sp)
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Star, null, tint = Color(0xFFff9f1c), modifier = Modifier.size(14.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("4.9 (240+ jobs)", color = Color.Gray, fontSize = 12.sp)
                            }
                        }
                        
                        IconButton(
                            onClick = onChatClick,
                            modifier = Modifier.background(Color.White.copy(alpha = 0.05f), CircleShape)
                        ) {
                            Icon(Icons.Default.Chat, null, tint = Color.White)
                        }
                        Spacer(Modifier.width(8.dp))
                        IconButton(
                            onClick = { showContactSheet = true },
                            modifier = Modifier.background(Color(0xFFff9f1c), CircleShape)
                        ) {
                            Icon(Icons.Default.Call, null, tint = Color.White)
                        }
                    }

                    Spacer(Modifier.height(24.dp))
                    
                    Text("Safety Protocol: Verified Pro • Sanitized Kit • Masked", color = Color.LightGray, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    
                    Spacer(Modifier.height(16.dp))
                    
                    LinearProgressIndicator(
                        progress = { 0.65f },
                        modifier = Modifier.fillMaxWidth().height(6.dp).clip(CircleShape),
                        color = Color(0xFFff9f1c),
                        trackColor = Color.White.copy(alpha = 0.1f)
                    )
                }
            }
        }
    }

    if (showContactSheet) {
        ModalBottomSheet(
            onDismissRequest = { showContactSheet = false },
            containerColor = Color(0xFF161922),
            dragHandle = { BottomSheetDefaults.DragHandle(color = Color.Gray) }
        ) {
            Column(modifier = Modifier.padding(24.dp).padding(bottom = 32.dp)) {
                Text("Contact Rahul Sharma", color = Color.White, fontWeight = FontWeight.Black, fontSize = 20.sp)
                Spacer(Modifier.height(24.dp))
                
                ContactOption(
                    icon = Icons.Default.Call,
                    title = "Call Professional",
                    subtitle = "Standard call rates apply",
                    onClick = { /* Call logic */ }
                )
                
                Spacer(Modifier.height(16.dp))
                
                ContactOption(
                    icon = Icons.Default.Chat,
                    title = "In-App Chat",
                    subtitle = "Secure and history saved",
                    onClick = {
                        showContactSheet = false
                        onChatClick()
                    }
                )

                Spacer(Modifier.height(16.dp))

                ContactOption(
                    icon = Icons.Default.SupportAgent,
                    title = "SmartService Help",
                    subtitle = "Contact support for any issues",
                    onClick = { /* Support logic */ }
                )
            }
        }
    }
}

@Composable
private fun ContactOption(icon: androidx.compose.ui.graphics.vector.ImageVector, title: String, subtitle: String, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        color = Color.White.copy(alpha = 0.05f),
        shape = RoundedCornerShape(16.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp).fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, null, tint = Color(0xFFff9f1c), modifier = Modifier.size(24.dp))
            Spacer(Modifier.width(16.dp))
            Column {
                Text(title, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                Text(subtitle, color = Color.Gray, fontSize = 12.sp)
            }
        }
    }
}
