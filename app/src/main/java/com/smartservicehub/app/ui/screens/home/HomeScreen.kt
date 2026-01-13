package com.smartservicehub.app.ui.screens.home

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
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
import com.smartservicehub.shared.network.Category
import com.smartservicehub.shared.network.Service

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
        categories: List<Category>,
        featuredServices: List<Service>,
        onCategoryClick: (Category) -> Unit,
        onServiceClick: (Service) -> Unit
) {
    Scaffold(
            topBar = {
                TopAppBar(
                        title = {
                            Column {
                                Text(
                                        "SmartServiceHub",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFFFFD700) // Gold
                                )
                                Text(
                                        "Enterprise Service Marketplace",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color(0xFF10D5C2) // Cyan
                                )
                            }
                        },
                        actions = {
                            IconButton(onClick = { /* Notifications */}) {
                                Icon(
                                        Icons.Default.Notifications,
                                        contentDescription = null,
                                        tint = Color.White
                                )
                            }
                            IconButton(onClick = { /* Profile */}) {
                                Icon(
                                        Icons.Default.AccountCircle,
                                        contentDescription = null,
                                        tint = Color.White
                                )
                            }
                        },
                        colors =
                                TopAppBarDefaults.topAppBarColors(
                                        containerColor = Color(0xFF0A0A0A)
                                )
                )
            },
            containerColor = Color(0xFF0A0A0A)
    ) { padding ->
        LazyColumn(modifier = Modifier.fillMaxSize().padding(padding).padding(horizontal = 16.dp)) {
            // Search Bar
            item {
                Spacer(modifier = Modifier.height(16.dp))
                OutlinedTextField(
                        value = "",
                        onValueChange = {},
                        placeholder = { Text("Search services...", color = Color.Gray) },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        leadingIcon = {
                            Icon(Icons.Default.Search, contentDescription = null, tint = Color.Gray)
                        },
                        colors =
                                OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = Color(0xFF10D5C2),
                                        unfocusedBorderColor = Color.DarkGray,
                                        focusedContainerColor = Color(0xFF1A1A1A),
                                        unfocusedContainerColor = Color(0xFF1A1A1A)
                                )
                )
            }

            // Categories Section
            item {
                SectionHeader("Categories", "View All")
                LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        contentPadding = PaddingValues(vertical = 8.dp)
                ) { items(categories) { category -> CategoryCard(category, onCategoryClick) } }
            }

            // Featured Services
            item { SectionHeader("Featured Services", "See More") }

            items(featuredServices) { service ->
                ServiceItem(service, onServiceClick)
                Spacer(modifier = Modifier.height(12.dp))
            }

            item { Spacer(modifier = Modifier.height(80.dp)) }
        }
    }
}

@Composable
fun SectionHeader(title: String, action: String) {
    Row(
            modifier = Modifier.fillMaxWidth().padding(top = 24.dp, bottom = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
                title,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = Color.White
        )
        Text(action, style = MaterialTheme.typography.labelLarge, color = Color(0xFF10D5C2))
    }
}

@Composable
fun CategoryCard(category: Category, onClick: (Category) -> Unit) {
    Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.width(80.dp).clickable { onClick(category) }
    ) {
        Box(
                modifier =
                        Modifier.size(64.dp)
                                .background(
                                        brush =
                                                Brush.linearGradient(
                                                        colors =
                                                                listOf(
                                                                        Color(0xFF1A1A1A),
                                                                        Color(0xFF2A2A2A)
                                                                )
                                                ),
                                        shape = RoundedCornerShape(16.dp)
                                )
                                .border(1.dp, Color(0xFF333333), RoundedCornerShape(16.dp)),
                contentAlignment = Alignment.Center
        ) {
            Icon(
                    imageVector = Icons.Default.Build, // Dynamic icon based on name
                    contentDescription = null,
                    tint = Color(0xFFFFD700),
                    modifier = Modifier.size(32.dp)
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(
                category.name,
                style = MaterialTheme.typography.labelMedium,
                color = Color.LightGray,
                fontWeight = FontWeight.Medium
        )
    }
}

@Composable
fun ServiceItem(service: Service, onClick: (Service) -> Unit) {
    Card(
            modifier = Modifier.fillMaxWidth().clickable { onClick(service) },
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF1A1A1A)),
            border = BorderStroke(1.dp, Color(0xFF333333))
    ) {
        Row(modifier = Modifier.padding(12.dp).fillMaxWidth()) {
            Box(
                    modifier =
                            Modifier.size(100.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Color.DarkGray)
            ) {
                // Placeholder for Image
                Icon(
                        Icons.Default.Image,
                        contentDescription = null,
                        modifier = Modifier.align(Alignment.Center),
                        tint = Color.Gray
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                        service.name,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                )
                Text(
                        service.category,
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFF10D5C2)
                )

                Spacer(modifier = Modifier.height(8.dp))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                            Icons.Default.Star,
                            contentDescription = null,
                            tint = Color(0xFFFFD700),
                            modifier = Modifier.size(16.dp)
                    )
                    Text(
                            "${service.rating ?: 0.0} (${service.reviews_count ?: 0} reviews)",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.Gray,
                            modifier = Modifier.padding(start = 4.dp)
                    )
                }
            }

            Column(horizontalAlignment = Alignment.End) {
                Text(
                        "$${service.price}",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color(0xFFFFD700)
                )
                Text("per hour", style = MaterialTheme.typography.labelSmall, color = Color.Gray)
            }
        }
    }
}
