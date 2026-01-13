package com.smartservicehub.app.ui.screens.booking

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
import com.smartservicehub.shared.network.Service
import com.smartservicehub.shared.ui.components.CyberButton

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ServiceDetailScreen(
        service: Service,
        onBackClick: () -> Unit,
        onBookClick: (String, String, String) -> Unit
) {
    var selectedDate by remember { mutableStateOf("Jan 10, 2026") }
    var selectedTime by remember { mutableStateOf("14:00") }
    var address by remember { mutableStateOf("") }

    Scaffold(
            containerColor = Color(0xFF0A0A0A),
            bottomBar = {
                Surface(
                        color = Color(0xFF1A1A1A),
                        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
                        border = BorderStroke(1.dp, Color(0xFF333333))
                ) {
                    Row(
                            modifier = Modifier.padding(24.dp).fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                    "Total Price",
                                    color = Color.Gray,
                                    style = MaterialTheme.typography.labelSmall
                            )
                            Text(
                                    "$${service.price}",
                                    color = Color(0xFFFFD700),
                                    style = MaterialTheme.typography.headlineSmall,
                                    fontWeight = FontWeight.ExtraBold
                            )
                        }
                        CyberButton(
                                text = "Book Now",
                                onClick = { onBookClick(selectedDate, selectedTime, address) },
                                modifier = Modifier.width(180.dp)
                        )
                    }
                }
            }
    ) { padding ->
        Column(
                modifier =
                        Modifier.fillMaxSize()
                                .padding(padding)
                                .verticalScroll(rememberScrollState())
        ) {
            // Header Image
            Box(modifier = Modifier.height(300.dp).fillMaxWidth()) {
                Box(modifier = Modifier.fillMaxSize().background(Color.DarkGray))
                IconButton(
                        onClick = onBackClick,
                        modifier =
                                Modifier.padding(16.dp)
                                        .background(Color.Black.copy(alpha = 0.5f), CircleShape)
                ) { Icon(Icons.Default.ArrowBack, contentDescription = null, tint = Color.White) }
            }

            Column(modifier = Modifier.padding(24.dp)) {
                Text(
                        service.name,
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                )
                Text(
                        service.category,
                        style = MaterialTheme.typography.titleMedium,
                        color = Color(0xFF10D5C2)
                )

                Spacer(modifier = Modifier.height(24.dp))

                Text("Description", color = Color.White, fontWeight = FontWeight.Bold)
                Text(
                        service.description,
                        color = Color.Gray,
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(top = 8.dp)
                )

                Spacer(modifier = Modifier.height(32.dp))

                // Date & Time Picker (Simulated Premium UI)
                Text("Schedule Service", color = Color.White, fontWeight = FontWeight.Bold)
                Row(
                        modifier = Modifier.padding(top = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    SelectionCard(
                            Icons.Default.DateRange,
                            selectedDate,
                            modifier = Modifier.weight(1f)
                    )
                    SelectionCard(Icons.Default.Timer, selectedTime, modifier = Modifier.weight(1f))
                }

                Spacer(modifier = Modifier.height(24.dp))

                Text("Service Location", color = Color.White, fontWeight = FontWeight.Bold)
                OutlinedTextField(
                        value = address,
                        onValueChange = { address = it },
                        placeholder = { Text("Enter your address", color = Color.DarkGray) },
                        modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                        shape = RoundedCornerShape(12.dp),
                                colors =
                                        OutlinedTextFieldDefaults.colors(
                                                focusedBorderColor = Color(0xFF10D5C2),
                                                unfocusedBorderColor = Color.DarkGray,
                                                focusedContainerColor = Color(0xFF1A1A1A),
                                                unfocusedContainerColor = Color(0xFF1A1A1A)
                                        )
                )

                Spacer(modifier = Modifier.height(32.dp))
            }
        }
    }
}

@Composable
fun SelectionCard(
        icon: androidx.compose.ui.graphics.vector.ImageVector,
        value: String,
        modifier: Modifier
) {
    Box(
            modifier =
                    modifier.clip(RoundedCornerShape(12.dp))
                            .background(Color(0xFF1A1A1A))
                            .border(1.dp, Color(0xFF333333), RoundedCornerShape(12.dp))
                            .padding(16.dp),
            contentAlignment = Alignment.CenterStart
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                    icon,
                    contentDescription = null,
                    tint = Color(0xFFFFD700),
                    modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Text(value, color = Color.White, style = MaterialTheme.typography.bodyMedium)
        }
    }
}
