package com.smartservicehub.admin.model

import com.smartservicehub.data.models.OrderStatus

data class AdminProvider(
    val providerId: String = "",
    val name: String = "",
    val email: String = "",
    val phone: String = "",
    val serviceType: String = "",
    val rating: Double = 0.0,
    val completedJobs: Int = 0,
    val isApproved: Boolean = false,
    val isBlocked: Boolean = false,
    val isOnline: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

data class AdminUser(
    val userId: String = "",
    val name: String = "",
    val email: String = "",
    val phone: String = "",
    val role: String = "USER",
    val city: String? = null,
    val isActive: Boolean = true,
    val isBlocked: Boolean = false,
    val isEmailVerified: Boolean = false,
    val createdAt: Long = 0L
)

data class AdminService(
    val serviceId: String = "",
    val name: String = "",
    val description: String = "",
    val category: String = "",
    val basePrice: Double = 0.0,
    val rating: Double = 0.0,
    val totalBookings: Int = 0,
    val isActive: Boolean = true,
    val isApproved: Boolean = false,
    val isFeatured: Boolean = false,
    val providerName: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

data class AdminOrder(
    val orderId: String = "",
    val customerName: String = "",
    val customerPhone: String = "",
    val providerId: String? = null,
    val providerName: String? = null,
    val providerPhone: String? = null,
    val category: String = "",
    val price: Double = 0.0,
    val distance: Double = 0.0,
    val status: OrderStatus = OrderStatus.PENDING,
    val createdAt: Long = System.currentTimeMillis()
)

data class ProviderFilter(
    val status: String = "all",
    val serviceType: String = "all"
)

data class UserFilter(
    val status: String = "all",
    val verification: String = "all",
    val dateRange: String = "all"
)

data class ServiceFilter(
    val status: String = "all",
    val category: String = "all",
    val featured: String = "all"
)

data class OrderFilter(
    val status: String = "all",
    val dateRange: String = "all"
)

data class DashboardStats(
    val totalUsers: Int = 0,
    val totalOrders: Int = 0,
    val totalRevenue: Double = 0.0,
    val activeProviders: Int = 0,
    val todayOrders: Int = 0,
    val pendingOrders: Int = 0,
    val completedOrders: Int = 0
)

data class ProviderEarning(
    val providerId: String = "",
    val providerName: String = "",
    val totalOrders: Int = 0,
    val totalEarnings: Double = 0.0,
    val payoutStatus: String = "pending"
)

data class Payout(
    val payoutId: String = "",
    val providerId: String = "",
    val providerName: String = "",
    val amount: Double = 0.0,
    val status: String = "pending",
    val requestedAt: Long = System.currentTimeMillis(),
    val processedAt: Long = 0
)

enum class AdminWithdrawalStatus {
    PENDING, PROCESSING, COMPLETED, FAILED
}

data class AdminStats(
    val totalUsers: Int = 0,
    val totalProviders: Int = 0,
    val totalServices: Int = 0,
    val totalOrders: Int = 0
)

data class AdminActivity(
    val id: String = "",
    val type: String = "",
    val description: String = "",
    val timestamp: Long = System.currentTimeMillis()
)
