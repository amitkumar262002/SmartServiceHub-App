package com.smartservicehub.provider.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.smartservicehub.provider.ui.viewmodel.AcceptState
import com.smartservicehub.provider.ui.viewmodel.IncomingOrderViewModel
import com.smartservicehub.shared.theme.DangerRed
import com.smartservicehub.shared.theme.PrimaryOrange
import com.smartservicehub.shared.theme.SuccessGreen

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun IncomingOrderScreen(
        onBack: () -> Unit,
        onOrderAccepted: (String) -> Unit,
        viewModel: IncomingOrderViewModel = hiltViewModel()
) {
    val order by viewModel.order.collectAsState()
    val acceptState by viewModel.acceptState.collectAsState()

    // Handle side-effects (navigation)
    LaunchedEffect(acceptState) {
        if (acceptState is AcceptState.Success) {
            order?.let { onOrderAccepted(it.orderId) }
        }
    }

    Scaffold(
            topBar = {
                TopAppBar(
                        title = { Text("New Order Request", color = Color.White) },
                        navigationIcon = {
                            IconButton(onClick = onBack) {
                                Icon(
                                        Icons.Default.ArrowBack,
                                        contentDescription = "Back",
                                        tint = Color.White
                                )
                            }
                        },
                        colors =
                                TopAppBarDefaults.topAppBarColors(
                                        containerColor = MaterialTheme.colorScheme.background
                                )
                )
            },
            containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        if (order == null) {
            Box(
                    modifier = Modifier.fillMaxSize().padding(padding),
                    contentAlignment = Alignment.Center
            ) { CircularProgressIndicator(color = PrimaryOrange) }
        } else {
            val validOrder = order!!
            Column(
                    modifier = Modifier.padding(padding).fillMaxSize().padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.SpaceBetween
            ) {
                // Timer / Header
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                            text = "Expire in 00:59", // Mock timer
                            style = MaterialTheme.typography.displayMedium,
                            color = DangerRed,
                            fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(text = "Potential Earnings", color = Color.Gray)
                    Text(
                            text = "₹${validOrder.totalPrice}",
                            style = MaterialTheme.typography.displaySmall,
                            color = SuccessGreen,
                            fontWeight = FontWeight.Bold
                    )
                }

                // Details
                Card(
                        colors =
                                CardDefaults.cardColors(
                                        containerColor = MaterialTheme.colorScheme.surface
                                ),
                        modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                                "Service",
                                style = MaterialTheme.typography.labelLarge,
                                color = Color.Gray
                        )
                        Text(
                                validOrder.serviceId,
                                style = MaterialTheme.typography.titleLarge,
                                color = Color.White
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                                "Location",
                                style = MaterialTheme.typography.labelLarge,
                                color = Color.Gray
                        )
                        Text(
                                "${validOrder.latitude}, ${validOrder.longitude}",
                                style = MaterialTheme.typography.bodyLarge,
                                color = Color.White
                        )
                    }
                }

                // Actions
                Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Button(
                            onClick = onBack,
                            colors =
                                    ButtonDefaults.buttonColors(
                                            containerColor =
                                                    MaterialTheme.colorScheme.surfaceVariant
                                    ),
                            modifier = Modifier.weight(1f).height(56.dp)
                    ) { Text("Reject", color = Color.White) }

                    Button(
                            onClick = {
                                // TODO: Get real provider ID
                                val providerId =
                                        com.google.firebase.auth.FirebaseAuth.getInstance()
                                                .currentUser
                                                ?.uid
                                                ?: "test_provider"
                                viewModel.acceptOrder(providerId)
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = PrimaryOrange),
                            modifier = Modifier.weight(1f).height(56.dp),
                            enabled = acceptState !is AcceptState.Loading
                    ) {
                        if (acceptState is AcceptState.Loading) {
                            CircularProgressIndicator(
                                    modifier = Modifier.size(24.dp),
                                    color = Color.Black,
                                    strokeWidth = 2.dp
                            )
                        } else {
                            Text("ACCEPT", color = Color.Black, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}
