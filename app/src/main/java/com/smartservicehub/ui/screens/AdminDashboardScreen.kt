package com.smartservicehub.ui.screens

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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.smartservicehub.data.model.BookingStatus
import androidx.compose.ui.graphics.Brush
import androidx.compose.material3.TabRowDefaults.SecondaryIndicator
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.foundation.shape.CircleShape
import com.smartservicehub.ui.components.StandardBackground
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminDashboardScreen(
    onBack: () -> Unit
) {
    var selectedTab by remember { mutableStateOf(0) }
    val tabs = listOf("Overview", "Services", "Users", "Providers", "Bookings")

    StandardBackground(starCount = 100) {
        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                TopAppBar(
                    title = { Text("Control Center", fontWeight = FontWeight.Black, color = Color.White) },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent),
                    navigationIcon = {
                        IconButton(onClick = onBack) {
                            Icon(Icons.Default.ArrowBack, null, tint = Color.White)
                        }
                    }
                )
            }
        ) { padding ->
            Column(modifier = Modifier.padding(padding)) {
                ScrollableTabRow(
                    selectedTabIndex = selectedTab,
                    edgePadding = 16.dp,
                    containerColor = Color.Transparent,
                    divider = {},
                    contentColor = Color(0xFF00C9FF),
                    indicator = { tabPositions ->
                        SecondaryIndicator(
                            Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                            color = Color(0xFF00C9FF),
                            height = 3.dp
                        )
                    }
                ) {
                    tabs.forEachIndexed { index, title ->
                        Tab(
                            selected = selectedTab == index,
                            onClick = { selectedTab = index },
                            text = { Text(title, color = if(selectedTab == index) Color.White else Color.Gray, fontWeight = FontWeight.Bold) }
                        )
                    }
                }
                
                Box(modifier = Modifier.fillMaxSize().padding(16.dp)) {
                    when (selectedTab) {
                        0 -> AdminOverview()
                        1 -> AdminServiceManagement()
                        2 -> AdminUserManagement()
                        3 -> AdminProviderManagement()
                        4 -> AdminBookingManagement()
                    }
                }
            }
        }
    }
}

@Composable
fun AdminServiceManagement() {
    val scope = rememberCoroutineScope()
    var isSeeding by remember { mutableStateOf(false) }
    var seedResult by remember { mutableStateOf<String?>(null) }
    var showAddDialog by remember { mutableStateOf(false) }

    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            StatCard("Total Services", "200+", Icons.Default.Category, Color(0xFFE91E63), Modifier.weight(1f))
            StatCard("Active", "185", Icons.Default.CheckCircle, Color(0xFF00BCD4), Modifier.weight(1f))
        }

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Button(
                onClick = { showAddDialog = true },
                modifier = Modifier.weight(1f).height(56.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00C9FF).copy(alpha = 0.2f)),
                shape = RoundedCornerShape(16.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF00C9FF))
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Add, null, tint = Color(0xFF00C9FF))
                    Spacer(Modifier.width(8.dp))
                    Text("Add Service", color = Color(0xFF00C9FF), fontWeight = FontWeight.Bold)
                }
            }

            Button(
                onClick = {
                    scope.launch {
                        isSeeding = true
                        val result = com.smartservicehub.data.utils.DataSeeder.seedServices()
                        isSeeding = false
                        seedResult = if (result.isSuccess) "Success: ${result.getOrNull()} services added" else "Failed: ${result.exceptionOrNull()?.message}"
                    }
                },
                modifier = Modifier.weight(1f).height(56.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFFD700)),
                shape = RoundedCornerShape(16.dp),
                enabled = !isSeeding
            ) {
                if (isSeeding) {
                    CircularProgressIndicator(color = Color.Black, modifier = Modifier.size(24.dp))
                } else {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.CloudUpload, null, tint = Color.Black)
                        Spacer(Modifier.width(8.dp))
                        Text("Seed 200+", color = Color.Black, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        seedResult?.let {
            Text(it, color = if (it.startsWith("Success")) Color.Green else Color.Red, fontWeight = FontWeight.Medium)
        }

        if (showAddDialog) {
            AddServiceDialog(onDismiss = { showAddDialog = false })
        }

        Spacer(Modifier.height(8.dp))
        Text("Active Collections", fontWeight = FontWeight.ExtraBold, fontSize = 20.sp, color = Color.White)

        LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            items(listOf("Cleaning", "Plumber", "Electrician", "AC Repair", "Mechanic")) { category ->
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = Color.White.copy(alpha = 0.05f),
                    shape = RoundedCornerShape(16.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.1f))
                ) {
                    Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text(category, modifier = Modifier.weight(1f), fontWeight = FontWeight.Bold, color = Color.White)
                        Text("20 Services", color = Color.Gray, fontSize = 12.sp)
                        Spacer(Modifier.width(8.dp))
                        Icon(Icons.Default.ChevronRight, null, tint = Color.Gray)
                    }
                }
            }
        }
    }
}

@Composable
fun AddServiceDialog(onDismiss: () -> Unit) {
    var name by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("") }
    var price by remember { mutableStateOf("") }
    var imageUrl by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    val scope = rememberCoroutineScope()
    val firestore = com.google.firebase.firestore.FirebaseFirestore.getInstance()

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color(0xFF121212),
        title = { Text("Manual Service Entry", color = Color.White, fontWeight = FontWeight.Black) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Service Name") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = category, onValueChange = { category = it }, label = { Text("Category") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = price, onValueChange = { price = it }, label = { Text("Base Price") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = imageUrl, onValueChange = { imageUrl = it }, label = { Text("Image URL") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = description, onValueChange = { description = it }, label = { Text("Description") }, modifier = Modifier.fillMaxWidth(), minLines = 3)
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    scope.launch {
                        val id = "manual_${System.currentTimeMillis()}"
                        val service = com.smartservicehub.data.models.Service(
                            id = id,
                            name = name,
                            category = category,
                            basePrice = price.toDoubleOrNull() ?: 0.0,
                            imageUrl = imageUrl,
                            description = description,
                            active = true
                        )
                        firestore.collection("services").document(id).set(service)
                        onDismiss()
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFFD700))
            ) {
                Text("Add to Database", color = Color.Black, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel", color = Color.Gray) }
        }
    )
}

@Composable
fun AdminOverview() {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            StatCard("Total Users", "1,240", Icons.Default.People, Color(0xFF2196F3), Modifier.weight(1f))
            StatCard("Active Jobs", "85", Icons.Default.Work, Color(0xFF4CAF50), Modifier.weight(1f))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            StatCard("Revenue", "₹4.2L", Icons.Default.Payments, Color(0xFFFF9800), Modifier.weight(1f))
            StatCard("Pending", "12", Icons.Default.PendingActions, Color(0xFFF44336), Modifier.weight(1f))
        }
        
        Spacer(Modifier.height(8.dp))
        Text("Recent Activity", fontWeight = FontWeight.ExtraBold, fontSize = 20.sp, color = Color.White)
        
        LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            items(5) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = Color.White.copy(alpha = 0.05f),
                    shape = RoundedCornerShape(16.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.1f))
                ) {
                    Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            modifier = Modifier.size(40.dp),
                            shape = CircleShape,
                            color = Color(0xFF00C9FF).copy(alpha = 0.1f)
                        ) {
                            Icon(Icons.Default.Notifications, null, tint = Color(0xFF00C9FF), modifier = Modifier.padding(8.dp))
                        }
                        Spacer(Modifier.width(16.dp))
                        Column {
                            Text("New Booking #${1000 + it}", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = Color.White)
                            Text("User: John Doe • Service: AC Repair", fontSize = 12.sp, color = Color.Gray)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun StatCard(label: String, value: String, icon: ImageVector, color: Color, modifier: Modifier) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(24.dp),
        color = Color.White.copy(alpha = 0.05f),
        border = androidx.compose.foundation.BorderStroke(1.dp, color.copy(alpha = 0.3f))
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Icon(icon, null, tint = color, modifier = Modifier.size(24.dp))
            Spacer(Modifier.height(16.dp))
            Text(value, fontSize = 26.sp, fontWeight = FontWeight.Black, color = Color.White)
            Text(label, fontSize = 12.sp, color = Color.Gray, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable fun AdminUserManagement() { Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { Text("User Management Logic Ready", color = Color.Gray) } }
@Composable fun AdminProviderManagement() { Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { Text("Provider Moderation Logic Ready", color = Color.Gray) } }
@Composable fun AdminBookingManagement() { Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { Text("Full Booking Control Logic Ready", color = Color.Gray) } }
