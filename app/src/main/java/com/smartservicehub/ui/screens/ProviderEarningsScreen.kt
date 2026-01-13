package com.smartservicehub.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.smartservicehub.ui.components.EarningsChart
import com.smartservicehub.ui.components.StandardBackground

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProviderEarningsScreen(
    onBack: () -> Unit
) {
    StandardBackground(starCount = 100) {
        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                TopAppBar(
                    title = { Text("Earnings Dashboard", fontWeight = FontWeight.Bold, color = Color.White) },
                    navigationIcon = {
                        IconButton(onClick = onBack) {
                            Icon(Icons.Default.ArrowBack, null, tint = Color.White)
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent)
                )
            }
        ) { padding ->
            Column(
                modifier = Modifier
                    .padding(padding)
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp)
            ) {
                // Header Stats Card
                Card(
                    modifier = Modifier.fillMaxWidth().height(180.dp),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.Transparent),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.1f))
                ) {
                    Box(modifier = Modifier.fillMaxSize().background(
                        Brush.linearGradient(listOf(Color(0xFF4D5BF0), Color(0xFF6E00FF)))
                    ).padding(24.dp)) {
                        Column {
                            Text("Total Lifetime Earnings", color = Color.White.copy(alpha = 0.8f), fontSize = 14.sp)
                            Text("₹1,24,500.00", color = Color.White, fontSize = 28.sp, fontWeight = FontWeight.Black)
                            Spacer(Modifier.height(20.dp))
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Column {
                                    Text("This Month", color = Color.White.copy(alpha = 0.7f), fontSize = 12.sp)
                                    Text("₹18,400", color = Color.White, fontWeight = FontWeight.Bold)
                                }
                                Column {
                                    Text("Completed", color = Color.White.copy(alpha = 0.7f), fontSize = 12.sp)
                                    Text("142 Jobs", color = Color.White, fontWeight = FontWeight.Bold)
                                }
                                Column {
                                    Text("Rating", color = Color.White.copy(alpha = 0.7f), fontSize = 12.sp)
                                    Text("4.9 ⭐", color = Color.White, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
                
                Spacer(Modifier.height(32.dp))
                Text("Weekly Performance", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = Color.White)
                Spacer(Modifier.height(16.dp))
                
                Surface(
                    color = Color.White.copy(alpha = 0.05f),
                    shape = RoundedCornerShape(20.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.1f))
                ) {
                    Box(Modifier.padding(16.dp)) {
                        EarningsChart(data = listOf(400f, 800f, 1200f, 900f, 1500f, 2100f, 1800f))
                    }
                }
                
                Spacer(Modifier.height(32.dp))
                Text("Recent Payouts", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = Color.White)
                Spacer(Modifier.height(16.dp))
                
                repeat(3) {
                    Surface(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                        shape = RoundedCornerShape(16.dp),
                        color = Color.White.copy(alpha = 0.05f),
                        border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.05f))
                    ) {
                        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.AccountBalance, null, tint = Color(0xFF4CAF50))
                            Spacer(Modifier.width(16.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Payout to Bank Account", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Color.White)
                                Text("Jan ${10 - it}, 2024 • Success", fontSize = 11.sp, color = Color.Gray)
                            }
                            Text("₹4,500", fontWeight = FontWeight.Black, color = Color.White)
                        }
                    }
                }
                
                Spacer(modifier = Modifier.height(100.dp))
            }
        }
    }
}
