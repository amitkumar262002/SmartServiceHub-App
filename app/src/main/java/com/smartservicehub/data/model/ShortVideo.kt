package com.smartservicehub.data.model

import com.google.firebase.firestore.IgnoreExtraProperties

@IgnoreExtraProperties
data class ShortVideo(
    val id: String = "",
    val videoUrl: String = "",
    val thumbnailUrl: String = "",
    val title: String = "",
    val description: String = "",
    val serviceId: String = "",
    val serviceCategory: String = "",
    val providerId: String = "",
    val providerName: String = "",
    val likes: Int = 0,
    val views: Int = 0,
    val shares: Int = 0,
    val commentsCount: Int = 0,
    val createdAt: Long = System.currentTimeMillis(),
    val hashtags: List<String> = emptyList(),
    val offerBadge: String? = null,
    val isVerifiedProvider: Boolean = true
)

data class VideoComment(
    val id: String = "",
    val userId: String = "",
    val userName: String = "",
    val content: String = "",
    val createdAt: Long = System.currentTimeMillis()
)
