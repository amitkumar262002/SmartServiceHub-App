package com.smartservicehub.provider.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.PowerSettingsNew
import androidx.compose.material3.*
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
import com.smartservicehub.data.models.Order
import com.smartservicehub.provider.ui.viewmodel.ProviderDashboardViewModel
import com.smartservicehub.shared.theme.PrimaryOrange
import com.smartservicehub.shared.theme.SuccessGreen

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProviderDashboardScreen(
        onOrderClick: (String) -> Unit,
        onNotificationClick: () -> Unit,
        viewModel: ProviderDashboardViewModel = hiltViewModel()
) {
        val isOnline by viewModel.isOnline.collectAsState()
        val orders by viewModel.availableOrders.collectAsState()

        Scaffold(
                topBar = {
                        TopAppBar(
                                title = {
                                        Text(
                                                "OPERATIONS CENTER",
                                                color = PrimaryOrange,
                                                style =
                                                        MaterialTheme.typography.titleLarge.copy(
                                                                fontWeight = FontWeight.Black,
                                                                letterSpacing = 2.sp,
                                                                fontFamily =
                                                                        androidx.compose.ui.text
                                                                                .font.FontFamily
                                                                                .Monospace
                                                        )
                                        )
                                },
                                colors =
                                        TopAppBarDefaults.topAppBarColors(
                                                containerColor = Color.Black
                                        ),
                                actions = {
                                        IconButton(onClick = onNotificationClick) {
                                                Icon(
                                                        imageVector = Icons.Default.Notifications,
                                                        contentDescription = "Notifications",
                                                        tint = PrimaryOrange
                                                )
                                        }
                                        Switch(
                                                checked = isOnline,
                                                onCheckedChange = { viewModel.toggleOnline() },
                                                colors =
                                                        SwitchDefaults.colors(
                                                                checkedThumbColor = Color.Black,
                                                                checkedTrackColor = SuccessGreen,
                                                                uncheckedThumbColor = Color.Gray,
                                                                uncheckedTrackColor =
                                                                        Color(0xFF1A1A1A)
                                                        )
                                        )
                                        Spacer(modifier = Modifier.width(16.dp))
                                }
                        )
                },
                containerColor = Color.Black
        ) { padding ->
                Column(
                        modifier = Modifier.padding(padding).fillMaxSize().padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                ) {

                        // Status Card (Enterprise Monitor Style)
                        Card(
                                colors =
                                        CardDefaults.cardColors(containerColor = Color(0xFF111111)),
                                shape = RoundedCornerShape(4.dp),
                                border =
                                        BorderStroke(
                                                1.dp,
                                                if (isOnline) SuccessGreen.copy(alpha = 0.3f)
                                                else Color(0xFF222222)
                                        ),
                                modifier = Modifier.fillMaxWidth().padding(bottom = 24.dp)
                        ) {
                                Row(
                                        modifier = Modifier.padding(20.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                ) {
                                        Box(contentAlignment = Alignment.Center) {
                                                if (isOnline) {
                                                        val infiniteTransition =
                                                                rememberInfiniteTransition()
                                                        val scale by
                                                                infiniteTransition.animateFloat(
                                                                        initialValue = 1f,
                                                                        targetValue = 1.5f,
                                                                        animationSpec =
                                                                                infiniteRepeatable(
                                                                                        tween(2000),
                                                                                        RepeatMode
                                                                                                .Reverse
                                                                                )
                                                                )
                                                        Surface(
                                                                modifier =
                                                                        Modifier.size(
                                                                                40.dp * scale
                                                                        ),
                                                                shape =
                                                                        androidx.compose.foundation
                                                                                .shape.CircleShape,
                                                                color =
                                                                        SuccessGreen.copy(
                                                                                alpha = 0.1f
                                                                        )
                                                        ) {}
                                                }
                                                Icon(
                                                        imageVector =
                                                                if (isOnline)
                                                                        Icons.Default
                                                                                .NotificationsActive
                                                                else Icons.Default.PowerSettingsNew,
                                                        contentDescription = "Status",
                                                        tint =
                                                                if (isOnline) SuccessGreen
                                                                else Color(0xFF333333),
                                                        modifier = Modifier.size(32.dp)
                                                )
                                        }
                                        Spacer(modifier = Modifier.width(20.dp))
                                        Column {
                                                Text(
                                                        text =
                                                                if (isOnline)
                                                                        "NETWORK STATUS: ACTIVE"
                                                                else "NETWORK STATUS: OFFLINE",
                                                        style = MaterialTheme.typography.labelLarge,
                                                        fontWeight = FontWeight.Black,
                                                        color =
                                                                if (isOnline) SuccessGreen
                                                                else Color.Gray,
                                                        fontFamily =
                                                                androidx.compose.ui.text.font
                                                                        .FontFamily.Monospace
                                                )
                                                Text(
                                                        text =
                                                                if (isOnline)
                                                                        "SCANNING FREQUENCY: 2.4GHz... ORDERS PENDING"
                                                                else
                                                                        "PROTOCOL HALTED: INITIATE LINK TO BEGIN",
                                                        style = MaterialTheme.typography.bodySmall,
                                                        color = Color.DarkGray,
                                                        fontFamily =
                                                                androidx.compose.ui.text.font
                                                                        .FontFamily.Monospace
                                                )
                                        }
                                }
                        }

                        if (isOnline) {
                                Text(
                                        "INCOMING REQUEST STREAM",
                                        modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.DarkGray,
                                        fontWeight = FontWeight.Bold,
                                        letterSpacing = 2.sp
                                )

                                if (orders.isEmpty()) {
                                        Box(
                                                modifier = Modifier.weight(1f),
                                                contentAlignment = Alignment.Center
                                        ) {
                                                Column(
                                                        horizontalAlignment =
                                                                Alignment.CenterHorizontally
                                                ) {
                                                        CircularProgressIndicator(
                                                                color = SuccessGreen,
                                                                modifier = Modifier.size(24.dp),
                                                                strokeWidth = 2.dp
                                                        )
                                                        Spacer(Modifier.height(16.dp))
                                                        Text(
                                                                "WAITING FOR DATA PACKETS...",
                                                                color = Color.DarkGray,
                                                                fontSize = 10.sp,
                                                                letterSpacing = 1.sp
                                                        )
                                                }
                                        }
                                } else {
                                        LazyColumn(
                                                verticalArrangement = Arrangement.spacedBy(16.dp)
                                        ) {
                                                items(orders) { order ->
                                                        IncomingOrderCard(
                                                                order = order,
                                                                onClick = {
                                                                        onOrderClick(order.orderId)
                                                                }
                                                        )
                                                }
                                        }
                                }
                        }
                }
        }
}

@Composable
fun IncomingOrderCard(order: Order, onClick: () -> Unit) {
        Card(
                onClick = onClick,
                colors = CardDefaults.cardColors(containerColor = Color(0xFF0A0A0A)),
                shape = RoundedCornerShape(4.dp),
                border = BorderStroke(1.dp, Color(0xFF1A1A1A)),
                elevation = CardDefaults.cardElevation(0.dp)
        ) {
                Column(modifier = Modifier.padding(20.dp)) {
                        Row(
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth()
                        ) {
                                Surface(color = PrimaryOrange, shape = RoundedCornerShape(2.dp)) {
                                        Text(
                                                text = " NEW REQUEST ",
                                                modifier =
                                                        Modifier.padding(
                                                                horizontal = 4.dp,
                                                                vertical = 2.dp
                                                        ),
                                                style = MaterialTheme.typography.labelSmall,
                                                color = Color.Black,
                                                fontWeight = FontWeight.Black
                                        )
                                }
                                Text(
                                        text = "₹${order.totalPrice}",
                                        style = MaterialTheme.typography.titleLarge,
                                        color = PrimaryOrange,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontFamily =
                                                androidx.compose.ui.text.font.FontFamily.Monospace
                                )
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                                text = "UNIT ID: ${order.orderId.takeLast(8).uppercase()}",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.Gray,
                                fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace
                        )
                        Text(
                                text =
                                        "TARGET COORDINATES: LAT(${order.latitude}) LNG(${order.longitude})",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White,
                                fontWeight = FontWeight.Medium,
                                fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace
                        )
                        Spacer(modifier = Modifier.height(24.dp))
                        Button(
                                onClick = onClick,
                                colors =
                                        ButtonDefaults.buttonColors(containerColor = PrimaryOrange),
                                shape = RoundedCornerShape(2.dp),
                                modifier = Modifier.fillMaxWidth()
                        ) {
                                Text(
                                        "ANALYSIS & ACCEPT",
                                        color = Color.Black,
                                        fontWeight = FontWeight.Black,
                                        letterSpacing = 1.sp
                                )
                        }
                }
        }
}
