package com.smartservicehub.provider.ui.screens.dashboard

import androidx.compose.foundation.*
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.smartservicehub.shared.network.Order

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProviderDashboardScreen(
        stats: Map<String, String>,
        activeJobs: List<Order>,
        isOnline: Boolean,
        onOnlineStatusChange: (Boolean) -> Unit,
        onJobClick: (Order) -> Unit
) {
        Scaffold(
                topBar = {
                        TopAppBar(
                                title = {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                                Box(
                                                        modifier =
                                                                Modifier.size(12.dp)
                                                                        .clip(CircleShape)
                                                                        .background(
                                                                                if (isOnline)
                                                                                        Color(
                                                                                                0xFF00FF88
                                                                                        )
                                                                                else Color.Gray
                                                                        )
                                                )
                                                Spacer(modifier = Modifier.width(8.dp))
                                                Text(
                                                        if (isOnline) "ONLINE" else "OFFLINE",
                                                        style = MaterialTheme.typography.labelLarge,
                                                        fontWeight = FontWeight.Bold,
                                                        color =
                                                                if (isOnline) Color(0xFF00FF88)
                                                                else Color.Gray
                                                )
                                        }
                                },
                                actions = {
                                        Switch(
                                                checked = isOnline,
                                                onCheckedChange = onOnlineStatusChange,
                                                colors =
                                                        SwitchDefaults.colors(
                                                                checkedThumbColor = Color.White,
                                                                checkedTrackColor =
                                                                        Color(0xFF00FF88)
                                                        )
                                        )
                                },
                                colors =
                                        TopAppBarDefaults.topAppBarColors(
                                                containerColor = Color(0xFF0A0A0A)
                                        )
                        )
                },
                containerColor = Color(0xFF0A0A0A)
        ) { padding ->
                LazyColumn(
                        modifier =
                                Modifier.fillMaxSize().padding(padding).padding(horizontal = 16.dp)
                ) {
                        // Stats Grid
                        item {
                                Spacer(modifier = Modifier.height(16.dp))
                                Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                                ) {
                                        StatCard(
                                                "Today's Earnings",
                                                stats["earnings"] ?: "$0.00",
                                                Color(0xFFFFD700),
                                                Modifier.weight(1f)
                                        )
                                        StatCard(
                                                "Completion Rate",
                                                stats["rate"] ?: "0%",
                                                Color(0xFF10D5C2),
                                                Modifier.weight(1f)
                                        )
                                }
                                Spacer(modifier = Modifier.height(16.dp))
                                Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                                ) {
                                        StatCard(
                                                "Active Jobs",
                                                stats["jobs"] ?: "0",
                                                Color(0xFF00FF88),
                                                Modifier.weight(1f)
                                        )
                                        StatCard(
                                                "Total Rating",
                                                stats["rating"] ?: "0.0",
                                                Color(0xFFFF6B6B),
                                                Modifier.weight(1f)
                                        )
                                }
                        }

                        // Active Jobs Header
                        item {
                                Text(
                                        "Active Job Requests",
                                        style = MaterialTheme.typography.titleLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White,
                                        modifier = Modifier.padding(top = 24.dp, bottom = 12.dp)
                                )
                        }

                        if (activeJobs.isEmpty()) {
                                item { EmptyJobsState() }
                        } else {
                                items(activeJobs) { job ->
                                        JobCard(job, onJobClick)
                                        Spacer(modifier = Modifier.height(12.dp))
                                }
                        }

                        item { Spacer(modifier = Modifier.height(80.dp)) }
                }
        }
}

@Composable
fun StatCard(label: String, value: String, accentColor: Color, modifier: Modifier = Modifier) {
        Card(
                modifier = modifier,
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF1A1A1A)),
                border = BorderStroke(1.dp, accentColor.copy(alpha = 0.3f))
        ) {
                Column(modifier = Modifier.padding(16.dp)) {
                        Text(label, style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                        Text(
                                value,
                                style = MaterialTheme.typography.headlineMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = accentColor
                        )
                }
        }
}

@Composable
fun JobCard(job: Order, onClick: (Order) -> Unit) {
        Card(
                modifier = Modifier.fillMaxWidth().clickable { onClick(job) },
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF1A1A1A)),
                border = BorderStroke(1.dp, Color(0xFF333333))
        ) {
                Row(
                        modifier = Modifier.padding(16.dp).fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                ) {
                        Box(
                                modifier =
                                        Modifier.size(48.dp)
                                                .clip(CircleShape)
                                                .background(Color(0xFF2A2A2A)),
                                contentAlignment = Alignment.Center
                        ) {
                                Icon(
                                        Icons.Default.LocationOn,
                                        contentDescription = null,
                                        tint = Color(0xFF10D5C2)
                                )
                        }

                        Spacer(modifier = Modifier.width(16.dp))

                        Column(modifier = Modifier.weight(1f)) {
                                Text(
                                        "Service: ${job.service_id}",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                )
                                Text(
                                        job.address,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Color.Gray,
                                        maxLines = 1
                                )
                                Text(
                                        "${job.scheduled_date} at ${job.scheduled_time}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color(0xFF10D5C2)
                                )
                        }

                        Button(
                                onClick = { onClick(job) },
                                colors =
                                        ButtonDefaults.buttonColors(
                                                containerColor = Color(0xFF00FF88)
                                        ),
                                shape = RoundedCornerShape(8.dp),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)
                        ) { Text("View", color = Color.Black, fontWeight = FontWeight.Bold) }
                }
        }
}

@Composable
fun EmptyJobsState() {
        Column(
                modifier = Modifier.fillMaxWidth().padding(vertical = 48.dp),
                horizontalAlignment = Alignment.CenterHorizontally
        ) {
                Icon(
                        Icons.Default.HourglassEmpty,
                        contentDescription = null,
                        modifier = Modifier.size(64.dp),
                        tint = Color.DarkGray
                )
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                        "Waiting for job requests...",
                        style = MaterialTheme.typography.bodyLarge,
                        color = Color.Gray
                )
        }
}
