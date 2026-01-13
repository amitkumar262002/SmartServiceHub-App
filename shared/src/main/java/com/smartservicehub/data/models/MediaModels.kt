package com.smartservicehub.data.models

import com.google.firebase.database.PropertyName

data class MediaUpload(
    @PropertyName("id") val id: String = "",
    @PropertyName("fileName") val fileName: String = "",
    @PropertyName("fileType") val fileType: MediaType = MediaType.OTHER,
    @PropertyName("fileSize") val fileSize: Long = 0L,
    @PropertyName("mimeType") val mimeType: String = "",
    @PropertyName("uploadedBy") val uploadedBy: String = "",
    @PropertyName("status") val status: UploadStatus = UploadStatus.PENDING,
    @PropertyName("downloadUrl") val downloadUrl: String = "",
    @PropertyName("timestamp") val timestamp: Long = System.currentTimeMillis()
)

enum class MediaType {
    @PropertyName("image") IMAGE,
    @PropertyName("video") VIDEO,
    @PropertyName("audio") AUDIO,
    @PropertyName("pdf") PDF,
    @PropertyName("document") DOCUMENT,
    @PropertyName("other") OTHER
}

enum class UploadStatus {
    @PropertyName("pending") PENDING,
    @PropertyName("uploading") UPLOADING,
    @PropertyName("completed") COMPLETED,
    @PropertyName("failed") FAILED
}

data class ShortVideo(
    val id: String = "",
    val videoUrl: String = "",
    val username: String = "",
    val profileImage: String = "",
    val description: String = "",
    val musicName: String = "",
    val likes: Int = 0,
    val comments: Int = 0,
    val shares: Int = 0,
    val isLiked: Boolean = false,
    val isSaved: Boolean = false,
    val isFollowing: Boolean = false
)

data class ShortComment(
    val id: String = "",
    val username: String = "",
    val userProfileImage: String = "",
    val text: String = "",
    val timestamp: String = "",
    val likes: Int = 0,
    val isLiked: Boolean = false
)
