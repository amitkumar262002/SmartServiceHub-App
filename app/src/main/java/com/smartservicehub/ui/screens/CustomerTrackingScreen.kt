package com.smartservicehub.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.*
import com.smartservicehub.shared.theme.DarkCardBG
import com.smartservicehub.shared.theme.OrangeGradient
import com.smartservicehub.shared.theme.ScreenBG
import com.smartservicehub.shared.theme.SuccessGreen

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CustomerTrackingScreen(orderId: String, onBack: () -> Unit) {
    val context = LocalContext.current
    
    // Simulate driver location (In production, collect from shared repository flow)
    val driverLoc = LatLng(28.6273, 77.3725)
    val customerLoc = LatLng(28.6300, 77.3800)
    
    val cameraPositionState = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(driverLoc, 15f)
    }

    Scaffold(
        containerColor = ScreenBG,
        topBar = {
            TopAppBar(
                title = { Text("Track Live Delivery", fontWeight = FontWeight.Black) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, null)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = ScreenBG)
            )
        }
    ) { padding ->
        Box(modifier = Modifier.padding(padding).fillMaxSize()) {
            GoogleMap(
                modifier = Modifier.fillMaxSize(),
                cameraPositionState = cameraPositionState,
                uiSettings = MapUiSettings(zoomControlsEnabled = false)
            ) {
                Marker(
                    state = MarkerState(position = driverLoc),
                    title = "Professional",
                    snippet = "Rahul Sharma"
                )
                Marker(
                    state = MarkerState(position = customerLoc),
                    title = "Your Location"
                )
            }
            
            // ETA Floating Card
            Surface(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(20.dp),
                color = DarkCardBG,
                shape = RoundedCornerShape(16.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.1f))
            ) {
                Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Call, null, tint = SuccessGreen, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(12.dp))
                    Text("Arriving in 8 mins", fontWeight = FontWeight.Bold, color = Color.White)
                }
            }
            
            // Bottom Info Card
            Surface(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth(),
                color = DarkCardBG,
                shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp)
            ) {
                Column(modifier = Modifier.padding(24.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(modifier = Modifier.size(50.dp), shape = CircleShape, color = Color.Gray.copy(alpha = 0.1f)) {
                            // Professional Avatar
                        }
                        Spacer(Modifier.width(16.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Rahul Sharma", fontWeight = FontWeight.Black, fontSize = 20.sp)
                            Text("Professional Partner • 4.9 ★", color = Color(0xFFF9A826), fontSize = 12.sp)
                        }
                        
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            FilledIconButton(
                                onClick = { context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:9876543210"))) },
                                colors = IconButtonDefaults.filledIconButtonColors(containerColor = Color.White.copy(alpha = 0.05f))
                            ) {
                                Icon(Icons.Default.Call, null, tint = Color.White)
                            }
                            FilledIconButton(
                                onClick = { /* Chat */ },
                                colors = IconButtonDefaults.filledIconButtonColors(containerColor = Color.White.copy(alpha = 0.05f))
                            ) {
                                Icon(Icons.Default.Chat, null, tint = Color.White)
                            }
                        }
                    }
                    
                    Spacer(Modifier.height(24.dp))
                    
                    Button(
                        onClick = { /* Help */ },
                        modifier = Modifier.fillMaxWidth().height(56.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                        contentPadding = PaddingValues()
                    ) {
                        Box(
                            modifier = Modifier.fillMaxSize().background(OrangeGradient),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("NEED HELP?", fontWeight = FontWeight.Black)
                        }
                    }
                }
            }
        }
    }
}
