package com.smartservicehub.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun SearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
    recentSearches: List<String> = emptyList(),
    onMicClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    var isFocused by remember { mutableStateOf(false) }
    val popularSearches = listOf("Deep Cleaning", "AC Repair", "Men's Salon", "Electrician")

    Column(modifier = modifier.fillMaxWidth()) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            shape = RoundedCornerShape(20.dp),
            color = Color.White.copy(alpha = 0.05f),
            border = androidx.compose.foundation.BorderStroke(
                1.dp, 
                Brush.horizontalGradient(listOf(Color(0xFF00C9FF).copy(alpha = 0.3f), Color.Transparent))
            ),
            tonalElevation = 8.dp
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Search,
                    contentDescription = "Search",
                    tint = Color(0xFF00C9FF),
                    modifier = Modifier.size(20.dp)
                )
                
                Box(modifier = Modifier.weight(1f).padding(horizontal = 12.dp)) {
                    if (query.isEmpty()) {
                        Text(
                            text = "Search for services...",
                            color = Color.Gray,
                            fontSize = 15.sp
                        )
                    }
                    BasicTextField(
                        value = query,
                        onValueChange = { 
                            onQueryChange(it)
                            isFocused = true
                        },
                        singleLine = true,
                        textStyle = TextStyle(
                            fontSize = 15.sp,
                            color = Color.White,
                            fontWeight = FontWeight.Medium
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                if (query.isNotEmpty()) {
                    IconButton(onClick = { onQueryChange("") }, modifier = Modifier.size(20.dp)) {
                        Icon(Icons.Default.Close, null, tint = Color.Gray, modifier = Modifier.size(16.dp))
                    }
                } else if (onMicClick != null) {
                    IconButton(onClick = onMicClick, modifier = Modifier.size(24.dp)) {
                        Icon(Icons.Default.Mic, null, tint = Color(0xFF00C9FF), modifier = Modifier.size(18.dp))
                    }
                }
            }
        }

        // Search Suggestions (Advanced Feature)
        if (query.isEmpty()) {
            Column(modifier = Modifier.padding(top = 8.dp)) {
                if (recentSearches.isNotEmpty()) {
                    Text(
                        "RECENT SEARCHES", 
                        fontSize = 9.sp, 
                        color = Color.Gray, 
                        fontWeight = FontWeight.Black, 
                        modifier = Modifier.padding(horizontal = 24.dp, vertical = 4.dp)
                    )
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 24.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(bottom = 8.dp)
                    ) {
                        items(recentSearches) { search ->
                            SuggestionChip(text = search, onClick = { onQueryChange(search) }, isRecent = true)
                        }
                    }
                }

                Text(
                    "POPULAR NOW", 
                    fontSize = 9.sp, 
                    color = Color.Gray, 
                    fontWeight = FontWeight.Black, 
                    modifier = Modifier.padding(horizontal = 24.dp, vertical = 4.dp)
                )
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 24.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(popularSearches) { search ->
                        SuggestionChip(text = search, onClick = { onQueryChange(search) }, isRecent = false)
                    }
                }
            }
        }
    }
}

@Composable
fun SuggestionChip(text: String, onClick: () -> Unit, isRecent: Boolean) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        color = Color.White.copy(alpha = 0.05f),
        border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.1f))
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
        ) {
            if (isRecent) {
                Icon(Icons.Default.History, null, tint = Color.Gray, modifier = Modifier.size(12.dp))
                Spacer(Modifier.width(6.dp))
            } else {
                Text("🔥", fontSize = 10.sp)
                Spacer(Modifier.width(4.dp))
            }
            Text(
                text = text,
                color = Color.LightGray,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}
