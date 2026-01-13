package com.smartservicehub.shared.chat.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import com.smartservicehub.data.models.ChatMessage
import com.smartservicehub.data.models.MessageType
import com.smartservicehub.data.models.UserRole
import com.smartservicehub.data.repository.BookingChatRepository
import java.util.UUID
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ChatViewModel @Inject constructor(
    private val chatRepository: BookingChatRepository,
    private val auth: FirebaseAuth
) : ViewModel() {

    private val _messages = MutableStateFlow<List<ChatMessage>>(emptyList())
    val messages: StateFlow<List<ChatMessage>> = _messages.asStateFlow()

    private val _currentMessage = MutableStateFlow("")
    val currentMessage: StateFlow<String> = _currentMessage.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _currentChatId = MutableStateFlow("")
    val currentChatId: StateFlow<String> = _currentChatId.asStateFlow()

    fun loadChatMessages(orderId: String) {
        if (_currentChatId.value == orderId) return
        
        _currentChatId.value = orderId
        viewModelScope.launch {
            _isLoading.value = true
            try {
                chatRepository.getChatMessages(orderId).collect { messageList ->
                    _messages.value = messageList
                }
            } catch (e: Exception) {
                // Handle error
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun updateMessage(message: String) {
        _currentMessage.value = message
    }

    fun sendMessage() {
        val messageText = _currentMessage.value.trim()
        if (messageText.isEmpty()) return
        
        val chatId = _currentChatId.value
        if (chatId.isEmpty()) return
        
        viewModelScope.launch {
            try {
                val chatMessage = ChatMessage(
                    id = UUID.randomUUID().toString(),
                    orderId = chatId,
                    senderId = getCurrentUserId(),
                    senderName = auth.currentUser?.displayName ?: "Customer",
                    senderRole = UserRole.CUSTOMER,
                    type = MessageType.TEXT,
                    content = messageText,
                    timestamp = System.currentTimeMillis()
                )
                
                chatRepository.sendMessage(chatId, chatMessage)
                _currentMessage.value = ""
            } catch (e: Exception) {
                // Handle error
            }
        }
    }

    fun getCurrentUserId(): String {
        return auth.currentUser?.uid ?: ""
    }
}
