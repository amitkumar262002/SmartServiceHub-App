package com.smartservicehub.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp

sealed class BottomNavItem(val route: String, val icon: ImageVector, val label: String) {
    object Home : BottomNavItem("home", Icons.Default.Home, "Home")
    object Shorts : BottomNavItem("shorts", Icons.Default.PlayCircle, "Shorts")
    object Bookings : BottomNavItem("bookings", Icons.Default.ReceiptLong, "Bookings")
    object Profile : BottomNavItem("profile", Icons.Default.Person, "Profile")
}

@Composable
fun BottomNavBar(
    currentRoute: String,
    onNavigate: (String) -> Unit
) {
    val items = listOf(
        BottomNavItem.Home,
        BottomNavItem.Shorts,
        BottomNavItem.Bookings,
        BottomNavItem.Profile
    )

    NavigationBar(
        containerColor = Color(0xFF151515).copy(alpha = 0.95f),
        tonalElevation = 12.dp
    ) {
        items.forEach { item ->
            val selected = currentRoute == item.route
            NavigationBarItem(
                icon = { 
                    Icon(
                        item.icon, 
                        contentDescription = item.label,
                        tint = if (selected) Color(0xFFFFBF00) else Color.White.copy(alpha = 0.5f)
                    ) 
                },
                label = { 
                    Text(
                        item.label,
                        color = if (selected) Color(0xFFFFBF00) else Color.White.copy(alpha = 0.5f)
                    ) 
                },
                selected = selected,
                onClick = { onNavigate(item.route) },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = Color(0xFFFFBF00),
                    selectedTextColor = Color(0xFFFFBF00),
                    unselectedIconColor = Color.White.copy(alpha = 0.5f),
                    unselectedTextColor = Color.White.copy(alpha = 0.5f),
                    indicatorColor = Color(0xFF00CC00).copy(alpha = 0.2f)
                )
            )
        }
    }
}
