package com.smartservicehub.admin.screen.settings

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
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
import com.smartservicehub.admin.viewmodel.SettingsViewModel
import com.smartservicehub.admin.viewmodel.ServiceCategory

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    viewModel: SettingsViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var showEditCommissionDialog by remember { mutableStateOf(false) }
    var showAddCategoryDialog by remember { mutableStateOf(false) }
    var showEditTermsDialog by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        viewModel.loadSettings()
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
                        text = "Settings",
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Text(
                        text = "App configuration and preferences",
                        fontSize = 14.sp,
                        color = Color.White.copy(alpha = 0.8f)
                    )
                }

                IconButton(
                    onClick = { viewModel.loadSettings() },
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
                    // Commission Settings Card
                    CommissionSettingsCard(
                        commissionRate = uiState.commissionRate,
                        onEditCommission = { showEditCommissionDialog = true }
                    )
                }

                item {
                    // Category Management Card
                    CategoryManagementCard(
                        categories = uiState.categories,
                        onAddCategory = { showAddCategoryDialog = true },
                        onDeleteCategory = { viewModel.deleteCategory(it) }
                    )
                }

                item {
                    // App Configuration Card
                    AppConfigurationCard(
                        settings = uiState.appSettings,
                        onUpdateSetting = { key, value ->
                            viewModel.updateAppSetting(key, value)
                        }
                    )
                }

                item {
                    // Terms & Privacy Card
                    TermsPrivacyCard(
                        termsContent = uiState.termsContent,
                        privacyContent = uiState.privacyContent,
                        onEditTerms = { showEditTermsDialog = true }
                    )
                }
            }
        }
    }

    // Edit Commission Dialog
    if (showEditCommissionDialog) {
        EditCommissionDialog(
            currentRate = uiState.commissionRate,
            onDismiss = { showEditCommissionDialog = false },
            onSave = { newRate ->
                viewModel.updateCommissionRate(newRate)
                showEditCommissionDialog = false
            }
        )
    }

    // Add Category Dialog
    if (showAddCategoryDialog) {
        AddCategoryDialog(
            onDismiss = { showAddCategoryDialog = false },
            onAdd = { name, icon ->
                viewModel.addCategory(name, icon)
                showAddCategoryDialog = false
            }
        )
    }

    // Edit Terms Dialog
    if (showEditTermsDialog) {
        EditTermsDialog(
            termsContent = uiState.termsContent,
            privacyContent = uiState.privacyContent,
            onDismiss = { showEditTermsDialog = false },
            onSave = { terms, privacy ->
                viewModel.updateTermsAndPrivacy(terms, privacy)
                showEditTermsDialog = false
            }
        )
    }
}

@Composable
fun CommissionSettingsCard(
    commissionRate: Double,
    onEditCommission: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
    ) {
        Column(
            modifier = Modifier.padding(20.dp)
        ) {
            Text(
                text = "Commission Settings",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Black
            )

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Current Commission Rate",
                        fontSize = 14.sp,
                        color = Color(0xFF666666)
                    )
                    Text(
                        text = "${String.format("%.1f", commissionRate)}%",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF6200EA)
                    )
                }

                Button(
                    onClick = onEditCommission,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF6200EA)
                    )
                ) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = "Edit"
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Edit Rate")
                }
            }
        }
    }
}

@Composable
fun CategoryManagementCard(
    categories: List<ServiceCategory>,
    onAddCategory: () -> Unit,
    onDeleteCategory: (String) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
    ) {
        Column(
            modifier = Modifier.padding(20.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Service Categories",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Black
                )

                Button(
                    onClick = onAddCategory,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF4CAF50)
                    )
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "Add"
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Add Category")
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (categories.isEmpty()) {
                Text(
                    text = "No categories added yet",
                    fontSize = 14.sp,
                    color = Color(0xFF666666),
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            } else {
                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    categories.forEach { category ->
                        CategoryItem(
                            category = category,
                            onDelete = { onDeleteCategory(category.id) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun CategoryItem(
    category: ServiceCategory,
    onDelete: () -> Unit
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
                imageVector = Icons.Default.Category,
                contentDescription = category.name,
                tint = Color(0xFF6200EA),
                modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = category.name,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                color = Color.Black
            )
        }

        IconButton(
            onClick = onDelete,
            modifier = Modifier
                .background(
                    Color(0xFFF44336).copy(alpha = 0.1f),
                    RoundedCornerShape(8.dp)
                )
        ) {
            Icon(
                imageVector = Icons.Default.Delete,
                contentDescription = "Delete",
                tint = Color(0xFFF44336),
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
fun AppConfigurationCard(
    settings: Map<String, String>,
    onUpdateSetting: (String, String) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
    ) {
        Column(
            modifier = Modifier.padding(20.dp)
        ) {
            Text(
                text = "App Configuration",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Black
            )

            Spacer(modifier = Modifier.height(16.dp))

            SettingItem(
                title = "App Version",
                value = settings["appVersion"] ?: "1.0.0",
                icon = Icons.Default.Info,
                isEditable = false
            )

            Spacer(modifier = Modifier.height(12.dp))

            SettingItem(
                title = "Maintenance Mode",
                value = settings["maintenanceMode"] ?: "false",
                icon = Icons.Default.Build,
                isEditable = true,
                onEdit = { onUpdateSetting("maintenanceMode", it) }
            )

            Spacer(modifier = Modifier.height(12.dp))

            SettingItem(
                title = "Max Upload Size",
                value = settings["maxUploadSize"] ?: "10MB",
                icon = Icons.Default.CloudUpload,
                isEditable = true,
                onEdit = { onUpdateSetting("maxUploadSize", it) }
            )
        }
    }
}

@Composable
fun SettingItem(
    title: String,
    value: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    isEditable: Boolean,
    onEdit: ((String) -> Unit)? = null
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
                imageVector = icon,
                contentDescription = title,
                tint = Color(0xFF666666),
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(
                    text = title,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color.Black
                )
                Text(
                    text = value,
                    fontSize = 12.sp,
                    color = Color(0xFF666666)
                )
            }
        }

        if (isEditable && onEdit != null) {
            IconButton(
                onClick = { onEdit(value) },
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
        }
    }
}

@Composable
fun TermsPrivacyCard(
    termsContent: String,
    privacyContent: String,
    onEditTerms: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
    ) {
        Column(
            modifier = Modifier.padding(20.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Terms & Privacy",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Black
                )

                Button(
                    onClick = onEditTerms,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFFF9800)
                    )
                ) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = "Edit"
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Edit Content")
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Terms of Service",
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                color = Color.Black
            )
            Text(
                text = termsContent.take(200) + if (termsContent.length > 200) "..." else "",
                fontSize = 12.sp,
                color = Color(0xFF666666),
                maxLines = 3
            )

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "Privacy Policy",
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                color = Color.Black
            )
            Text(
                text = privacyContent.take(200) + if (privacyContent.length > 200) "..." else "",
                fontSize = 12.sp,
                color = Color(0xFF666666),
                maxLines = 3
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditCommissionDialog(
    currentRate: Double,
    onDismiss: () -> Unit,
    onSave: (Double) -> Unit
) {
    var newRate by remember { mutableStateOf(currentRate.toString()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Edit Commission Rate",
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                OutlinedTextField(
                    value = newRate,
                    onValueChange = { newRate = it },
                    label = { Text("Commission Rate (%)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                Text(
                    text = "This percentage will be deducted from provider earnings as admin commission.",
                    fontSize = 12.sp,
                    color = Color(0xFF666666)
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val rate = newRate.toDoubleOrNull() ?: 0.0
                    if (rate > 0 && rate <= 100) {
                        onSave(rate)
                    }
                },
                enabled = newRate.toDoubleOrNull() ?: 0.0 > 0
            ) {
                Text("Save")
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
fun AddCategoryDialog(
    onDismiss: () -> Unit,
    onAdd: (String, String) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var icon by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Add Service Category",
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
                    label = { Text("Category Name") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                OutlinedTextField(
                    value = icon,
                    onValueChange = { icon = it },
                    label = { Text("Icon Name") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (name.isNotBlank() && icon.isNotBlank()) {
                        onAdd(name, icon)
                    }
                },
                enabled = name.isNotBlank() && icon.isNotBlank()
            ) {
                Text("Add Category")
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
fun EditTermsDialog(
    termsContent: String,
    privacyContent: String,
    onDismiss: () -> Unit,
    onSave: (String, String) -> Unit
) {
    var terms by remember { mutableStateOf(termsContent) }
    var privacy by remember { mutableStateOf(privacyContent) }
    var selectedTab by remember { mutableStateOf(0) }
    val tabs = listOf("Terms of Service", "Privacy Policy")

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Edit Terms & Privacy",
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column {
                TabRow(selectedTabIndex = selectedTab) {
                    tabs.forEachIndexed { index, title ->
                        Tab(
                            selected = selectedTab == index,
                            onClick = { selectedTab = index },
                            text = { Text(title) }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                when (selectedTab) {
                    0 -> OutlinedTextField(
                        value = terms,
                        onValueChange = { terms = it },
                        label = { Text("Terms of Service") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(200.dp),
                        maxLines = 10
                    )
                    1 -> OutlinedTextField(
                        value = privacy,
                        onValueChange = { privacy = it },
                        label = { Text("Privacy Policy") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(200.dp),
                        maxLines = 10
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(terms, privacy)
                },
                enabled = terms.isNotBlank() && privacy.isNotBlank()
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

