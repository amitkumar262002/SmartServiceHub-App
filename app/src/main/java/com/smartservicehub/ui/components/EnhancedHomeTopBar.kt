package com.smartservicehub.ui.components

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.res.painterResource
import com.smartservicehub.R
import androidx.compose.foundation.Image
import androidx.compose.ui.layout.ContentScale
import kotlinx.coroutines.delay

private val AppYellow = Color(0xFFFFBF00)
private val CardBg = Color(0xFF151515).copy(alpha = 0.9f)

@Composable
fun EnhancedHomeTopBar(
    currentLocation: String,
    onLocationClick: () -> Unit,
    onLogoClick: () -> Unit,
    onNotificationClick: () -> Unit,
    onCartClick: () -> Unit
) {
    var notificationCount by remember { mutableStateOf(3) }
    var cartCount by remember { mutableStateOf(2) }
    
    val infiniteTransition = rememberInfiniteTransition(label = "logo")
    val logoScale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.05f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "logo_scale"
    )

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        colors = CardDefaults.cardColors(containerColor = CardBg),
        shape = RoundedCornerShape(20.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.clickable { onLogoClick() }
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .graphicsLayer(scaleX = logoScale, scaleY = logoScale),
                        contentAlignment = Alignment.Center
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.anamika_ai_logo),
                            contentDescription = "Hub",
                            modifier = Modifier.fillMaxSize().clip(CircleShape),
                            contentScale = ContentScale.Crop
                        )
                    }
                    
                    Spacer(modifier = Modifier.width(12.dp))
                    
                    Column {
                        Text(
                            "SmartServiceHub",
                            color = AppYellow,
                            fontWeight = FontWeight.Black,
                            fontSize = 18.sp
                        )
                        Text(
                            "PREMIUM NETWORK",
                            color = Color.White.copy(alpha = 0.6f),
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    NotificationBadge(count = notificationCount, onClick = onNotificationClick)
                    CartBadge(count = cartCount, onClick = onCartClick)
                }
            }
            
            Spacer(modifier = Modifier.height(12.dp))
            
            LocationSelector(currentLocation = currentLocation, onLocationClick = onLocationClick)
        }
    }
}

@Composable
fun NotificationBadge(count: Int, onClick: () -> Unit) {
    Box(modifier = Modifier.clickable { onClick() }) {
        IconButton(
            onClick = onClick,
            modifier = Modifier.size(36.dp).background(Color.White.copy(alpha = 0.05f), CircleShape)
        ) {
            Icon(Icons.Default.Notifications, null, tint = AppYellow, modifier = Modifier.size(18.dp))
        }
        if (count > 0) {
            Surface(
                color = Color.Red,
                shape = CircleShape,
                modifier = Modifier.size(16.dp).align(Alignment.TopEnd)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(text = count.toString(), color = Color.White, fontSize = 8.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun CartBadge(count: Int, onClick: () -> Unit) {
    Box(modifier = Modifier.clickable { onClick() }) {
        IconButton(
            onClick = onClick,
            modifier = Modifier.size(36.dp).background(Color.White.copy(alpha = 0.05f), CircleShape)
        ) {
            Icon(Icons.Default.ShoppingCart, null, tint = AppYellow, modifier = Modifier.size(18.dp))
        }
        if (count > 0) {
            Surface(
                color = AppYellow,
                shape = CircleShape,
                modifier = Modifier.size(16.dp).align(Alignment.TopEnd)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(text = count.toString(), color = Color.Black, fontSize = 8.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun LocationSelector(currentLocation: String, onLocationClick: () -> Unit) {
    Surface(
        onClick = onLocationClick,
        modifier = Modifier.fillMaxWidth(),
        color = Color.White.copy(alpha = 0.03f),
        shape = RoundedCornerShape(12.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, AppYellow.copy(alpha = 0.1f))
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.LocationOn, null, tint = AppYellow, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text("Location", color = Color.White.copy(alpha = 0.4f), fontSize = 8.sp, fontWeight = FontWeight.Bold)
                    Text(currentLocation, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Black)
                }
            }
            Icon(Icons.Default.ExpandMore, null, tint = AppYellow, modifier = Modifier.size(16.dp))
        }
    }
}
