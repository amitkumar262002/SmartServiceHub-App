package com.smartservicehub.provider.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.smartservicehub.data.models.Notification
import com.smartservicehub.data.models.NotificationType
import com.smartservicehub.provider.ui.viewmodel.NotificationViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotificationScreen(onBack: () -> Unit, viewModel: NotificationViewModel = hiltViewModel()) {
    val notifications by viewModel.notifications.collectAsState()

    Scaffold(
            containerColor = Color(0xFF0F1115),
            topBar = {
                TopAppBar(
                        title = {
                            Text("Notifications", fontWeight = FontWeight.Bold, color = Color.White)
                        },
                        colors =
                                TopAppBarDefaults.topAppBarColors(
                                        containerColor = Color.Transparent
                                ),
                        navigationIcon = {
                            IconButton(onClick = onBack) {
                                Icon(
                                        Icons.Default.ArrowBack,
                                        contentDescription = "Back",
                                        tint = Color.White
                                )
                            }
                        },
                        actions = {
                            TextButton(onClick = { viewModel.clearAll() }) {
                                Text("Clear All", color = Color(0xFF4D5BF0))
                            }
                        }
                )
            }
    ) { padding ->
        if (notifications.isEmpty()) {
            Box(
                    modifier = Modifier.fillMaxSize().padding(padding),
                    contentAlignment = Alignment.Center
            ) { Text("No new notifications", color = Color.Gray) }
        } else {
            LazyColumn(
                    modifier = Modifier.fillMaxSize().padding(padding),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
            ) { items(notifications) { notification -> NotificationCard(notification) } }
        }
    }
}

@Composable
fun NotificationCard(notification: Notification) {
    val statusColor =
            when (notification.type) {
                NotificationType.BOOKING_UPDATE -> Color(0xFF00FF88)
                NotificationType.CHAT_MESSAGE -> Color(0xFFFFD600)
                else -> Color.White
            }

    Surface(
            shape = RoundedCornerShape(16.dp),
            color = Color.White.copy(alpha = 0.05f),
            modifier = Modifier.fillMaxWidth()
    ) {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Surface(
                    modifier = Modifier.size(40.dp),
                    shape = CircleShape,
                    color = statusColor.copy(alpha = 0.1f)
            ) {
                Icon(
                        when (notification.type) {
                            NotificationType.CHAT_MESSAGE -> Icons.Default.Chat
                            else -> Icons.Default.Notifications
                        },
                        contentDescription = null,
                        tint = statusColor,
                        modifier = Modifier.padding(10.dp)
                )
            }

            Spacer(Modifier.width(16.dp))

            Column {
                Text(notification.title, fontWeight = FontWeight.Bold, color = Color.White)
                Text(notification.message, fontSize = 12.sp, color = Color.Gray)
                Text(
                        SimpleDateFormat("h:mm a", Locale.getDefault())
                                .format(Date(notification.createdAt)),
                        fontSize = 10.sp,
                        color = Color.DarkGray
                )
            }
        }
    }
}
