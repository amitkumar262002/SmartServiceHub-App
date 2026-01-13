package com.smartservicehub.provider.ui.screens.jobs

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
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
fun JobManagementScreen(
        job: Order,
        onStatusUpdate: (String) -> Unit,
        onNavigateClick: () -> Unit,
        onBackClick: () -> Unit
) {
    Scaffold(
            topBar = {
                TopAppBar(
                        title = { Text("JOB INTERFACE", fontWeight = FontWeight.Bold) },
                        navigationIcon = {
                            IconButton(onClick = onBackClick) {
                                Icon(
                                        Icons.Default.ArrowBack,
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
        Column(modifier = Modifier.fillMaxSize().padding(padding).padding(24.dp)) {
            // Service Info
            Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF1A1A1A)),
                    shape = RoundedCornerShape(24.dp),
                    border = BorderStroke(1.dp, Color(0xFF333333))
            ) {
                Column(modifier = Modifier.padding(24.dp)) {
                    Text(
                            "Service Detail",
                            color = Color(0xFFFF6B35),
                            style = MaterialTheme.typography.labelMedium
                    )
                    Text(
                            job.service_id,
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                                Icons.Default.LocationOn,
                                contentDescription = null,
                                tint = Color.Gray,
                                modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                                job.address,
                                color = Color.Gray,
                                style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            // Progress Timeline
            JobTimeline(job.status)

            Spacer(modifier = Modifier.weight(1f))

            // Action Buttons based on status
            Column(modifier = Modifier.fillMaxWidth()) {
                when (job.status) {
                    "pending" -> {
                        Button(
                                onClick = { onStatusUpdate("accepted") },
                                modifier = Modifier.fillMaxWidth().height(60.dp),
                                shape = RoundedCornerShape(16.dp),
                                colors =
                                        ButtonDefaults.buttonColors(
                                                containerColor = Color(0xFF00FF88)
                                        )
                        ) {
                            Text(
                                    "ACCEPT JOB",
                                    color = Color.Black,
                                    fontWeight = FontWeight.ExtraBold
                            )
                        }
                    }
                    "accepted" -> {
                        Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            Button(
                                    onClick = onNavigateClick,
                                    modifier = Modifier.weight(1f).height(60.dp),
                                    shape = RoundedCornerShape(16.dp),
                                    colors =
                                            ButtonDefaults.buttonColors(
                                                    containerColor = Color(0xFF1A1A1A)
                                            )
                            ) { Text("NAVIGATE", color = Color.White) }
                            Button(
                                    onClick = { onStatusUpdate("in_progress") },
                                    modifier = Modifier.weight(1f).height(60.dp),
                                    shape = RoundedCornerShape(16.dp),
                                    colors =
                                            ButtonDefaults.buttonColors(
                                                    containerColor = Color(0xFFFFD700)
                                            )
                            ) {
                                Text("START JOB", color = Color.Black, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                    "in_progress" -> {
                        Button(
                                onClick = { onStatusUpdate("completed") },
                                modifier = Modifier.fillMaxWidth().height(60.dp),
                                shape = RoundedCornerShape(16.dp),
                                colors =
                                        ButtonDefaults.buttonColors(
                                                containerColor = Color(0xFF00FF88)
                                        )
                        ) {
                            Text(
                                    "FINISH & SETTLE",
                                    color = Color.Black,
                                    fontWeight = FontWeight.ExtraBold
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun JobTimeline(currentStatus: String) {
    val statuses = listOf("pending", "accepted", "in_progress", "completed")
    val currentIndex = statuses.indexOf(currentStatus)

    Column(modifier = Modifier.padding(horizontal = 8.dp)) {
        statuses.forEachIndexed { index, status ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                        modifier =
                                Modifier.size(12.dp)
                                        .clip(CircleShape)
                                        .background(
                                                if (index <= currentIndex) Color(0xFF00FF88)
                                                else Color.DarkGray
                                        )
                )
                Spacer(modifier = Modifier.width(16.dp))
                Text(
                        status.replace("_", " ").uppercase(),
                        color = if (index <= currentIndex) Color.White else Color.DarkGray,
                        fontWeight =
                                if (index == currentIndex) FontWeight.Bold else FontWeight.Normal
                )
            }
            if (index < statuses.size - 1) {
                Box(
                        modifier =
                                Modifier.padding(start = 5.dp)
                                        .width(2.dp)
                                        .height(30.dp)
                                        .background(
                                                if (index < currentIndex) Color(0xFF00FF88)
                                                else Color.DarkGray
                                        )
                )
            }
        }
    }
}
