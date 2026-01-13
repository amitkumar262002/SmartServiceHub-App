package com.smartservicehub.admin.screen.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.smartservicehub.admin.screen.auth.AdminLoginScreen
import com.smartservicehub.admin.screen.dashboard.AdminDashboardScreen
import com.smartservicehub.admin.screen.users.UserManagementScreen
import com.smartservicehub.admin.screen.providers.ProviderManagementScreen
import com.smartservicehub.admin.screen.services.ServiceManagementScreen
import com.smartservicehub.admin.screen.orders.OrderManagementScreen
// import com.smartservicehub.admin.screen.chat.ChatMonitoringScreen
import com.smartservicehub.admin.screen.payments.PaymentsScreen
import com.smartservicehub.admin.screen.notifications.NotificationsScreen
import com.smartservicehub.admin.screen.settings.SettingsScreen

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminNavigation() {
    val navController = rememberNavController()
    var isLoggedIn by remember { mutableStateOf(false) }

    if (!isLoggedIn) {
        AdminLoginScreen(
            onLoginSuccess = { isLoggedIn = true }
        )
    } else {
        AdminMainScreen(navController = navController)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminMainScreen(navController: NavHostController) {
    var selectedItem by remember { mutableStateOf(0) }
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            AdminDrawerContent(
                selectedItem = selectedItem,
                onItemSelected = { index, route ->
                    selectedItem = index
                    navController.navigate(route)
                },
                onLogout = {
                    // Handle logout
                }
            )
        }
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color(0xFF6200EA),
                            Color(0xFF3700B3)
                        )
                    )
                )
        ) {
            // Top Bar
            TopAppBar(
                title = {
                    Text(
                        text = "SmartServiceHub Admin",
                        color = Color.White,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    IconButton(
                        onClick = { /* Open drawer */ }
                    ) {
                        Icon(
                            imageVector = Icons.Default.Menu,
                            contentDescription = "Menu",
                            tint = Color.White
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.Transparent
                )
            )

            // Navigation Content
            NavHost(
                navController = navController,
                startDestination = "dashboard"
            ) {
                composable("dashboard") {
                    AdminDashboardScreen(
                        onNavigateToUsers = { navController.navigate("users") },
                        onNavigateToProviders = { navController.navigate("providers") },
                        onNavigateToServices = { navController.navigate("services") },
                        onNavigateToOrders = { navController.navigate("orders") },
                        onNavigateToChat = { navController.navigate("chat") },
                        onNavigateToPayments = { navController.navigate("payments") },
                        onNavigateToNotifications = { navController.navigate("notifications") },
                        onNavigateToSettings = { navController.navigate("settings") }
                    )
                }
                composable("users") {
                    UserManagementScreen(
                        onNavigateToUserDetail = { userId ->
                            navController.navigate("user_detail/$userId")
                        }
                    )
                }
                composable("providers") {
                    ProviderManagementScreen(
                        onNavigateToProviderDetail = { providerId ->
                            navController.navigate("provider_detail/$providerId")
                        }
                    )
                }
                composable("services") {
                    ServiceManagementScreen(
                        onNavigateToServiceDetail = { serviceId ->
                            navController.navigate("service_detail/$serviceId")
                        }
                    )
                }
                composable("orders") {
                    OrderManagementScreen(
                        onNavigateToOrderDetail = { orderId ->
                            navController.navigate("order_detail/$orderId")
                        }
                    )
                }
                composable("chat") {
                    // ChatMonitoringScreen() // TODO: Implement ChatMonitoringScreen
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("Chat Monitoring - Coming Soon", color = Color.White)
                    }
                }
                composable("payments") {
                    PaymentsScreen()
                }
                composable("notifications") {
                    NotificationsScreen()
                }
                composable("settings") {
                    SettingsScreen()
                }
                // Detail screens
                composable("user_detail/{userId}") {
                    // User Detail Screen
                }
                composable("provider_detail/{providerId}") {
                    // Provider Detail Screen
                }
                composable("service_detail/{serviceId}") {
                    // Service Detail Screen
                }
                composable("order_detail/{orderId}") {
                    // Order Detail Screen
                }
            }
        }
    }
}

@Composable
fun AdminDrawerContent(
    selectedItem: Int,
    onItemSelected: (Int, String) -> Unit,
    onLogout: () -> Unit
) {
    val menuItems = listOf(
        DrawerItem(
            icon = Icons.Default.Dashboard,
            title = "Dashboard",
            route = "dashboard"
        ),
        DrawerItem(
            icon = Icons.Default.People,
            title = "User Management",
            route = "users"
        ),
        DrawerItem(
            icon = Icons.Default.Work,
            title = "Provider Management",
            route = "providers"
        ),
        DrawerItem(
            icon = Icons.Default.Category,
            title = "Service Management",
            route = "services"
        ),
        DrawerItem(
            icon = Icons.Default.ShoppingCart,
            title = "Order Management",
            route = "orders"
        ),
        DrawerItem(
            icon = Icons.Default.Chat,
            title = "Chat Monitoring",
            route = "chat"
        ),
        DrawerItem(
            icon = Icons.Default.Payments,
            title = "Payments & Commission",
            route = "payments"
        ),
        DrawerItem(
            icon = Icons.Default.Notifications,
            title = "Notifications",
            route = "notifications"
        ),
        DrawerItem(
            icon = Icons.Default.Settings,
            title = "Settings",
            route = "settings"
        )
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .padding(16.dp)
    ) {
        // Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 24.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(50.dp)
                    .background(
                        Color(0xFF6200EA).copy(alpha = 0.1f),
                        RoundedCornerShape(25.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.AdminPanelSettings,
                    contentDescription = "Admin",
                    tint = Color(0xFF6200EA),
                    modifier = Modifier.size(30.dp)
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column {
                Text(
                    text = "Admin Panel",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Black
                )
                Text(
                    text = "SmartServiceHub",
                    fontSize = 14.sp,
                    color = Color(0xFF666666)
                )
            }
        }

        Divider(modifier = Modifier.padding(vertical = 8.dp))

        // Menu Items
        menuItems.forEachIndexed { index, item ->
            NavigationDrawerItem(
                icon = item.icon,
                title = item.title,
                selected = selectedItem == index,
                onClick = {
                    onItemSelected(index, item.route)
                }
            )
        }

        Spacer(modifier = Modifier.weight(1f))

        // Logout Button
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onLogout() },
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(
                containerColor = Color(0xFFF44336).copy(alpha = 0.1f)
            )
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Logout,
                    contentDescription = "Logout",
                    tint = Color(0xFFF44336),
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(16.dp))
                Text(
                    text = "Logout",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color(0xFFF44336)
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
    }
}

@Composable
fun NavigationDrawerItem(
    icon: ImageVector,
    title: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .clickable { onClick() },
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (selected) Color(0xFF6200EA).copy(alpha = 0.1f) else Color.Transparent
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = if (selected) Color(0xFF6200EA) else Color(0xFF666666),
                modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.width(16.dp))
            Text(
                text = title,
                fontSize = 16.sp,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                color = if (selected) Color(0xFF6200EA) else Color.Black
            )
        }
    }
}

data class DrawerItem(
    val icon: ImageVector,
    val title: String,
    val route: String
)
