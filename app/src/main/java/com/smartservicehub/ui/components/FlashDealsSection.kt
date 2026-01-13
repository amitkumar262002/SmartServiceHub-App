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

data class FlashDeal(
    val id: String,
    val title: String,
    val originalPrice: Double,
    val discountPrice: Double,
    val discountPercent: Int,
    val timeLeft: String,
    val imageUrl: String,
    val claimed: Int,
    val totalAvailable: Int
)

@Composable
fun FlashDealsSection(onDealClick: (String) -> Unit) {
    val flashDeals = remember {
        listOf(
            FlashDeal("f1", "Premium Sofa Cleaning", 2499.0, 1299.0, 48, "2h 15m", "https://images.unsplash.com/photo-1581578731548-c64695ce6958?q=80&w=400", 72, 100),
            FlashDeal("f2", "Full Home Sanitization", 3999.0, 1999.0, 50, "1h 45m", "https://images.unsplash.com/photo-1621905235276-24e1837937ce?q=80&w=400", 85, 100),
            FlashDeal("f3", "Luxury Spa at Home", 2999.0, 1499.0, 50, "4h 30m", "https://images.unsplash.com/photo-1560066984-138dadb4c035?q=80&w=400", 40, 100)
        )
    }

    Column(modifier = Modifier.padding(vertical = 16.dp).fillMaxWidth()) {
        Row(modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Column {
                Text("ENTERPRISE DEALS", color = AppYellow, fontWeight = FontWeight.Black, fontSize = 20.sp, letterSpacing = 1.sp)
                Text("Limited window for VIP services", color = Color.White.copy(alpha = 0.6f), fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }
            Text("ALL DEALS", color = AppYellow, fontWeight = FontWeight.Bold, fontSize = 12.sp, modifier = Modifier.clickable { })
        }

        Spacer(Modifier.height(16.dp))

        LazyRow(contentPadding = PaddingValues(horizontal = 20.dp), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            items(flashDeals) { deal ->
                FlashDealCard(deal = deal, onDealClick = onDealClick)
            }
        }
    }
}

@Composable
fun FlashDealCard(deal: FlashDeal, onDealClick: (String) -> Unit) {
    Card(
        modifier = Modifier.width(260.dp).clickable { onDealClick(deal.id) },
        colors = CardDefaults.cardColors(containerColor = CardBg),
        shape = RoundedCornerShape(20.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 10.dp)
    ) {
        Column {
            Box {
                AsyncImage(model = deal.imageUrl, contentDescription = null, modifier = Modifier.height(130.dp).fillMaxWidth(), contentScale = androidx.compose.ui.layout.ContentScale.Crop)
                Surface(color = Color.Red, shape = RoundedCornerShape(bottomEnd = 12.dp), modifier = Modifier.align(Alignment.TopStart)) {
                    Text("-${deal.discountPercent}%", color = Color.White, fontWeight = FontWeight.Black, fontSize = 12.sp, modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp))
                }
            }
            
            Column(modifier = Modifier.padding(16.dp)) {
                Text(deal.title, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp, maxLines = 1)
                Spacer(modifier = Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("₹${deal.discountPrice.toInt()}", color = AppYellow, fontWeight = FontWeight.Black, fontSize = 20.sp)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("₹${deal.originalPrice.toInt()}", color = Color.White.copy(alpha = 0.3f), fontSize = 13.sp, modifier = Modifier.graphicsLayer { alpha = 0.6f })
                }
                Spacer(modifier = Modifier.height(12.dp))
                Column {
                    Row(horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                        Text("⏳ ${deal.timeLeft}", color = AppYellow, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        Text("${deal.claimed}% CLAIMED", color = Color.White.copy(alpha = 0.5f), fontSize = 9.sp, fontWeight = FontWeight.Black)
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    LinearProgressIndicator(
                        progress = { deal.claimed / 100f },
                        modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp)),
                        color = AppYellow,
                        trackColor = Color.White.copy(alpha = 0.1f)
                    )
                }
                Spacer(modifier = Modifier.height(16.dp))
                Button(
                    onClick = { onDealClick(deal.id) },
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = AppYellow, contentColor = Color.Black),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("CLAIM EXCLUSIVE", fontWeight = FontWeight.Black, fontSize = 13.sp)
                }
            }
        }
    }
}
