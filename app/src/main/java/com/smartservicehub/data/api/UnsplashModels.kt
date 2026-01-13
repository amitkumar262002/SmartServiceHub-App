package com.smartservicehub.data.api

import com.google.gson.annotations.SerializedName

data class UnsplashSearchResponse(
    val total: Int,
    @SerializedName("total_pages") val totalPages: Int,
    val results: List<UnsplashPhoto>
)

data class UnsplashPhoto(
    val id: String,
    val description: String?,
    @SerializedName("alt_description") val altDescription: String?,
    val urls: UnsplashPhotoUrls,
    val user: UnsplashUser,
    val likes: Int
)

data class UnsplashPhotoUrls(
    val raw: String,
    val full: String,
    val regular: String,
    val small: String,
    val thumb: String
)

data class UnsplashUser(
    val id: String,
    val username: String,
    val name: String,
    @SerializedName("profile_image") val profileImage: UnsplashUserProfileImage,
    val links: UnsplashUserLinks
)

data class UnsplashUserProfileImage(
    val small: String,
    val medium: String,
    val large: String
)

data class UnsplashUserLinks(
    val html: String
)
