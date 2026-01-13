package com.smartservicehub.shared.network

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.*
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import java.util.concurrent.TimeUnit

/**
 * Base API configuration for SmartServiceHub
 * Shared between Customer and Provider apps
 */
object ApiConfig {
    // Change to your backend URL
    // For Android Emulator: use 10.0.2.2
    // For Physical Device: use your computer's IP address
    private const val BASE_URL = "http://10.0.2.2:5000/"
    
    // For production
    // private const val BASE_URL = "https://your-production-api.com/"
    
    private val loggingInterceptor = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BODY
    }
    
    private val okHttpClient = OkHttpClient.Builder()
        .addInterceptor(loggingInterceptor)
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .build()
    
    val retrofit: Retrofit = Retrofit.Builder()
        .baseUrl(BASE_URL)
        .client(okHttpClient)
        .addConverterFactory(GsonConverterFactory.create())
        .build()
}

/**
 * API Service Interface
 * All API endpoints for SmartServiceHub
 */
interface ApiService {
    
    // ==================== AUTHENTICATION ====================
    
    @POST("api/auth/register")
    suspend fun register(@Body request: RegisterRequest): ApiResponse<AuthResponse>
    
    @POST("api/auth/login")
    suspend fun login(@Body request: LoginRequest): ApiResponse<AuthResponse>
    
    @POST("api/auth/google")
    suspend fun googleAuth(@Body request: GoogleAuthRequest): ApiResponse<AuthResponse>
    
    // ==================== SERVICES ====================
    
    @GET("api/services")
    suspend fun getServices(
        @Query("category") category: String? = null,
        @Query("location") location: String? = null
    ): ApiResponse<ServicesResponse>
    
    @GET("api/services/{id}")
    suspend fun getServiceDetail(@Path("id") serviceId: String): ApiResponse<ServiceDetailResponse>
    
    @GET("api/services/categories")
    suspend fun getCategories(): ApiResponse<CategoriesResponse>
    
    // ==================== ORDERS ====================
    
    @POST("api/orders")
    suspend fun createOrder(
        @Header("Authorization") token: String,
        @Body request: CreateOrderRequest
    ): ApiResponse<OrderResponse>
    
    @GET("api/orders")
    suspend fun getOrders(
        @Header("Authorization") token: String
    ): ApiResponse<OrdersListResponse>
    
    @GET("api/orders/{id}")
    suspend fun getOrderDetail(
        @Header("Authorization") token: String,
        @Path("id") orderId: String
    ): ApiResponse<OrderResponse>
    
    @PUT("api/orders/{id}/status")
    suspend fun updateOrderStatus(
        @Header("Authorization") token: String,
        @Path("id") orderId: String,
        @Body request: UpdateOrderStatusRequest
    ): ApiResponse<OrderResponse>
    
    // ==================== ADMIN ====================
    
    @GET("api/admin/stats")
    suspend fun getAdminStats(
        @Header("Authorization") token: String
    ): ApiResponse<AdminStatsResponse>
    
    // ==================== HEALTH CHECK ====================
    
    @GET("api/health")
    suspend fun healthCheck(): ApiResponse<HealthResponse>
}


// ==================== API CLIENT ====================

object ApiClient {
    val apiService: ApiService by lazy {
        ApiConfig.retrofit.create(ApiService::class.java)
    }
}
