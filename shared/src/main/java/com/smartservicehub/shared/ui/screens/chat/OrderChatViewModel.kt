package com.smartservicehub.shared.ui.screens.chat

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import com.smartservicehub.data.models.ChatMessage
import com.smartservicehub.data.models.MessageType
import com.smartservicehub.data.models.UserRole
import com.smartservicehub.data.repository.BookingChatRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import java.util.UUID
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

@HiltViewModel
class OrderChatViewModel
@Inject
constructor(private val chatRepository: BookingChatRepository, private val auth: FirebaseAuth) :
        ViewModel() {

    private val _messages = MutableStateFlow<List<ChatMessage>>(emptyList())
    val messages: StateFlow<List<ChatMessage>> = _messages.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private var currentOrderId: String = ""

    fun initChat(orderId: String) {
        if (currentOrderId == orderId) return
        currentOrderId = orderId
        observeMessages()
    }

    private fun observeMessages() {
        viewModelScope.launch {
            _isLoading.value = true
            chatRepository.getChatMessages(currentOrderId).collect { messageList ->
                _messages.value = messageList
                _isLoading.value = false
            }
        }
    }

    fun sendMessage(content: String, role: UserRole) {
        if (content.isBlank() || currentOrderId.isEmpty()) return

        val message =
                ChatMessage(
                        id = UUID.randomUUID().toString(),
                        orderId = currentOrderId,
                        senderId = auth.currentUser?.uid ?: "",
                        senderName = auth.currentUser?.displayName ?: "User",
                        senderRole = role,
                        type = MessageType.TEXT,
                        content = content,
                        timestamp = System.currentTimeMillis()
                )

        viewModelScope.launch { chatRepository.sendMessage(currentOrderId, message) }
    }
}
