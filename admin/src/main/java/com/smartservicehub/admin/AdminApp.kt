package com.smartservicehub.admin

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.smartservicehub.admin.ui.screens.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminApp() {
    val navController = rememberNavController()
    val currentRoute = navController.currentBackStackEntryAsState().value?.destination?.route
    
    Scaffold(
        bottomBar = {
            if (currentRoute != "login") {
                AdminBottomBar(navController = navController, currentRoute = currentRoute)
            }
        }
    ) { paddingValues ->
        NavHost(
            navController = navController,
            startDestination = "dashboard",
            modifier = Modifier.padding(paddingValues)
        ) {
            composable("login") {
                AdminLoginScreen(
                    onLoginSuccess = {
                        navController.navigate("dashboard") {
                            popUpTo("login") { inclusive = true }
                        }
                    }
                )
            }
            
            composable("dashboard") {
                DashboardScreen(
                    onNavigateToUsers = { navController.navigate("users") },
                    onNavigateToOrders = { navController.navigate("orders") },
                    onNavigateToProviders = { navController.navigate("providers") }
                )
            }
            
            composable("users") {
                UsersScreen()
            }
            
            composable("orders") {
                OrdersScreen()
            }
            
            composable("providers") {
                ProvidersScreen()
            }
            
            composable("services") {
                ServicesScreen()
            }
            
            composable("analytics") {
                AnalyticsScreen()
            }
            
            composable("settings") {
                SettingsScreen()
            }
        }
    }
}

@Composable
fun AdminBottomBar(
    navController: NavHostController,
    currentRoute: String?
) {
    NavigationBar {
        val items = listOf(
            BottomNavItem("dashboard", "Dashboard", Icons.Default.Dashboard),
            BottomNavItem("users", "Users", Icons.Default.People),
            BottomNavItem("orders", "Orders", Icons.Default.ShoppingCart),
            BottomNavItem("providers", "Providers", Icons.Default.Work),
            BottomNavItem("analytics", "Analytics", Icons.Default.Analytics)
        )
        
        items.forEach { item ->
            NavigationBarItem(
                icon = { Icon(item.icon, contentDescription = item.label) },
                label = { Text(item.label) },
                selected = currentRoute == item.route,
                onClick = {
                    navController.navigate(item.route) {
                        popUpTo(navController.graph.startDestinationId) {
                            saveState = true
                        }
                        launchSingleTop = true
                        restoreState = true
                    }
                }
            )
        }
    }
}

data class BottomNavItem(
    val route: String,
    val label: String,
    val icon: androidx.compose.ui.graphics.vector.ImageVector
)
