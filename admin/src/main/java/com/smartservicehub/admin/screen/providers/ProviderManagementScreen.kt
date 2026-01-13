package com.smartservicehub.admin.screen.providers

import androidx.compose.animation.*
import androidx.compose.foundation.background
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
import com.smartservicehub.admin.viewmodel.AdminProviderManagementViewModel
import com.smartservicehub.admin.model.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProviderManagementScreen(
    onNavigateToProviderDetail: (String) -> Unit,
    viewModel: AdminProviderManagementViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var searchQuery by remember { mutableStateOf("") }
    var showFilterDialog by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        viewModel.loadAdminProviders()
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
                        text = "Provider Management",
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Text(
                        text = "Verify and manage service providers",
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
                        onClick = { viewModel.loadAdminProviders() },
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
                    viewModel.searchAdminProviders(it)
                },
                placeholder = { Text("Search providers by name, service, or email...") },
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

            // Providers List
            if (uiState.isLoading) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = Color.White)
                }
            } else if (uiState.providers.isEmpty()) {
                EmptyProvidersState()
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(uiState.providers) { provider ->
                        ProviderCard(
                            provider = provider,
                            onProviderClick = { onNavigateToProviderDetail(provider.providerId) },
                            onViewDocuments = { viewModel.viewAdminProviderDocuments(provider.providerId) },
                            onApprove = { viewModel.approveAdminProvider(provider.providerId) },
                            onReject = { viewModel.rejectAdminProvider(provider.providerId) },
                            onSuspend = { viewModel.suspendAdminProvider(provider.providerId, !provider.isBlocked) }
                        )
                    }
                }
            }
        }
    }

    // Filter Dialog
    if (showFilterDialog) {
        ProviderFilterDialog(
            onDismiss = { showFilterDialog = false },
            onApplyFilter = { filter ->
                viewModel.applyFilter(filter)
                showFilterDialog = false
            }
        )
    }

    // Documents Dialog
    if (uiState.showDocumentsDialog) {
        DocumentsDialog(
            onDismiss = { viewModel.closeDocumentsDialog() }
        )
    }
}

@Composable
fun ProviderCard(
    provider: AdminProvider,
    onProviderClick: () -> Unit,
    onViewDocuments: () -> Unit,
    onApprove: () -> Unit,
    onReject: () -> Unit,
    onSuspend: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onProviderClick() },
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            // Provider Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Profile Picture
                    Box(
                        modifier = Modifier
                            .size(50.dp)
                            .background(
                                Color(0xFF2196F3).copy(alpha = 0.1f),
                                RoundedCornerShape(25.dp)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Work,
                            contentDescription = "Provider",
                            tint = Color(0xFF2196F3),
                            modifier = Modifier.size(30.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column {
                        Text(
                            text = provider.name,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.Black
                        )
                        Text(
                            text = provider.serviceType,
                            fontSize = 12.sp,
                            color = Color(0xFF666666)
                        )
                    }
                }

                // Status Badges
                Column {
                    VerificationBadge(
                        isApproved = provider.isApproved,
                        isBlocked = provider.isBlocked
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    OnlineStatusBadge(
                        isOnline = provider.isOnline
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Provider Details
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                DetailItem(
                    icon = Icons.Default.Email,
                    label = "Email",
                    value = provider.email
                )
                DetailItem(
                    icon = Icons.Default.Phone,
                    label = "Phone",
                    value = provider.phone
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                DetailItem(
                    icon = Icons.Default.Star,
                    label = "Rating",
                    value = String.format("%.1f", provider.rating)
                )
                DetailItem(
                    icon = Icons.Default.Work,
                    label = "Jobs",
                    value = "${provider.completedJobs}"
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Join Date and Actions
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Joined: ${formatDate(provider.createdAt)}",
                    fontSize = 12.sp,
                    color = Color(0xFF666666)
                )

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Documents Button
                    IconButton(
                        onClick = onViewDocuments,
                        modifier = Modifier
                            .background(
                                Color(0xFF6200EA).copy(alpha = 0.1f),
                                RoundedCornerShape(8.dp)
                            )
                    ) {
                        Icon(
                            imageVector = Icons.Default.Description,
                            contentDescription = "Documents",
                            tint = Color(0xFF6200EA),
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    // Approve/Reject Buttons (only if not approved)
                    if (!provider.isApproved) {
                        IconButton(
                            onClick = onApprove,
                            modifier = Modifier
                                .background(
                                    Color(0xFF4CAF50).copy(alpha = 0.1f),
                                    RoundedCornerShape(8.dp)
                                )
                        ) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = "Approve",
                                tint = Color(0xFF4CAF50),
                                modifier = Modifier.size(20.dp)
                            )
                        }

                        IconButton(
                            onClick = onReject,
                            modifier = Modifier
                                .background(
                                    Color(0xFFF44336).copy(alpha = 0.1f),
                                    RoundedCornerShape(8.dp)
                                )
                        ) {
                            Icon(
                                imageVector = Icons.Default.Cancel,
                                contentDescription = "Reject",
                                tint = Color(0xFFF44336),
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    // Suspend/Unsuspend Button
                    IconButton(
                        onClick = onSuspend,
                        modifier = Modifier
                            .background(
                                if (provider.isBlocked) Color(0xFF4CAF50).copy(alpha = 0.1f) else Color(0xFFFF9800).copy(alpha = 0.1f),
                                RoundedCornerShape(8.dp)
                            )
                    ) {
                        Icon(
                            imageVector = if (provider.isBlocked) Icons.Default.CheckCircle else Icons.Default.Block,
                            contentDescription = if (provider.isBlocked) "Unsuspend" else "Suspend",
                            tint = if (provider.isBlocked) Color(0xFF4CAF50) else Color(0xFFFF9800),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun VerificationBadge(
    isApproved: Boolean,
    isBlocked: Boolean
) {
    val (color, text) = when {
        isBlocked -> Color(0xFFF44336) to "Suspended"
        isApproved -> Color(0xFF4CAF50) to "Approved"
        else -> Color(0xFFFF9800) to "Pending"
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
fun OnlineStatusBadge(
    isOnline: Boolean
) {
    val (color, text) = if (isOnline) {
        Color(0xFF4CAF50) to "Online"
    } else {
        Color(0xFF9E9E9E) to "Offline"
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
fun DetailItem(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    value: String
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
            text = value,
            fontSize = 12.sp,
            color = Color(0xFF666666)
        )
    }
}

@Composable
fun EmptyProvidersState() {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Work,
                contentDescription = "No Providers",
                tint = Color.White.copy(alpha = 0.7f),
                modifier = Modifier.size(64.dp)
            )
            
            Text(
                text = "No Providers Found",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )
            
            Text(
                text = "Providers will appear here when they register",
                fontSize = 14.sp,
                color = Color.White.copy(alpha = 0.7f),
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProviderFilterDialog(
    onDismiss: () -> Unit,
    onApplyFilter: (ProviderFilter) -> Unit
) {
    var selectedStatus by remember { mutableStateOf("all") }
    var selectedVerification by remember { mutableStateOf("all") }
    var selectedService by remember { mutableStateOf("all") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Filter Providers",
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
                        onClick = { selectedStatus = "approved" },
                        label = { Text("Approved") },
                        selected = selectedStatus == "approved"
                    )
                    FilterChip(
                        onClick = { selectedStatus = "pending" },
                        label = { Text("Pending") },
                        selected = selectedStatus == "pending"
                    )
                    FilterChip(
                        onClick = { selectedStatus = "suspended" },
                        label = { Text("Suspended") },
                        selected = selectedStatus == "suspended"
                    )
                }

                Text(
                    text = "Service Type",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium
                )
                // This would be populated from actual service types
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        onClick = { selectedService = "all" },
                        label = { Text("All") },
                        selected = selectedService == "all"
                    )
                    FilterChip(
                        onClick = { selectedService = "plumbing" },
                        label = { Text("Plumbing") },
                        selected = selectedService == "plumbing"
                    )
                    FilterChip(
                        onClick = { selectedService = "electrical" },
                        label = { Text("Electrical") },
                        selected = selectedService == "electrical"
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onApplyFilter(
                        ProviderFilter(
                            status = selectedStatus,
                            serviceType = selectedService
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
fun DocumentsDialog(
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Provider Documents",
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                DocumentStatusItem(
                    document = "Business License",
                    status = "Verified",
                    uploaded = true
                )
                DocumentStatusItem(
                    document = "ID Proof",
                    status = "Verified",
                    uploaded = true
                )
                DocumentStatusItem(
                    document = "Address Proof",
                    status = "Pending",
                    uploaded = true
                )
                DocumentStatusItem(
                    document = "Service Certificate",
                    status = "Not Uploaded",
                    uploaded = false
                )
            }
        },
        confirmButton = {
            Button(onClick = onDismiss) {
                Text("Close")
            }
        }
    )
}

@Composable
fun DocumentStatusItem(
    document: String,
    status: String,
    uploaded: Boolean
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = if (uploaded) Icons.Default.Description else Icons.Default.UploadFile,
                contentDescription = document,
                tint = if (uploaded) Color(0xFF4CAF50) else Color(0xFF9E9E9E),
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = document,
                fontSize = 14.sp,
                color = Color.Black
            )
        }
        
        Text(
            text = status,
            fontSize = 12.sp,
            color = when (status) {
                "Verified" -> Color(0xFF4CAF50)
                "Pending" -> Color(0xFFFF9800)
                else -> Color(0xFF9E9E9E)
            }
        )
    }
}

// Helper function
private fun formatDate(timestamp: Long): String {
    val date = java.util.Date(timestamp)
    val format = java.text.SimpleDateFormat("MMM dd, yyyy", java.util.Locale.getDefault())
    return format.format(date)
}
