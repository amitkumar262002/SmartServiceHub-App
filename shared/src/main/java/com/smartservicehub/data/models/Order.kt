package com.smartservicehub.data.models

import com.google.firebase.firestore.PropertyName

data class Order(
    @PropertyName("orderId") val orderId: String = "",
    @PropertyName("customerId") val customerId: String = "",
    @PropertyName("customerName") val customerName: String = "",
    @PropertyName("providerId") val providerId: String = "",
    @PropertyName("providerName") val providerName: String = "",
    @PropertyName("serviceId") val serviceId: String = "",
    @PropertyName("serviceType") val serviceType: String = "",
    @PropertyName("totalPrice") val totalPrice: Double = 0.0,
    @PropertyName("status") val status: OrderStatus = OrderStatus.PENDING,
    @PropertyName("pickupAddress") val pickupAddress: String = "",
    @PropertyName("latitude") val latitude: Double = 0.0,
    @PropertyName("longitude") val longitude: Double = 0.0,
    @PropertyName("createdAt") val createdAt: Long = System.currentTimeMillis(),
    @PropertyName("acceptedAt") val acceptedAt: Long? = null,
    @PropertyName("startedAt") val startedAt: Long? = null,
    @PropertyName("completedAt") val completedAt: Long? = null,
    @PropertyName("cancelledAt") val cancelledAt: Long? = null,
    @PropertyName("cancellationReason") val cancellationReason: String? = null,
    @PropertyName("cancelledBy") val cancelledBy: String? = null,
    @PropertyName("customerPhone") val customerPhone: String = "",
    @PropertyName("providerPhone") val providerPhone: String = "",
    @PropertyName("providerLocation") val providerLocation: LocationData? = null
)

enum class OrderStatus {
    @PropertyName("PENDING") PENDING,
    @PropertyName("CREATED") CREATED,
    @PropertyName("ASSIGNED") ASSIGNED,
    @PropertyName("ACCEPTED") ACCEPTED,
    @PropertyName("REJECTED") REJECTED,
    @PropertyName("ON_THE_WAY") ON_THE_WAY,
    @PropertyName("ONGOING") ONGOING,
    @PropertyName("IN_PROGRESS") IN_PROGRESS,
    @PropertyName("COMPLETED") COMPLETED,
    @PropertyName("CANCELLED") CANCELLED,
    @PropertyName("DISPUTED") DISPUTED
}

enum class PaymentMethod {
    @PropertyName("cod") COD,
    @PropertyName("online") ONLINE,
    @PropertyName("wallet") WALLET
}

enum class PaymentStatus {
    @PropertyName("pending") PENDING,
    @PropertyName("paid") PAID,
    @PropertyName("failed") FAILED,
    @PropertyName("refunded") REFUNDED
}
