package com.smartservicehub.data.model

data class CommunityPost(
    val id: String = "",
    val userId: String = "",
    val userName: String = "",
    val userImage: String = "",
    val content: String = "",
    val imageUrl: String? = null,
    val likes: Int = 0,
    val comments: List<CommunityComment> = emptyList(),
    val timestamp: Long = System.currentTimeMillis()
)

data class CommunityComment(
    val id: String = "",
    val userId: String = "",
    val userName: String = "",
    val content: String = "",
    val timestamp: Long = System.currentTimeMillis()
)
