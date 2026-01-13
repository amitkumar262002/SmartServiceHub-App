package com.smartservicehub.data.remote.ai

import com.smartservicehub.data.models.ai.GeminiRequest
import com.smartservicehub.data.models.ai.GeminiResponse
import com.smartservicehub.data.models.ai.OpenAiRequest
import com.smartservicehub.data.models.ai.OpenAiResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

interface OpenAiApiService {
    @POST("v1/chat/completions")
    suspend fun generateResponse(
        @Header("Authorization") authorization: String,
        @Body request: OpenAiRequest
    ): Response<OpenAiResponse>
}

interface GeminiApiService {
    @POST("v1beta/models/{model}:generateContent")
    suspend fun generateContent(
        @Path("model") model: String,
        @Query("key") apiKey: String,
        @Body request: GeminiRequest
    ): Response<GeminiResponse>
}
