package com.smartservicehub.data.repository

import com.smartservicehub.data.api.UnsplashApi
import com.smartservicehub.data.api.UnsplashPhoto
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class UnsplashRepository @Inject constructor(
    private val unsplashApi: UnsplashApi
) {
    // Note: In production, client_id should be stored securely.
    // For this demonstration, we'll pass it as a parameter or use a constant.
    private val ACCESS_KEY = "zF2w8Yy9Y8Z4J9xHm7kT9wL7pNqR3sXf5vB2aDc1jEo" 

    suspend fun searchPhotos(query: String, page: Int = 1, perPage: Int = 30): Result<List<UnsplashPhoto>> {
        return try {
            val response = unsplashApi.searchPhotos(
                query = query,
                page = page,
                perPage = perPage,
                clientId = ACCESS_KEY
            )
            Result.success(response.results)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
