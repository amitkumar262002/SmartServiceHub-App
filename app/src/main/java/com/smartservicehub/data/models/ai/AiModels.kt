package com.smartservicehub.data.models.ai

import com.google.gson.annotations.SerializedName

// --- Common ---
data class ChatMessage(
    val id: String = java.util.UUID.randomUUID().toString(),
    val text: String,
    val isUser: Boolean, // true = User, false = AI
    val provider: AiProvider,
    val imageUri: String? = null,
    val timestamp: Long = System.currentTimeMillis()
)

enum class AiProvider(val displayName: String, val modelName: String) {
    BADSHAH("Badshah", "gpt-4o-mini"),
    ANKITA("Ankita", "gemini-2.0-flash")
}

// --- OpenAI Models ---
data class OpenAiRequest(
    val model: String,
    val messages: List<OpenAiMessage>,
    val store: Boolean = true
)

data class OpenAiMessage(
    val role: String,
    val content: String
)

data class OpenAiResponse(
    val choices: List<OpenAiChoice>
)

data class OpenAiChoice(
    val message: OpenAiMessage
)

// --- Gemini Models ---
data class GeminiRequest(
    val contents: List<GeminiContent>
)

data class GeminiContent(
    val parts: List<GeminiPart>
)

data class GeminiPart(
    val text: String
)

data class GeminiResponse(
    val candidates: List<GeminiCandidate>?
)

data class GeminiCandidate(
    val content: GeminiContent?
)
