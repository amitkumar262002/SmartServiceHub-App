package com.smartservicehub.admin.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.smartservicehub.admin.repository.ChatRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class ChatMonitoringUiState(
        val isLoading: Boolean = false,
        val chatRooms: List<ChatRoom> = emptyList(),
        val messages: List<ChatMessage> = emptyList(),
        val errorMessage: String? = null
)

@HiltViewModel
class ChatMonitoringViewModel @Inject constructor(private val chatRepository: ChatRepository) :
        ViewModel() {

    private val _uiState = MutableStateFlow(ChatMonitoringUiState())
    val uiState: StateFlow<ChatMonitoringUiState> = _uiState.asStateFlow()

    init {
        loadChatRooms()
    }

    fun loadChatRooms() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)

            try {
                // This would need to be implemented in ChatRepository
                // For now, using mock data
                val mockChatRooms =
                        listOf(
                                ChatRoom(
                                        chatRoomId = "1",
                                        orderId = "ORD001",
                                        customerName = "John Doe",
                                        providerName = "Mike Wilson",
                                        lastMessage =
                                                ChatMessage(
                                                        messageId = "msg1",
                                                        senderId = "cust1",
                                                        senderName = "John Doe",
                                                        senderType = "customer",
                                                        content = "When can you start the work?",
                                                        timestamp =
                                                                System.currentTimeMillis() - 3600000
                                                ),
                                        lastMessageTime = System.currentTimeMillis() - 3600000,
                                        unreadCount = 2
                                ),
                                ChatRoom(
                                        chatRoomId = "2",
                                        orderId = "ORD002",
                                        customerName = "Jane Smith",
                                        providerName = "Sarah Johnson",
                                        lastMessage =
                                                ChatMessage(
                                                        messageId = "msg2",
                                                        senderId = "prov1",
                                                        senderName = "Sarah Johnson",
                                                        senderType = "provider",
                                                        content = "I'll be there in 30 minutes",
                                                        timestamp =
                                                                System.currentTimeMillis() - 7200000
                                                ),
                                        lastMessageTime = System.currentTimeMillis() - 7200000,
                                        unreadCount = 0
                                )
                        )

                _uiState.value = _uiState.value.copy(chatRooms = mockChatRooms, isLoading = false)
            } catch (e: Exception) {
                _uiState.value =
                        _uiState.value.copy(
                                isLoading = false,
                                errorMessage = "Failed to load chat rooms: ${e.message}"
                        )
            }
        }
    }

    fun loadMessages(chatRoomId: String) {
        viewModelScope.launch {
            try {
                // This would need to be implemented in ChatRepository
                // For now, using mock data
                val mockMessages =
                        listOf(
                                ChatMessage(
                                        messageId = "msg1",
                                        senderId = "cust1",
                                        senderName = "John Doe",
                                        senderType = "customer",
                                        content = "Hi, I need help with plumbing",
                                        timestamp = System.currentTimeMillis() - 7200000
                                ),
                                ChatMessage(
                                        messageId = "msg2",
                                        senderId = "prov1",
                                        senderName = "Mike Wilson",
                                        senderType = "provider",
                                        content =
                                                "Hello! I can help you with that. What's the issue?",
                                        timestamp = System.currentTimeMillis() - 6000000
                                ),
                                ChatMessage(
                                        messageId = "msg3",
                                        senderId = "cust1",
                                        senderName = "John Doe",
                                        senderType = "customer",
                                        content = "My kitchen sink is leaking",
                                        timestamp = System.currentTimeMillis() - 4800000
                                ),
                                ChatMessage(
                                        messageId = "msg4",
                                        senderId = "prov1",
                                        senderName = "Mike Wilson",
                                        senderType = "provider",
                                        content =
                                                "I can come over today to fix it. Are you available?",
                                        timestamp = System.currentTimeMillis() - 3600000
                                ),
                                ChatMessage(
                                        messageId = "msg5",
                                        senderId = "cust1",
                                        senderName = "John Doe",
                                        senderType = "customer",
                                        content = "When can you start the work?",
                                        timestamp = System.currentTimeMillis() - 1800000
                                )
                        )

                _uiState.value = _uiState.value.copy(messages = mockMessages)
            } catch (e: Exception) {
                _uiState.value =
                        _uiState.value.copy(errorMessage = "Failed to load messages: ${e.message}")
            }
        }
    }

    fun clearError() {
        _uiState.value = _uiState.value.copy(errorMessage = null)
    }
}

// Data classes
data class ChatRoom(
        val chatRoomId: String = "",
        val orderId: String? = null,
        val customerName: String = "",
        val providerName: String = "",
        val lastMessage: ChatMessage? = null,
        val lastMessageTime: Long = System.currentTimeMillis(),
        val unreadCount: Int = 0
)

data class ChatMessage(
        val messageId: String = "",
        val senderId: String = "",
        val senderName: String? = null,
        val senderType: String = "", // "customer" or "provider"
        val content: String = "",
        val timestamp: Long = System.currentTimeMillis()
)
