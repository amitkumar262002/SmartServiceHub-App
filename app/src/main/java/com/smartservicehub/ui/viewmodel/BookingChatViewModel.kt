package com.smartservicehub.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import com.smartservicehub.data.models.ChatMessage
import com.smartservicehub.data.models.MessageType
import com.smartservicehub.data.models.UserRole
import com.smartservicehub.data.repository.BookingChatRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.util.UUID
import javax.inject.Inject

@HiltViewModel
class BookingChatViewModel @Inject constructor(
    private val repository: BookingChatRepository,
    private val auth: FirebaseAuth
) : ViewModel() {

    private val _bookingMessages = MutableStateFlow<List<ChatMessage>>(emptyList())
    val bookingMessages: StateFlow<List<ChatMessage>> = _bookingMessages

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    fun loadBookingChat(bookingId: String) {
        viewModelScope.launch {
            _isLoading.value = true
            repository.getChatMessages(bookingId).collect { messages ->
                _bookingMessages.value = messages
                _isLoading.value = false
            }
        }
    }

    fun sendBookingMessage(bookingId: String, content: String) {
        val message = ChatMessage(
            id = UUID.randomUUID().toString(),
            orderId = bookingId,
            senderId = auth.currentUser?.uid ?: "",
            senderName = auth.currentUser?.displayName ?: "Me",
            senderRole = UserRole.CUSTOMER,
            type = MessageType.TEXT,
            content = content,
            timestamp = System.currentTimeMillis()
        )
        viewModelScope.launch {
            repository.sendMessage(bookingId, message)
        }
    }
}
