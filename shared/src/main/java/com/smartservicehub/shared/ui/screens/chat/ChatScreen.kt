package com.smartservicehub.shared.ui.screens.chat

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.shape.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.smartservicehub.data.models.ChatMessage

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatScreen(
        messages: List<ChatMessage>,
        currentUserId: String,
        onSendMessage: (String) -> Unit,
        onBackClick: () -> Unit
) {
    var messageText by remember { mutableStateOf("") }

    Scaffold(
            topBar = {
                TopAppBar(
                        title = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                        modifier =
                                                Modifier.size(40.dp)
                                                        .clip(CircleShape)
                                                        .background(Color.Gray)
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text(
                                            "Secure Interface",
                                            style = MaterialTheme.typography.titleMedium,
                                            color = Color.White
                                    )
                                    Text(
                                            "Online",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Color(0xFF00FF88)
                                    )
                                }
                            }
                        },
                        navigationIcon = {
                            IconButton(onClick = onBackClick) {
                                Icon(
                                        Icons.Default.ArrowBack,
                                        contentDescription = null,
                                        tint = Color.White
                                )
                            }
                        },
                        colors =
                                TopAppBarDefaults.topAppBarColors(
                                        containerColor = Color(0xFF0A0A0A)
                                )
                )
            },
            containerColor = Color(0xFF0A0A0A),
            bottomBar = {
                Surface(
                        color = Color(0xFF1A1A1A),
                        modifier = Modifier.padding(16.dp),
                        shape = RoundedCornerShape(24.dp),
                        border = BorderStroke(1.dp, Color(0xFF333333))
                ) {
                    Row(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                    ) {
                        TextField(
                                value = messageText,
                                onValueChange = { messageText = it },
                                placeholder = { Text("Encrypted message...", color = Color.Gray) },
                                modifier = Modifier.weight(1f),
                                colors =
                                        TextFieldDefaults.colors(
                                                focusedContainerColor = Color.Transparent,
                                                unfocusedContainerColor = Color.Transparent,
                                                focusedIndicatorColor = Color.Transparent,
                                                unfocusedIndicatorColor = Color.Transparent,
                                                cursorColor = Color(0xFF10D5C2),
                                                focusedTextColor = Color.White,
                                                unfocusedTextColor = Color.White
                                        )
                        )
                        IconButton(
                                onClick = {
                                    if (messageText.isNotBlank()) {
                                        onSendMessage(messageText)
                                        messageText = ""
                                    }
                                },
                                colors =
                                        IconButtonDefaults.iconButtonColors(
                                                containerColor = Color(0xFF10D5C2)
                                        )
                        ) {
                            Icon(
                                    Icons.Default.Send,
                                    contentDescription = null,
                                    tint = Color.Black
                            )
                        }
                    }
                }
            }
    ) { padding ->
        LazyColumn(
                modifier = Modifier.fillMaxSize().padding(padding).padding(horizontal = 16.dp),
                reverseLayout = true
        ) {
            items(messages.reversed()) { message ->
                val isMe = message.senderId == currentUserId
                ChatBubble(message, isMe)
            }
        }
    }
}

@Composable
fun ChatBubble(message: ChatMessage, isMe: Boolean) {
    val bubbleColor = if (isMe) Color(0xFF10D5C2) else Color(0xFF1A1A1A)
    val textColor = if (isMe) Color.Black else Color.White
    val alignment = if (isMe) Alignment.CenterEnd else Alignment.CenterStart
    val shape =
            if (isMe) {
                RoundedCornerShape(
                        topStart = 20.dp,
                        topEnd = 20.dp,
                        bottomStart = 20.dp,
                        bottomEnd = 4.dp
                )
            } else {
                RoundedCornerShape(
                        topStart = 20.dp,
                        topEnd = 20.dp,
                        bottomStart = 4.dp,
                        bottomEnd = 20.dp
                )
            }

    Box(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp), contentAlignment = alignment) {
        Column(horizontalAlignment = if (isMe) Alignment.End else Alignment.Start) {
            Surface(
                    color = bubbleColor,
                    shape = shape,
                    border = if (!isMe) BorderStroke(1.dp, Color(0xFF333333)) else null
            ) {
                Text(
                        text = message.content, // Changed from message.message to message.content
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                        color = textColor,
                        style = MaterialTheme.typography.bodyMedium
                )
            }
            Text(
                    "Seen",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.DarkGray,
                    modifier = Modifier.padding(top = 2.dp)
            )
        }
    }
}
