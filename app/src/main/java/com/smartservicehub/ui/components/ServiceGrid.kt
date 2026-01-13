package com.smartservicehub.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.SearchOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.smartservicehub.data.models.Service
import com.smartservicehub.ui.components.shimmerBrush

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ServicesGrid(
    searchQuery: String = "",
    onServiceClick: (Service) -> Unit
) {
    val repository = com.google.firebase.firestore.FirebaseFirestore.getInstance() // Simulating repo access
    var allServices by remember { mutableStateOf<List<Service>>(emptyList()) }
    var selectedCategory by remember { mutableStateOf("Cleaning") }
    
    // In a real app, this would be in a ViewModel. For speed, we use a simple effect.
    LaunchedEffect(Unit) {
        // Fetching from our rich mock repository
        val mockRepo = com.smartservicehub.data.repository.ServiceRepository(repository)
        mockRepo.getAllServices().onSuccess {
            allServices = it
        }
    }

    val categories = listOf("Cleaning", "Repair", "Beauty", "Wellness", "Automotive")

    val isSearching = searchQuery.isNotEmpty()
    val filteredServices = if (isSearching) {
        allServices.filter { 
            it.name.contains(searchQuery, ignoreCase = true) || 
            it.category.contains(searchQuery, ignoreCase = true) ||
            it.description.contains(searchQuery, ignoreCase = true)
        }
    } else {
        allServices.filter { it.category == selectedCategory }
    }

    Column(modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp)) {
        
        if (!isSearching) {
            // Category Selector (Professional Glassmorphism)
            LazyRow(
                modifier = Modifier.padding(vertical = 12.dp),
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(categories) { category ->
                    val isSelected = selectedCategory == category
                    Surface(
                        onClick = { selectedCategory = category },
                        shape = RoundedCornerShape(16.dp),
                        color = if (isSelected) Color(0xFF00C9FF).copy(alpha = 0.2f) else Color.White.copy(alpha = 0.05f),
                        border = androidx.compose.foundation.BorderStroke(1.dp, if (isSelected) Color(0xFF00C9FF) else Color.White.copy(alpha = 0.1f)),
                        modifier = Modifier.height(42.dp)
                    ) {
                        Box(modifier = Modifier.padding(horizontal = 16.dp), contentAlignment = Alignment.Center) {
                            Text(
                                category, 
                                fontWeight = if (isSelected) FontWeight.Black else FontWeight.Bold,
                                color = if (isSelected) Color.White else Color.Gray,
                                fontSize = 13.sp
                            )
                        }
                    }
                }
            }

            Text(
                text = "$selectedCategory Experts",
                style = MaterialTheme.typography.titleLarge,
                color = Color.White,
                fontWeight = FontWeight.Black,
                fontSize = 20.sp,
                modifier = Modifier.padding(horizontal = 24.dp, vertical = 12.dp)
            )
        } else {
            Text(
                text = "Results for \"$searchQuery\"",
                style = MaterialTheme.typography.titleLarge,
                color = Color.White,
                fontWeight = FontWeight.Black,
                fontSize = 18.sp,
                modifier = Modifier.padding(horizontal = 24.dp, vertical = 20.dp)
            )
        }

        if (filteredServices.isEmpty() && isSearching) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 60.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Surface(
                        modifier = Modifier.size(80.dp),
                        shape = CircleShape,
                        color = Color.White.copy(alpha = 0.05f)
                    ) {
                        Icon(
                            Icons.Default.SearchOff,
                            null,
                            modifier = Modifier.padding(20.dp),
                            tint = Color.Gray.copy(alpha = 0.3f)
                        )
                    }
                    Spacer(Modifier.height(16.dp))
                    Text(
                        "No services matching \"$searchQuery\"",
                        color = Color.Gray,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                    Text(
                        "Try a different keyword",
                        color = Color.Gray.copy(alpha = 0.5f),
                        fontSize = 12.sp
                    )
                }
            }
        } else {
            FlowRow(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                maxItemsInEachRow = 4,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                filteredServices.forEach { service ->
                    ServiceCard(service, onServiceClick)
                }
            }
        }
    }
}

@Composable
fun ServiceCard(service: Service, onClick: (Service) -> Unit) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clickable { onClick(service) }
            .width(82.dp)
    ) {
        Surface(
            modifier = Modifier.size(72.dp),
            shape = RoundedCornerShape(22.dp),
            color = Color.White.copy(alpha = 0.05f),
            border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.08f))
        ) {
            var isLoading by remember { mutableStateOf(true) }
            Box(contentAlignment = Alignment.Center) {
                if (service.imageUrl.isNotEmpty()) {
                    AsyncImage(
                        model = service.imageUrl,
                        contentDescription = service.name,
                        modifier = Modifier.fillMaxSize().background(shimmerBrush(showShimmer = isLoading)),
                        onSuccess = { isLoading = false },
                        contentScale = ContentScale.Crop
                    )
                } else {
                    Text(text = service.icon, fontSize = 30.sp)
                }
                
                // Luminous Accent
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(Color.Transparent, Color(0xFF00C9FF).copy(alpha = 0.1f))
                            )
                        )
                )
            }
        }
        
        Spacer(modifier = Modifier.height(10.dp))
        
        Text(
            text = service.name,
            color = Color.White,
            textAlign = TextAlign.Center,
            maxLines = 2,
            minLines = 2,
            overflow = TextOverflow.Ellipsis,
            fontWeight = FontWeight.Bold,
            fontSize = 11.sp,
            lineHeight = 13.sp
        )
    }
}

