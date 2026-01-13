package com.smartservicehub.ui

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.navigation.NavType
import androidx.navigation.compose.*
import androidx.navigation.navArgument
import com.smartservicehub.data.models.UserRole
import com.smartservicehub.navigation.Screen
import com.smartservicehub.shared.ui.screens.chat.OrderChatScreen
import com.smartservicehub.ui.components.BottomNavBar
import com.smartservicehub.ui.screens.AdminDashboardScreen
import com.smartservicehub.ui.screens.AdvancedBookingScreen
import com.smartservicehub.ui.screens.AuthScreen
import com.smartservicehub.ui.screens.SignUpScreen
import com.smartservicehub.ui.screens.BookingsScreen
import com.smartservicehub.ui.screens.CallProScreen
import com.smartservicehub.ui.screens.CartScreen
import com.smartservicehub.ui.screens.ChatIntroScreen
import com.smartservicehub.ui.screens.ChatScreen as AIChatScreen
import com.smartservicehub.ui.screens.CommunityScreen
import com.smartservicehub.ui.screens.HomeScreen
import com.smartservicehub.ui.screens.LocationSelectionScreen
import com.smartservicehub.ui.screens.NotificationScreen
import com.smartservicehub.ui.screens.ProfileScreen
import com.smartservicehub.ui.screens.ProviderEarningsScreen
import com.smartservicehub.ui.screens.ServiceDetailScreen
import com.smartservicehub.ui.screens.SplashScreen
import com.smartservicehub.ui.screens.TrackOrderScreen
import com.smartservicehub.ui.screens.shorts.ShortsUploadScreen
import com.smartservicehub.ui.screens.CategoryDetailScreen
import com.smartservicehub.ui.screens.ShortsFeedScreen

@Composable
fun SmartServiceHubApp() {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val bottomBarRoutes = listOf(Screen.Home.route, Screen.Shorts.route, "bookings", "profile")
    val showBottomBar = currentRoute in bottomBarRoutes

    var hasSeenChatIntro by rememberSaveable { mutableStateOf(false) }
    val firebaseAuth = com.google.firebase.auth.FirebaseAuth.getInstance()
    var isLoggedIn by remember { mutableStateOf(firebaseAuth.currentUser != null) }

    var currentLocation by rememberSaveable { mutableStateOf("Select") }

    Scaffold(
            bottomBar = {
                if (showBottomBar && currentRoute != null) {
                    BottomNavBar(
                            currentRoute = currentRoute,
                            onNavigate = { route ->
                                navController.navigate(route) {
                                    popUpTo(Screen.Home.route) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                    )
                }
            }
    ) { innerPadding ->
        NavHost(
                navController = navController,
                startDestination = Screen.Splash.route,
                modifier = Modifier.padding(innerPadding)
        ) {
            composable(Screen.Splash.route) {
                SplashScreen(
                        onNavigate = {
                            if (isLoggedIn) {
                                navController.navigate(Screen.Home.route) {
                                    popUpTo(Screen.Splash.route) { inclusive = true }
                                }
                            } else {
                                navController.navigate("auth") {
                                    popUpTo(Screen.Splash.route) { inclusive = true }
                                }
                            }
                        }
                )
            }

            composable("auth") {
                AuthScreen(
                        onAuthSuccess = {
                            isLoggedIn = true
                            navController.navigate(Screen.Home.route) {
                                popUpTo("auth") { inclusive = true }
                            }
                        },
                        onNavigateToSignUp = {
                            navController.navigate("signup")
                        }
                )
            }

            composable("signup") {
                SignUpScreen(
                    onBackToLogin = {
                        navController.popBackStack()
                    },
                    onSignUpSuccess = {
                        isLoggedIn = true
                        navController.navigate(Screen.Home.route) {
                            popUpTo("signup") { inclusive = true }
                        }
                    }
                )
            }

            composable(Screen.Home.route) {
                HomeScreen(
                        currentLocation = currentLocation,
                        onServiceClick = { serviceId ->
                            navController.navigate(Screen.ServiceDetail.createRoute(serviceId))
                        },
                        onLocationClick = {
                            navController.navigate(Screen.LocationSelection.route)
                        },
                        onCartClick = { navController.navigate("cart") },
                        onNotificationClick = { navController.navigate("notifications") },
                        onChatClick = { navController.navigate("chat") },
                        onCategoryClick = { categoryId ->
                            navController.navigate("category_detail/$categoryId")
                        }
                )
            }

            composable(
                "category_detail/{categoryId}",
                arguments = listOf(navArgument("categoryId") { type = NavType.StringType })
            ) { backStackEntry ->
                val categoryId = backStackEntry.arguments?.getString("categoryId") ?: ""
                CategoryDetailScreen(
                    categoryId = categoryId,
                    onBackClick = { navController.popBackStack() },
                    onServiceClick = { serviceId ->
                        navController.navigate(Screen.ServiceDetail.createRoute(serviceId))
                    },
                    onProviderCall = { providerId ->
                        // Handle provider call
                    }
                )
            }

            composable(
                    Screen.ServiceDetail.route,
                    arguments = listOf(navArgument("serviceId") { type = NavType.StringType })
            ) { backStackEntry ->
                ServiceDetailScreen(
                        serviceId = backStackEntry.arguments?.getString("serviceId"),
                        onBack = { navController.popBackStack() },
                        onBookNow = { serviceId ->
                            navController.navigate("advanced_booking/$serviceId")
                        },
                        onNavigate = { id ->
                            navController.navigate(Screen.ServiceDetail.createRoute(id))
                        }
                )
            }

            composable("advanced_booking/{serviceId}") { backStackEntry ->
                AdvancedBookingScreen(
                        serviceId = backStackEntry.arguments?.getString("serviceId"),
                        onBack = { navController.popBackStack() },
                        onSuccess = { bookingId ->
                            navController.navigate("bookings") { popUpTo(Screen.Home.route) }
                        }
                )
            }

            composable("cart") {
                CartScreen(
                        onBack = { navController.popBackStack() },
                        onCheckout = { navController.navigate("advanced_booking/cart") }
                )
            }

            composable(Screen.Shorts.route) {
                ShortsFeedScreen(
                    onBack = { navController.popBackStack() },
                    onProfileClick = { /* Navigate to creator profile */ }
                )
            }

            composable("bookings") {
                BookingsScreen(
                        onTrackOrder = { bookingId ->
                            navController.navigate(Screen.TrackOrder.createRoute(bookingId))
                        },
                        onCallPro = { bookingId ->
                            navController.navigate(Screen.CallPro.createRoute(bookingId))
                        },
                        onChat = { id -> navController.navigate("booking_chat/$id") }
                )
            }

            composable("profile") {
                ProfileScreen(
                        onLogout = {
                            isLoggedIn = false
                            navController.navigate("auth") {
                                popUpTo(Screen.Home.route) { inclusive = true }
                            }
                        },
                        onNavigate = { route -> navController.navigate(route) }
                )
            }

            composable("chat") {
                if (hasSeenChatIntro) {
                    AIChatScreen(
                            onBack = { navController.popBackStack() },
                            onNavigate = { route -> navController.navigate(route) }
                    )
                } else {
                    ChatIntroScreen(onStartClick = { hasSeenChatIntro = true })
                }
            }

            composable("admin_dashboard") {
                AdminDashboardScreen(onBack = { navController.popBackStack() })
            }
            composable("provider_earnings") {
                ProviderEarningsScreen(onBack = { navController.popBackStack() })
            }
            composable("notifications") {
                NotificationScreen(onBack = { navController.popBackStack() })
            }
            composable("community") { CommunityScreen(onBack = { navController.popBackStack() }) }

            composable(Screen.LocationSelection.route) {
                LocationSelectionScreen(
                        onBack = { navController.popBackStack() },
                        onLocationSaved = { address ->
                            currentLocation = address.split(",").firstOrNull() ?: "Selected"
                            navController.popBackStack()
                        }
                )
            }

            composable("booking_chat/{orderId}") { backStackEntry ->
                val orderId = backStackEntry.arguments?.getString("orderId") ?: ""
                OrderChatScreen(
                        orderId = orderId,
                        currentUserId = firebaseAuth.currentUser?.uid ?: "",
                        userRole = UserRole.CUSTOMER,
                        onBack = { navController.popBackStack() }
                )
            }

            composable(Screen.ShortsUpload.route) {
                ShortsUploadScreen(onBack = { navController.popBackStack() })
            }

            composable(
                    Screen.TrackOrder.route,
                    arguments = listOf(navArgument("bookingId") { type = NavType.StringType })
            ) { backStackEntry ->
                TrackOrderScreen(
                        bookingId = backStackEntry.arguments?.getString("bookingId"),
                        onBack = { navController.popBackStack() },
                        onCallClick = {
                            val id = backStackEntry.arguments?.getString("bookingId") ?: "unknown"
                            navController.navigate(Screen.CallPro.createRoute(id))
                        },
                        onChatClick = { bookingId ->
                            navController.navigate("booking_chat/$bookingId")
                        }
                )
            }

            composable(
                    Screen.CallPro.route,
                    arguments = listOf(navArgument("bookingId") { type = NavType.StringType })
            ) { backStackEntry ->
                CallProScreen(
                        bookingId = backStackEntry.arguments?.getString("bookingId"),
                        onBack = { navController.popBackStack() }
                )
            }
        }
    }
}
