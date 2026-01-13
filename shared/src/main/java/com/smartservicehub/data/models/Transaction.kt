package com.smartservicehub.data.models

import com.google.firebase.firestore.PropertyName

data class Transaction(
        @PropertyName("id") val id: String = "",
        @PropertyName("type") val type: TransactionType = TransactionType.EARNING,
        @PropertyName("amount") val amount: Double = 0.0,
        @PropertyName("description") val description: String = "",
        @PropertyName("timestamp") val timestamp: Long = System.currentTimeMillis(),
        @PropertyName("orderId") val orderId: String = ""
)

enum class TransactionType {
    @PropertyName("EARNING") EARNING,
    @PropertyName("WITHDRAWAL") WITHDRAWAL,
    @PropertyName("REFUND") REFUND
}
