package com.smartservicehub.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.smartservicehub.data.model.Booking
import com.smartservicehub.data.model.BookingStatus
import com.smartservicehub.data.models.Order
import com.smartservicehub.data.models.OrderStatus
import com.smartservicehub.ui.components.LeafletTrackingView
import com.smartservicehub.ui.components.StandardBackground
import com.smartservicehub.ui.viewmodel.BookingsViewModel
import com.smartservicehub.shared.theme.AppYellow
import com.smartservicehub.shared.theme.AppGreen

private val CardBg = Color(0xFF151515)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookingsScreen(
    onTrackOrder: (String) -> Unit = {},
    onCallPro: (String) -> Unit = {},
    onChat: (String) -> Unit = {},
    viewModel: BookingsViewModel = hiltViewModel()
) {
    var selectedTab by remember { mutableStateOf(0) }
    val tabs = listOf("ACTIVE", "ARCHIVE", "HISTORY")
    val orders by viewModel.orders.collectAsState()

    StandardBackground(starCount = 100) {
        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                Column {
                    CenterAlignedTopAppBar(
                        title = {
                            Text("MY BOOKINGS", fontWeight = FontWeight.Black, fontSize = 22.sp, color = AppYellow, letterSpacing = 2.sp)
                        },
                        colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = Color.Transparent),
                        actions = {
                            IconButton(onClick = { }) {
                                Icon(Icons.Default.SupportAgent, null, tint = AppYellow)
                            }
                        }
                    )

                    ScrollableTabRow(
                        selectedTabIndex = selectedTab,
                        containerColor = Color.Transparent,
                        edgePadding = 20.dp,
                        divider = {},
                        indicator = { tabPositions ->
                            TabRowDefaults.SecondaryIndicator(
                                Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                                color = AppYellow,
                                height = 3.dp
                            )
                        }
                    ) {
                        tabs.forEachIndexed { index, title ->
                            Tab(
                                selected = selectedTab == index,
                                onClick = { selectedTab = index },
                                text = {
                                    Text(title, fontWeight = FontWeight.Black, color = if (selectedTab == index) AppYellow else Color.White.copy(alpha = 0.4f), fontSize = 12.sp)
                                }
                            )
                        }
                    }
                }
            }
        ) { padding ->
            Box(modifier = Modifier.padding(padding).fillMaxSize()) {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    val filteredOrders = when(selectedTab) {
                        0 -> orders.filter { it.status != OrderStatus.COMPLETED && it.status != OrderStatus.CANCELLED }
                        2 -> orders.filter { it.status == OrderStatus.COMPLETED || it.status == OrderStatus.CANCELLED }
                        else -> emptyList()
                    }

                    if (filteredOrders.isEmpty()) {
                        item { EmptyState() }
                    } else {
                        items(filteredOrders) { order ->
                            OrderCard(order, onTrackOrder, onCallPro, onChat)
                        }
                    }
                    item { Spacer(Modifier.height(100.dp)) }
                }
            }
        }
    }
}

@Composable
fun OrderCard(order: Order, onTrack: (String) -> Unit, onCall: (String) -> Unit, onChat: (String) -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = CardBg.copy(alpha = 0.9f)),
        border = androidx.compose.foundation.BorderStroke(1.dp, AppYellow.copy(alpha = 0.1f))
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column {
                    Text("ORDER ID", color = Color.White.copy(alpha = 0.5f), fontSize = 8.sp, fontWeight = FontWeight.Black)
                    Text("#${order.orderId.takeLast(7)}", color = Color.White, fontWeight = FontWeight.Black, fontSize = 15.sp)
                }
                StatusBadge(order.status)
            }
            
            Spacer(Modifier.height(16.dp))
            HorizontalDivider(color = Color.White.copy(alpha = 0.05f))
            Spacer(Modifier.height(16.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(45.dp).background(AppYellow.copy(alpha = 0.1f), RoundedCornerShape(12.dp)), contentAlignment = Alignment.Center) {
                    Icon(Icons.Default.Engineering, null, tint = AppYellow, modifier = Modifier.size(24.dp))
                }
                Spacer(Modifier.width(16.dp))
                Column {
                    Text(order.serviceType, fontWeight = FontWeight.Black, color = Color.White, fontSize = 16.sp)
                    Text("Premium Enterprise Service", color = AppYellow, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                }
            }

            Spacer(Modifier.height(24.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                if (order.status == OrderStatus.ON_THE_WAY) {
                    Button(onClick = { onTrack(order.orderId) }, modifier = Modifier.weight(1f).height(48.dp), colors = ButtonDefaults.buttonColors(containerColor = AppYellow, contentColor = Color.Black), shape = RoundedCornerShape(12.dp)) {
                        Text("TRACK LIVE", fontWeight = FontWeight.Black, fontSize = 12.sp)
                    }
                }
                OutlinedButton(onClick = { onChat(order.orderId) }, modifier = Modifier.weight(1f).height(48.dp), border = androidx.compose.foundation.BorderStroke(1.dp, AppYellow.copy(alpha = 0.3f)), colors = ButtonDefaults.outlinedButtonColors(contentColor = AppYellow), shape = RoundedCornerShape(12.dp)) {
                    Text("CHAT", fontWeight = FontWeight.Black, fontSize = 12.sp)
                }
            }
        }
    }
}

@Composable
fun StatusBadge(status: OrderStatus) {
    val color = when (status) {
        OrderStatus.COMPLETED -> AppGreen
        OrderStatus.CANCELLED -> Color.Red
        else -> AppYellow
    }
    Surface(color = color.copy(alpha = 0.1f), shape = RoundedCornerShape(8.dp), border = androidx.compose.foundation.BorderStroke(1.dp, color.copy(alpha = 0.2f))) {
        Text(status.name, color = color, fontSize = 9.sp, fontWeight = FontWeight.Black, modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp))
    }
}

@Composable
fun EmptyState() {
    Column(modifier = Modifier.fillMaxWidth().padding(40.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Icon(Icons.Default.Inbox, null, modifier = Modifier.size(60.dp), tint = Color.White.copy(alpha = 0.1f))
        Spacer(Modifier.height(16.dp))
        Text("No records found in this vault", color = Color.White.copy(alpha = 0.3f), fontWeight = FontWeight.Bold)
    }
}
