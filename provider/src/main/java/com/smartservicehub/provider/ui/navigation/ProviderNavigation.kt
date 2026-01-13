package com.smartservicehub.provider.ui.navigation

sealed class ProviderScreen(val route: String) {
    object Login : ProviderScreen("login")
    object Dashboard : ProviderScreen("dashboard")
    object IncomingOrder : ProviderScreen("incoming_order/{orderId}") {
        fun createRoute(orderId: String) = "incoming_order/$orderId"
    }
    object ActiveJob : ProviderScreen("active_job/{orderId}") {
        fun createRoute(orderId: String) = "active_job/$orderId"
    }
    object Chat : ProviderScreen("chat/{orderId}") {
        fun createRoute(orderId: String) = "chat/$orderId"
    }
    object Notifications : ProviderScreen("notifications")
}
