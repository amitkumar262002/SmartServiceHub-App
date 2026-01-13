package com.smartservicehub.data.api

import retrofit2.http.GET
import retrofit2.http.Query

interface UnsplashApi {
    @GET("search/photos")
    suspend fun searchPhotos(
        @Query("query") query: String,
        @Query("page") page: Int = 1,
        @Query("per_page") perPage: Int = 20,
        @Query("client_id") clientId: String // This will be the Unsplash Access Key
    ): UnsplashSearchResponse

    companion object {
        const val BASE_URL = "https://api.unsplash.com/"
    }
}
