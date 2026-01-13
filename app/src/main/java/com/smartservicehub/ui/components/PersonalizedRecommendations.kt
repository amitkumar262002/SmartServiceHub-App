package com.smartservicehub.ui.components

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import kotlinx.coroutines.delay

@Composable
fun PersonalizedRecommendations(
    onServiceClick: (String) -> Unit,
    onBookNow: (String) -> Unit = {}
) {
    // Enhanced AI-powered recommendations with Amazon-style personalization
    val recommendations = remember {
        listOf(
            PersonalizedRecommendation(
                id = "1",
                title = "Premium Home Cleaning",
                subtitle = "⏰ 2 weeks since last service • 95% match",
                discount = "25% OFF",
                timeSlot = "Today 4:30 PM",
                imageUrl = "https://images.unsplash.com/photo-1581578731548-c64695cc6952?w=300",
                urgency = Urgency.HIGH,
                category = "Home",
                aiScore = 95,
                reason = "Based on your booking history"
            ),
            PersonalizedRecommendation(
                id = "2", 
                title = "Professional Car Detailing",
                subtitle = "🔥 Trending in your area • 88% match",
                discount = "20% OFF",
                timeSlot = "Tomorrow 10:00 AM",
                imageUrl = "https://images.unsplash.com/photo-1552519507-da3b142c6e3d?w=300",
                urgency = Urgency.MEDIUM,
                category = "Auto",
                aiScore = 88,
                reason = "Similar users loved this"
            ),
            PersonalizedRecommendation(
                id = "3",
                title = "Luxury Spa & Wellness",
                subtitle = "✨ New for you • 82% match",
                discount = "FIRST TIME",
                timeSlot = "This Weekend",
                imageUrl = "https://images.unsplash.com/photo-1540555700478-4be289fbecef?w=300",
                urgency = Urgency.LOW,
                category = "Wellness",
                aiScore = 82,
                reason = "Recommended based on preferences"
            ),
            PersonalizedRecommendation(
                id = "4",
                title = "Kitchen Deep Cleaning",
                subtitle = "⚡ Limited time offer • 79% match",
                discount = "30% OFF",
                timeSlot = "Today 6:00 PM",
                imageUrl = "https://images.unsplash.com/photo-1556911223-e452028ea097?w=300",
                urgency = Urgency.MEDIUM,
                category = "Home",
                aiScore = 79,
                reason = "Popular in your neighborhood"
            )
        )
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 16.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        "🎯 For You",
                        color = Color.White,
                        fontWeight = FontWeight.Black,
                        fontSize = 20.sp
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    
                    // AI badge
                    Surface(
                        color = Color(0xFF146EB4),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(
                            "AI",
                            color = Color.White,
                            fontSize = 8.sp,
                            fontWeight = FontWeight.Black,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
                Text(
                    "Personalized with ${recommendations.size} factors",
                    color = Color(0xFF146EB4),
                    fontSize = 12.sp
                )
            }
            
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "Why these?",
                    color = Color(0xFF146EB4),
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp
                )
                Spacer(modifier = Modifier.width(4.dp))
                IconButton(
                    onClick = { /* Explain AI */ },
                    modifier = Modifier
                        .background(
                            Color.White.copy(alpha = 0.1f),
                            RoundedCornerShape(8.dp)
                        )
                        .size(28.dp)
                ) {
                    Icon(
                        Icons.Default.Info,
                        contentDescription = "AI Info",
                        tint = Color(0xFF146EB4),
                        modifier = Modifier.size(14.dp)
                    )
                }
            }
        }

        LazyRow(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            items(recommendations) { recommendation ->
                EnhancedPersonalizedRecommendationCard(
                    recommendation = recommendation,
                    onServiceClick = onServiceClick,
                    onBookNow = onBookNow
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EnhancedPersonalizedRecommendationCard(
    recommendation: PersonalizedRecommendation,
    onServiceClick: (String) -> Unit,
    onBookNow: (String) -> Unit
) {
    var isVisible by remember { mutableStateOf(false) }
    
    LaunchedEffect(Unit) {
        delay(100)
        isVisible = true
    }

    Card(
        modifier = Modifier
            .width(300.dp)
            .height(220.dp)
            .clickable { onServiceClick(recommendation.id) }
            .animateContentSize(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White.copy(alpha = 0.08f)
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = if (isVisible) 12.dp else 0.dp
        )
    ) {
        Box {
            // Background Image
            AsyncImage(
                model = recommendation.imageUrl,
                contentDescription = recommendation.title,
                modifier = Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(20.dp)),
                contentScale = androidx.compose.ui.layout.ContentScale.Crop
            )
            
            // Gradient Overlay
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                Color.Transparent,
                                Color.Black.copy(alpha = 0.9f)
                            )
                        )
                    )
            )
            
            // AI Score Badge
            Surface(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(12.dp),
                color = Color(0xFF146EB4),
                shape = RoundedCornerShape(20.dp)
            ) {
                Text(
                    text = "${recommendation.aiScore}% match",
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                    color = Color.White,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Black
                )
            }
            
            // Urgency Badge
            if (recommendation.urgency != Urgency.LOW) {
                Surface(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(12.dp),
                    color = when (recommendation.urgency) {
                        Urgency.HIGH -> Color.Red
                        Urgency.MEDIUM -> Color(0xFFFF9800)
                        else -> Color.Transparent
                    },
                    shape = RoundedCornerShape(20.dp)
                ) {
                    Text(
                        text = when (recommendation.urgency) {
                            Urgency.HIGH -> "URGENT"
                            Urgency.MEDIUM -> "TRENDING"
                            else -> ""
                        },
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                        color = Color.White,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Black
                    )
                }
            }
            
            // Content
            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(16.dp)
            ) {
                // Discount Badge
                Surface(
                    color = when (recommendation.discount) {
                        "FIRST TIME" -> Color(0xFF4CAF50)
                        else -> Color(0xFFFF9900)
                    },
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = recommendation.discount,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        color = Color.White,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Black
                    )
                }
                
                Spacer(modifier = Modifier.height(8.dp))
                
                Text(
                    text = recommendation.title,
                    color = Color.White,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Black,
                    maxLines = 1
                )
                
                Text(
                    text = recommendation.subtitle,
                    color = Color.Gray,
                    fontSize = 11.sp,
                    maxLines = 2
                )
                
                Spacer(modifier = Modifier.height(8.dp))
                
                // AI Reason
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Default.SmartToy,
                        contentDescription = "AI",
                        tint = Color(0xFF146EB4),
                        modifier = Modifier.size(12.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = recommendation.reason,
                        color = Color(0xFF146EB4),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Medium,
                        maxLines = 1
                    )
                }
                
                Spacer(modifier = Modifier.height(8.dp))
                
                // Quick Book Button
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Default.Schedule,
                            contentDescription = null,
                            tint = Color(0xFF146EB4),
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = recommendation.timeSlot,
                            color = Color(0xFF146EB4),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    
                    IconButton(
                        onClick = { onBookNow(recommendation.id) },
                        modifier = Modifier
                            .background(
                                Color(0xFF146EB4),
                                RoundedCornerShape(20.dp)
                            )
                            .size(32.dp)
                    ) {
                        Icon(
                            Icons.Default.ArrowForward,
                            contentDescription = "Book Now",
                            tint = Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PersonalizedRecommendationCard(
    recommendation: PersonalizedRecommendation,
    onServiceClick: (String) -> Unit,
    onBookNow: (String) -> Unit
) {
    var isVisible by remember { mutableStateOf(false) }
    
    LaunchedEffect(Unit) {
        delay(100)
        isVisible = true
    }

    Card(
        modifier = Modifier
            .width(280.dp)
            .height(200.dp)
            .clickable { onServiceClick(recommendation.id) }
            .animateContentSize(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White.copy(alpha = 0.08f)
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = if (isVisible) 12.dp else 0.dp
        )
    ) {
        Box {
            // Background Image
            AsyncImage(
                model = recommendation.imageUrl,
                contentDescription = recommendation.title,
                modifier = Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(20.dp)),
                contentScale = androidx.compose.ui.layout.ContentScale.Crop
            )
            
            // Gradient Overlay
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                Color.Transparent,
                                Color.Black.copy(alpha = 0.8f)
                            )
                        )
                    )
            )
            
            // Urgency Badge
            if (recommendation.urgency != Urgency.LOW) {
                Surface(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(12.dp),
                    color = when (recommendation.urgency) {
                        Urgency.HIGH -> Color.Red
                        Urgency.MEDIUM -> Color(0xFFFF9800)
                        else -> Color.Transparent
                    },
                    shape = RoundedCornerShape(20.dp)
                ) {
                    Text(
                        text = when (recommendation.urgency) {
                            Urgency.HIGH -> "URGENT"
                            Urgency.MEDIUM -> "TRENDING"
                            else -> ""
                        },
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                        color = Color.White,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Black
                    )
                }
            }
            
            // Content
            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(16.dp)
            ) {
                // Discount Badge
                Surface(
                    color = Color(0xFF00C9FF),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = recommendation.discount,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        color = Color.Black,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Black
                    )
                }
                
                Spacer(modifier = Modifier.height(8.dp))
                
                Text(
                    text = recommendation.title,
                    color = Color.White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Black,
                    maxLines = 1
                )
                
                Text(
                    text = recommendation.subtitle,
                    color = Color.Gray,
                    fontSize = 12.sp,
                    maxLines = 1
                )
                
                Spacer(modifier = Modifier.height(8.dp))
                
                // Quick Book Button
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Default.Schedule,
                            contentDescription = null,
                            tint = Color(0xFF00C9FF),
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = recommendation.timeSlot,
                            color = Color(0xFF00C9FF),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    
                    IconButton(
                        onClick = { onBookNow(recommendation.id) },
                        modifier = Modifier
                            .background(
                                Color(0xFF00C9FF),
                                RoundedCornerShape(20.dp)
                            )
                            .size(32.dp)
                    ) {
                        Icon(
                            Icons.Default.ArrowForward,
                            contentDescription = "Book Now",
                            tint = Color.Black,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun SmartRemindersSection(
    onBookNow: (String, String) -> Unit = { _, _ -> }
) {
    val reminders = remember {
        listOf(
            SmartReminder(
                id = "1",
                title = "Home Cleaning Due",
                message = "2 weeks since last cleaning — slot at 4:30 PM?",
                serviceId = "cleaning",
                timeSlot = "Today 4:30 PM",
                discount = "20% OFF",
                priority = Priority.HIGH
            ),
            SmartReminder(
                id = "2",
                title = "Car Maintenance",
                message = "Monthly service recommended for your vehicle",
                serviceId = "car",
                timeSlot = "Tomorrow 10:00 AM", 
                discount = "15% OFF",
                priority = Priority.MEDIUM
            )
        )
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 16.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    "Smart Reminders",
                    color = Color.White,
                    fontWeight = FontWeight.Black,
                    fontSize = 20.sp
                )
                Text(
                    "Never miss a service",
                    color = Color(0xFF00C9FF),
                    fontSize = 12.sp
                )
            }
        }

        reminders.forEach { reminder ->
            SmartReminderCard(
                reminder = reminder,
                onBookNow = onBookNow
            )
            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

@Composable
fun SmartReminderCard(
    reminder: SmartReminder,
    onBookNow: (String, String) -> Unit
) {
    var isExpanded by remember { mutableStateOf(false) }
    
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .clickable { isExpanded = !isExpanded },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = when (reminder.priority) {
                Priority.HIGH -> Color.Red.copy(alpha = 0.1f)
                Priority.MEDIUM -> Color(0xFFFF9800).copy(alpha = 0.1f)
                else -> Color.White.copy(alpha = 0.05f)
            }
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Default.Notifications,
                            contentDescription = null,
                            tint = when (reminder.priority) {
                                Priority.HIGH -> Color.Red
                                Priority.MEDIUM -> Color(0xFFFF9800)
                                else -> Color(0xFF00C9FF)
                            },
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = reminder.title,
                            color = Color.White,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    
                    Spacer(modifier = Modifier.height(4.dp))
                    
                    Text(
                        text = reminder.message,
                        color = Color.Gray,
                        fontSize = 14.sp,
                        lineHeight = 18.sp
                    )
                }
                
                if (reminder.discount.isNotEmpty()) {
                    Surface(
                        color = Color(0xFF00C9FF),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = reminder.discount,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            color = Color.Black,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Black
                        )
                    }
                }
            }
            
            if (isExpanded) {
                Spacer(modifier = Modifier.height(12.dp))
                
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Default.Schedule,
                            contentDescription = null,
                            tint = Color(0xFF00C9FF),
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = reminder.timeSlot,
                            color = Color(0xFF00C9FF),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    
                    Row {
                        OutlinedButton(
                            onClick = { /* Dismiss */ },
                            modifier = Modifier.padding(end = 8.dp),
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = Color.Gray
                            ),
                            border = BorderStroke(1.dp, Color.Gray),
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)
                        ) {
                            Text("Dismiss", fontSize = 12.sp)
                        }
                        
                        Button(
                            onClick = { onBookNow(reminder.serviceId, reminder.timeSlot) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFF00C9FF),
                                contentColor = Color.Black
                            ),
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)
                        ) {
                            Text("Book Now", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

data class PersonalizedRecommendation(
    val id: String,
    val title: String,
    val subtitle: String,
    val discount: String,
    val timeSlot: String,
    val imageUrl: String,
    val urgency: Urgency,
    val category: String,
    val aiScore: Int = 0,
    val reason: String = ""
)

data class SmartReminder(
    val id: String,
    val title: String,
    val message: String,
    val serviceId: String,
    val timeSlot: String,
    val discount: String,
    val priority: Priority
)

enum class Urgency {
    HIGH, MEDIUM, LOW
}

enum class Priority {
    HIGH, MEDIUM, LOW
}
