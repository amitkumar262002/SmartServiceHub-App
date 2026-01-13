package com.smartservicehub.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.smartservicehub.data.models.Notification
import com.smartservicehub.data.models.NotificationType
import com.smartservicehub.ui.components.StandardBackground
import com.smartservicehub.ui.viewmodel.NotificationViewModel
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotificationScreen(
    onBack: () -> Unit = {},
    viewModel: NotificationViewModel = hiltViewModel()
) {
    val notifications by viewModel.notifications.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()

    StandardBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {
            // Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                }
                
                Text(
                    text = "Notifications",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )
                
                if (notifications.isNotEmpty()) {
                    TextButton(onClick = { viewModel.clearAll() }) {
                        Text("Clear All")
                    }
                }
            }

            if (isLoading) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            } else if (notifications.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            Icons.Default.Notifications,
                            contentDescription = "No notifications",
                            modifier = Modifier.size(64.dp),
                            tint = Color.Gray
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "No notifications",
                            fontSize = 16.sp,
                            color = Color.Gray
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(notifications) { notification ->
                        NotificationItem(
                            notification = notification,
                            onMarkAsRead = { viewModel.markAsRead(notification.notificationId) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun NotificationItem(
    notification: Notification,
    onMarkAsRead: () -> Unit
) {
    val dateFormat = remember { SimpleDateFormat("MMM dd, HH:mm", Locale.getDefault()) }
    
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp)),
        colors = CardDefaults.cardColors(
            containerColor = if (notification.isRead) 
                Color.White.copy(alpha = 0.7f) 
                else Color.White
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                // Notification icon and title
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = when (notification.type) {
                            com.smartservicehub.data.models.NotificationType.GENERAL -> Icons.Default.Info
                            com.smartservicehub.data.models.NotificationType.ORDER_CREATED -> Icons.Default.Event
                            com.smartservicehub.data.models.NotificationType.ORDER_ACCEPTED -> Icons.Default.CheckCircle
                            com.smartservicehub.data.models.NotificationType.ORDER_STARTED -> Icons.Default.PlayArrow
                            com.smartservicehub.data.models.NotificationType.ORDER_COMPLETED -> Icons.Default.TaskAlt
                            com.smartservicehub.data.models.NotificationType.ORDER_CANCELLED -> Icons.Default.Cancel
                            com.smartservicehub.data.models.NotificationType.PAYMENT_RECEIVED -> Icons.Default.Payment
                            com.smartservicehub.data.models.NotificationType.PROVIDER_ASSIGNED -> Icons.Default.Person
                            com.smartservicehub.data.models.NotificationType.EMERGENCY_ALERT -> Icons.Default.Warning
                            com.smartservicehub.data.models.NotificationType.ADMIN_MESSAGE -> Icons.Default.AdminPanelSettings
                            com.smartservicehub.data.models.NotificationType.RATING_REQUEST -> Icons.Default.Star
                            else -> Icons.Default.Info
                        },
                        contentDescription = null,
                        modifier = Modifier.size(24.dp),
                        tint = when (notification.type) {
                            com.smartservicehub.data.models.NotificationType.GENERAL -> Color(0xFF78909C)
                            com.smartservicehub.data.models.NotificationType.ORDER_CREATED -> Color(0xFF4CAF50)
                            com.smartservicehub.data.models.NotificationType.ORDER_ACCEPTED -> Color(0xFF2196F3)
                            com.smartservicehub.data.models.NotificationType.ORDER_STARTED -> Color(0xFFFF9800)
                            com.smartservicehub.data.models.NotificationType.ORDER_COMPLETED -> Color(0xFF4CAF50)
                            com.smartservicehub.data.models.NotificationType.ORDER_CANCELLED -> Color(0xFFE53935)
                            com.smartservicehub.data.models.NotificationType.PAYMENT_RECEIVED -> Color(0xFF4CAF50)
                            com.smartservicehub.data.models.NotificationType.PROVIDER_ASSIGNED -> Color(0xFF9C27B0)
                            com.smartservicehub.data.models.NotificationType.EMERGENCY_ALERT -> Color(0xFFE53935)
                            com.smartservicehub.data.models.NotificationType.ADMIN_MESSAGE -> Color(0xFF607D8B)
                            com.smartservicehub.data.models.NotificationType.RATING_REQUEST -> Color(0xFF9C27B0)
                            else -> Color(0xFF78909C)
                        },
                    )
                    
                    Spacer(modifier = Modifier.width(12.dp))
                    
                    Column(
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = notification.title,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.Black
                        )
                        
                        Spacer(modifier = Modifier.height(4.dp))
                        
                        Text(
                            text = notification.body,
                            fontSize = 14.sp,
                            color = Color.Gray,
                            maxLines = 2
                        )
                    }
                }
                
                // Time and unread indicator
                Column(
                    horizontalAlignment = Alignment.End
                ) {
                    if (!notification.isRead) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .background(
                                    Color.Red,
                                    RoundedCornerShape(4.dp)
                                )
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                    }
                    
                    Text(
                        text = dateFormat.format(Date(notification.createdAt)),
                        fontSize = 12.sp,
                        color = Color.Gray
                    )
                }
            }
        }
    }
}
