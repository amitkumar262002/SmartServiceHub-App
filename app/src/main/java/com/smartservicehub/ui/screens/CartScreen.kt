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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.AsyncImage
import com.smartservicehub.data.model.CartItem
import com.smartservicehub.ui.components.PriceBreakup
import com.smartservicehub.ui.viewmodel.CartViewModel
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.shape.CircleShape
import com.smartservicehub.ui.components.StandardBackground

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CartScreen(
    onBack: () -> Unit,
    onCheckout: () -> Unit,
    viewModel: CartViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val cart = uiState.cart
    val isLoading = uiState.isLoading
    val haptic = androidx.compose.ui.platform.LocalHapticFeedback.current

    StandardBackground(starCount = 100) {
        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                TopAppBar(
                    title = { 
                        Column {
                            Text("My Shopping Cart", fontWeight = FontWeight.Black, color = Color.White, fontSize = 20.sp)
                            if (cart.items.isNotEmpty()) {
                                Text("${cart.items.size} Items", color = Color.Gray, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent),
                    navigationIcon = {
                        IconButton(onClick = onBack) {
                            Icon(Icons.Default.ArrowBackIosNew, contentDescription = "Back", tint = Color.White, modifier = Modifier.size(20.dp))
                        }
                    },
                    actions = {
                        IconButton(onClick = { /* Search in cart */ }) {
                            Icon(Icons.Default.Search, null, tint = Color.White)
                        }
                    }
                )
            },
            bottomBar = {
                if (cart.items.isNotEmpty()) {
                    Surface(
                        color = Color(0xFF0D1018).copy(alpha = 0.95f),
                        shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.05f))
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp)
                                .navigationBarsPadding()
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text("Grand Total", color = Color.Gray, fontSize = 12.sp, fontWeight = FontWeight.Black)
                                    Text(
                                        "₹${"%.2f".format(cart.finalTotal)}",
                                        fontSize = 28.sp,
                                        fontWeight = FontWeight.Black,
                                        color = Color.White
                                    )
                                }
                                Button(
                                    onClick = { 
                                        haptic.performHapticFeedback(androidx.compose.ui.hapticfeedback.HapticFeedbackType.LongPress)
                                        onCheckout() 
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF9F1C)),
                                    shape = RoundedCornerShape(20.dp),
                                    modifier = Modifier.height(60.dp).padding(horizontal = 8.dp)
                                ) {
                                    Text("Proceed to Book", fontWeight = FontWeight.Black, color = Color.Black, fontSize = 16.sp)
                                    Spacer(Modifier.width(10.dp))
                                    Icon(Icons.Default.ArrowForward, null, tint = Color.Black, modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                    }
                }
            }
        ) { padding ->
            if (isLoading) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = Color(0xFFFF9F1C))
                }
            } else if (cart.items.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize().padding(padding),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Surface(
                            shape = CircleShape,
                            color = Color.White.copy(alpha = 0.03f),
                            modifier = Modifier.size(120.dp)
                        ) {
                            Icon(Icons.Default.ShoppingCart, null, modifier = Modifier.padding(30.dp), tint = Color.Gray.copy(alpha = 0.3f))
                        }
                        Spacer(Modifier.height(24.dp))
                        Text("Your Amazon-style cart is empty!", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Black)
                        Text("Add items to get started", color = Color.Gray, fontSize = 14.sp)
                        Spacer(Modifier.height(32.dp))
                        Button(
                            onClick = onBack,
                            colors = ButtonDefaults.buttonColors(containerColor = Color.White.copy(alpha = 0.1f)),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Text("Shop Now", color = Color.White)
                        }
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize().padding(padding),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(20.dp)
                ) {
                    items(cart.items) { item ->
                        CartItemRow(
                            item = item,
                            onRemove = { viewModel.removeFromCart(item.serviceId) },
                            onQtyChange = { newQty -> viewModel.updateQuantity(item.serviceId, newQty) }
                        )
                    }

                    // Price Details Section
                    item {
                        Surface(
                            color = Color.White.copy(alpha = 0.03f),
                            shape = RoundedCornerShape(28.dp),
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.05f)),
                            modifier = Modifier.padding(top = 8.dp)
                        ) {
                            Column(modifier = Modifier.padding(24.dp)) {
                                Text("Price Details", fontWeight = FontWeight.Black, color = Color.White, fontSize = 18.sp)
                                Spacer(Modifier.height(20.dp))
                                PriceRow("Subtotal (${cart.items.size} items)", "₹${"%.2f".format(cart.subTotal)}")
                                PriceRow("Tax & GST (18%)", "₹${"%.2f".format(cart.taxAmount)}")
                                PriceRow("Service Fee", "₹${"%.2f".format(cart.serviceFee)}")
                                if (cart.couponDiscount > 0) {
                                    PriceRow("Discount", "-₹${"%.2f".format(cart.couponDiscount)}", Color(0xFF27AE60))
                                }
                                Divider(modifier = Modifier.padding(vertical = 16.dp), color = Color.White.copy(alpha = 0.1f))
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("Order Total", fontWeight = FontWeight.Black, fontSize = 18.sp, color = Color.White)
                                    Text("₹${"%.2f".format(cart.finalTotal)}", fontWeight = FontWeight.Black, fontSize = 18.sp, color = Color(0xFFFF9F1C))
                                }
                            }
                        }
                    }
                    
                    item { Spacer(modifier = Modifier.height(120.dp)) }
                }
            }
        }
    }
}

@Composable
fun PriceRow(label: String, value: String, valueColor: Color = Color.LightGray) {
    Row(modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, color = Color.Gray, fontSize = 14.sp)
        Text(value, color = valueColor, fontSize = 14.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun CartItemRow(item: CartItem, onRemove: () -> Unit, onQtyChange: (Int) -> Unit) {
    Surface(
        color = Color.White.copy(alpha = 0.04f),
        shape = RoundedCornerShape(28.dp),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.06f))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                AsyncImage(
                    model = item.imageUrl,
                    contentDescription = null,
                    modifier = Modifier.size(90.dp).clip(RoundedCornerShape(20.dp)).background(Color.DarkGray),
                    contentScale = androidx.compose.ui.layout.ContentScale.Crop
                )
                Spacer(Modifier.width(20.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(item.serviceName, fontWeight = FontWeight.Black, fontSize = 18.sp, color = Color.White)
                    Text("In Stock", color = Color(0xFF27AE60), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(8.dp))
                    Text("₹${item.price}", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Black)
                }
            }
            
            Spacer(Modifier.height(20.dp))
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Quantity Selector
                Surface(
                    color = Color.White.copy(alpha = 0.05f),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.1f))
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(horizontal = 4.dp)) {
                        IconButton(onClick = { onQtyChange(item.quantity - 1) }, modifier = Modifier.size(32.dp)) {
                            Icon(Icons.Default.Remove, null, tint = Color.White, modifier = Modifier.size(16.dp))
                        }
                        Text(
                            text = item.quantity.toString(),
                            color = Color.White,
                            fontWeight = FontWeight.Black,
                            modifier = Modifier.padding(horizontal = 12.dp)
                        )
                        IconButton(onClick = { onQtyChange(item.quantity + 1) }, modifier = Modifier.size(32.dp)) {
                            Icon(Icons.Default.Add, null, tint = Color.White, modifier = Modifier.size(16.dp))
                        }
                    }
                }
                
                Row {
                    TextButton(onClick = onRemove) {
                        Text("Save for Later", color = Color(0xFF00C9FF), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                    Spacer(Modifier.width(8.dp))
                    IconButton(
                        onClick = onRemove,
                        modifier = Modifier.background(Color.Red.copy(alpha = 0.1f), CircleShape).size(40.dp)
                    ) {
                        Icon(Icons.Default.Delete, contentDescription = "Remove", tint = Color.Red, modifier = Modifier.size(18.dp))
                    }
                }
            }
        }
    }
}
