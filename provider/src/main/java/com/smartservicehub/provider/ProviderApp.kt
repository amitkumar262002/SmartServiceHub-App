package com.smartservicehub.provider

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.smartservicehub.data.models.UserRole
import com.smartservicehub.provider.ui.navigation.ProviderScreen
import com.smartservicehub.provider.ui.screens.ActiveJobScreen
import com.smartservicehub.provider.ui.screens.IncomingOrderScreen
import com.smartservicehub.provider.ui.screens.NotificationScreen
import com.smartservicehub.provider.ui.screens.ProviderDashboardScreen
import com.smartservicehub.shared.ui.screens.chat.OrderChatScreen

@Composable
fun ProviderApp() {
    val navController = rememberNavController()

    // Temporary: Get ID from FirebaseAuth or use dummy until Login is implemented fully
    val currentUser = com.google.firebase.auth.FirebaseAuth.getInstance().currentUser
    val providerId = currentUser?.uid ?: "test_provider"

    Scaffold { padding ->
        NavHost(
                navController = navController,
                startDestination = ProviderScreen.Dashboard.route,
                modifier = Modifier.padding(padding)
        ) {
            composable(ProviderScreen.Dashboard.route) {
                ProviderDashboardScreen(
                        onOrderClick = { orderId ->
                            navController.navigate(
                                    ProviderScreen.IncomingOrder.createRoute(orderId)
                            )
                        },
                        onNotificationClick = {
                            navController.navigate(ProviderScreen.Notifications.route)
                        }
                )
            }

            composable(
                    route = ProviderScreen.IncomingOrder.route,
                    arguments = listOf(navArgument("orderId") { type = NavType.StringType })
            ) {
                IncomingOrderScreen(
                        onBack = { navController.popBackStack() },
                        onOrderAccepted = { orderId ->
                            navController.navigate(ProviderScreen.ActiveJob.createRoute(orderId)) {
                                popUpTo(ProviderScreen.Dashboard.route)
                            }
                        }
                )
            }

            composable(
                    route = ProviderScreen.ActiveJob.route,
                    arguments = listOf(navArgument("orderId") { type = NavType.StringType })
            ) {
                ActiveJobScreen(
                        onChat = { orderId ->
                            navController.navigate(ProviderScreen.Chat.createRoute(orderId))
                        },
                        onBack = {
                            navController.navigate(ProviderScreen.Dashboard.route) {
                                popUpTo(ProviderScreen.Dashboard.route) { inclusive = true }
                            }
                        }
                )
            }

            composable(
                    route = ProviderScreen.Chat.route,
                    arguments = listOf(navArgument("orderId") { type = NavType.StringType })
            ) { backStackEntry ->
                val orderId = backStackEntry.arguments?.getString("orderId") ?: ""
                OrderChatScreen(
                        orderId = orderId,
                        currentUserId = providerId,
                        userRole = UserRole.PROVIDER,
                        onBack = { navController.popBackStack() }
                )
            }

            composable(ProviderScreen.Notifications.route) {
                NotificationScreen(onBack = { navController.popBackStack() })
            }
        }
    }
}
