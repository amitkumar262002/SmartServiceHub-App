package com.smartservicehub.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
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

data class Offer(
    val id: String,
    val serviceName: String,
    val discount: String,
    val startPrice: String,
    val rating: Double,
    val imageUrl: String
)

val premiumOffers = listOf(
    Offer("1", "Full Deep Clean", "FLAT 40% OFF", "₹899", 4.9, "https://images.unsplash.com/photo-1584622650111-993a426fbf0a?w=400&q=80"),
    Offer("2", "Salon at Home", "UP TO 50% OFF", "₹399", 4.8, "https://images.unsplash.com/photo-1512496011931-a2c388278af0?w=400&q=80"),
    Offer("3", "Luxury Spa", "BUY 1 GET 1", "₹1299", 4.9, "https://images.unsplash.com/photo-1515377905703-c4788e51af15?w=400&q=80"),
    Offer("4", "Kitchen Expert", "SAVE ₹200", "₹499", 4.7, "https://images.unsplash.com/photo-1527515637462-cff94eecc1ac?w=400&q=80")
)

@Composable
fun BestOffersSection(
    offers: List<Offer> = premiumOffers,
    onBookClick: (Offer) -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth().padding(vertical = 24.dp)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Limited Time Offers",
                style = MaterialTheme.typography.titleLarge,
                color = Color.White,
                fontWeight = FontWeight.Black
            )
            TextButton(onClick = { /* See All */ }) {
                Text(
                    text = "View All",
                    style = MaterialTheme.typography.labelLarge,
                    color = Color(0xFF4D5BF0),
                    fontWeight = FontWeight.Bold
                )
            }
        }
        
        Spacer(modifier = Modifier.height(12.dp))
        
        LazyRow(
            contentPadding = PaddingValues(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            items(offers) { offer ->
                OfferCard(offer, onBookClick)
            }
        }
    }
}

@Composable
fun OfferCard(offer: Offer, onClick: (Offer) -> Unit) {
    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF161625)),
        modifier = Modifier.width(200.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.05f))
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(120.dp)
            ) {
                AsyncImage(
                    model = offer.imageUrl,
                    contentDescription = offer.serviceName,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
                
                // Overlay Gradient
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(Color.Transparent, Color.Black.copy(alpha = 0.5f))
                            )
                        )
                )

                // Discount Badge
                Surface(
                    color = Color(0xFF4D5BF0),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.padding(12.dp).align(Alignment.TopStart)
                ) {
                    Text(
                        text = offer.discount,
                        color = Color.White,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }
            
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = offer.serviceName,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp
                )
                
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 4.dp)) {
                    Icon(
                        imageVector = Icons.Default.Star,
                        contentDescription = "Rating",
                        tint = Color(0xFFFFD700),
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "${String.format("%.1f", offer.rating)} • Starting @ ${offer.startPrice}",
                        color = Color.Gray,
                        fontSize = 12.sp,
                        modifier = Modifier.padding(start = 4.dp)
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))
                
                Button(
                    onClick = { onClick(offer) },
                    modifier = Modifier.fillMaxWidth().height(40.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4D5BF0)),
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(0.dp)
                ) {
                    Text(text = "Claim Offer", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
