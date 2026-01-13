package com.smartservicehub.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

data class CategoryItem(
    val id: String,
    val name: String,
    val icon: ImageVector,
    val isAll: Boolean = false
)

@Composable
fun CategoryGrid(
    selectedCategory: String = "all",
    onCategoryClick: (String) -> Unit
) {
    val categories = remember {
        listOf(
            CategoryItem("all", "All", Icons.Default.Home, isAll = true),
            CategoryItem("cleaning", "Cleaning", Icons.Default.CleaningServices),
            CategoryItem("plumber", "Plumber", Icons.Default.Plumbing),
            CategoryItem("electrician", "Electrician", Icons.Default.ElectricalServices),
            CategoryItem("appliance", "Appliance Repair", Icons.Default.Build),
            CategoryItem("ac_repair", "AC Repair", Icons.Default.AcUnit),
            CategoryItem("mechanic", "Mechanic", Icons.Default.DirectionsCar),
            CategoryItem("tutor", "Tutor", Icons.Default.MenuBook),
            CategoryItem("carpenter", "Carpenter", Icons.Default.Carpenter),
            CategoryItem("painter", "Painter", Icons.Default.FormatPaint),
            CategoryItem("pest_control", "Pest Control", Icons.Default.BugReport),
            CategoryItem("security", "Security", Icons.Default.Security)
        )
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 16.dp)
    ) {
        LazyVerticalGrid(
            columns = GridCells.Fixed(3),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.height(420.dp)
        ) {
            items(categories) { category ->
                CategoryCard(
                    category = category,
                    isSelected = selectedCategory == category.id,
                    onClick = { onCategoryClick(category.id) }
                )
            }
        }
    }
}

@Composable
fun CategoryCard(
    category: CategoryItem,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(if (category.isAll) 80.dp else 95.dp)
            .clickable { onClick() },
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected && category.isAll) {
                Color.Transparent
            } else {
                Color(0xFF1E2A3A).copy(alpha = 0.9f)
            }
        ),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(
            defaultElevation = if (isSelected) 8.dp else 2.dp
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .then(
                    if (isSelected && category.isAll) {
                        Modifier.background(
                            brush = Brush.linearGradient(
                                colors = listOf(
                                    Color(0xFFFFB800),
                                    Color(0xFFFF8C00)
                                )
                            ),
                            shape = RoundedCornerShape(16.dp)
                        )
                    } else {
                        Modifier
                    }
                ),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier.padding(8.dp)
            ) {
                Icon(
                    imageVector = category.icon,
                    contentDescription = category.name,
                    tint = if (isSelected && category.isAll) Color.White else getCategoryColor(category.id),
                    modifier = Modifier.size(if (category.isAll) 28.dp else 32.dp)
                )
                
                Spacer(modifier = Modifier.height(8.dp))
                
                Text(
                    text = category.name,
                    color = if (isSelected && category.isAll) Color.White else Color.White,
                    fontSize = if (category.isAll) 14.sp else 12.sp,
                    fontWeight = if (isSelected && category.isAll) FontWeight.Bold else FontWeight.Medium,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
fun getCategoryColor(categoryId: String): Color {
    return when (categoryId) {
        "cleaning" -> Color(0xFFFFB74D)
        "plumber" -> Color(0xFF64B5F6)
        "electrician" -> Color(0xFFFFD54F)
        "appliance" -> Color(0xFF81C784)
        "ac_repair" -> Color(0xFF4FC3F7)
        "mechanic" -> Color(0xFFE57373)
        "tutor" -> Color(0xFFBA68C8)
        "carpenter" -> Color(0xFF9575CD)
        "painter" -> Color(0xFFF06292)
        "pest_control" -> Color(0xFF4DB6AC)
        "security" -> Color(0xFF4DD0E1)
        else -> Color(0xFFFFB800)
    }
}
