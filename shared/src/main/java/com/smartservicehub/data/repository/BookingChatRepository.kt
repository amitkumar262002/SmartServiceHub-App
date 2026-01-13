package com.smartservicehub.data.repository

import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import com.smartservicehub.data.models.ChatMessage
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

@Singleton
class BookingChatRepository @Inject constructor(private val database: FirebaseDatabase) {
    private val chatRef = database.getReference("chats")

    fun getChatMessages(orderId: String): Flow<List<ChatMessage>> = callbackFlow {
        val listener =
                object : ValueEventListener {
                    override fun onDataChange(snapshot: DataSnapshot) {
                        val messages =
                                snapshot.children.mapNotNull {
                                    it.getValue(ChatMessage::class.java)
                                }
                        trySend(messages)
                    }

                    override fun onCancelled(error: DatabaseError) {
                        close(error.toException())
                    }
                }
        chatRef.child(orderId).addValueEventListener(listener)
        awaitClose { chatRef.child(orderId).removeEventListener(listener) }
    }

    suspend fun sendMessage(orderId: String, message: ChatMessage): Result<Unit> {
        return try {
            chatRef.child(orderId).child(message.id).setValue(message).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
