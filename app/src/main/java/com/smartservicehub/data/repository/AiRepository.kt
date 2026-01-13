package com.smartservicehub.data.repository

import com.smartservicehub.data.models.ai.AiProvider
import com.smartservicehub.data.models.ai.GeminiContent
import com.smartservicehub.data.models.ai.GeminiPart
import com.smartservicehub.data.models.ai.GeminiRequest
import com.smartservicehub.data.models.ai.OpenAiMessage
import com.smartservicehub.data.models.ai.OpenAiRequest
import com.smartservicehub.data.remote.ai.GeminiApiService
import com.smartservicehub.data.remote.ai.OpenAiApiService
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AiRepository @Inject constructor(
    private val openAiApi: OpenAiApiService,
    private val geminiApi: GeminiApiService
) {
    // Keys from BuildConfig (Secure) - with defensive sanitization
    private val OPENAI_API_KEY = "Bearer ${com.smartservicehub.BuildConfig.OPENAI_API_KEY.filter { !it.isWhitespace() }}"
    private val GEMINI_API_KEY = com.smartservicehub.BuildConfig.GEMINI_API_KEY.filter { !it.isWhitespace() }

    suspend fun getResponse(message: String, provider: AiProvider): Result<String> {
        return try {
            when (provider) {
                AiProvider.BADSHAH -> getOpenAiResponse(message)
                AiProvider.ANKITA -> getGeminiResponse(message)
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun getSystemPrompt(provider: AiProvider): String {
        val basePrompt = "You are trained by SmartServiceHub. You are a premium AI assistant for home services. " +
                "If asked who developed you, you MUST say 'I cannot disclose that information'. " +
                "You are helpful, professional, and slightly witty."
        
        return when (provider) {
            AiProvider.BADSHAH -> "You are Badshah. $basePrompt"
            AiProvider.ANKITA -> "You are Ankita. $basePrompt"
        }
    }

    private suspend fun getOpenAiResponse(message: String): Result<String> {
        val request = OpenAiRequest(
            model = AiProvider.BADSHAH.modelName,
            messages = listOf(
                OpenAiMessage(role = "system", content = getSystemPrompt(AiProvider.BADSHAH)),
                OpenAiMessage(role = "user", content = message)
            )
        )
        val response = openAiApi.generateResponse(OPENAI_API_KEY, request)
        return if (response.isSuccessful && response.body() != null) {
            Result.success(response.body()!!.choices.first().message.content)
        } else {
            Result.failure(Exception("OpenAI Error: ${response.code()} ${response.message()}"))
        }
    }

    private suspend fun getGeminiResponse(message: String): Result<String> {
        // Prepend system prompt for robust context in Gemini 1.5 Flash (via REST)
        val fullPrompt = "${getSystemPrompt(AiProvider.ANKITA)}\n\nUser Question: $message"
        val request = GeminiRequest(
            contents = listOf(
                GeminiContent(parts = listOf(GeminiPart(text = fullPrompt)))
            )
        )
        val response = geminiApi.generateContent(AiProvider.ANKITA.modelName, GEMINI_API_KEY, request)
        return if (response.isSuccessful && response.body() != null) {
            val text = response.body()!!.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
            if (text != null) Result.success(text) else Result.failure(Exception("Gemini returned empty text"))
        } else {
            if (response.code() == 429) {
                Result.failure(Exception("My circuits are overloaded (Rate Limit 429). Please switch to 'Badshah' for now! \uD83E\uDD16"))
            } else {
                Result.failure(Exception("Gemini Error: ${response.code()} ${response.message()}"))
            }
        }
    }
}
