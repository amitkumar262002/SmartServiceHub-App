package com.smartservicehub.shared.network

// ==================== REQUEST MODELS ====================

data class RegisterRequest(
    val email: String,
    val password: String,
    val name: String,
    val role: String, // "customer" or "provider"
    val phone: String = ""
)

data class LoginRequest(
    val email: String,
    val password: String
)

data class GoogleAuthRequest(
    val idToken: String,
    val role: String // "customer" or "provider"
)

data class CreateOrderRequest(
    val service_id: String,
    val provider_id: String,
    val scheduled_date: String,
    val scheduled_time: String,
    val address: String,
    val phone: String,
    val notes: String = "",
    val price: Double
)

data class UpdateOrderStatusRequest(
    val status: String // "accepted", "in_progress", "completed", "cancelled"
)

// ==================== RESPONSE MODELS ====================

data class ApiResponse<T>(
    val success: Boolean,
    val message: String? = null,
    val data: T? = null,
    val error: String? = null
)

data class AuthResponse(
    val user: User,
    val token: String
)

data class User(
    val uid: String,
    val email: String,
    val name: String,
    val role: String,
    val phone: String? = null,
    val created_at: String? = null,
    val status: String? = null,
    val verified: Boolean? = null,
    // Provider specific
    val services: List<String>? = null,
    val rating: Double? = null,
    val total_jobs: Int? = null,
    val earnings: Double? = null,
    val kyc_status: String? = null
)

data class ServicesResponse(
    val services: List<Service>,
    val count: Int
)

data class Service(
    val id: String,
    val name: String,
    val description: String,
    val category: String,
    val price: Double,
    val provider_id: String,
    val image_url: String? = null,
    val rating: Double? = null,
    val reviews_count: Int? = null
)

data class ServiceDetailResponse(
    val service: ServiceDetail
)

data class ServiceDetail(
    val id: String,
    val name: String,
    val description: String,
    val category: String,
    val price: Double,
    val provider_id: String,
    val image_url: String? = null,
    val rating: Double? = null,
    val reviews_count: Int? = null,
    val provider: Provider? = null
)

data class Provider(
    val name: String,
    val rating: Double,
    val total_jobs: Int
)

data class CategoriesResponse(
    val categories: List<Category>
)

data class Category(
    val id: Int,
    val name: String,
    val icon: String,
    val color: String
)

data class OrderResponse(
    val order: Order
)

data class OrdersListResponse(
    val orders: List<Order>,
    val count: Int
)

data class Order(
    val id: String,
    val customer_id: String,
    val service_id: String,
    val provider_id: String,
    val scheduled_date: String,
    val scheduled_time: String,
    val address: String,
    val phone: String,
    val notes: String? = null,
    val price: Double,
    val status: String,
    val created_at: String,
    val updated_at: String
)

data class AdminStatsResponse(
    val users: StatItem,
    val providers: StatItem,
    val services: StatItem,
    val orders: StatItem,
    val revenue: RevenueStatItem
)

data class StatItem(
    val total: Int,
    val trend: Int
)

data class RevenueStatItem(
    val total: Double,
    val trend: Int
)

data class HealthResponse(
    val status: String,
    val service: String,
    val version: String,
    val timestamp: String
)
