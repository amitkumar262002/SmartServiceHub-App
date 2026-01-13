package com.smartservicehub.data.models

import com.google.firebase.database.PropertyName

data class ChatMessage(
        @PropertyName("id") val id: String = "",
        @PropertyName("orderId") val orderId: String = "",
        @PropertyName("senderId") val senderId: String = "",
        @PropertyName("senderName") val senderName: String = "",
        @PropertyName("senderRole") val senderRole: UserRole = UserRole.CUSTOMER,
        @PropertyName("type") val type: MessageType = MessageType.TEXT,
        @PropertyName("content") val content: String = "",
        @PropertyName("mediaUrl") val mediaUrl: String = "",
        @PropertyName("mediaName") val mediaName: String = "",
        @PropertyName("mediaSize") val mediaSize: Long = 0L,
        @PropertyName("mediaType") val mediaType: String = "",
        @PropertyName("thumbnailUrl") val thumbnailUrl: String = "",
        @PropertyName("timestamp") val timestamp: Long = System.currentTimeMillis(),
        @PropertyName("seen") val seen: Boolean = false,
        @PropertyName("seenAt") val seenAt: Long? = null,
        @PropertyName("delivered") val delivered: Boolean = false,
        @PropertyName("deliveredAt") val deliveredAt: Long? = null,
        @PropertyName("edited") val edited: Boolean = false,
        @PropertyName("editedAt") val editedAt: Long? = null,
        @PropertyName("deleted") val deleted: Boolean = false,
        @PropertyName("deletedAt") val deletedAt: Long? = null,
        @PropertyName("replyTo") val replyTo: String? = null,
        @PropertyName("forwarded") val forwarded: Boolean = false,
        @PropertyName("originalSenderId") val originalSenderId: String? = null
)

enum class MessageType {
    @PropertyName("text") TEXT,
    @PropertyName("image") IMAGE,
    @PropertyName("video") VIDEO,
    @PropertyName("audio") AUDIO,
    @PropertyName("document") DOCUMENT,
    @PropertyName("pdf") PDF,
    @PropertyName("location") LOCATION,
    @PropertyName("contact") CONTACT,
    @PropertyName("system") SYSTEM
}

enum class UserRole {
    @PropertyName("customer") CUSTOMER,
    @PropertyName("provider") PROVIDER,
    @PropertyName("admin") ADMIN
}
