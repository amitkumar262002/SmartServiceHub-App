package com.smartservicehub.data.util

import com.smartservicehub.data.model.Cart
import com.smartservicehub.data.model.CartItem

object PriceCalculator {
    fun calculateTotal(items: List<CartItem>): Double {
        return items.sumOf { (it.price * it.quantity) + it.addons.sumOf { addon -> addon.price } }
    }

    data class PriceBreakdown(
        val subTotal: Double,
        val serviceFee: Double,
        val tax: Double,
        val discount: Double,
        val total: Double
    )

    fun getBreakdown(cart: Cart): PriceBreakdown {
        val subTotal = cart.subTotal
        val tax = cart.taxAmount
        val total = cart.finalTotal
        
        return PriceBreakdown(
            subTotal = subTotal,
            serviceFee = cart.serviceFee,
            tax = tax,
            discount = cart.couponDiscount,
            total = total
        )
    }
}
