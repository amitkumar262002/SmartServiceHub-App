package com.smartservicehub.provider.ui.screens.earnings

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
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
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EarningsScreen(
        totalBalance: Double,
        todayEarnings: Double,
        weeklyStats: List<Float>,
        onWithdrawClick: () -> Unit
) {
        Scaffold(
                topBar = {
                        TopAppBar(
                                title = {
                                        Text(
                                                "WALLET & ANALYTICS",
                                                fontWeight = FontWeight.ExtraBold,
                                                letterSpacing = 2.sp
                                        )
                                },
                                colors =
                                        TopAppBarDefaults.topAppBarColors(
                                                containerColor = Color(0xFF0A0A0A),
                                                titleContentColor = Color.White
                                        )
                        )
                },
                containerColor = Color(0xFF0A0A0A)
        ) { padding ->
                Column(
                        modifier =
                                Modifier.fillMaxSize()
                                        .padding(padding)
                                        .verticalScroll(rememberScrollState())
                                        .padding(24.dp)
                ) {
                        // Main Balance Card
                        Box(
                                modifier =
                                        Modifier.fillMaxWidth()
                                                .height(200.dp)
                                                .clip(RoundedCornerShape(24.dp))
                                                .background(
                                                        brush =
                                                                Brush.linearGradient(
                                                                        colors =
                                                                                listOf(
                                                                                        Color(
                                                                                                0xFFFF6B35
                                                                                        ),
                                                                                        Color(
                                                                                                0xFFD45D2D
                                                                                        )
                                                                                )
                                                                )
                                                )
                                                .padding(24.dp)
                        ) {
                                Column {
                                        Text(
                                                "Total Available Balance",
                                                color = Color.White.copy(alpha = 0.8f)
                                        )
                                        Text(
                                                "$${totalBalance}",
                                                style = MaterialTheme.typography.displayMedium,
                                                fontWeight = FontWeight.Black,
                                                color = Color.White
                                        )
                                        Spacer(modifier = Modifier.weight(1f))
                                        Button(
                                                onClick = onWithdrawClick,
                                                colors =
                                                        ButtonDefaults.buttonColors(
                                                                containerColor = Color.Black
                                                        ),
                                                shape = RoundedCornerShape(12.dp)
                                        ) { Text("Instant Payout", fontWeight = FontWeight.Bold) }
                                }
                                Icon(
                                        Icons.Default.AccountBalanceWallet,
                                        contentDescription = null,
                                        modifier =
                                                Modifier.align(Alignment.BottomEnd)
                                                        .size(100.dp)
                                                        .graphicsLayer(alpha = 0.1f),
                                        tint = Color.White
                                )
                        }

                        Spacer(modifier = Modifier.height(32.dp))

                        // Stats Section
                        Text(
                                "PERFORMANCE ANALYTICS",
                                color = Color.Gray,
                                style = MaterialTheme.typography.labelMedium
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                                AnalyticsMiniCard(
                                        "Today",
                                        "+$todayEarnings",
                                        Icons.Default.TrendingUp,
                                        Color(0xFF00FF88),
                                        Modifier.weight(1f)
                                )
                                AnalyticsMiniCard(
                                        "Total Jobs",
                                        "148",
                                        Icons.Default.Work,
                                        Color(0xFF10D5C2),
                                        Modifier.weight(1f)
                                )
                        }

                        Spacer(modifier = Modifier.height(32.dp))

                        // Weekly Trend (Cyberpunk Bar Chart)
                        Text(
                                "WEEKLY TREND",
                                color = Color.Gray,
                                style = MaterialTheme.typography.labelMedium
                        )

                        Column(
                                modifier =
                                        Modifier.padding(top = 16.dp)
                                                .fillMaxWidth()
                                                .height(180.dp)
                                                .clip(RoundedCornerShape(16.dp))
                                                .background(Color(0xFF1A1A1A))
                                                .padding(20.dp)
                        ) {
                                Row(
                                        modifier = Modifier.fillMaxSize(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.Bottom
                                ) {
                                        weeklyStats.forEachIndexed { index, value ->
                                                Box(
                                                        modifier =
                                                                Modifier.width(30.dp)
                                                                        .fillMaxHeight(value)
                                                                        .clip(
                                                                                RoundedCornerShape(
                                                                                        topStart =
                                                                                                4.dp,
                                                                                        topEnd =
                                                                                                4.dp
                                                                                )
                                                                        )
                                                                        .background(
                                                                                if (index ==
                                                                                                weeklyStats
                                                                                                        .size -
                                                                                                        1
                                                                                )
                                                                                        Color(
                                                                                                0xFFFF6B35
                                                                                        )
                                                                                else
                                                                                        Color(
                                                                                                0xFF333333
                                                                                        )
                                                                        )
                                                )
                                        }
                                }
                        }

                        Spacer(modifier = Modifier.height(32.dp))
                }
        }
}

@Composable
fun AnalyticsMiniCard(
        label: String,
        value: String,
        icon: androidx.compose.ui.graphics.vector.ImageVector,
        color: Color,
        modifier: Modifier
) {
        Surface(
                modifier = modifier,
                color = Color(0xFF1A1A1A),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, Color(0xFF333333))
        ) {
                Column(modifier = Modifier.padding(16.dp)) {
                        Icon(
                                icon,
                                contentDescription = null,
                                tint = color,
                                modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(label, color = Color.Gray, style = MaterialTheme.typography.labelSmall)
                        Text(
                                value,
                                color = Color.White,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold
                        )
                }
        }
}
