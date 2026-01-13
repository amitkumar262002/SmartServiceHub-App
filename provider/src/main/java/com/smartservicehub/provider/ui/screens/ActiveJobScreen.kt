package com.smartservicehub.provider.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.Navigation
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.*
import com.smartservicehub.data.models.OrderStatus
import com.smartservicehub.provider.ui.viewmodel.ActiveJobViewModel
import com.smartservicehub.shared.theme.PrimaryOrange
import com.smartservicehub.shared.theme.SuccessGreen

@Composable
fun ActiveJobScreen(
        onChat: (String) -> Unit,
        onBack: () -> Unit, // Usually no back, but maybe home
        viewModel: ActiveJobViewModel = hiltViewModel()
) {
        val order by viewModel.order.collectAsState()
        val context = LocalContext.current

        // Default Delhi location
        val defaultPos = LatLng(28.6139, 77.2090)
        val cameraPositionState = rememberCameraPositionState {
                position = CameraPosition.fromLatLngZoom(defaultPos, 15f)
        }

        LaunchedEffect(order) {
                order?.providerLocation?.let { loc ->
                        cameraPositionState.position =
                                CameraPosition.fromLatLngZoom(
                                        LatLng(loc.latitude, loc.longitude),
                                        15f
                                )
                }
        }

        Scaffold(containerColor = Color.Black) { padding ->
                Box(modifier = Modifier.fillMaxSize().padding(padding)) {
                        // Map Layer
                        GoogleMap(
                                modifier = Modifier.fillMaxSize(),
                                cameraPositionState = cameraPositionState
                        ) {
                                order?.let { o ->
                                        Marker(
                                                state =
                                                        MarkerState(
                                                                position =
                                                                        LatLng(
                                                                                o.latitude,
                                                                                o.longitude
                                                                        )
                                                        ),
                                                title = "Customer"
                                        )
                                        o.providerLocation?.let { p ->
                                                // Provider Marker
                                                Marker(
                                                        state =
                                                                MarkerState(
                                                                        position =
                                                                                LatLng(
                                                                                        p.latitude,
                                                                                        p.longitude
                                                                                )
                                                                ),
                                                        title = "You",
                                                        icon =
                                                                com.google.android.gms.maps.model
                                                                        .BitmapDescriptorFactory
                                                                        .defaultMarker(
                                                                                com.google.android
                                                                                        .gms.maps
                                                                                        .model
                                                                                        .BitmapDescriptorFactory
                                                                                        .HUE_ORANGE
                                                                        )
                                                )
                                        }
                                }
                        }

                        // Bottom Sheet / Card
                        Column(
                                modifier =
                                        Modifier.align(Alignment.BottomCenter)
                                                .fillMaxWidth()
                                                .background(
                                                        MaterialTheme.colorScheme.surface,
                                                        shape = MaterialTheme.shapes.large
                                                )
                                                .padding(16.dp)
                        ) {
                                order?.let { activeOrder ->
                                        Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                        ) {
                                                Column {
                                                        Text(
                                                                text = activeOrder.status.name,
                                                                style =
                                                                        MaterialTheme.typography
                                                                                .labelMedium,
                                                                color = PrimaryOrange
                                                        )
                                                        Text(
                                                                text = "En Route to Customer",
                                                                style =
                                                                        MaterialTheme.typography
                                                                                .titleMedium,
                                                                color = Color.White,
                                                                fontWeight = FontWeight.Bold
                                                        )
                                                }
                                                IconButton(onClick = { /* Call Action */}) {
                                                        Icon(
                                                                Icons.Default.Call,
                                                                contentDescription = "Call",
                                                                tint = SuccessGreen
                                                        )
                                                }
                                        }

                                        Spacer(modifier = Modifier.height(16.dp))

                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                                Button(
                                                        onClick = { onChat(activeOrder.orderId) },
                                                        colors =
                                                                ButtonDefaults.buttonColors(
                                                                        containerColor =
                                                                                MaterialTheme
                                                                                        .colorScheme
                                                                                        .surfaceVariant
                                                                ),
                                                        modifier = Modifier.weight(1f)
                                                ) {
                                                        Icon(
                                                                Icons.Default.Chat,
                                                                contentDescription = null
                                                        )
                                                        Spacer(modifier = Modifier.width(8.dp))
                                                        Text("Chat", color = Color.White)
                                                }
                                                Button(
                                                        onClick = { /* Navigate Intent */},
                                                        colors =
                                                                ButtonDefaults.buttonColors(
                                                                        containerColor =
                                                                                MaterialTheme
                                                                                        .colorScheme
                                                                                        .surfaceVariant
                                                                ),
                                                        modifier = Modifier.weight(1f)
                                                ) {
                                                        Icon(
                                                                Icons.Default.Navigation,
                                                                contentDescription = null
                                                        )
                                                        Spacer(modifier = Modifier.width(8.dp))
                                                        Text("Navigate", color = Color.White)
                                                }
                                        }

                                        Spacer(modifier = Modifier.height(16.dp))

                                        // Status Action Button
                                        val actionText =
                                                when (activeOrder.status) {
                                                        OrderStatus.ACCEPTED -> "START JOURNEY"
                                                        OrderStatus.ON_THE_WAY ->
                                                                "ARRIVED" // Or "Start Job"
                                                        OrderStatus.ASSIGNED -> "ACCEPT"
                                                        else -> "COMPLETE JOB"
                                                }

                                        Button(
                                                onClick = {
                                                        val nextStatus =
                                                                when (activeOrder.status) {
                                                                        OrderStatus.ACCEPTED ->
                                                                                OrderStatus
                                                                                        .ON_THE_WAY
                                                                        OrderStatus.ON_THE_WAY ->
                                                                                OrderStatus
                                                                                        .COMPLETED // Simplification
                                                                        else ->
                                                                                OrderStatus
                                                                                        .COMPLETED
                                                                }
                                                        viewModel.updateStatus(nextStatus)
                                                        if (nextStatus == OrderStatus.COMPLETED) {
                                                                onBack() // Go back to dashboard
                                                        }
                                                },
                                                colors =
                                                        ButtonDefaults.buttonColors(
                                                                containerColor = PrimaryOrange
                                                        ),
                                                modifier = Modifier.fillMaxWidth().height(56.dp)
                                        ) {
                                                Text(
                                                        actionText,
                                                        color = Color.Black,
                                                        fontWeight = FontWeight.Bold
                                                )
                                        }
                                }
                        }
                }
        }
}
