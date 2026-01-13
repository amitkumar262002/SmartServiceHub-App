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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

// Service Category data class
data class ServiceCategory(
    val id: String,
    val name: String,
    val icon: String,
    val color: Color,
    val serviceCount: Int,
    val avgRating: Float,
    val trending: Boolean = false
)

@Composable
fun EnhancedServiceCategories(onCategoryClick: (String) -> Unit) {
    // Auto-generated service categories data
    val categories = remember {
        listOf(
            ServiceCategory(
                id = "cleaning",
                name = "Cleaning",
                icon = "Cleaning",
                color = Color(0xFF4CAF50),
                serviceCount = 156,
                avgRating = 4.7f,
                trending = true
            ),
            ServiceCategory(
                id = "appliances",
                name = "Appliances",
                icon = "HomeRepair",
                color = Color(0xFF2196F3),
                serviceCount = 89,
                avgRating = 4.8f,
                trending = false
            ),
            ServiceCategory(
                id = "beauty",
                name = "Beauty & Spa",
                icon = "Spa",
                color = Color(0xFFE91E63),
                serviceCount = 234,
                avgRating = 4.9f,
                trending = true
            ),
            ServiceCategory(
                id = "plumbing",
                name = "Plumbing",
                icon = "Plumbing",
                color = Color(0xFF9C27B0),
                serviceCount = 67,
                avgRating = 4.6f,
                trending = false
            ),
            ServiceCategory(
                id = "electrical",
                name = "Electrical",
                icon = "Electrical",
                color = Color(0xFFFF9800),
                serviceCount = 78,
                avgRating = 4.5f,
                trending = false
            ),
            ServiceCategory(
                id = "pest",
                name = "Pest Control",
                icon = "Pest",
                color = Color(0xFF795548),
                serviceCount = 45,
                avgRating = 4.7f,
                trending = false
            ),
            ServiceCategory(
                id = "painting",
                name = "Painting",
                icon = "Paint",
                color = Color(0xFF607D8B),
                serviceCount = 92,
                avgRating = 4.8f,
                trending = true
            ),
            ServiceCategory(
                id = "moving",
                name = "Moving & Packing",
                icon = "LocalShipping",
                color = Color(0xFF00BCD4),
                serviceCount = 34,
                avgRating = 4.9f,
                trending = false
            )
        )
    }

    Column(
        modifier = Modifier
            .padding(vertical = 16.dp)
            .fillMaxWidth()
    ) {
        // Header with Amazon Departments style
        Row(
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    "🛍️ Shop by Category", 
                    color = Color.White, 
                    fontWeight = FontWeight.Black, 
                    fontSize = 20.sp
                )
                Text(
                    "Browse our wide range of services", 
                    color = Color.Gray, 
                    fontSize = 12.sp
                )
            }
            
            Text(
                "View all",
                color = Color(0xFF146EB4),
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp
            )
        }

        Spacer(Modifier.height(16.dp))

        LazyRow(
            contentPadding = PaddingValues(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(categories) { category ->
                EnhancedCategoryCard(category = category, onCategoryClick = onCategoryClick)
            }
        }
    }
}

@Composable
fun EnhancedCategoryCard(category: ServiceCategory, onCategoryClick: (String) -> Unit) {
    var isVisible by remember { mutableStateOf(false) }
    
    LaunchedEffect(Unit) {
        delay(50)
        isVisible = true
    }

    Card(
        modifier = Modifier
            .width(100.dp)
            .clickable { 
                onCategoryClick(category.id)
            }
            .animateContentSize(),
        colors = CardDefaults.cardColors(
            containerColor = category.color.copy(alpha = 0.15f)
        ),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        border = androidx.compose.foundation.BorderStroke(
            1.dp, 
            category.color.copy(alpha = 0.3f)
        )
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Icon container with gradient
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .background(
                        Brush.radialGradient(
                            colors = listOf(
                                category.color.copy(alpha = 0.3f),
                                category.color.copy(alpha = 0.1f)
                            )
                        ),
                        shape = RoundedCornerShape(12.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    getCategoryIcon(category.icon),
                    contentDescription = category.name,
                    tint = category.color,
                    modifier = Modifier.size(28.dp)
                )
            }
            
            Spacer(modifier = Modifier.height(8.dp))
            
            // Category name
            Text(
                category.name,
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp,
                maxLines = 1
            )
            
            Spacer(modifier = Modifier.height(4.dp))
            
            // Service count
            Text(
                "${category.serviceCount} services",
                color = Color.Gray,
                fontWeight = FontWeight.Normal,
                fontSize = 9.sp
            )
            
            Spacer(modifier = Modifier.height(4.dp))
            
            // Rating
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    Icons.Default.Star,
                    contentDescription = "Rating",
                    tint = Color(0xFFFFD700),
                    modifier = Modifier.size(10.dp)
                )
                Spacer(modifier = Modifier.width(2.dp))
                Text(
                    category.avgRating.toString(),
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 9.sp
                )
            }
            
            // Trending badge
            if (category.trending) {
                Spacer(modifier = Modifier.height(4.dp))
                Surface(
                    color = Color(0xFFFF6B35),
                    shape = RoundedCornerShape(6.dp),
                    modifier = Modifier.clip(RoundedCornerShape(6.dp))
                ) {
                    Text(
                        "🔥",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 8.sp,
                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun getCategoryIcon(iconName: String): ImageVector {
    return when (iconName) {
        "Cleaning" -> Icons.Default.CleaningServices
        "HomeRepair" -> Icons.Default.Build
        "Spa" -> Icons.Default.Spa
        "Plumbing" -> Icons.Default.WaterDrop
        "Electrical" -> Icons.Default.ElectricalServices
        "Pest" -> Icons.Default.PestControl
        "Paint" -> Icons.Default.FormatPaint
        "LocalShipping" -> Icons.Default.LocalShipping
        else -> Icons.Default.Category
    }
}
