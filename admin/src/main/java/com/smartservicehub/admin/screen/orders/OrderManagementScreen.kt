package com.smartservicehub.admin.screen.orders

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.smartservicehub.admin.viewmodel.OrderManagementViewModel
import com.smartservicehub.admin.model.*
import com.smartservicehub.data.models.OrderStatus

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OrderManagementScreen(
    onNavigateToOrderDetail: (String) -> Unit,
    viewModel: OrderManagementViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var searchQuery by remember { mutableStateOf("") }
    var showFilterDialog by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        viewModel.loadOrders()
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
                        text = "Order Management",
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Text(
                        text = "Monitor and manage all orders",
                        fontSize = 14.sp,
                        color = Color.White.copy(alpha = 0.8f)
                    )
                }

                Row {
                    IconButton(
                        onClick = { showFilterDialog = true },
                        modifier = Modifier
                            .background(
                                Color.White.copy(alpha = 0.2f),
                                RoundedCornerShape(12.dp)
                            )
                    ) {
                        Icon(
                            imageVector = Icons.Default.FilterList,
                            contentDescription = "Filter",
                            tint = Color.White
                        )
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    IconButton(
                        onClick = { viewModel.loadOrders() },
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
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Search Bar
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { 
                    searchQuery = it
                    viewModel.searchOrders(it)
                },
                placeholder = { Text("Search orders by ID, customer, or provider...") },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = "Search"
                    )
                },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { 
                            searchQuery = ""
                            viewModel.clearSearch()
                        }) {
                            Icon(
                                imageVector = Icons.Default.Clear,
                                contentDescription = "Clear"
                            )
                        }
                    }
                },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text),
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Orders List
            if (uiState.isLoading) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = Color.White)
                }
            } else if (uiState.orders.isEmpty()) {
                EmptyOrdersState()
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(uiState.orders) { order ->
                        OrderCard(
                            order = order,
                            onOrderClick = { onNavigateToOrderDetail(order.orderId) },
                            onAssignProvider = { viewModel.assignProvider(order.orderId, it) },
                            onCancelOrder = { viewModel.cancelOrder(order.orderId) },
                            onRefundOrder = { viewModel.refundOrder(order.orderId) }
                        )
                    }
                }
            }
        }
    }

    // Filter Dialog
    if (showFilterDialog) {
        OrderFilterDialog(
            onDismiss = { showFilterDialog = false },
            onApplyFilter = { filter ->
                viewModel.applyFilter(filter)
                showFilterDialog = false
            }
        )
    }

    // Assign Provider Dialog
    if (uiState.showAssignDialog) {
        AssignProviderDialog(
            order = uiState.selectedOrder,
            providers = uiState.availableProviders,
            onDismiss = { viewModel.closeAssignDialog() },
            onAssign = { providerId ->
                viewModel.assignProvider(uiState.selectedOrder?.orderId ?: "", providerId)
            }
        )
    }
}

@Composable
fun OrderCard(
    order: AdminOrder,
    onOrderClick: () -> Unit,
    onAssignProvider: (String) -> Unit,
    onCancelOrder: () -> Unit,
    onRefundOrder: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onOrderClick() },
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            // Order Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Order #${order.orderId.takeLast(6)}",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.Black
                    )
                    Text(
                        text = order.category,
                        fontSize = 12.sp,
                        color = Color(0xFF666666)
                    )
                }

                // Status Badge
                OrderStatusBadge(status = order.status)
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Customer and Provider Info
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                UserInfoItem(
                    icon = Icons.Default.Person,
                    label = "Customer",
                    name = order.customerName,
                    phone = order.customerPhone
                )
                UserInfoItem(
                    icon = Icons.Default.Work,
                    label = "Provider",
                    name = order.providerName ?: "Not Assigned",
                    phone = order.providerPhone
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Order Details
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                DetailItem(
                    icon = Icons.Default.AttachMoney,
                    label = "Price",
                    value = "₹${String.format("%.2f", order.price)}"
                )
                DetailItem(
                    icon = Icons.Default.Schedule,
                    label = "Date",
                    value = formatDate(order.createdAt)
                )
                DetailItem(
                    icon = Icons.Default.LocationOn,
                    label = "Distance",
                    value = "${order.distance} km"
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Order Timeline (simplified)
            OrderProgressIndicator(status = order.status)

            Spacer(modifier = Modifier.height(12.dp))

            // Action Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Assign Provider Button (only if not assigned)
                if (order.providerId == null) {
                    OutlinedButton(
                        onClick = { onAssignProvider("") },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = Color(0xFF2196F3)
                        ),
                        border = BorderStroke(1.dp, Color(0xFF2196F3))
                    ) {
                        Icon(
                            imageVector = Icons.Default.PersonAdd,
                            contentDescription = "Assign Provider",
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Assign Provider")
                    }
                }

                // Cancel Order Button (only if not completed)
                if (order.status != OrderStatus.COMPLETED && order.status != OrderStatus.CANCELLED) {
                    OutlinedButton(
                        onClick = onCancelOrder,
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = Color(0xFFF44336)
                        ),
                        border = BorderStroke(1.dp, Color(0xFFF44336))
                    ) {
                        Icon(
                            imageVector = Icons.Default.Cancel,
                            contentDescription = "Cancel Order",
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Cancel")
                    }
                }

                // Refund Button (only if completed)
                if (order.status == OrderStatus.COMPLETED) {
                    OutlinedButton(
                        onClick = onRefundOrder,
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = Color(0xFFFF9800)
                        ),
                        border = BorderStroke(1.dp, Color(0xFFFF9800))
                    ) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "Refund",
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Refund")
                    }
                }
            }
        }
    }
}

@Composable
fun OrderStatusBadge(status: OrderStatus) {
    val (color, text) = when (status) {
        OrderStatus.PENDING -> Color(0xFFFFA726) to "Pending"
        OrderStatus.ACCEPTED -> Color(0xFF42A5F5) to "Accepted"
        OrderStatus.REJECTED -> Color(0xFF757575) to "Rejected"
        OrderStatus.ONGOING -> Color(0xFF29B6F6) to "Ongoing"
        OrderStatus.IN_PROGRESS -> Color(0xFF9C27B0) to "In Progress"
        OrderStatus.COMPLETED -> Color(0xFF66BB6A) to "Completed"
        OrderStatus.CANCELLED -> Color(0xFFEF5350) to "Cancelled"
        OrderStatus.DISPUTED -> Color(0xFFFF7043) to "Disputed"
        OrderStatus.CREATED -> Color(0xFF64B5F6) to "Created"
        OrderStatus.ASSIGNED -> Color(0xFF4DB6AC) to "Assigned"
        OrderStatus.ON_THE_WAY -> Color(0xFFBA68C8) to "On the way"
    }

    Badge(
        containerColor = color.copy(alpha = 0.1f),
        contentColor = color
    ) {
        Text(
            text = text,
            fontSize = 10.sp,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        )
    }
}

@Composable
fun RowScope.UserInfoItem(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    name: String,
    phone: String?
) {
    Column(
        modifier = Modifier.weight(1f)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = Color(0xFF666666),
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = label,
                fontSize = 10.sp,
                color = Color(0xFF666666)
            )
        }
        Text(
            text = name,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            color = Color.Black
        )
        phone?.let {
            Text(
                text = it,
                fontSize = 10.sp,
                color = Color(0xFF666666)
            )
        }
    }
}

@Composable
fun DetailItem(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    value: String
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = Color(0xFF666666),
            modifier = Modifier.size(16.dp)
        )
        Text(
            text = value,
            fontSize = 10.sp,
            color = Color(0xFF666666)
        )
    }
}

@Composable
fun OrderProgressIndicator(status: OrderStatus) {
    val progress = when (status) {
        OrderStatus.PENDING -> 0.2f
        OrderStatus.ACCEPTED -> 0.4f
        OrderStatus.ONGOING -> 0.6f
        OrderStatus.IN_PROGRESS -> 0.8f
        OrderStatus.COMPLETED -> 1.0f
        OrderStatus.CREATED -> 0.1f
        OrderStatus.ASSIGNED -> 0.3f
        OrderStatus.ON_THE_WAY -> 0.5f
        OrderStatus.CANCELLED, OrderStatus.REJECTED, OrderStatus.DISPUTED -> 0.0f
    }

    LinearProgressIndicator(
        progress = progress,
        modifier = Modifier
            .fillMaxWidth()
            .height(8.dp)
            .clip(RoundedCornerShape(4.dp)),
        color = when (status) {
            OrderStatus.COMPLETED -> Color(0xFF4CAF50)
            OrderStatus.CANCELLED, OrderStatus.REJECTED -> Color(0xFFF44336)
            else -> Color(0xFF2196F3)
        }
    )
}

@Composable
fun EmptyOrdersState() {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Icon(
                imageVector = Icons.Default.ShoppingCart,
                contentDescription = "No Orders",
                tint = Color.White.copy(alpha = 0.7f),
                modifier = Modifier.size(64.dp)
            )
            
            Text(
                text = "No Orders Found",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )
            
            Text(
                text = "Orders will appear here when customers place them",
                fontSize = 14.sp,
                color = Color.White.copy(alpha = 0.7f),
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OrderFilterDialog(
    onDismiss: () -> Unit,
    onApplyFilter: (OrderFilter) -> Unit
) {
    var selectedStatus by remember { mutableStateOf("all") }
    var selectedDateRange by remember { mutableStateOf("all") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Filter Orders",
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = "Status",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        onClick = { selectedStatus = "all" },
                        label = { Text("All") },
                        selected = selectedStatus == "all"
                    )
                    FilterChip(
                        onClick = { selectedStatus = "pending" },
                        label = { Text("Pending") },
                        selected = selectedStatus == "pending"
                    )
                    FilterChip(
                        onClick = { selectedStatus = "active" },
                        label = { Text("Active") },
                        selected = selectedStatus == "active"
                    )
                    FilterChip(
                        onClick = { selectedStatus = "completed" },
                        label = { Text("Completed") },
                        selected = selectedStatus == "completed"
                    )
                }

                Text(
                    text = "Date Range",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        onClick = { selectedDateRange = "all" },
                        label = { Text("All Time") },
                        selected = selectedDateRange == "all"
                    )
                    FilterChip(
                        onClick = { selectedDateRange = "today" },
                        label = { Text("Today") },
                        selected = selectedDateRange == "today"
                    )
                    FilterChip(
                        onClick = { selectedDateRange = "week" },
                        label = { Text("This Week") },
                        selected = selectedDateRange == "week"
                    )
                    FilterChip(
                        onClick = { selectedDateRange = "month" },
                        label = { Text("This Month") },
                        selected = selectedDateRange == "month"
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onApplyFilter(
                        OrderFilter(
                            status = selectedStatus,
                            dateRange = selectedDateRange
                        )
                    )
                }
            ) {
                Text("Apply Filter")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AssignProviderDialog(
    order: AdminOrder?,
    providers: List<AdminProvider>,
    onDismiss: () -> Unit,
    onAssign: (String) -> Unit
) {
    var selectedProviderId by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Assign Provider",
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = "Order: ${order?.orderId?.takeLast(6) ?: ""}",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium
                )
                
                Text(
                    text = "Select a provider to assign to this order:",
                    fontSize = 14.sp
                )

                if (providers.isEmpty()) {
                    Text(
                        text = "No available providers found",
                        fontSize = 14.sp,
                        color = Color(0xFF666666)
                    )
                } else {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.height(200.dp)
                    ) {
                        items(providers) { provider ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { selectedProviderId = provider.providerId },
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                RadioButton(
                                    selected = selectedProviderId == provider.providerId,
                                    onClick = { selectedProviderId = provider.providerId }
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text(
                                        text = provider.name,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Medium
                                    )
                                    Text(
                                        text = "${provider.serviceType} • Rating: ${String.format("%.1f", provider.rating)}",
                                        fontSize = 12.sp,
                                        color = Color(0xFF666666)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (selectedProviderId.isNotEmpty()) {
                        onAssign(selectedProviderId)
                    }
                },
                enabled = selectedProviderId.isNotEmpty()
            ) {
                Text("Assign Provider")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}



// Helper function
private fun formatDate(timestamp: Long): String {
    val date = java.util.Date(timestamp)
    val format = java.text.SimpleDateFormat("MMM dd", java.util.Locale.getDefault())
    return format.format(date)
}
