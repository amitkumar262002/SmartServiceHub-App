package com.smartservicehub.ui.components

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import kotlinx.coroutines.delay

private val AppYellow = Color(0xFFFFBF00)
private val CardBg = Color(0xFF151515)
private val AppGreen = Color(0xFF00CC00)

data class TrendingService(
    val id: String,
    val name: String,
    val category: String,
    val price: Double,
    val rating: Float,
    val bookings: Int,
    val imageUrl: String,
    val hot: Boolean = false
)

@Composable
fun TrendingServicesSection(onServiceClick: (String) -> Unit) {
    val trendingServices = remember {
        listOf(
            TrendingService("t1", "Full Villa Deep Clean", "DEEP CLEAN", 4999.0, 4.9f, 120, "https://images.unsplash.com/photo-1581578731548-c64695ce6958?q=80&w=400", true),
            TrendingService("t2", "Smart AC Overhaul", "APPLIANCE", 1499.0, 4.8f, 350, "https://images.unsplash.com/photo-1621905235276-24e1837937ce?q=80&w=400", true),
            TrendingService("t3", "Express Car Detailing", "AUTO", 1999.0, 4.7f, 210, "https://images.unsplash.com/photo-1556911223-e452028ea097?q=80&w=400")
        )
    }

    Column(modifier = Modifier.padding(vertical = 16.dp).fillMaxWidth()) {
        Row(modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Column {
                Text("MARKET TRENDS", color = AppYellow, fontWeight = FontWeight.Black, fontSize = 20.sp, letterSpacing = 1.sp)
                Text("High-demand enterprise solutions", color = Color.White.copy(alpha = 0.6f), fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }
            Icon(Icons.Default.TrendingUp, null, tint = AppYellow, modifier = Modifier.size(24.dp))
        }

        Spacer(Modifier.height(16.dp))

        LazyRow(contentPadding = PaddingValues(horizontal = 20.dp), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            items(trendingServices) { service ->
                TrendingServiceCard(service = service, onServiceClick = onServiceClick)
            }
        }
    }
}

@Composable
fun TrendingServiceCard(service: TrendingService, onServiceClick: (String) -> Unit) {
    Card(
        modifier = Modifier.width(200.dp).clickable { onServiceClick(service.id) },
        colors = CardDefaults.cardColors(containerColor = CardBg),
        shape = RoundedCornerShape(20.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
    ) {
        Column {
            Box {
                AsyncImage(model = service.imageUrl, contentDescription = null, modifier = Modifier.height(110.dp).fillMaxWidth(), contentScale = androidx.compose.ui.layout.ContentScale.Crop)
                if (service.hot) {
                    Surface(color = AppYellow, shape = RoundedCornerShape(bottomEnd = 12.dp), modifier = Modifier.align(Alignment.TopStart)) {
                        Text("TOP ROLE", color = Color.Black, fontWeight = FontWeight.Black, fontSize = 8.sp, modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp))
                    }
                }
            }
            
            Column(modifier = Modifier.padding(12.dp)) {
                Text(service.category, color = AppYellow, fontWeight = FontWeight.Black, fontSize = 9.sp)
                Text(service.name, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp, maxLines = 1)
                Spacer(modifier = Modifier.height(8.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("₹${service.price.toInt()}", color = Color.White, fontWeight = FontWeight.Black, fontSize = 16.sp)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Star, null, tint = AppYellow, modifier = Modifier.size(12.dp))
                        Text(String.format("%.1f", service.rating), color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
                Button(
                    onClick = { onServiceClick(service.id) },
                    modifier = Modifier.fillMaxWidth().height(40.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = AppYellow, contentColor = Color.Black),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text("BOOK NOW", fontWeight = FontWeight.Black, fontSize = 12.sp)
                }
            }
        }
    }
}
