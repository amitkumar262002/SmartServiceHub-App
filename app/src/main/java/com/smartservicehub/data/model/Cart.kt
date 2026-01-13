package com.smartservicehub.data.model

import com.google.firebase.firestore.IgnoreExtraProperties

@IgnoreExtraProperties
data class Cart(
    val userId: String = "",
    val items: List<CartItem> = emptyList(),
    val couponCode: String? = null,
    val couponDiscount: Double = 0.0,
    val serviceFee: Double = 49.0,
    val taxRate: Double = 0.05 // 5% GST
) {
    val subTotal: Double get() = items.sumOf { it.price * it.quantity }
    val taxAmount: Double get() = subTotal * taxRate
    val finalTotal: Double get() = subTotal + taxAmount + serviceFee - couponDiscount
}

data class CartItem(
    val serviceId: String = "",
    val serviceName: String = "",
    val price: Double = 0.0,
    val quantity: Int = 1,
    val imageUrl: String = "",
    val providerId: String = "",
    val addons: List<ServiceAddon> = emptyList()
)

data class ServiceAddon(
    val id: String = "",
    val name: String = "",
    val price: Double = 0.0
)
