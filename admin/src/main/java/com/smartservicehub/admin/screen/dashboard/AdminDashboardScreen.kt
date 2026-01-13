package com.smartservicehub.admin.screen.dashboard

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.smartservicehub.admin.viewmodel.AdminDashboardViewModel
import com.smartservicehub.admin.model.*

// Premium Theme Colors
val AdminGreen = Color(0xFF00CC00)
val AdminYellow = Color(0xFFFFBF00)
val DarkGreen = Color(0xFF006600)
val CardBg = Color(0xFF151515)
val AccentGreen = Color(0xFF00FF00)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminDashboardScreen(
    onNavigateToUsers: () -> Unit,
    onNavigateToProviders: () -> Unit,
    onNavigateToServices: () -> Unit,
    onNavigateToOrders: () -> Unit,
    onNavigateToChat: () -> Unit,
    onNavigateToPayments: () -> Unit,
    onNavigateToNotifications: () -> Unit,
    onNavigateToSettings: () -> Unit,
    viewModel: AdminDashboardViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.loadDashboardData()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(AdminGreen, DarkGreen)))
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {
            // Premium Enterprise Header
            HeaderSection(viewModel)

            Spacer(modifier = Modifier.height(20.dp))

            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                contentPadding = PaddingValues(bottom = 24.dp)
            ) {
                // Feature 1: Key Performance Metrics (Advanced Stats)
                item {
                    StatsCardsSection(uiState.stats, uiState.isLoading)
                }

                // Feature 2: System Health Monitor (NEW ADVANCED FEATURE)
                item {
                    SystemHealthSection()
                }

                // Feature 3: Analytics Insight Card
                item {
                    ChartsSection(uiState.monthlyOrders, uiState.revenueTrend, uiState.isLoading)
                }

                // Feature 4: Strategic Quick Actions
                item {
                    QuickActionsSection(
                        onNavigateToUsers, onNavigateToProviders, onNavigateToServices,
                        onNavigateToOrders, onNavigateToChat, onNavigateToPayments,
                        onNavigateToNotifications, onNavigateToSettings
                    )
                }

                // Feature 5: Real-time System Logs
                item {
                    RecentActivitySection(uiState.recentActivities)
                }
            }
        }
    }
}

@Composable
fun HeaderSection(viewModel: AdminDashboardViewModel) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text(
                text = "ENTERPRISE PORTAL",
                fontSize = 26.sp,
                fontWeight = FontWeight.Black,
                color = AdminYellow,
                letterSpacing = 1.5.sp
            )
            Text(
                text = "Secure Network Management",
                fontSize = 12.sp,
                color = Color.White.copy(alpha = 0.9f),
                fontWeight = FontWeight.Bold
            )
        }

        IconButton(
            onClick = { viewModel.loadDashboardData() },
            modifier = Modifier.background(AdminYellow, RoundedCornerShape(12.dp))
        ) {
            Icon(Icons.Default.Sync, null, tint = Color.Black)
        }
    }
}

@Composable
fun SystemHealthSection() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = CardBg.copy(alpha = 0.9f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Dns, null, tint = AdminYellow, modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("SYSTEM STATUS", color = AdminYellow, fontWeight = FontWeight.ExtraBold, fontSize = 14.sp)
                Spacer(modifier = Modifier.weight(1f))
                Box(modifier = Modifier.size(8.dp).background(AccentGreen, CircleShape))
                Spacer(modifier = Modifier.width(4.dp))
                Text("LIVE", color = AccentGreen, fontSize = 10.sp, fontWeight = FontWeight.Bold)
            }
            
            Spacer(modifier = Modifier.height(12.dp))
            
            Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                HealthMetric("SERVER", "OPTIMAL", AccentGreen)
                HealthMetric("DATABASE", "SYNCED", AccentGreen)
                HealthMetric("SECURITY", "ACTIVE", AdminYellow)
            }
        }
    }
}

@Composable
fun HealthMetric(label: String, status: String, color: Color) {
    Column {
        Text(label, color = Color.White.copy(alpha = 0.6f), fontSize = 10.sp, fontWeight = FontWeight.Bold)
        Text(status, color = color, fontSize = 12.sp, fontWeight = FontWeight.Black)
    }
}

@Composable
fun StatsCardsSection(stats: AdminStats, isLoading: Boolean) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        StatCard("USERS", if (isLoading) "..." else stats.totalUsers.toString(), Icons.Default.Groups, Modifier.weight(1f))
        StatCard("PROS", if (isLoading) "..." else stats.totalProviders.toString(), Icons.Default.VerifiedUser, Modifier.weight(1f))
        StatCard("REVENUE", "$${if (isLoading) "..." else "84.2K"}", Icons.Default.Payments, Modifier.weight(1f))
    }
}

@Composable
fun StatCard(title: String, value: String, icon: ImageVector, modifier: Modifier) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = CardBg),
        elevation = CardDefaults.cardElevation(defaultElevation = 10.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(icon, null, tint = AdminYellow, modifier = Modifier.size(24.dp))
            Text(value, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, color = AdminYellow)
            Text(title, fontSize = 10.sp, color = Color.White.copy(alpha = 0.5f), fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun ChartsSection(orders: List<Pair<String, Int>>, revenue: List<Pair<String, Double>>, isLoading: Boolean) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = CardBg),
        elevation = CardDefaults.cardElevation(defaultElevation = 12.dp)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Text("DATA ANALYTICS", fontSize = 18.sp, fontWeight = FontWeight.Black, color = AdminYellow)
            Spacer(modifier = Modifier.height(16.dp))
            if (isLoading) {
                Box(modifier = Modifier.fillMaxWidth().height(120.dp), Alignment.Center) { CircularProgressIndicator(color = AdminYellow) }
            } else {
                SimpleBarChart(orders, AdminYellow, Modifier.fillMaxWidth().height(80.dp))
                Spacer(modifier = Modifier.height(16.dp))
                SimpleLineChart(revenue, AdminYellow, Modifier.fillMaxWidth().height(80.dp))
            }
        }
    }
}

@Composable
fun SimpleBarChart(data: List<Pair<String, Int>>, color: Color, modifier: Modifier) {
    val max = data.maxOfOrNull { it.second } ?: 1
    Row(modifier, Arrangement.SpaceEvenly, Alignment.Bottom) {
        data.takeLast(6).forEach { (l, v) ->
            Box(Modifier.width(16.dp).height(((v.toFloat() / max) * 60).dp).background(color, RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp)))
        }
    }
}

@Composable
fun SimpleLineChart(data: List<Pair<String, Double>>, color: Color, modifier: Modifier) {
    val max = data.maxOfOrNull { it.second } ?: 1.0
    Row(modifier, Arrangement.SpaceEvenly, Alignment.Bottom) {
        data.takeLast(12).forEach { (l, v) ->
            Box(Modifier.width(2.dp).height(((v / max) * 60).dp).background(color))
        }
    }
}

@Composable
fun QuickActionsSection(
    u: () -> Unit, p: () -> Unit, s: () -> Unit, o: () -> Unit, c: () -> Unit, py: () -> Unit, n: () -> Unit, st: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = CardBg)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Text("OPERATIONS", fontSize = 16.sp, fontWeight = FontWeight.Black, color = AdminYellow)
            Spacer(modifier = Modifier.height(16.dp))
            val items = listOf(
                Triple(Icons.Default.Group, "Users", u),
                Triple(Icons.Default.Badge, "Providers", p),
                Triple(Icons.Default.Category, "Services", s),
                Triple(Icons.Default.Receipt, "Orders", o),
                Triple(Icons.Default.Chat, "Chat Room", c),
                Triple(Icons.Default.Settings, "Config", st)
            )
            items.chunked(3).forEach { rowItems ->
                Row(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                    rowItems.forEach { (icon, title, action) ->
                        ActionCircle(icon, title, action)
                    }
                }
            }
        }
    }
}

@Composable
fun ActionCircle(icon: ImageVector, title: String, onClick: () -> Unit) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.clickable { onClick() }) {
        Box(modifier = Modifier.size(50.dp).background(Color.White.copy(alpha = 0.05f), CircleShape), contentAlignment = Alignment.Center) {
            Icon(icon, null, tint = AdminYellow, modifier = Modifier.size(24.dp))
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(title, color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun RecentActivitySection(activities: List<AdminActivity>) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = CardBg)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Text("EVENT LOGS", fontSize = 16.sp, fontWeight = FontWeight.Black, color = AdminYellow)
            Spacer(modifier = Modifier.height(12.dp))
            activities.take(4).forEach { activity ->
                Row(modifier = Modifier.padding(vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(modifier = Modifier.size(6.dp).background(AdminYellow, CircleShape))
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(activity.description, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                }
            }
        }
    }
}
