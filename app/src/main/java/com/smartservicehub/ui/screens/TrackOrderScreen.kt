package com.smartservicehub.ui.screens

import android.content.Intent
import android.net.Uri
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.smartservicehub.ui.components.StandardBackground
import com.smartservicehub.ui.components.LeafletTrackingView

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TrackOrderScreen(
    bookingId: String?,
    onBack: () -> Unit,
    onCallClick: () -> Unit,
    onChatClick: (String) -> Unit
) {
    val context = LocalContext.current
    var showStreetView by remember { mutableStateOf(false) }
    var showContactSheet by remember { mutableStateOf(false) }
    var isSimulatingCall by remember { mutableStateOf(false) }
    
    val currentPhase = 3 
    
    StandardBackground(starCount = 60) {
        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                CenterAlignedTopAppBar(
                    title = { Text("Track Live Delivery", fontWeight = FontWeight.Black, color = Color.White) },
                    navigationIcon = {
                        IconButton(onClick = onBack) {
                            Icon(Icons.Default.ArrowBackIosNew, null, tint = Color.White, modifier = Modifier.size(20.dp))
                        }
                    },
                    colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = Color.Transparent)
                )
            }
        ) { padding ->
            Column(
                modifier = Modifier
                    .padding(padding)
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
            ) {
                // Map Container
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(280.dp)
                        .padding(16.dp)
                        .clip(RoundedCornerShape(32.dp)),
                    color = Color(0xFF161922).copy(alpha = 0.8f),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.1f))
                ) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        LeafletTrackingView(
                            driverLat = 19.0760,
                            driverLng = 72.8777,
                            customerLat = 19.1000,
                            customerLng = 72.9000
                        )
                        
                        Surface(
                            color = Color(0xFF4D5BF0).copy(alpha = 0.9f),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.padding(16.dp).align(Alignment.TopStart)
                        ) {
                            Text("IN PROGRESS", color = Color.White, modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp), fontWeight = FontWeight.Black, fontSize = 11.sp)
                        }
                    }
                }

                // ETA Section
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("ESTIMATED ARRIVAL", color = Color.Gray, fontSize = 10.sp, fontWeight = FontWeight.Black)
                        Text("8 - 12 Mins", color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 24.sp)
                    }
                    Surface(color = Color(0xFF00b894).copy(alpha = 0.1f), shape = RoundedCornerShape(12.dp)) {
                        Text("ON TIME", color = Color(0xFF00b894), modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp), fontWeight = FontWeight.Black, fontSize = 12.sp)
                    }
                }

                Spacer(Modifier.height(24.dp))
                TrackingProgressCard(currentPhase)
                
                Spacer(Modifier.height(24.dp))
                StatusTimelineSection()

                Spacer(Modifier.height(24.dp))

                // Pro Profile Card
                Surface(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                    shape = RoundedCornerShape(32.dp),
                    color = Color(0xFF1E1E2E).copy(alpha = 0.9f),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.1f))
                ) {
                    Column(modifier = Modifier.padding(24.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Surface(modifier = Modifier.size(60.dp), shape = CircleShape, color = Color.DarkGray) {
                                Icon(Icons.Default.Person, null, modifier = Modifier.padding(12.dp), tint = Color.White)
                            }
                            Spacer(Modifier.width(16.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Rahul Sharma", fontWeight = FontWeight.Black, fontSize = 20.sp, color = Color.White)
                                Text("Premium Partner • 4.9 ★", color = Color(0xFFF9A826), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                            FilledIconButton(
                                onClick = { showContactSheet = true },
                                colors = IconButtonDefaults.filledIconButtonColors(containerColor = Color(0xFFff9f1c)),
                                modifier = Modifier.size(54.dp)
                            ) {
                                Icon(Icons.Default.ContactSupport, null, tint = Color.White)
                            }
                        }

                        Spacer(Modifier.height(24.dp))
                        HorizontalDivider(color = Color.White.copy(alpha = 0.05f))
                        Spacer(Modifier.height(24.dp))

                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Button(
                                onClick = { showStreetView = true },
                                modifier = Modifier.fillMaxWidth().height(56.dp),
                                shape = RoundedCornerShape(16.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF6C63FF))
                            ) {
                                Icon(Icons.Default.Streetview, null)
                                Spacer(Modifier.width(12.dp))
                                Text("See House (Street View)", fontWeight = FontWeight.Bold)
                            }

                            Button(
                                onClick = {
                                    val gmmIntentUri = Uri.parse("google.navigation:q=19.1000,72.9000")
                                    val mapIntent = Intent(Intent.ACTION_VIEW, gmmIntentUri)
                                    mapIntent.setPackage("com.google.android.apps.maps")
                                    context.startActivity(mapIntent)
                                },
                                modifier = Modifier.fillMaxWidth().height(56.dp),
                                shape = RoundedCornerShape(16.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4D5BF0))
                            ) {
                                Icon(Icons.Default.Navigation, null)
                                Spacer(Modifier.width(12.dp))
                                Text("Google Maps Navigation", fontWeight = FontWeight.Bold)
                            }
                            
                            TextButton(
                                onClick = { onChatClick(bookingId ?: "unknown") },
                                modifier = Modifier.fillMaxWidth(),
                                colors = ButtonDefaults.textButtonColors(contentColor = Color(0xFF00C9FF))
                            ) {
                                Icon(Icons.Default.Chat, null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(8.dp))
                                Text("Chat with Rahul Sharma", fontSize = 14.sp, fontWeight = FontWeight.Black)
                            }
                        }
                    }
                }
                Spacer(Modifier.height(40.dp))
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
                Text("Professional Contact", color = Color.White, fontWeight = FontWeight.Black, fontSize = 20.sp)
                Spacer(Modifier.height(24.dp))
                ContactOption(
                    icon = Icons.Default.Call,
                    title = "Call Rahul Sharma",
                    subtitle = "Privacy protected call",
                    onClick = { 
                        showContactSheet = false
                        isSimulatingCall = true
                    }
                )
                Spacer(Modifier.height(16.dp))
                ContactOption(
                    icon = Icons.Default.Chat,
                    title = "In-App Message",
                    subtitle = "Always free and secure",
                    onClick = {
                        showContactSheet = false
                        onChatClick(bookingId ?: "unknown")
                    }
                )
                Spacer(Modifier.height(16.dp))
                ContactOption(
                    icon = Icons.Default.Emergency,
                    title = "SmartService Support",
                    subtitle = "Dispute or safety issue",
                    onClick = { showContactSheet = false }
                )
            }
        }
    }

    if (isSimulatingCall) {
        CallSimulationOverlay(onEndCall = { isSimulatingCall = false })
    }

    if (showStreetView) {
        Dialog(onDismissRequest = { showStreetView = false }, properties = DialogProperties(usePlatformDefaultWidth = false)) {
            Surface(modifier = Modifier.fillMaxSize(), color = Color.Black) {
                Column {
                    Row(modifier = Modifier.fillMaxWidth().padding(16.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("House Preview", color = Color.White, fontWeight = FontWeight.Black, fontSize = 20.sp)
                        IconButton(onClick = { showStreetView = false }) { Icon(Icons.Default.Close, null, tint = Color.White) }
                    }
                    AndroidView(modifier = Modifier.fillMaxSize(), factory = { ctx ->
                        WebView(ctx).apply {
                            settings.javaScriptEnabled = true
                            webViewClient = WebViewClient()
                            loadUrl("https://www.google.com/maps/@?api=1&map_action=pano&viewpoint=19.1000,72.9000")
                        }
                    })
                }
            }
        }
    }
}

@Composable
fun StatusTimelineSection() {
    val events = listOf(
        "Professional is on the way" to "11:45 AM",
        "Materials picked up from hub" to "11:30 AM",
        "Professional reached service center" to "11:10 AM",
        "Service request accepted by pro" to "10:55 AM"
    )

    Surface(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
        shape = RoundedCornerShape(24.dp),
        color = Color.White.copy(alpha = 0.03f),
        border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.05f))
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Text("SERVICE TIMELINE", color = Color.Gray, fontSize = 10.sp, fontWeight = FontWeight.Black, letterSpacing = 1.sp)
            Spacer(Modifier.height(16.dp))
            events.forEachIndexed { index, event ->
                Row(verticalAlignment = Alignment.Top) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Surface(shape = CircleShape, modifier = Modifier.size(8.dp), color = if (index == 0) Color(0xFF00C9FF) else Color.Gray.copy(alpha = 0.5f)) {}
                        if (index != events.size - 1) {
                            Box(modifier = Modifier.width(1.dp).height(30.dp).background(Color.Gray.copy(alpha = 0.2f)))
                        }
                    }
                    Spacer(Modifier.width(16.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(event.first, color = if (index == 0) Color.White else Color.Gray, fontSize = 13.sp, fontWeight = if (index == 0) FontWeight.Bold else FontWeight.Medium)
                        Text(event.second, color = Color.Gray, fontSize = 11.sp)
                    }
                }
            }
        }
    }
}

@Composable
fun CallSimulationOverlay(onEndCall: () -> Unit) {
    Dialog(onDismissRequest = onEndCall, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Surface(modifier = Modifier.fillMaxSize(), color = Color(0xFF0F172A)) {
            Column(modifier = Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                Surface(modifier = Modifier.size(120.dp), shape = CircleShape, color = Color.White.copy(alpha = 0.1f)) {
                    Box(contentAlignment = Alignment.Center) { Icon(Icons.Default.Person, null, modifier = Modifier.size(64.dp), tint = Color.White) }
                }
                Spacer(Modifier.height(32.dp))
                Text("Rahul Sharma", color = Color.White, fontWeight = FontWeight.Black, fontSize = 28.sp)
                Text("Connecting securely...", color = Color(0xFF00C9FF), fontSize = 16.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(100.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(40.dp)) {
                    IconButton(onClick = {}, modifier = Modifier.size(64.dp).background(Color.White.copy(alpha = 0.1f), CircleShape)) { Icon(Icons.Default.MicOff, null, tint = Color.White) }
                    IconButton(onClick = onEndCall, modifier = Modifier.size(72.dp).background(Color.Red, CircleShape)) { Icon(Icons.Default.CallEnd, null, tint = Color.White, modifier = Modifier.size(32.dp)) }
                    IconButton(onClick = {}, modifier = Modifier.size(64.dp).background(Color.White.copy(alpha = 0.1f), CircleShape)) { Icon(Icons.Default.VolumeUp, null, tint = Color.White) }
                }
            }
        }
    }
}

@Composable
private fun ContactOption(icon: androidx.compose.ui.graphics.vector.ImageVector, title: String, subtitle: String, onClick: () -> Unit) {
    Surface(onClick = onClick, color = Color.White.copy(alpha = 0.05f), shape = RoundedCornerShape(16.dp)) {
        Row(modifier = Modifier.padding(16.dp).fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, null, tint = Color(0xFFff9f1c), modifier = Modifier.size(24.dp))
            Spacer(Modifier.width(16.dp))
            Column {
                Text(title, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                Text(subtitle, color = Color.Gray, fontSize = 12.sp)
            }
        }
    }
}

@Composable
fun TrackingProgressCard(currentPhase: Int) {
    Surface(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp), shape = RoundedCornerShape(24.dp), color = Color.White.copy(alpha = 0.05f), border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.1f))) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                TrackingDot("Placed", currentPhase >= 1)
                ProgressLine(currentPhase >= 2)
                TrackingDot("Preparing", currentPhase >= 2)
                ProgressLine(currentPhase >= 3)
                TrackingDot("On Way", currentPhase >= 3)
                ProgressLine(currentPhase >= 4)
                TrackingDot("Arrived", currentPhase >= 4)
            }
        }
    }
}

@Composable
fun TrackingDot(label: String, active: Boolean) {
    val scale by animateFloatAsState(if (active) 1.2f else 1f)
    val color = if (active) Color(0xFFF9A826) else Color.Gray.copy(alpha = 0.5f)
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(modifier = Modifier.size(16.dp).graphicsLayer(scaleX = scale, scaleY = scale).clip(CircleShape).background(color).border(2.dp, if (active) Color.White.copy(alpha = 0.5f) else Color.Transparent, CircleShape))
        Spacer(Modifier.height(8.dp))
        Text(label, color = if (active) Color.White else Color.Gray, fontSize = 10.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun RowScope.ProgressLine(active: Boolean) {
    val progress by animateFloatAsState(if (active) 1f else 0f, tween(1000))
    Box(modifier = Modifier.weight(1f).height(4.dp).clip(RoundedCornerShape(2.dp)).background(Color.Gray.copy(alpha = 0.2f))) {
        Box(modifier = Modifier.fillMaxWidth(progress).fillMaxHeight().background(Brush.horizontalGradient(listOf(Color(0xFFff9f1c), Color(0xFFff5e00)))))
    }
}
