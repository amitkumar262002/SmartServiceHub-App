package com.smartservicehub.admin.screen.services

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
import com.smartservicehub.admin.viewmodel.ServiceManagementViewModel
import com.smartservicehub.admin.model.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ServiceManagementScreen(
    onNavigateToServiceDetail: (String) -> Unit,
    viewModel: ServiceManagementViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var searchQuery by remember { mutableStateOf("") }
    var showFilterDialog by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        viewModel.loadServices()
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
                        text = "Service Management",
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Text(
                        text = "Manage all services and categories",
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
                        onClick = { viewModel.loadServices() },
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
                    viewModel.searchServices(it)
                },
                placeholder = { Text("Search services by name or category...") },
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

            // Services List
            if (uiState.isLoading) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = Color.White)
                }
            } else if (uiState.services.isEmpty()) {
                EmptyServicesState()
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(uiState.services) { service ->
                        ServiceCard(
                            service = service,
                            onServiceClick = { onNavigateToServiceDetail(service.serviceId) },
                            onEditService = { viewModel.editService(service) },
                            onToggleStatus = { viewModel.toggleServiceStatus(service.serviceId, !service.isActive) },
                            onApprove = { viewModel.approveService(service.serviceId) },
                            onReject = { viewModel.rejectService(service.serviceId) },
                            onToggleFeatured = { viewModel.toggleFeatured(service.serviceId, !service.isFeatured) }
                        )
                    }
                }
            }
        }
    }

    // Filter Dialog
    if (showFilterDialog) {
        ServiceFilterDialog(
            onDismiss = { showFilterDialog = false },
            onApplyFilter = { filter ->
                viewModel.applyFilter(filter)
                showFilterDialog = false
            }
        )
    }

    // Edit Service Dialog
    if (uiState.showEditDialog) {
        EditServiceDialog(
            service = uiState.selectedService,
            onDismiss = { viewModel.closeEditDialog() },
            onSave = { name, description, category, price ->
                viewModel.updateService(
                    uiState.selectedService?.serviceId ?: "",
                    name,
                    description,
                    category,
                    price
                )
            }
        )
    }
}

@Composable
fun ServiceCard(
    service: AdminService,
    onServiceClick: () -> Unit,
    onEditService: () -> Unit,
    onToggleStatus: () -> Unit,
    onApprove: () -> Unit,
    onReject: () -> Unit,
    onToggleFeatured: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onServiceClick() },
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            // Service Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = service.name,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.Black
                    )
                    Text(
                        text = service.category,
                        fontSize = 12.sp,
                        color = Color(0xFF666666)
                    )
                }

                // Status Badges
                Column {
                    ServiceStatusBadge(
                        isActive = service.isActive,
                        isApproved = service.isApproved
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    FeaturedBadge(
                        isFeatured = service.isFeatured
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Description
            Text(
                text = service.description,
                fontSize = 14.sp,
                color = Color(0xFF424242),
                maxLines = 2
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Service Details
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                DetailItem(
                    icon = Icons.Default.AttachMoney,
                    label = "Price",
                    value = "₹${String.format("%.2f", service.basePrice)}"
                )
                DetailItem(
                    icon = Icons.Default.Star,
                    label = "Rating",
                    value = String.format("%.1f", service.rating)
                )
                DetailItem(
                    icon = Icons.Default.Work,
                    label = "Bookings",
                    value = "${service.totalBookings}"
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Provider and Created Date
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Provider: ${service.providerName}",
                    fontSize = 12.sp,
                    color = Color(0xFF666666)
                )
                Text(
                    text = "Created: ${formatDate(service.createdAt)}",
                    fontSize = 12.sp,
                    color = Color(0xFF666666)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Action Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                IconButton(
                    onClick = onEditService,
                    modifier = Modifier
                        .background(
                            Color(0xFF2196F3).copy(alpha = 0.1f),
                            RoundedCornerShape(8.dp)
                        )
                ) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = "Edit",
                        tint = Color(0xFF2196F3),
                        modifier = Modifier.size(20.dp)
                    )
                }

                IconButton(
                    onClick = onToggleStatus,
                    modifier = Modifier
                        .background(
                            if (service.isActive) Color(0xFF4CAF50).copy(alpha = 0.1f) else Color(0xFF9E9E9E).copy(alpha = 0.1f),
                            RoundedCornerShape(8.dp)
                        )
                ) {
                    Icon(
                        imageVector = if (service.isActive) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                        contentDescription = if (service.isActive) "Disable" else "Enable",
                        tint = if (service.isActive) Color(0xFF4CAF50) else Color(0xFF9E9E9E),
                        modifier = Modifier.size(20.dp)
                    )
                }

                // Approve/Reject Buttons (only if not approved)
                if (!service.isApproved) {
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

                // Feature/Unfeature Button
                IconButton(
                    onClick = onToggleFeatured,
                    modifier = Modifier
                        .background(
                            if (service.isFeatured) Color(0xFFFF9800).copy(alpha = 0.1f) else Color(0xFF9E9E9E).copy(alpha = 0.1f),
                            RoundedCornerShape(8.dp)
                        )
                ) {
                    Icon(
                        imageVector = if (service.isFeatured) Icons.Default.Star else Icons.Default.StarBorder,
                        contentDescription = if (service.isFeatured) "Unfeature" else "Feature",
                        tint = if (service.isFeatured) Color(0xFFFF9800) else Color(0xFF9E9E9E),
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun ServiceStatusBadge(
    isActive: Boolean,
    isApproved: Boolean
) {
    val (color, text) = when {
        !isApproved -> Color(0xFFFF9800) to "Pending"
        isActive -> Color(0xFF4CAF50) to "Active"
        else -> Color(0xFF9E9E9E) to "Inactive"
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
fun FeaturedBadge(
    isFeatured: Boolean
) {
    if (isFeatured) {
        Badge(
            containerColor = Color(0xFFFF9800).copy(alpha = 0.1f),
            contentColor = Color(0xFFFF9800)
        ) {
            Text(
                text = "Featured",
                fontSize = 10.sp,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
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
            fontSize = 12.sp,
            color = Color(0xFF666666)
        )
    }
}

@Composable
fun EmptyServicesState() {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Category,
                contentDescription = "No Services",
                tint = Color.White.copy(alpha = 0.7f),
                modifier = Modifier.size(64.dp)
            )
            
            Text(
                text = "No Services Found",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )
            
            Text(
                text = "Services will appear here when providers add them",
                fontSize = 14.sp,
                color = Color.White.copy(alpha = 0.7f),
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ServiceFilterDialog(
    onDismiss: () -> Unit,
    onApplyFilter: (ServiceFilter) -> Unit
) {
    var selectedStatus by remember { mutableStateOf("all") }
    var selectedCategory by remember { mutableStateOf("all") }
    var selectedFeatured by remember { mutableStateOf("all") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Filter Services",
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
                        onClick = { selectedStatus = "active" },
                        label = { Text("Active") },
                        selected = selectedStatus == "active"
                    )
                    FilterChip(
                        onClick = { selectedStatus = "inactive" },
                        label = { Text("Inactive") },
                        selected = selectedStatus == "inactive"
                    )
                    FilterChip(
                        onClick = { selectedStatus = "pending" },
                        label = { Text("Pending") },
                        selected = selectedStatus == "pending"
                    )
                }

                Text(
                    text = "Category",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        onClick = { selectedCategory = "all" },
                        label = { Text("All") },
                        selected = selectedCategory == "all"
                    )
                    FilterChip(
                        onClick = { selectedCategory = "plumbing" },
                        label = { Text("Plumbing") },
                        selected = selectedCategory == "plumbing"
                    )
                    FilterChip(
                        onClick = { selectedCategory = "electrical" },
                        label = { Text("Electrical") },
                        selected = selectedCategory == "electrical"
                    )
                }

                Text(
                    text = "Featured",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        onClick = { selectedFeatured = "all" },
                        label = { Text("All") },
                        selected = selectedFeatured == "all"
                    )
                    FilterChip(
                        onClick = { selectedFeatured = "featured" },
                        label = { Text("Featured") },
                        selected = selectedFeatured == "featured"
                    )
                    FilterChip(
                        onClick = { selectedFeatured = "regular" },
                        label = { Text("Regular") },
                        selected = selectedFeatured == "regular"
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onApplyFilter(
                        ServiceFilter(
                            status = selectedStatus,
                            category = selectedCategory,
                            featured = selectedFeatured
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
fun EditServiceDialog(
    service: AdminService?,
    onDismiss: () -> Unit,
    onSave: (String, String, String, Double) -> Unit
) {
    var name by remember { mutableStateOf(service?.name ?: "") }
    var description by remember { mutableStateOf(service?.description ?: "") }
    var category by remember { mutableStateOf(service?.category ?: "") }
    var price by remember { mutableStateOf(service?.basePrice?.toString() ?: "") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Edit Service",
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Service Name") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Description") },
                    modifier = Modifier.fillMaxWidth(),
                    maxLines = 3
                )

                OutlinedTextField(
                    value = category,
                    onValueChange = { category = it },
                    label = { Text("Category") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                OutlinedTextField(
                    value = price,
                    onValueChange = { price = it },
                    label = { Text("Base Price (₹)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val servicePrice = price.toDoubleOrNull() ?: 0.0
                    if (name.isNotBlank() && description.isNotBlank() && category.isNotBlank() && servicePrice > 0) {
                        onSave(name, description, category, servicePrice)
                    }
                },
                enabled = name.isNotBlank() && description.isNotBlank() && category.isNotBlank() && price.isNotBlank()
            ) {
                Text("Save Changes")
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
    val format = java.text.SimpleDateFormat("MMM dd, yyyy", java.util.Locale.getDefault())
    return format.format(date)
}
