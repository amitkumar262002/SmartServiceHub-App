package com.smartservicehub.data.repository

import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.smartservicehub.data.models.Notification
import com.smartservicehub.data.models.NotificationType
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

@Singleton
class NotificationRepository @Inject constructor(private val firestore: FirebaseFirestore) {

    private val notificationsCollection = firestore.collection("notifications")

    fun getNotificationsFlow(userId: String): Flow<List<Notification>> = callbackFlow {
        val listener =
                notificationsCollection
                        .whereEqualTo("userId", userId)
                        .orderBy("createdAt", Query.Direction.DESCENDING)
                        .limit(50)
                        .addSnapshotListener { snapshot, error ->
                            if (error != null) {
                                close(error)
                                return@addSnapshotListener
                            }
                            val notifications =
                                    snapshot?.documents?.mapNotNull {
                                        it.toObject(Notification::class.java)
                                                ?.copy(notificationId = it.id)
                                    }
                                            ?: emptyList()
                            trySend(notifications)
                        }
        awaitClose { listener.remove() }
    }

    suspend fun sendNotification(notification: Notification): Result<Unit> {
        return try {
            notificationsCollection.add(notification).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun createNotification(
        userId: String,
        title: String,
        body: String,
        type: NotificationType
    ): Result<String> {
        return try {
            val notification = Notification(
                userId = userId,
                title = title,
                body = body,
                type = type,
                isRead = false,
                createdAt = System.currentTimeMillis()
            )
            val docRef = notificationsCollection.add(notification).await()
            Result.success(docRef.id)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun markAsRead(notificationId: String): Result<Unit> {
        return try {
            notificationsCollection.document(notificationId).update("isRead", true).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun clearNotifications(userId: String): Result<Unit> {
        return try {
            val batch = firestore.batch()
            val snapshot = notificationsCollection.whereEqualTo("userId", userId).get().await()
            snapshot.documents.forEach { batch.delete(it.reference) }
            batch.commit().await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
