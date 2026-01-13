package com.smartservicehub.ui.components

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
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
import kotlinx.coroutines.delay

private val AppYellow = Color(0xFFFFBF00)
private val CardBg = Color(0xFF1A1A1A)

@Composable
fun EnhancedSearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
    recentSearches: List<String>,
    onMicClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showSuggestions by remember { mutableStateOf(false) }
    
    val aiSuggestions = remember(query) {
        if (query.length > 2) {
            listOf(
                "$query - Top Rated Pro",
                "$query - Enterprise Quality",
                "$query - Eco-friendly option",
                "$query - Express booking"
            )
        } else emptyList()
    }

    Column(modifier = modifier) {
        // Main search bar
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = CardBg),
            shape = RoundedCornerShape(16.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Default.Search, null, tint = AppYellow, modifier = Modifier.size(20.dp))
                
                TextField(
                    value = query,
                    onValueChange = { 
                        onQueryChange(it)
                        showSuggestions = it.isNotEmpty()
                    },
                    modifier = Modifier.weight(1f),
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = Color.Transparent,
                        unfocusedContainerColor = Color.Transparent,
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedIndicatorColor = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent,
                        cursorColor = AppYellow
                    ),
                    placeholder = {
                        Text("Search enterprise services...", color = Color.White.copy(alpha = 0.4f), fontSize = 14.sp)
                    },
                    singleLine = true
                )
                
                IconButton(
                    onClick = onMicClick,
                    modifier = Modifier.size(36.dp).background(AppYellow.copy(alpha = 0.1f), RoundedCornerShape(8.dp))
                ) {
                    Icon(Icons.Default.Mic, null, tint = AppYellow, modifier = Modifier.size(18.dp))
                }
            }
        }
        
        if (showSuggestions && (aiSuggestions.isNotEmpty() || recentSearches.isNotEmpty())) {
            Surface(
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                color = CardBg.copy(alpha = 0.95f),
                shape = RoundedCornerShape(16.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, AppYellow.copy(alpha = 0.1f))
            ) {
                Column(modifier = Modifier.padding(vertical = 8.dp)) {
                    if (aiSuggestions.isNotEmpty()) {
                        Text("AI INSIGHTS", color = AppYellow, fontWeight = FontWeight.Black, fontSize = 10.sp, modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp))
                        aiSuggestions.forEach { suggestion ->
                            SearchSuggestionItem(suggestion, Icons.Default.AutoAwesome, AppYellow) { 
                                onQueryChange(suggestion.split(" - ")[0])
                                showSuggestions = false
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SearchSuggestionItem(text: String, icon: androidx.compose.ui.graphics.vector.ImageVector, iconTint: Color, onClick: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().clickable { onClick() }.padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, null, tint = iconTint, modifier = Modifier.size(16.dp))
        Spacer(modifier = Modifier.width(12.dp))
        Text(text, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Medium, modifier = Modifier.weight(1f))
        Icon(Icons.Default.NorthWest, null, tint = Color.White.copy(alpha = 0.2f), modifier = Modifier.size(14.dp))
    }
}
