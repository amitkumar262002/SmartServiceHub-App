package com.smartservicehub.ui.viewmodel

import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.smartservicehub.data.models.ai.AiProvider
import com.smartservicehub.data.models.ai.ChatMessage
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ChatViewModel @Inject constructor(
    private val aiRepository: com.smartservicehub.data.repository.AiRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ChatUiState())
    val uiState = _uiState.asStateFlow()

    fun sendMessage(text: String) {
        if (text.isBlank()) return
        
        val currentUserMessage = ChatMessage(text = text, isUser = true, provider = _uiState.value.selectedProvider)
        _uiState.update { it.copy(messages = it.messages + currentUserMessage, isLoading = true, error = null) }
        
        viewModelScope.launch {
            val result = aiRepository.getResponse(text, _uiState.value.selectedProvider)
            
            if (result.isSuccess) {
                val aiMessage = ChatMessage(
                    text = result.getOrDefault("I'm speechless."),
                    isUser = false,
                    provider = _uiState.value.selectedProvider
                )
                _uiState.update { it.copy(messages = it.messages + aiMessage, isLoading = false) }
            } else {
                _uiState.update { it.copy(isLoading = false, error = result.exceptionOrNull()?.message ?: "Unknown error") }
            }
        }
    }

    fun sendImageMessage(uri: String) {
        val currentUserMessage = ChatMessage(
            text = "Sent an image", 
            isUser = true, 
            provider = _uiState.value.selectedProvider,
            imageUri = uri
        )
        _uiState.update { it.copy(messages = it.messages + currentUserMessage, isLoading = true, error = null) }
        
        viewModelScope.launch {
            // Placeholder: AI doesn't process images yet in this flow, but we add a response
            val result = aiRepository.getResponse("I sent you an image. Can you see it?", _uiState.value.selectedProvider)
            
             if (result.isSuccess) {
                val aiMessage = ChatMessage(
                    text = "I see your image! It looks great. How can I help with it?",
                    isUser = false,
                    provider = _uiState.value.selectedProvider
                )
                _uiState.update { it.copy(messages = it.messages + aiMessage, isLoading = false) }
            } else {
                _uiState.update { it.copy(isLoading = false, error = result.exceptionOrNull()?.message ?: "Unknown error") }
            }
        }
    }
    
    fun switchProvider(provider: AiProvider) {
        _uiState.update { it.copy(selectedProvider = provider) }
    }
    
    fun clearChat() {
        _uiState.update { it.copy(messages = emptyList(), error = null) }
    }
}

data class ChatUiState(
    val messages: List<ChatMessage> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null,
    val selectedProvider: AiProvider = AiProvider.BADSHAH
)
