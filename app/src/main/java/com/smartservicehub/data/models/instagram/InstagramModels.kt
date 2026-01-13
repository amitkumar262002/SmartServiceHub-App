package com.smartservicehub.data.models.instagram

import com.google.gson.annotations.SerializedName

data class InstagramMediaResponse(
    @SerializedName("data")
    val data: List<InstagramMediaItem> = emptyList(),
    @SerializedName("paging")
    val paging: InstagramPaging? = null
)

data class InstagramMediaItem(
    @SerializedName("id")
    val id: String,
    @SerializedName("caption")
    val caption: String? = null,
    @SerializedName("media_type")
    val mediaType: String,
    @SerializedName("media_url")
    val mediaUrl: String,
    @SerializedName("thumbnail_url")
    val thumbnailUrl: String? = null,
    @SerializedName("permalink")
    val permalink: String? = null,
    @SerializedName("username")
    val username: String? = null,
    @SerializedName("timestamp")
    val timestamp: String? = null
)

data class InstagramPaging(
    @SerializedName("cursors")
    val cursors: InstagramCursors? = null,
    @SerializedName("next")
    val next: String? = null
)

data class InstagramCursors(
    @SerializedName("before")
    val before: String? = null,
    @SerializedName("after")
    val after: String? = null
)
