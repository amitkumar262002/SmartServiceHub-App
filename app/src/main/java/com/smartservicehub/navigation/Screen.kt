package com.smartservicehub.navigation

sealed class Screen(val route: String) {
    object Splash : Screen("splash")
    object Home : Screen("home")
    object ServiceDetail : Screen("service_detail/{serviceId}") {
        fun createRoute(serviceId: String) = "service_detail/$serviceId"
    }
    object LocationSelection : Screen("location_selection")
    object Shorts : Screen("shorts")
    object ShortsUpload : Screen("shorts_upload")
    object Booking : Screen("booking/{serviceId}") {
        fun createRoute(serviceId: String) = "booking/$serviceId"
    }
    object TrackOrder : Screen("track_order/{bookingId}") {
        fun createRoute(bookingId: String) = "track_order/$bookingId"
    }
    object CallPro : Screen("call_pro/{bookingId}") {
        fun createRoute(bookingId: String) = "call_pro/$bookingId"
    }
}
