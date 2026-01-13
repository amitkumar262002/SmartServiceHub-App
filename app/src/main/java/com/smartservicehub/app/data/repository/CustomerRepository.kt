package com.smartservicehub.app.data.repository

import com.smartservicehub.shared.firebase.FirebaseManager
import com.smartservicehub.shared.network.*
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CustomerRepository
@Inject
constructor(private val apiService: ApiService, private val firebaseManager: FirebaseManager) {
    suspend fun getCategories() = apiService.getCategories()

    suspend fun getServices(category: String? = null) = apiService.getServices(category)

    suspend fun getServiceDetail(id: String) = apiService.getServiceDetail(id)

    suspend fun createOrder(token: String, request: CreateOrderRequest) =
            apiService.createOrder("Bearer $token", request)

    suspend fun getOrders(token: String) = apiService.getOrders("Bearer $token")

    fun getUserId() = firebaseManager.getCurrentUserId()

    fun isLoggedIn() = firebaseManager.isLoggedIn()
}
