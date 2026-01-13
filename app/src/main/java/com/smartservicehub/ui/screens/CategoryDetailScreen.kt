package com.smartservicehub.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.draw.scale
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import androidx.hilt.navigation.compose.hiltViewModel
import com.smartservicehub.data.models.Service
import com.smartservicehub.shared.theme.AppYellow
import com.smartservicehub.ui.components.StandardBackground
import com.smartservicehub.ui.viewmodel.ServiceViewModel
import com.smartservicehub.data.models.ShortVideo
import com.smartservicehub.ui.components.shorts.VideoPlayer
import androidx.compose.material.icons.outlined.*
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.style.TextOverflow
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CategoryDetailScreen(
    categoryId: String,
    onBackClick: () -> Unit,
    onServiceClick: (String) -> Unit,
    onProviderCall: (String) -> Unit
) {
    val viewModel: ServiceViewModel = hiltViewModel()
    val uiState by viewModel.uiState.collectAsState()
    val services = uiState.services
    val isLoading = uiState.isLoading
    
    // Category display name mapping
    val categoryName = remember(categoryId) {
        when(categoryId.lowercase()) {
            "cleaning" -> "Cleaning"
            "plumber" -> "Plumber"
            "electrician" -> "Electrician"
            "appliance" -> "Appliance Repair"
            "ac_repair" -> "AC Repair"
            "mechanic" -> "Mechanic"
            "tutor" -> "Tutor"
            "carpenter" -> "Carpenter"
            "painter" -> "Painter"
            "pest_control" -> "Pest Control"
            "security" -> "Security"
            else -> categoryId.replaceFirstChar { it.uppercase() }
        }
    }
    
    // Load services from repository
    LaunchedEffect(categoryName) {
        viewModel.loadServicesByCategory(categoryName)
    }
    
    var selectedTab by remember { mutableStateOf(0) }
    val tabs = listOf("Services", "Providers", "Videos", "Reviews")
    
    StandardBackground(starCount = 20) {
        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                TopAppBar(
                    title = { 
                        Column {
                            Text(categoryName, fontWeight = FontWeight.Bold, color = Color.White)
                            Text(
                                "${services.size} Services Available", 
                                fontSize = 12.sp, 
                                color = AppYellow
                            )
                        }
                    },
                    navigationIcon = {
                        IconButton(onClick = onBackClick) {
                            Icon(Icons.Default.ArrowBack, null, tint = Color.White)
                        }
                    },
                    actions = {
                        IconButton(onClick = { /* Share */ }) {
                            Icon(Icons.Default.Share, null, tint = Color.White)
                        }
                        IconButton(onClick = { /* Favorite */ }) {
                            Icon(Icons.Default.FavoriteBorder, null, tint = AppYellow)
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = Color(0xFF1A1A1A).copy(alpha = 0.95f)
                    )
                )
            }
        ) { padding ->
            if (isLoading) {
                Box(
                    modifier = Modifier.fillMaxSize().padding(padding),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = AppYellow)
                }
            } else if (services.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize().padding(padding),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Icon(
                            Icons.Default.SearchOff,
                            null,
                            tint = Color.Gray,
                            modifier = Modifier.size(80.dp)
                        )
                        Text(
                            "No services found in $categoryName",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Button(
                            onClick = onBackClick,
                            colors = ButtonDefaults.buttonColors(containerColor = AppYellow)
                        ) {
                            Text("Go Back", color = Color.Black)
                        }
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding),
                    contentPadding = PaddingValues(bottom = 100.dp)
                ) {
                    // Hero Banner
                    item {
                        CategoryHeroBanner(categoryName, services.size)
                    }
                    
                    // Quick Stats
                    item {
                        QuickStatsRow()
                    }
                    
                    // Tabs
                    item {
                        ScrollableTabRow(
                            selectedTabIndex = selectedTab,
                            containerColor = Color.Transparent,
                            contentColor = AppYellow,
                            edgePadding = 16.dp
                        ) {
                            tabs.forEachIndexed { index, title ->
                                Tab(
                                    selected = selectedTab == index,
                                    onClick = { selectedTab = index },
                                    text = { 
                                        Text(
                                            title, 
                                            fontWeight = if (selectedTab == index) FontWeight.Bold else FontWeight.Normal
                                        ) 
                                    }
                                )
                            }
                        }
                        Spacer(Modifier.height(16.dp))
                    }
                    
                    when (selectedTab) {
                        0 -> {
                            // Services Tab - Display Firebase services
                            item {
                                Text(
                                    "Popular Services",
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 16.dp)
                                )
                                Spacer(Modifier.height(12.dp))
                            }
                            items(services) { service ->
                                FirebaseServiceCard(service, AppYellow, onServiceClick)
                            }
                        }
                        1 -> {
                            // Providers Tab
                            items(8) { index ->
                                TopProviderCard(index, AppYellow, onProviderCall)
                            }
                        }
                        2 -> {
                            // Videos Tab (Service Spotlights)
                            item {
                                CategoryShortsSection(categoryId)
                            }
                        }
                        3 -> {
                            // Reviews Tab
                            items(5) { index ->
                                ReviewCard(index)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun CategoryHeroBanner(categoryName: String, serviceCount: Int) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(180.dp)
            .background(
                Brush.verticalGradient(
                    listOf(AppYellow.copy(alpha = 0.2f), Color.Transparent)
                )
            )
            .padding(16.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                "Premium $categoryName Services",
                fontSize = 16.sp,
                color = Color.White,
                fontWeight = FontWeight.Medium
            )
            Spacer(Modifier.height(12.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Default.Star, null, tint = Color(0xFFFFD700), modifier = Modifier.size(20.dp))
                Text(
                    "4.8",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Text(
                    "• $serviceCount Services",
                    fontSize = 14.sp,
                    color = Color.White.copy(alpha = 0.8f)
                )
            }
        }
    }
}

@Composable
fun QuickStatsRow() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 24.dp, horizontal = 16.dp),
        horizontalArrangement = Arrangement.SpaceEvenly
    ) {
        QuickStatItem(Icons.Default.Verified, "150+", "Pros")
        QuickStatItem(Icons.Default.Star, "4.8", "Rating")
        QuickStatItem(Icons.Default.Bolt, "2Hrs", "Speed")
        QuickStatItem(Icons.Default.Security, "Secure", "Safe")
    }
}

@Composable
fun QuickStatItem(icon: androidx.compose.ui.graphics.vector.ImageVector, value: String, label: String) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.padding(8.dp)
    ) {
        Icon(icon, null, tint = AppYellow, modifier = Modifier.size(28.dp))
        Spacer(Modifier.height(4.dp))
        Text(value, fontWeight = FontWeight.Bold, color = Color.White, fontSize = 14.sp)
        Text(label, fontSize = 11.sp, color = Color.Gray)
    }
}

@Composable
fun FirebaseServiceCard(service: Service, color: Color, onClick: (String) -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp)
            .clickable { onClick(service.id) },
        colors = CardDefaults.cardColors(
            containerColor = Color.White.copy(alpha = 0.05f)
        ),
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.1f))
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Service image or placeholder
            if (service.imageUrl.isNotEmpty()) {
                AsyncImage(
                    model = service.imageUrl,
                    contentDescription = service.name,
                    modifier = Modifier
                        .size(60.dp)
                        .clip(RoundedCornerShape(12.dp)),
                    contentScale = ContentScale.Crop
                )
            } else {
                Box(
                    modifier = Modifier
                        .size(60.dp)
                        .background(color.copy(alpha = 0.2f), RoundedCornerShape(12.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Default.Build,
                        null,
                        tint = color,
                        modifier = Modifier.size(32.dp)
                    )
                }
            }
            
            Spacer(Modifier.width(16.dp))
            
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    service.name,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    fontSize = 16.sp
                )
                Spacer(Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Star, null, tint = Color(0xFFFFD700), modifier = Modifier.size(14.dp))
                    Text(" ${String.format("%.1f", service.rating)} • ${service.timeRequired}", fontSize = 12.sp, color = Color.Gray)
                }
            }
            
            Text(
                "₹${service.basePrice.toInt()}",
                fontWeight = FontWeight.Bold,
                color = color,
                fontSize = 18.sp
            )
            Spacer(Modifier.width(8.dp))
            Icon(Icons.Default.ChevronRight, null, tint = color)
        }
    }
}

@Composable
fun ServiceCard(serviceName: String, color: Color, onClick: (String) -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp)
            .clickable { onClick(serviceName) },
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFF1A1A1A).copy(alpha = 0.9f)
        ),
        border = BorderStroke(1.dp, color.copy(alpha = 0.3f))
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(60.dp)
                    .background(color.copy(alpha = 0.2f), RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Default.Build,
                    null,
                    tint = color,
                    modifier = Modifier.size(32.dp)
                )
            }
            
            Spacer(Modifier.width(16.dp))
            
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    serviceName,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    fontSize = 16.sp
                )
                Spacer(Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Star, null, tint = Color(0xFFFFD700), modifier = Modifier.size(14.dp))
                    Text(" 4.8 • 30 mins", fontSize = 12.sp, color = Color.Gray)
                }
            }
            
            Text(
                "₹499",
                fontWeight = FontWeight.Bold,
                color = AppYellow,
                fontSize = 18.sp
            )
            Spacer(Modifier.width(8.dp))
            Icon(Icons.Default.ChevronRight, null, tint = AppYellow)
        }
    }
}

@Composable
fun TopProviderCard(index: Int, color: Color, onCall: (String) -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFF1A1A1A).copy(alpha = 0.9f)
        ),
        border = BorderStroke(1.dp, color.copy(alpha = 0.2f))
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(60.dp)
                    .clip(CircleShape)
                    .background(color.copy(alpha = 0.3f)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    "P${index + 1}",
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    fontSize = 18.sp
                )
            }
            
            Spacer(Modifier.width(16.dp))
            
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        "Provider ${index + 1}",
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        fontSize = 16.sp
                    )
                    Spacer(Modifier.width(4.dp))
                    Icon(
                        Icons.Default.Verified,
                        null,
                        tint = Color(0xFF00C853),
                        modifier = Modifier.size(16.dp)
                    )
                }
                Spacer(Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Star, null, tint = Color(0xFFFFD700), modifier = Modifier.size(14.dp))
                    Text(" 4.9 • 500+ jobs", fontSize = 12.sp, color = Color.Gray)
                }
                Spacer(Modifier.height(4.dp))
                Text("2.5 km away", fontSize = 11.sp, color = AppYellow)
            }
            
            IconButton(
                onClick = { onCall("provider_${index}") },
                modifier = Modifier
                    .background(Color(0xFF00C853), CircleShape)
                    .size(44.dp)
            ) {
                Icon(Icons.Default.Call, null, tint = Color.White)
            }
        }
    }
}

@Composable
fun ReviewCard(index: Int) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFF1A1A1A).copy(alpha = 0.9f)
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(AppYellow.copy(alpha = 0.3f)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        "U${index + 1}",
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
                Spacer(Modifier.width(12.dp))
                Column {
                    Text("User ${index + 1}", fontWeight = FontWeight.Bold, color = Color.White)
                    Row {
                        repeat(5) {
                            Icon(
                                Icons.Default.Star,
                                null,
                                tint = Color(0xFFFFD700),
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
            Text(
                "Excellent service! Very professional and completed work on time. Highly recommended for quality work.",
                color = Color.White.copy(alpha = 0.8f),
                fontSize = 14.sp
            )
            Spacer(Modifier.height(8.dp))
            Text("2 days ago", fontSize = 11.sp, color = Color.Gray)
        }
    }
}

@Composable
fun CategoryShortsSection(
    categoryId: String,
    viewModel: com.smartservicehub.ui.viewmodel.ShortsViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val videos = uiState.videos.take(3) // Show top 3 for category
    
    if (videos.isNotEmpty()) {
        Column(modifier = Modifier.padding(bottom = 80.dp)) {
            Text(
                "Service Spotlights",
                fontSize = 18.sp,
                fontWeight = FontWeight.Black,
                color = Color.White,
                modifier = Modifier.padding(16.dp)
            )
            
            videos.forEach { video ->
                PremiumReelCard(video)
                Spacer(Modifier.height(16.dp))
            }
        }
    } else if (uiState.isLoading) {
        Box(modifier = Modifier.fillMaxWidth().height(200.dp), contentAlignment = Alignment.Center) {
             CircularProgressIndicator(color = AppYellow)
        }
    }
}

@Composable
fun PremiumReelCard(video: ShortVideo) {
    var isLiked by remember { mutableStateOf(false) }
    var isPaused by remember { mutableStateOf(false) }
    var showHeart by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(500.dp)
            .padding(horizontal = 16.dp)
            .clip(RoundedCornerShape(24.dp))
            .pointerInput(Unit) {
                detectTapGestures(
                    onTap = { isPaused = !isPaused },
                    onDoubleTap = {
                        isLiked = true
                        showHeart = true
                        scope.launch {
                            delay(800)
                            showHeart = false
                        }
                    }
                )
            },
        colors = CardDefaults.cardColors(containerColor = Color.Black)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            VideoPlayer(
                videoUrl = video.videoUrl,
                isPlaying = !isPaused,
                modifier = Modifier.fillMaxSize()
            )
            
            // Overlays
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            listOf(Color.Transparent, Color.Black.copy(alpha = 0.6f)),
                            startY = 800f
                        )
                    )
            )

            // Bottom Info
            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(16.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    AsyncImage(
                        model = video.profileImage,
                        contentDescription = null,
                        modifier = Modifier.size(32.dp).clip(CircleShape),
                        contentScale = ContentScale.Crop
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(video.username, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                }
                Spacer(Modifier.height(8.dp))
                Text(video.description, color = Color.White, fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }

            // Side Actions
            Column(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    IconButton(onClick = { isLiked = !isLiked }) {
                        Icon(
                            if (isLiked) Icons.Default.Favorite else Icons.Outlined.FavoriteBorder,
                            null,
                            tint = if (isLiked) Color.Red else Color.White,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                    Text(video.likes.toString(), color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
                
                IconButton(onClick = {}) {
                    Icon(Icons.Outlined.ModeComment, null, tint = Color.White, modifier = Modifier.size(28.dp))
                }
                
                IconButton(onClick = {}) {
                    Icon(Icons.Outlined.Share, null, tint = Color.White, modifier = Modifier.size(28.dp))
                }
            }

            // Play/Pause Indicator
            if (isPaused) {
                Icon(
                    Icons.Default.PlayArrow,
                    null,
                    tint = Color.White.copy(alpha = 0.5f),
                    modifier = Modifier.size(60.dp).align(Alignment.Center)
                )
            }

            // Heart Animation
            if (showHeart) {
                Icon(
                    Icons.Default.Favorite,
                    null,
                    tint = Color.Red.copy(alpha = 0.8f),
                    modifier = Modifier.size(80.dp).align(Alignment.Center)
                )
            }
        }
    }
}
