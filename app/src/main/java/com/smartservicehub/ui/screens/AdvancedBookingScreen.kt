package com.smartservicehub.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.AsyncImage
import com.smartservicehub.data.model.Address
import com.smartservicehub.ui.components.StandardBackground
import com.smartservicehub.ui.viewmodel.AdvancedBookingViewModel
import com.smartservicehub.shared.theme.AppYellow

@OptIn(ExperimentalMaterial3Api::class, ExperimentalAnimationApi::class)
@Composable
fun AdvancedBookingScreen(
    serviceId: String? = null,
    onBack: () -> Unit,
    onSuccess: (String) -> Unit,
    viewModel: AdvancedBookingViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    
    LaunchedEffect(serviceId) {
        if (serviceId != null && serviceId != "cart") {
            viewModel.loadService(serviceId)
        }
    }

    StandardBackground(starCount = 30) {
        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                CenterAlignedTopAppBar(
                    title = {
                        Text(
                            "Secure Booking",
                            fontWeight = FontWeight.Black,
                            color = Color.White,
                            letterSpacing = 1.sp
                        )
                    },
                    navigationIcon = {
                        IconButton(onClick = onBack) {
                            Icon(Icons.Default.ArrowBack, null, tint = Color.White)
                        }
                    },
                    colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = Color.Transparent)
                )
            },
            bottomBar = {
                if (uiState.currentStep < 5) {
                    BottomCheckoutBar(uiState, onBook = { viewModel.createBooking() }, onNext = { viewModel.setStep(uiState.currentStep + 1) })
                }
            }
        ) { padding ->
            Box(Modifier.padding(padding).fillMaxSize()) {
                AnimatedContent(
                    targetState = uiState.currentStep,
                    transitionSpec = {
                        slideInHorizontally { if (targetState > initialState) it else -it } + fadeIn() with
                        slideOutHorizontally { if (targetState > initialState) -it else it } + fadeOut()
                    }
                ) { step ->
                    when (step) {
                        1 -> ServiceDetailStep(uiState)
                        2 -> DateTimeStep(uiState, viewModel)
                        3 -> AddressSelectionStep(uiState, viewModel)
                        4 -> PaymentSummaryStep(uiState, viewModel)
                        5 -> BookingSuccessStep(onSuccess)
                    }
                }
                
                if (uiState.isLoading) {
                    Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.5f)), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = Color(0xFFFFD700))
                    }
                }
            }
        }
    }
}

@Composable
fun StepIndicator(currentStep: Int) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        repeat(4) { index ->
            val step = index + 1
            Box(
                modifier = Modifier
                    .size(if (step == currentStep) 12.dp else 8.dp)
                    .clip(CircleShape)
                    .background(if (step <= currentStep) Color(0xFFFFD700) else Color.Gray.copy(alpha = 0.5f))
            )
            if (index < 3) {
                Box(modifier = Modifier.width(30.dp).height(2.dp).background(if (step < currentStep) Color(0xFFFFD700) else Color.Gray.copy(alpha = 0.3f)))
            }
        }
    }
}

@Composable
fun ServiceDetailStep(uiState: com.smartservicehub.ui.viewmodel.BookingUiState) {
    Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp)) {
        StepIndicator(1)
        Spacer(Modifier.height(24.dp))
        
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            color = Color.White.copy(alpha = 0.05f),
            border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.1f))
        ) {
            Column(Modifier.padding(20.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    AsyncImage(
                        model = uiState.selectedService?.imageUrl,
                        contentDescription = null,
                        modifier = Modifier.size(80.dp).clip(RoundedCornerShape(16.dp)),
                        contentScale = ContentScale.Crop
                    )
                    Spacer(Modifier.width(16.dp))
                    Column {
                        Text(uiState.selectedService?.name ?: "Loading...", fontSize = 20.sp, fontWeight = FontWeight.Black, color = Color.White)
                        Text(uiState.selectedService?.category ?: "", color = AppYellow, fontSize = 14.sp)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Star, null, tint = Color(0xFFFFD700), modifier = Modifier.size(14.dp))
                            Text(" ${String.format("%.1f", uiState.selectedService?.rating ?: 0f)}", color = Color.Gray, fontSize = 12.sp)
                        }
                    }
                }
                
                Spacer(Modifier.height(20.dp))
                Divider(color = Color.White.copy(alpha = 0.1f))
                Spacer(Modifier.height(20.dp))
                
                Text("Service Inclusions", fontWeight = FontWeight.Bold, color = Color.White)
                uiState.selectedService?.inclusions?.forEach { 
                    Row(Modifier.padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Check, null, tint = Color.Green, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(it, color = Color.LightGray, fontSize = 14.sp)
                    }
                }
            }
        }
        
        Spacer(Modifier.height(20.dp))
        Text("Amazon-Style Reliability", fontSize = 12.sp, color = Color.Gray, modifier = Modifier.align(Alignment.CenterHorizontally))
    }
}

@Composable
fun DateTimeStep(uiState: com.smartservicehub.ui.viewmodel.BookingUiState, viewModel: AdvancedBookingViewModel) {
    Column(modifier = Modifier.fillMaxSize().padding(20.dp)) {
        StepIndicator(2)
        Spacer(Modifier.height(24.dp))
        Text("Select Preferred Slot", fontSize = 22.sp, fontWeight = FontWeight.Black, color = Color.White)
        Spacer(Modifier.height(16.dp))
        
        val dates = listOf("Tomorrow, 12 Jan", "Tue, 13 Jan", "Wed, 14 Jan", "Thu, 15 Jan")
        LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            items(dates) { date ->
                val isSelected = uiState.selectedDate == date
                Surface(
                    modifier = Modifier.clickable { viewModel.selectDate(date) },
                    shape = RoundedCornerShape(16.dp),
                    color = if(isSelected) Color(0xFFFFD700) else Color.White.copy(alpha = 0.05f),
                    border = if(isSelected) null else androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.1f))
                ) {
                    Text(date, modifier = Modifier.padding(16.dp), color = if(isSelected) Color.Black else Color.White, fontWeight = FontWeight.Bold)
                }
            }
        }
        
        Spacer(Modifier.height(24.dp))
        Text("Available Times", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.White)
        Spacer(Modifier.height(16.dp))
        
        val times = listOf("09:00 AM", "11:30 AM", "02:00 PM", "04:30 PM", "07:00 PM")
        FlowRow(Modifier.fillMaxWidth(), mainAxisSpacing = 8.dp, crossAxisSpacing = 8.dp) {
            times.forEach { time ->
                val isSelected = uiState.selectedTime == time
                Surface(
                    modifier = Modifier.clickable { viewModel.selectTime(time) },
                    shape = CircleShape,
                    color = if(isSelected) Color(0xFFFFD700) else Color.White.copy(alpha = 0.05f)
                ) {
                    Text(time, modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp), color = if(isSelected) Color.Black else Color.White)
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FlowRow(modifier: Modifier = Modifier, mainAxisSpacing: androidx.compose.ui.unit.Dp = 0.dp, crossAxisSpacing: androidx.compose.ui.unit.Dp = 0.dp, content: @Composable () -> Unit) {
    androidx.compose.foundation.layout.FlowRow(modifier, horizontalArrangement = Arrangement.spacedBy(mainAxisSpacing), verticalArrangement = Arrangement.spacedBy(crossAxisSpacing)) { content() }
}

@Composable
fun AddressSelectionStep(uiState: com.smartservicehub.ui.viewmodel.BookingUiState, viewModel: AdvancedBookingViewModel) {
    Column(modifier = Modifier.fillMaxSize().padding(20.dp)) {
        StepIndicator(3)
        Spacer(Modifier.height(24.dp))
        Text("Delivery Address", fontSize = 22.sp, fontWeight = FontWeight.Black, color = Color.White)
        Spacer(Modifier.height(16.dp))
        
        Surface(
            modifier = Modifier.fillMaxWidth().clickable { viewModel.selectAddress(Address("Home", "123, Cyber Tower, Hitech City, Hyderabad", "17.4483", "78.3915")) },
            shape = RoundedCornerShape(20.dp),
            color = Color.White.copy(alpha = 0.05f),
            border = androidx.compose.foundation.BorderStroke(1.dp, if(uiState.selectedAddress != null) Color(0xFFFFD700) else Color.White.copy(alpha = 0.1f))
        ) {
            Row(Modifier.padding(20.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Home, null, tint = AppYellow)
                Spacer(Modifier.width(16.dp))
                Column(Modifier.weight(1f)) {
                    Text("Home", fontWeight = FontWeight.Bold, color = Color.White)
                    Text("123, Cyber Tower, Hitech City, Hyderabad", fontSize = 13.sp, color = Color.Gray)
                }
                if (uiState.selectedAddress != null) Icon(Icons.Default.CheckCircle, null, tint = Color(0xFFFFD700))
            }
        }
        
        Spacer(Modifier.height(16.dp))
        TextButton(onClick = { }, modifier = Modifier.align(Alignment.CenterHorizontally)) {
            Icon(Icons.Default.Add, null)
            Spacer(Modifier.width(8.dp))
            Text("Add New Address")
        }
    }
}

@Composable
fun PaymentSummaryStep(uiState: com.smartservicehub.ui.viewmodel.BookingUiState, viewModel: AdvancedBookingViewModel) {
    Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp)) {
        StepIndicator(4)
        Spacer(Modifier.height(24.dp))
        Text("Final Confirmation", fontSize = 22.sp, fontWeight = FontWeight.Black, color = Color.White)
        
        Spacer(Modifier.height(16.dp))
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            color = Color.White.copy(alpha = 0.05f),
            border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.1f))
        ) {
            Column(Modifier.padding(20.dp)) {
                DetailRow("Service", uiState.selectedService?.name ?: "")
                DetailRow("Date", uiState.selectedDate)
                DetailRow("Time", uiState.selectedTime)
                DetailRow("Address", uiState.selectedAddress?.label ?: "")
                
                Spacer(Modifier.height(16.dp))
                Divider(color = Color.White.copy(alpha = 0.1f))
                Spacer(Modifier.height(16.dp))
                
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Grand Total", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    Text("₹${uiState.selectedService?.basePrice?.toInt()}", fontSize = 22.sp, fontWeight = FontWeight.Black, color = AppYellow)
                }
            }
        }
        
        Spacer(Modifier.height(24.dp))
        Text("By placing this order, you agree to our Service Terms & Conditions.", fontSize = 11.sp, color = Color.Gray, modifier = Modifier.align(Alignment.CenterHorizontally))
    }
}

@Composable
fun DetailRow(label: String, value: String) {
    Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, color = Color.Gray, fontSize = 14.sp)
        Text(value, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
    }
}

@Composable
fun BookingSuccessStep(onSuccess: (String) -> Unit) {
    Column(modifier = Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
        Surface(
            modifier = Modifier.size(100.dp),
            shape = CircleShape,
            color = Color(0xFF4CAF50).copy(alpha = 0.1f)
        ) {
            Icon(Icons.Default.CheckCircle, null, tint = Color(0xFF4CAF50), modifier = Modifier.size(60.dp).padding(16.dp))
        }
        Spacer(Modifier.height(24.dp))
        Text("Booking Confirmed!", fontSize = 28.sp, fontWeight = FontWeight.Black, color = Color.White)
        Text("A professional will be assigned shortly.", color = Color.Gray)
        Spacer(Modifier.height(40.dp))
        Button(
            onClick = { onSuccess("booking_success") },
            colors = ButtonDefaults.buttonColors(containerColor = Color.White.copy(alpha = 0.1f)),
            modifier = Modifier.width(200.dp),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text("Go to Bookings", color = Color.White)
        }
    }
}

@Composable
fun BottomCheckoutBar(uiState: com.smartservicehub.ui.viewmodel.BookingUiState, onBook: () -> Unit, onNext: () -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = Color(0xFF1A1A1A).copy(alpha = 0.95f),
        border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.1f)),
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
    ) {
        Row(
            modifier = Modifier.padding(24.dp).navigationBarsPadding(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text("Total Amount", fontSize = 12.sp, color = Color.Gray)
                Text("₹${uiState.selectedService?.basePrice?.toInt() ?: 0}", fontSize = 20.sp, fontWeight = FontWeight.Black, color = Color.White)
            }
            
            val isComplete = when(uiState.currentStep) {
                1 -> true
                2 -> uiState.selectedDate.isNotEmpty() && uiState.selectedTime.isNotEmpty()
                3 -> uiState.selectedAddress != null
                4 -> true
                else -> false
            }

            Button(
                onClick = { if (uiState.currentStep == 4) onBook() else onNext() },
                enabled = isComplete,
                colors = ButtonDefaults.buttonColors(containerColor = if (uiState.currentStep == 4) Color(0xFFFFD700) else Color.White),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.width(160.dp).height(50.dp)
            ) {
                Text(
                    if (uiState.currentStep == 4) "Place Order" else "Continue",
                    color = Color.Black,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
