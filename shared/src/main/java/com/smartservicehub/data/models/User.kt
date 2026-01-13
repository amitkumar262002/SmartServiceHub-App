package com.smartservicehub.data.models

import com.google.firebase.database.PropertyName

data class User(
        @PropertyName("uid") val uid: String = "",
        @PropertyName("name") val name: String = "",
        @PropertyName("phone") val phone: String = "",
        @PropertyName("email") val email: String = "",
        @PropertyName("role") val role: UserRole = UserRole.CUSTOMER,
        @PropertyName("profileImage") val profileImage: String = "",
        @PropertyName("createdAt") val createdAt: Long = System.currentTimeMillis(),
        @PropertyName("lastActive") val lastActive: Long = System.currentTimeMillis(),
        @PropertyName("isOnline") val isOnline: Boolean = false,
        @PropertyName("location") val location: UserLocation? = null,
        @PropertyName("preferences") val preferences: UserPreferences? = null,
        @PropertyName("verification") val verification: VerificationStatus? = null
)

data class UserLocation(
        @PropertyName("latitude") val latitude: Double = 0.0,
        @PropertyName("longitude") val longitude: Double = 0.0,
        @PropertyName("address") val address: String = "",
        @PropertyName("city") val city: String = "",
        @PropertyName("state") val state: String = "",
        @PropertyName("pincode") val pincode: String = ""
)

data class UserPreferences(
        @PropertyName("language") val language: String = "en",
        @PropertyName("notifications")
        val notifications: NotificationPreferences = NotificationPreferences(),
        @PropertyName("paymentMethods") val paymentMethods: List<String> = emptyList(),
        @PropertyName("favoriteServices") val favoriteServices: List<String> = emptyList()
)

data class NotificationPreferences(
        @PropertyName("orderUpdates") val orderUpdates: Boolean = true,
        @PropertyName("promotions") val promotions: Boolean = true,
        @PropertyName("chatMessages") val chatMessages: Boolean = true,
        @PropertyName("marketing") val marketing: Boolean = false
)

data class VerificationStatus(
        @PropertyName("phoneVerified") val phoneVerified: Boolean = false,
        @PropertyName("emailVerified") val emailVerified: Boolean = false,
        @PropertyName("identityVerified") val identityVerified: Boolean = false,
        @PropertyName("businessVerified") val businessVerified: Boolean = false
)
