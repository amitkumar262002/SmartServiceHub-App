package com.smartservicehub.shared.ui.screens.chat

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.hilt.navigation.compose.hiltViewModel
import com.smartservicehub.data.models.UserRole

@Composable
fun OrderChatScreen(
        orderId: String,
        currentUserId: String,
        userRole: UserRole,
        onBack: () -> Unit,
        viewModel: OrderChatViewModel = hiltViewModel()
) {
    val messages by viewModel.messages.collectAsState()

    LaunchedEffect(orderId) { viewModel.initChat(orderId) }

    ChatScreen(
            messages = messages,
            currentUserId = currentUserId,
            onSendMessage = { content -> viewModel.sendMessage(content, userRole) },
            onBackClick = onBack
    )
}
