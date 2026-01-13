package com.smartservicehub.data.models

import com.google.firebase.firestore.PropertyName

data class Withdrawal(
    @PropertyName("payoutId") val payoutId: String = "",
    @PropertyName("providerId") val providerId: String = "",
    @PropertyName("providerName") val providerName: String = "",
    @PropertyName("amount") val amount: Double = 0.0,
    @PropertyName("status") val status: String = "pending", // Or use WithdrawalStatus enum if mapped
    @PropertyName("requestedAt") val requestedAt: Long = System.currentTimeMillis(),
    @PropertyName("processedAt") val processedAt: Long = 0,
    @PropertyName("transactionId") val transactionId: String? = null
)

enum class WithdrawalStatus {
    PENDING, PROCESSING, COMPLETED, FAILED
}
