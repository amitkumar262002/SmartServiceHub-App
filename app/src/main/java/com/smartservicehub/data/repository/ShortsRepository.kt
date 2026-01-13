package com.smartservicehub.data.repository

import com.smartservicehub.data.models.ShortVideo
import com.smartservicehub.data.remote.instagram.InstagramApiService
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ShortsRepository @Inject constructor(
    private val instagramApi: InstagramApiService
) {
    // Ideally stored in a secure place, but hardcoded for this task as requested
    private val ACCESS_TOKEN = "IGAATziF0PCT9BZAGJVZAGJCVEplb2RnZAVkxYjlqdk12dkk3eXE1YUNJWDlzWXRoRXpoa2NtcjhVYWNobjIwZAjBJODFEUFFnOUxsUXhadVFmVlNuSklSX2tSQndIY3c3cFJvWXd1N2p1cFFadW9HN2xwVkFHU29VYXVVOEJRVEV6awZDZD"

    suspend fun getInstagramReels(): Result<List<ShortVideo>> {
        return try {
            val response = instagramApi.getUserMedia(accessToken = ACCESS_TOKEN)
            if (response.isSuccessful && response.body() != null) {
                val videos = response.body()!!.data
                    .filter { it.mediaType == "VIDEO" }
                    .map { item ->
                        ShortVideo(
                            id = item.id,
                            videoUrl = item.mediaUrl,
                            username = item.username ?: "SmartServiceHub",
                            profileImage = "https://ui-avatars.com/api/?name=${item.username ?: "S"}&background=random", // Placeholder or fetch profile
                            description = item.caption ?: "",
                            musicName = "Original Audio", // Instagram API doesn't usually give music metadata easily in Basic Display
                            likes = (100..5000).random(), // Mocking likes as Basic Display API might not return this for all tiers
                            comments = (10..500).random(),
                            shares = (5..200).random(),
                            isLiked = false,
                            isSaved = false
                        )
                    }
                Result.success(videos)
            } else {
                Result.failure(Exception("Failed to fetch Instagram Media: ${response.code()} ${response.message()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
