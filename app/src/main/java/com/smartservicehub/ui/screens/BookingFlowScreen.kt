package com.smartservicehub.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import com.smartservicehub.ui.components.PriceBreakup

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookingFlowScreen(
    serviceId: String?,
    onBack: () -> Unit,
    onSuccess: () -> Unit
) {
    var step by remember { mutableStateOf(1) }
    var selectedDate by remember { mutableStateOf("Jan 10, 2026") }
    var selectedTime by remember { mutableStateOf("") }
    var isProcessing by remember { mutableStateOf(false) }

    val dates = listOf("Jan 10, 2026", "Jan 11, 2026", "Jan 12, 2026", "Jan 13, 2026")
    val times = listOf("10:00 AM", "12:00 PM", "02:00 PM", "04:00 PM", "06:00 PM")

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Checkout") },
                navigationIcon = {
                    IconButton(onClick = { if (step > 1) step-- else onBack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        Column(modifier = Modifier.padding(padding).fillMaxSize().padding(16.dp)) {
            // Progress Header
            Row(modifier = Modifier.fillMaxWidth().padding(bottom = 24.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                BookingStepIndicator(label = "Schedule", active = step >= 1)
                BookingStepIndicator(label = "Address", active = step >= 2)
                BookingStepIndicator(label = "Payment", active = step >= 3)
            }

            when (step) {
                1 -> {
                    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                        Text("Select Date", fontWeight = FontWeight.Bold)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            dates.forEach { date ->
                                FilterChip(
                                    selected = selectedDate == date,
                                    onClick = { selectedDate = date },
                                    label = { Text(date) }
                                )
                            }
                        }
                        Text("Select Time", fontWeight = FontWeight.Bold)
                        LazyVerticalGrid(columns = GridCells.Fixed(3), verticalArrangement = Arrangement.spacedBy(8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.height(150.dp)) {
                            items(times) { time ->
                                FilterChip(
                                    selected = selectedTime == time,
                                    onClick = { selectedTime = time },
                                    label = { Text(time) }
                                )
                            }
                        }
                        Spacer(Modifier.weight(1f))
                        Button(onClick = { step = 2 }, modifier = Modifier.fillMaxWidth(), enabled = selectedTime.isNotEmpty()) {
                            Text("Next: Address Selection")
                        }
                    }
                }
                2 -> {
                    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                        Text("Select Service Address", fontWeight = FontWeight.Bold)
                        AddressCard(label = "Home", address = "Flat 402, Royal Residency, Indiranagar, Bangalore", selected = true)
                        AddressCard(label = "Office", address = "WeWork Galaxy, MG Road, Bangalore", selected = false)
                        
                        Spacer(Modifier.weight(1f))
                        Button(onClick = { step = 3 }, modifier = Modifier.fillMaxWidth()) {
                            Text("Next: Payment Summary")
                        }
                    }
                }
                3 -> {
                    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                        Text("Payment Summary", fontWeight = FontWeight.Bold)
                        PriceBreakup(
                            subTotal = 1999.0,
                            taxAmount = 1999.0 * 0.18,
                            serviceFee = 49.0,
                            finalTotal = 1999.0 * 1.18 + 49.0
                        )
                        
                        Spacer(Modifier.weight(1f))
                        Button(
                            onClick = {
                                isProcessing = true
                            },
                            modifier = Modifier.fillMaxWidth().height(56.dp)
                        ) {
                            if (isProcessing) CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
                            else Text("Pay & Confirm Booking")
                        }
                    }
                }
            }
        }
    }

    if (isProcessing) {
        LaunchedEffect(Unit) {
            delay(2000)
            isProcessing = false
            onSuccess()
        }
    }
}

@Composable
fun BookingStepIndicator(label: String, active: Boolean) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(modifier = Modifier.size(24.dp).background(if (active) MaterialTheme.colorScheme.primary else Color.Gray.copy(alpha = 0.3f), RoundedCornerShape(12.dp)), contentAlignment = Alignment.Center) {
            if (active) Icon(Icons.Default.CheckCircle, null, tint = Color.White, modifier = Modifier.size(16.dp))
        }
        Text(label, fontSize = 10.sp, color = if (active) MaterialTheme.colorScheme.primary else Color.Gray)
    }
}

@Composable
fun AddressCard(label: String, address: String, selected: Boolean) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface),
        border = if (selected) null else androidx.compose.foundation.BorderStroke(1.dp, Color.Gray.copy(alpha = 0.2f)),
        modifier = Modifier.fillMaxWidth().clickable { }
    ) {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.LocationOn, null, tint = MaterialTheme.colorScheme.primary)
            Spacer(Modifier.width(16.dp))
            Column {
                Text(label, fontWeight = FontWeight.Bold)
                Text(address, fontSize = 13.sp, color = Color.Gray)
            }
        }
    }
}
