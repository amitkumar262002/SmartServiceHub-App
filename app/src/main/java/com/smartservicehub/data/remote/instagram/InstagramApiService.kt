package com.smartservicehub.data.remote.instagram

import com.smartservicehub.data.models.instagram.InstagramMediaResponse
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Query

interface InstagramApiService {
    @GET("me/media")
    suspend fun getUserMedia(
        @Query("fields") fields: String = "id,caption,media_type,media_url,thumbnail_url,permalink,username,timestamp",
        @Query("access_token") accessToken: String
    ): Response<InstagramMediaResponse>
    
    @GET("refresh_access_token")
    suspend fun refreshAccessToken(
        @Query("grant_type") grantType: String = "ig_refresh_token",
        @Query("access_token") accessToken: String
    ): Response<Any> // We might need a model for this if we implement refresh logic
}
