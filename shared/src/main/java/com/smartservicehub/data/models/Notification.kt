package com.smartservicehub.data.models

import com.google.firebase.database.PropertyName

data class Notification(
        @PropertyName("id") val notificationId: String = "",
        @PropertyName("userId") val userId: String = "",
        @PropertyName("title") val title: String = "",
        @PropertyName("body") val body: String = "",
        @PropertyName("type") val type: NotificationType = NotificationType.GENERAL,
        @PropertyName("isRead") val isRead: Boolean = false,
        @PropertyName("createdAt") val createdAt: Long = System.currentTimeMillis()
) {
    val message: String
        get() = body
}

enum class NotificationType {
    @PropertyName("GENERAL") GENERAL,
    @PropertyName("ORDER_CREATED") ORDER_CREATED,
    @PropertyName("ORDER_ACCEPTED") ORDER_ACCEPTED,
    @PropertyName("ORDER_STARTED") ORDER_STARTED,
    @PropertyName("ORDER_COMPLETED") ORDER_COMPLETED,
    @PropertyName("ORDER_CANCELLED") ORDER_CANCELLED,
    @PropertyName("PAYMENT_RECEIVED") PAYMENT_RECEIVED,
    @PropertyName("PROVIDER_ASSIGNED") PROVIDER_ASSIGNED,
    @PropertyName("EMERGENCY_ALERT") EMERGENCY_ALERT,
    @PropertyName("ADMIN_MESSAGE") ADMIN_MESSAGE,
    @PropertyName("RATING_REQUEST") RATING_REQUEST,
    @PropertyName("INFO") INFO,
    @PropertyName("ORDER") ORDER,
    @PropertyName("PROMOTION") PROMOTION,
    @PropertyName("SECURITY") SECURITY,
    @PropertyName("BOOKING_UPDATE") BOOKING_UPDATE,
    @PropertyName("CHAT_MESSAGE") CHAT_MESSAGE
}
