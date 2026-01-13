package com.smartservicehub.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.AsyncImage
import com.smartservicehub.data.model.CartItem
import com.smartservicehub.data.models.Service
import com.smartservicehub.ui.viewmodel.CartViewModel
import com.smartservicehub.ui.viewmodel.ServiceViewModel
import com.smartservicehub.ui.components.StandardBackground
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class, androidx.compose.foundation.ExperimentalFoundationApi::class)
@Composable
fun ServiceDetailScreen(
    serviceId: String?,
    onBack: () -> Unit,
    onBookNow: (String) -> Unit,
    onNavigate: (String) -> Unit = {},
    cartViewModel: CartViewModel = hiltViewModel(),
    serviceViewModel: ServiceViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    val haptic = androidx.compose.ui.platform.LocalHapticFeedback.current
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val serviceState by serviceViewModel.selectedService.collectAsState()
    val uiState by serviceViewModel.uiState.collectAsState()
    
    LaunchedEffect(serviceId) {
        if (serviceId != null) {
            serviceViewModel.loadServiceDetail(serviceId)
        }
    }

    if (uiState.isLoading) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = Color(0xFFFF9F1C))
        }
        return
    }

    val service = serviceState ?: return // Show nothing if no service

    val pagerState = rememberPagerState(pageCount = { service.galleryImages.size })

    StandardBackground(starCount = 30) {
        Scaffold(
            containerColor = Color.Transparent,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            bottomBar = {
                ServiceActionBottomBar(
                    service = service,
                    onAddToCart = {
                        haptic.performHapticFeedback(androidx.compose.ui.hapticfeedback.HapticFeedbackType.LongPress)
                        cartViewModel.addToCart(
                            CartItem(
                                serviceId = service.id,
                                serviceName = service.name,
                                price = service.discountPrice,
                                imageUrl = service.imageUrl
                            )
                        )
                        scope.launch {
                            snackbarHostState.showSnackbar(
                                message = "Added ${service.name} to cart! 🛒",
                                duration = SnackbarDuration.Short
                            )
                        }
                    },
                    onBookNow = { 
                        haptic.performHapticFeedback(androidx.compose.ui.hapticfeedback.HapticFeedbackType.LongPress)
                        onBookNow(service.id) 
                    }
                )
            }
        ) { padding ->
            Box(modifier = Modifier.padding(padding).fillMaxSize()) {
                LazyColumn(modifier = Modifier.fillMaxSize()) {
                    // Amazon Style Image Section with vertical thumbnails
                    item {
                        Row(modifier = Modifier.fillMaxWidth().height(450.dp).padding(top = 16.dp)) {
                            // Left vertical thumbnails (Amazon sidebar style)
                            Column(
                                modifier = Modifier.width(60.dp).fillMaxHeight().padding(start = 8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                service.galleryImages.forEachIndexed { index, img ->
                                    Surface(
                                        modifier = Modifier.size(50.dp).clickable { 
                                            scope.launch { pagerState.animateScrollToPage(index) } 
                                        },
                                        shape = RoundedCornerShape(4.dp),
                                        border = BorderStroke(1.dp, if (pagerState.currentPage == index) Color(0xFFFF9F1C) else Color.White.copy(alpha = 0.1f))
                                    ) {
                                        AsyncImage(model = img, contentDescription = null, contentScale = ContentScale.Crop)
                                    }
                                }
                            }

                            // Main Pager
                            Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                                HorizontalPager(
                                    state = pagerState,
                                    modifier = Modifier.fillMaxSize()
                                ) { page ->
                                    AsyncImage(
                                        model = service.galleryImages[page],
                                        contentDescription = null,
                                        modifier = Modifier.fillMaxSize(),
                                        contentScale = ContentScale.Fit // Show full image like Amazon
                                    )
                                }
                                
                                // Page Indicator
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.BottomEnd)
                                        .padding(16.dp)
                                        .background(Color.Black.copy(alpha = 0.5f), CircleShape)
                                        .padding(horizontal = 10.dp, vertical = 4.dp)
                                ) {
                                    Text(
                                        "${pagerState.currentPage + 1} / ${service.galleryImages.size}",
                                        color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Black
                                    )
                                }
                            }
                        }
                    }

                    // Product Details Card (Amazon Style Header)
                    item {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = "Visit the SMART SERVICE Hub",
                                color = Color(0xFF00C9FF),
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.clickable {  }
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = service.name + ", Professional & Reliable Guarantee",
                                fontSize = 24.sp,
                                fontWeight = FontWeight.Normal, // Amazon titles are usually normal weight
                                color = Color.White
                            )
                            
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 8.dp)) {
                                Text(String.format("%.1f", service.rating), color = Color(0xFFFF9F1C), fontSize = 14.sp, fontWeight = FontWeight.Black)
                                Spacer(Modifier.width(4.dp))
                                Row {
                                    repeat(5) { i ->
                                        Icon(Icons.Default.Star, null, tint = if (i < 4) Color(0xFFFF9F1C) else Color.Gray, modifier = Modifier.size(16.dp))
                                    }
                                }
                                Icon(Icons.Default.KeyboardArrowDown, null, tint = Color.Gray, modifier = Modifier.size(16.dp))
                                Text(
                                    " ${service.reviewCount} ratings", 
                                    color = Color(0xFF00C9FF), 
                                    fontSize = 13.sp, 
                                    modifier = Modifier.padding(start = 8.dp)
                                )
                            }

                            Divider(modifier = Modifier.padding(vertical = 12.dp), color = Color.White.copy(alpha = 0.1f))

                            // Pricing (Amazon Style)
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "-${((service.basePrice - service.discountPrice) / service.basePrice * 100).toInt()}%",
                                    fontSize = 32.sp,
                                    fontWeight = FontWeight.Light,
                                    color = Color(0xFFFF4D4D)
                                )
                                Spacer(Modifier.width(12.dp))
                                Text(
                                    text = "₹${"%.0f".format(service.discountPrice)}",
                                    fontSize = 32.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            }
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 4.dp)) {
                                Text("M.R.P.: ", color = Color.Gray, fontSize = 13.sp)
                                Text(
                                    text = "₹${"%.0f".format(service.basePrice)}",
                                    style = MaterialTheme.typography.bodySmall.copy(textDecoration = TextDecoration.LineThrough),
                                    color = Color.Gray
                                )
                            }
                            Text("Inclusive of all taxes", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 8.dp))
                        }
                    }

                    // Amazon Trust Badges
                    item {
                        LazyRow(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
                            contentPadding = PaddingValues(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(24.dp)
                        ) {
                            item { TrustBadge(Icons.Default.Autorenew, "10 days Guarantee") }
                            item { TrustBadge(Icons.Default.ElectricBolt, "Express Service") }
                            item { TrustBadge(Icons.Default.Verified, "Top Professional") }
                            item { TrustBadge(Icons.Default.Security, "Secure Booking") }
                        }
                        Divider(modifier = Modifier.padding(vertical = 12.dp), color = Color.White.copy(alpha = 0.1f))
                    }

                    // Variant Selector (Duration)
                    item {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text("Select Duration", fontWeight = FontWeight.Bold, color = Color.White)
                            Spacer(Modifier.height(12.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                listOf("2 Hours", "4 Hours", "Full Day").forEachIndexed { i, size ->
                                    Surface(
                                        modifier = Modifier.size(width = 80.dp, height = 36.dp).clickable { },
                                        shape = RoundedCornerShape(4.dp),
                                        border = BorderStroke(1.dp, if (i == 0) Color(0xFFFF9F1C) else Color.White.copy(alpha = 0.2f)),
                                        color = if (i == 0) Color(0xFFFF9F1C).copy(alpha = 0.1f) else Color.Transparent
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Text(size, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }
                        }
                        Divider(modifier = Modifier.padding(vertical = 12.dp), color = Color.White.copy(alpha = 0.1f))
                    }

                    // Product Details Table
                    item {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text("Service Details", fontSize = 18.sp, fontWeight = FontWeight.Black, color = Color.White)
                            Spacer(Modifier.height(16.dp))
                            val details = listOf(
                                "Equipment" to (service.equipment.takeIf { it.isNotEmpty() }?.joinToString() ?: "Provided by Hub"),
                                "Professionals" to (service.professionals.takeIf { it.isNotEmpty() }?.joinToString() ?: "Expert Team"),
                                "Time Required" to (service.timeRequired.takeIf { it.isNotEmpty() } ?: "Flexible"),
                                "Warranty" to (service.warranty.takeIf { it.isNotEmpty() } ?: "Standard Protection"),
                                "Area Covered" to "All Rooms specified",
                                "Support" to "24/7 Priority"
                            )
                            details.forEach { (key, value) ->
                                Row(modifier = Modifier.padding(vertical = 4.dp)) {
                                    Text(key, modifier = Modifier.weight(1f), color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                    Text(value, modifier = Modifier.weight(1.5f), color = Color.LightGray, fontSize = 14.sp)
                                }
                            }
                        }
                        Divider(modifier = Modifier.padding(vertical = 12.dp), color = Color.White.copy(alpha = 0.1f))
                    }

                    // About This Item
                    item {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text("About this service", fontSize = 18.sp, fontWeight = FontWeight.Black, color = Color.White)
                            Spacer(Modifier.height(12.dp))
                            val points = listOf(
                                "HIGH PERFORMANCE CLEANING: Using industry-grade equipment for superior results.",
                                "SAFETY FIRST: All professionals are background-checked and COVID-vaccinated.",
                                "ECO-FRIENDLY: We use non-toxic, pet-safe chemicals only.",
                                "SATISFACTION GUARANTEED: Not happy? We'll re-do it for free within 24 hours.",
                                "EASY RESCHEDULING: Change your time slot anytime up to 2 hours before the start."
                            )
                            points.forEach { point ->
                                Row(modifier = Modifier.padding(vertical = 4.dp)) {
                                    Text("•", color = Color.White, modifier = Modifier.padding(end = 8.dp))
                                    Text(point, color = Color.LightGray, fontSize = 14.sp, lineHeight = 20.sp)
                                }
                            }
                        }
                        Divider(modifier = Modifier.padding(vertical = 12.dp), color = Color.White.copy(alpha = 0.1f))
                    }

                    // Amazon Style Offers Section
                    item {
                        Column(modifier = Modifier.padding(vertical = 16.dp)) {
                            Row(modifier = Modifier.padding(horizontal = 16.dp), verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.LocalOffer, null, tint = Color(0xFFFF9F1C), modifier = Modifier.size(20.dp))
                                Spacer(Modifier.width(8.dp))
                                Text("Available Offers & Flash Deals", fontWeight = FontWeight.Black, color = Color.White, fontSize = 16.sp)
                            }
                            Spacer(Modifier.height(16.dp))
                            LazyRow(
                                contentPadding = PaddingValues(horizontal = 16.dp),
                                horizontalArrangement = Arrangement.spacedBy(16.dp)
                            ) {
                                item { AmazonOfferCard("Bank Offer", "10% off on SBI Credit Cards", "T&C Apply") }
                                item { AmazonOfferCard("Flash Deal", "Get ₹200 back in wallet", "APPLY") }
                                item { AmazonOfferCard("Partner Offer", "Extra 5% off on Monthly Subs", "DETAILS") }
                            }
                        }
                    }

                    // Inclusions Section
                    item {
                        Surface(
                            modifier = Modifier.padding(16.dp).fillMaxWidth(),
                            color = Color.White.copy(alpha = 0.03f),
                            shape = RoundedCornerShape(24.dp),
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.05f))
                        ) {
                            Column(modifier = Modifier.padding(20.dp)) {
                                Text("What's Included", fontWeight = FontWeight.Black, color = Color.White, fontSize = 18.sp)
                                Spacer(Modifier.height(16.dp))
                                service.inclusions.chunked(2).forEach { rowItems ->
                                    Row(modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp)) {
                                        rowItems.forEach { inclusion ->
                                            Row(modifier = Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
                                                Icon(Icons.Default.CheckCircle, null, tint = Color(0xFF27AE60), modifier = Modifier.size(18.dp))
                                                Spacer(Modifier.width(10.dp))
                                                Text(inclusion, color = Color.LightGray, fontSize = 14.sp)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Reviews Section (Advanced)
                    item {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                "Customer Ratings & Reviews",
                                fontWeight = FontWeight.Black,
                                color = Color.White,
                                fontSize = 18.sp
                            )
                            Spacer(Modifier.height(20.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier.padding(end = 32.dp)
                                ) {
                                    Text(
                                        String.format("%.1f", service.rating),
                                        fontSize = 48.sp,
                                        fontWeight = FontWeight.Black,
                                        color = Color.White
                                    )
                                    Row {
                                        repeat(5) {
                                            Icon(
                                                Icons.Default.Star,
                                                null,
                                                tint = if (it < 4) Color(0xFFFF9F1C) else Color.Gray,
                                                modifier = Modifier.size(14.dp)
                                            )
                                        }
                                    }
                                    Text(
                                        "${service.reviewCount} total",
                                        fontSize = 12.sp,
                                        color = Color.Gray,
                                        modifier = Modifier.padding(top = 4.dp)
                                    )
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    AmazonRatingBar(5, 0.85f)
                                    AmazonRatingBar(4, 0.12f)
                                    AmazonRatingBar(3, 0.02f)
                                    AmazonRatingBar(2, 0.01f)
                                    AmazonRatingBar(1, 0.00f)
                                }
                            }
                        }
                    }

                    // Similar Products
                    item {
                        Column(modifier = Modifier.padding(vertical = 24.dp)) {
                            Text(
                                "Customers also viewed",
                                fontWeight = FontWeight.Black,
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 16.dp),
                                fontSize = 18.sp
                            )
                            Spacer(Modifier.height(20.dp))
                            LazyRow(
                                contentPadding = PaddingValues(horizontal = 16.dp),
                                horizontalArrangement = Arrangement.spacedBy(20.dp)
                            ) {
                                items(5) { index ->
                                    AmazonServiceCard(index) { id -> onNavigate(id) }
                                }
                            }
                        }
                    }
                    
                    item { Spacer(modifier = Modifier.height(100.dp)) }
                }

                // Transparent Header Buttons (Amazon Style)
                Row(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.background(Color.Black.copy(alpha = 0.4f), CircleShape)
                    ) {
                        Icon(Icons.Default.ArrowBackIosNew, null, tint = Color.White, modifier = Modifier.size(20.dp))
                    }
                    
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = { /* Open Search */ },
                            modifier = Modifier.background(Color.Black.copy(alpha = 0.4f), CircleShape)
                        ) {
                            Icon(Icons.Default.Search, null, tint = Color.White, modifier = Modifier.size(20.dp))
                        }
                        Spacer(Modifier.width(8.dp))
                        IconButton(
                            onClick = { 
                                val shareIntent = android.content.Intent().apply {
                                    action = android.content.Intent.ACTION_SEND
                                    putExtra(android.content.Intent.EXTRA_TEXT, "Check out this ${service.name} on SMART SERVICE Hub: https://smartservicehub.com/service/${service.id}")
                                    type = "text/plain"
                                }
                                context.startActivity(android.content.Intent.createChooser(shareIntent, "Share with"))
                            },
                            modifier = Modifier.background(Color.Black.copy(alpha = 0.4f), CircleShape)
                        ) {
                            Icon(Icons.Default.Share, null, tint = Color.White, modifier = Modifier.size(20.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun TrustBadge(icon: ImageVector, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.width(70.dp)) {
        Surface(
            modifier = Modifier.size(40.dp),
            shape = CircleShape,
            color = Color.White.copy(alpha = 0.05f),
            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.1f))
        ) {
            Icon(icon, null, tint = Color(0xFF00C9FF), modifier = Modifier.padding(8.dp))
        }
        Spacer(Modifier.height(8.dp))
        Text(label, color = Color(0xFF00C9FF), fontSize = 10.sp, fontWeight = FontWeight.Bold, textAlign = androidx.compose.ui.text.style.TextAlign.Center, lineHeight = 12.sp)
    }
}

@Composable
fun AmazonOfferCard(title: String, desc: String, tag: String) {
    Surface(
        color = Color.White.copy(alpha = 0.05f),
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.1f)),
        modifier = Modifier.width(240.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(title, fontWeight = FontWeight.Black, fontSize = 14.sp, color = Color.White)
            Text(desc, fontSize = 12.sp, color = Color.Gray, modifier = Modifier.padding(top = 4.dp), maxLines = 1)
            Text(tag, color = Color(0xFF00C9FF), fontWeight = FontWeight.Black, fontSize = 11.sp, modifier = Modifier.padding(top = 8.dp))
        }
    }
}

@Composable
fun AmazonRatingBar(stars: Int, progress: Float) {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(vertical = 3.dp)) {
        Text(stars.toString(), fontSize = 11.sp, color = Color.Gray, modifier = Modifier.width(12.dp), fontWeight = FontWeight.Bold)
        Spacer(Modifier.width(10.dp))
        LinearProgressIndicator(
            progress = progress,
            modifier = Modifier.weight(1f).height(4.dp).clip(CircleShape),
            color = Color(0xFFFF9F1C),
            trackColor = Color.White.copy(alpha = 0.05f)
        )
    }
}

@Composable
fun AmazonServiceCard(index: Int, onClick: (String) -> Unit) {
    val images = listOf(
        "https://images.unsplash.com/photo-1556911223-e452028ea097?q=80&w=300",
        "https://images.unsplash.com/photo-1584622650111-993a426fbf0a?q=80&w=300",
        "https://images.unsplash.com/photo-1527515637462-cff94eecc1ac?q=80&w=300"
    )
    val names = listOf("Bathroom Disinfect", "Sofa Shampooing", "Kitchen Expert")
    val prices = listOf("499", "899", "1299")

    Column(modifier = Modifier.width(150.dp).clickable { onClick("${index + 5}") }) {
        AsyncImage(
            model = images[index % images.size],
            contentDescription = null,
            modifier = Modifier.height(180.dp).fillMaxWidth().clip(RoundedCornerShape(20.dp)),
            contentScale = ContentScale.Crop
        )
        Spacer(Modifier.height(12.dp))
        Text(names[index % names.size], fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Color.White, maxLines = 1)
        Text("₹${prices[index % prices.size]}", color = Color(0xFF27AE60), fontSize = 16.sp, fontWeight = FontWeight.Black)
    }
}

@Composable
fun ServiceActionBottomBar(
    service: Service,
    onAddToCart: () -> Unit,
    onBookNow: () -> Unit
) {
    var quantity by remember { mutableIntStateOf(1) }

    Surface(
        color = Color(0xFF1A1D27).copy(alpha = 0.98f),
        modifier = Modifier.fillMaxWidth().border(1.dp, Color.White.copy(alpha = 0.05f), RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp))
    ) {
        Column(modifier = Modifier.padding(20.dp).navigationBarsPadding()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Quantity Selector (Amazon Style)
                Surface(
                    color = Color.White.copy(alpha = 0.05f),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.1f)),
                    modifier = Modifier.height(60.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 8.dp)
                    ) {
                        IconButton(onClick = { if (quantity > 1) quantity-- }, modifier = Modifier.size(32.dp)) {
                            Icon(Icons.Default.Remove, null, tint = Color.White, modifier = Modifier.size(16.dp))
                        }
                        Text(
                            text = quantity.toString(),
                            color = Color.White,
                            fontWeight = FontWeight.Black,
                            modifier = Modifier.padding(horizontal = 8.dp)
                        )
                        IconButton(onClick = { quantity++ }, modifier = Modifier.size(32.dp)) {
                            Icon(Icons.Default.Add, null, tint = Color.White, modifier = Modifier.size(16.dp))
                        }
                    }
                }

                OutlinedButton(
                    onClick = onAddToCart,
                    modifier = Modifier.weight(1f).height(60.dp),
                    shape = RoundedCornerShape(20.dp),
                    border = BorderStroke(2.dp, Color.White.copy(alpha = 0.1f)),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White)
                ) {
                    Text("Add to Cart", fontWeight = FontWeight.Black, fontSize = 16.sp)
                }
            }
            
            Spacer(Modifier.height(12.dp))
            
            Button(
                onClick = onBookNow,
                modifier = Modifier.fillMaxWidth().height(60.dp),
                shape = RoundedCornerShape(20.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF9F1C))
            ) {
                Text("Buy Now", fontWeight = FontWeight.Black, fontSize = 16.sp, color = Color.Black)
            }
        }
    }
}
