package com.smartservicehub.data.model

import com.google.firebase.firestore.IgnoreExtraProperties

@IgnoreExtraProperties
data class User(
    val uid: String = "",
    val name: String = "",
    val email: String = "",
    val phoneNumber: String = "",
    val profileImageUrl: String = "",
    val photoUrl: String = "", // For consistency with ProfileViewModel
    val role: String = "USER", // USER, PROVIDER, ADMIN
    val walletBalance: Double = 0.0,
    val savedAddresses: List<Address> = emptyList(),
    val createdAt: Long = System.currentTimeMillis(),
    val isActive: Boolean = true,
    val loyaltyPoints: Int = 0,
    val referralCode: String = "",
    val usedReferral: Boolean = false
)

// Address is now imported from com.smartservicehub.data.model.Booking
