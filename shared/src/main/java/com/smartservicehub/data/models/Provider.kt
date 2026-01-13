package com.smartservicehub.data.models

import com.google.firebase.database.PropertyName

data class Provider(
        @PropertyName("providerId") val providerId: String = "",
        @PropertyName("uid") val uid: String = providerId, // Alias for compatibility
        @PropertyName("name") val name: String = "",
        @PropertyName("businessName") val businessName: String = name,
        @PropertyName("description") val description: String = "",
        @PropertyName("email") val email: String = "",
        @PropertyName("phone") val phone: String = "",
        @PropertyName("serviceType") val serviceType: String = "",
        @PropertyName("services") val services: List<String> = emptyList(),
        @PropertyName("rating") val rating: Float = 0.0f,
        @PropertyName("totalJobs") val totalJobs: Int = 0,
        @PropertyName("completedJobs") val completedJobs: Int = 0,
        @PropertyName("isApproved") val isApproved: Boolean = false,
        @PropertyName("isBlocked") val isBlocked: Boolean = false,
        @PropertyName("isOnline") val isOnline: Boolean = false,
        @PropertyName("online") val online: Boolean = isOnline, // Alias for compatibility
        @PropertyName("currentOrderId") val currentOrderId: String? = null,
        @PropertyName("latitude") val latitude: Double = 0.0,
        @PropertyName("longitude") val longitude: Double = 0.0,
        @PropertyName("location") val location: ProviderLocation? = null,
        @PropertyName("workAreas") val workAreas: List<String> = emptyList(),
        @PropertyName("documents") val documents: ProviderDocuments? = null,
        @PropertyName("earnings") val earnings: ProviderEarnings? = null,
        @PropertyName("createdAt") val createdAt: Long = System.currentTimeMillis()
)

data class ProviderLocation(
        @PropertyName("latitude") val latitude: Double = 0.0,
        @PropertyName("longitude") val longitude: Double = 0.0,
        @PropertyName("bearing") val bearing: Float = 0.0f,
        @PropertyName("timestamp") val timestamp: Long = System.currentTimeMillis(),
        @PropertyName("accuracy") val accuracy: Float = 0.0f
)

data class ProviderDocuments(
        @PropertyName("idProof") val idProof: String = "",
        @PropertyName("addressProof") val addressProof: String = "",
        @PropertyName("businessLicense") val businessLicense: String = "",
        @PropertyName("certificate") val certificate: String = "",
        @PropertyName("verified") val verified: Boolean = false
)

data class ProviderEarnings(
        @PropertyName("totalEarnings") val totalEarnings: Double = 0.0,
        @PropertyName("thisMonth") val thisMonth: Double = 0.0,
        @PropertyName("thisWeek") val thisWeek: Double = 0.0,
        @PropertyName("today") val today: Double = 0.0,
        @PropertyName("pending") val pending: Double = 0.0,
        @PropertyName("withdrawn") val withdrawn: Double = 0.0
)
