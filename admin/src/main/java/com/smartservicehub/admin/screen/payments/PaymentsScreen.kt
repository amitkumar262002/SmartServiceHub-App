package com.smartservicehub.admin.screen.payments

import androidx.compose.animation.*
import androidx.compose.animation.core.*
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.smartservicehub.admin.viewmodel.PaymentsViewModel
import com.smartservicehub.admin.model.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PaymentsScreen(
    viewModel: PaymentsViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.loadPaymentsData()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF6200EA),
                        Color(0xFF3700B3)
                    )
                )
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Payments & Commission",
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Text(
                        text = "Manage earnings and commission",
                        fontSize = 14.sp,
                        color = Color.White.copy(alpha = 0.8f)
                    )
                }

                IconButton(
                    onClick = { viewModel.loadPaymentsData() },
                    modifier = Modifier
                        .background(
                            Color.White.copy(alpha = 0.2f),
                            RoundedCornerShape(12.dp)
                        )
                ) {
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = "Refresh",
                        tint = Color.White
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item {
                    // Commission Overview Card
                    CommissionOverviewCard(
                        totalRevenue = uiState.totalRevenue,
                        adminCommission = uiState.adminCommission,
                        providerEarnings = uiState.providerEarnings,
                        commissionRate = uiState.commissionRate
                    )
                }

                item {
                    // Commission Chart
                    CommissionChart(
                        monthlyData = uiState.monthlyCommissionData,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                item {
                    // Provider Earnings Table
                    ProviderEarningsTable(
                        earnings = uiState.providerEarningsList,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                item {
                    // Payout Status
                    PayoutStatusSection(
                        payouts = uiState.payouts,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}

@Composable
fun CommissionOverviewCard(
    totalRevenue: Double,
    adminCommission: Double,
    providerEarnings: Double,
    commissionRate: Double
) {
    val animatedTotalRevenue by animateFloatAsState(
        targetValue = totalRevenue.toFloat(),
        animationSpec = tween(
            durationMillis = 1500,
            easing = EaseOutQuart
        ),
        label = "total_revenue_animation"
    )

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
    ) {
        Column(
            modifier = Modifier.padding(20.dp)
        ) {
            Text(
                text = "Commission Overview",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Black
            )

            Spacer(modifier = Modifier.height(20.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                CommissionItem(
                    label = "Total Revenue",
                    value = "₹${String.format("%.2f", animatedTotalRevenue)}",
                    color = Color(0xFF4CAF50),
                    icon = Icons.Default.AttachMoney
                )
                CommissionItem(
                    label = "Admin Commission",
                    value = "₹${String.format("%.2f", adminCommission)}",
                    color = Color(0xFF6200EA),
                    icon = Icons.Default.AccountBalance
                )
                CommissionItem(
                    label = "Provider Earnings",
                    value = "₹${String.format("%.2f", providerEarnings)}",
                    color = Color(0xFF2196F3),
                    icon = Icons.Default.Work
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Commission Rate
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Current Commission Rate",
                    fontSize = 14.sp,
                    color = Color(0xFF666666)
                )
                Text(
                    text = "${String.format("%.1f", commissionRate)}%",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF6200EA)
                )
            }
        }
    }
}

@Composable
fun CommissionItem(
    label: String,
    value: String,
    color: Color,
    icon: androidx.compose.ui.graphics.vector.ImageVector
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .background(
                    color.copy(alpha = 0.1f),
                    RoundedCornerShape(20.dp)
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = color,
                modifier = Modifier.size(24.dp)
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = value,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = Color.Black
        )

        Text(
            text = label,
            fontSize = 12.sp,
            color = Color(0xFF666666)
        )
    }
}

@Composable
fun CommissionChart(
    monthlyData: List<Pair<String, Double>>,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
    ) {
        Column(
            modifier = Modifier.padding(20.dp)
        ) {
            Text(
                text = "Monthly Commission Trend",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Black
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Simple bar chart
            val maxValue = monthlyData.maxOfOrNull { it.second } ?: 0.0

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(150.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.Bottom
            ) {
                monthlyData.takeLast(6).forEach { (month, commission) ->
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.weight(1f)
                    ) {
                        val animatedHeight by animateDpAsState(
                            targetValue = ((commission / maxValue) * 100).dp,
                            animationSpec = tween(
                                durationMillis = 1000,
                                easing = EaseOutQuart
                            ),
                            label = "bar_animation"
                        )

                        Box(
                            modifier = Modifier
                                .width(20.dp)
                                .height(animatedHeight)
                                .background(
                                    Color(0xFF6200EA),
                                    RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp)
                                )
                        )

                        Spacer(modifier = Modifier.height(4.dp))

                        Text(
                            text = month.take(3),
                            fontSize = 10.sp,
                            color = Color(0xFF666666)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ProviderEarningsTable(
    earnings: List<ProviderEarning>,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
    ) {
        Column(
            modifier = Modifier.padding(20.dp)
        ) {
            Text(
                text = "Provider Earnings",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Black
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Table Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Provider",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF666666),
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = "Orders",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF666666),
                    modifier = Modifier.weight(0.5f)
                )
                Text(
                    text = "Earnings",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF666666),
                    modifier = Modifier.weight(0.8f)
                )
                Text(
                    text = "Status",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF666666),
                    modifier = Modifier.weight(0.7f)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Table Rows
            earnings.take(10).forEach { earning ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = earning.providerName,
                        fontSize = 12.sp,
                        color = Color.Black,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = "${earning.totalOrders}",
                        fontSize = 12.sp,
                        color = Color(0xFF666666),
                        modifier = Modifier.weight(0.5f)
                    )
                    Text(
                        text = "₹${String.format("%.2f", earning.totalEarnings)}",
                        fontSize = 12.sp,
                        color = Color.Black,
                        modifier = Modifier.weight(0.8f)
                    )
                    PayoutStatusBadge(status = earning.payoutStatus)
                }

                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }
}

@Composable
fun PayoutStatusSection(
    payouts: List<Payout>,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
    ) {
        Column(
            modifier = Modifier.padding(20.dp)
        ) {
            Text(
                text = "Recent Payouts",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Black
            )

            Spacer(modifier = Modifier.height(16.dp))

            if (payouts.isEmpty()) {
                Text(
                    text = "No recent payouts",
                    fontSize = 14.sp,
                    color = Color(0xFF666666),
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            } else {
                payouts.take(5).forEach { payout ->
                    PayoutItem(payout = payout)
                    Spacer(modifier = Modifier.height(12.dp))
                }
            }
        }
    }
}

@Composable
fun PayoutItem(payout: Payout) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = payout.providerName,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                color = Color.Black
            )
            Text(
                text = "Requested: ${formatDate(payout.requestedAt)}",
                fontSize = 12.sp,
                color = Color(0xFF666666)
            )
        }

        Column(
            horizontalAlignment = Alignment.End
        ) {
            Text(
                text = "₹${String.format("%.2f", payout.amount)}",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Black
            )
            
            PayoutStatusBadge(status = payout.status)
        }
    }
}

@Composable
fun PayoutStatusBadge(status: String) {
    val (color, text) = when (status) {
        "pending" -> Color(0xFFFF9800) to "Pending"
        "processing" -> Color(0xFF2196F3) to "Processing"
        "completed" -> Color(0xFF4CAF50) to "Completed"
        "failed" -> Color(0xFFF44336) to "Failed"
        else -> Color(0xFF9E9E9E) to "Unknown"
    }

    Badge(
        containerColor = color.copy(alpha = 0.1f),
        contentColor = color
    ) {
        Text(
            text = text,
            fontSize = 10.sp,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
        )
    }
}

// Helper function
private fun formatDate(timestamp: Long): String {
    val date = java.util.Date(timestamp)
    val format = java.text.SimpleDateFormat("MMM dd, yyyy", java.util.Locale.getDefault())
    return format.format(date)
}


