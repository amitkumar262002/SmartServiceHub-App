package com.smartservicehub.ui.screens

import android.content.Intent
import android.speech.RecognizerIntent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.*
import coil.compose.AsyncImage
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.smartservicehub.ui.components.*
import com.smartservicehub.ui.components.PersonalizedRecommendations
import com.smartservicehub.ui.components.SmartRemindersSection
import com.smartservicehub.shared.theme.PrimaryOrange
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

// Enhanced Service Data Models
data class ServiceCategory(
    val id: String,
    val name: String,
    val icon: String,
    val color: Color,
    val serviceCount: Int,
    val avgRating: Float,
    val trending: Boolean = false
)

data class FlashDeal(
    val id: String,
    val title: String,
    val originalPrice: Double,
    val discountPrice: Double,
    val discountPercent: Int,
    val timeLeft: String,
    val imageUrl: String,
    val claimed: Int,
    val totalAvailable: Int
)

data class TrendingService(
    val id: String,
    val name: String,
    val category: String,
    val price: Double,
    val rating: Float,
    val bookings: Int,
    val imageUrl: String,
    val hot: Boolean = false
)

@Composable
fun HomeScreen(
    currentLocation: String = "Select",
    onServiceClick: (String) -> Unit,
    onLocationClick: () -> Unit,
    onCartClick: () -> Unit,
    onNotificationClick: () -> Unit,
    onChatClick: () -> Unit = {},
    onCategoryClick: (String) -> Unit = {}
) {
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var recentSearches by rememberSaveable { mutableStateOf(setOf<String>()) }
    var isListening by remember { mutableStateOf(false) }
    var selectedCategory by rememberSaveable { mutableStateOf("all") }
    val haptic = LocalHapticFeedback.current
    val context = LocalContext.current

    // Voice to Text Launcher
    val speechLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        isListening = false
        if (result.resultCode == android.app.Activity.RESULT_OK) {
            val data = result.data
            val results = data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
            if (!results.isNullOrEmpty()) {
                val voiceQuery = results[0]
                searchQuery = voiceQuery
                recentSearches = (setOf(voiceQuery) + recentSearches).take(5).toSet()
                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
            }
        }
    }

    // Permission for Microphone
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                putExtra(RecognizerIntent.EXTRA_PROMPT, "Searching for services...")
            }
            speechLauncher.launch(intent)
        } else {
            isListening = false
        }
    }

    StandardBackground(starCount = 30) {
        val listState = rememberLazyListState()
        val scope = rememberCoroutineScope()
        
        // Floating animation for FAB
        val infiniteTransition = rememberInfiniteTransition(label = "fab_float")
        val translateY by infiniteTransition.animateFloat(
            initialValue = -5f,
            targetValue = 5f,
            animationSpec = infiniteRepeatable(
                animation = tween(1500, easing = LinearOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "floating"
        )

        Box(modifier = Modifier.fillMaxSize()) {
            LazyColumn(
                state = listState,
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 100.dp)
            ) {
                // Enhanced Top Bar
                item {
                    EnhancedHomeTopBar(
                        currentLocation = currentLocation,
                        onLocationClick = onLocationClick,
                        onLogoClick = { 
                            scope.launch {
                                listState.animateScrollToItem(0)
                            }
                        },
                        onNotificationClick = onNotificationClick,
                        onCartClick = { onCartClick() }
                    )
                }

                // Search Bar
                item {
                    Box(modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp)) {
                        EnhancedSearchBar(
                            query = searchQuery,
                            onQueryChange = { 
                                searchQuery = it
                                if (it.length > 3) {
                                    recentSearches = (setOf(it) + recentSearches).take(5).toSet()
                                }
                            },
                            recentSearches = recentSearches.toList(),
                            onMicClick = {
                                val permission = android.Manifest.permission.RECORD_AUDIO
                                val isGranted = androidx.core.content.ContextCompat.checkSelfPermission(
                                    context, permission
                                ) == android.content.pm.PackageManager.PERMISSION_GRANTED
                                if (isGranted) {
                                    val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                                        putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                                        putExtra(RecognizerIntent.EXTRA_PROMPT, "Searching for services...")
                                    }
                                    speechLauncher.launch(intent)
                                    isListening = true
                                } else {
                                    permissionLauncher.launch(permission)
                                    isListening = true
                                }
                            },
                            modifier = Modifier.padding(horizontal = 16.dp)
                        )
                    }
                }

                if (searchQuery.isEmpty()) {
                    // Category Grid (similar to uploaded image)
                    item { CategoryGrid(
                            selectedCategory = selectedCategory,
                            onCategoryClick = { categoryId ->
                                if (categoryId == "all") {
                                    selectedCategory = "all"
                                } else {
                                    onCategoryClick(categoryId)
                                }
                            }
                        ) 
                    }
                    item { FlashDealsSection(onDealClick = { onServiceClick(it) }) }
                }
            }
            
            // AI Assistant Floating Action Button
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(bottom = 16.dp, end = 16.dp)
                    .graphicsLayer { translationY = translateY }
                    .size(60.dp)
                    .clip(CircleShape)
                    .background(Color(0xFF5865F2))
                    .clickable { onChatClick() },
                contentAlignment = Alignment.Center
            ) {
                AsyncImage(
                    model = com.smartservicehub.R.drawable.anamika_ai_logo_circle,
                    contentDescription = "AI Assistant",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = androidx.compose.ui.layout.ContentScale.Crop
                )
            }
        }
    }
}

// AI Greeting and Analytics sections removed for fresh look

@Composable
fun TrustBanner() {
    Card(modifier = Modifier.padding(16.dp).fillMaxWidth()) {
        Column(modifier = Modifier.padding(20.dp)) {
            Text("SECURE HUB", fontWeight = FontWeight.Bold, color = PrimaryOrange)
            Row {
                Icon(Icons.Default.Security, null, tint = Color.Green)
                Text(" AES-256 SECURED")
            }
        }
    }
}
