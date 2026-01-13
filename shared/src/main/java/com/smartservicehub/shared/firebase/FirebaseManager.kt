package com.smartservicehub.shared.firebase

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import com.google.firebase.firestore.FirebaseFirestore
import com.smartservicehub.data.models.ChatMessage
import com.smartservicehub.data.models.Notification
import com.smartservicehub.data.models.Order
import com.smartservicehub.data.models.ProviderLocation
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

/**
 * Firebase Manager Centralized Firebase operations for SmartServiceHub Shared between Customer and
 * Provider apps
 */
object FirebaseManager {

    // Firebase instances
    val auth: FirebaseAuth = FirebaseAuth.getInstance()
    val database: FirebaseDatabase = FirebaseDatabase.getInstance()
    val firestore: FirebaseFirestore = FirebaseFirestore.getInstance()

    // ==================== AUTHENTICATION ====================

    /** Sign in with email and password */
    suspend fun signInWithEmail(email: String, password: String): Result<String> {
        return try {
            val result = auth.signInWithEmailAndPassword(email, password).await()
            val idToken = result.user?.getIdToken(false)?.await()?.token
            if (idToken != null) {
                Result.success(idToken)
            } else {
                Result.failure(Exception("Failed to get token"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /** Sign in with Google */
    suspend fun signInWithGoogle(idToken: String): Result<String> {
        return try {
            val credential = GoogleAuthProvider.getCredential(idToken, null)
            val result = auth.signInWithCredential(credential).await()
            val token = result.user?.getIdToken(false)?.await()?.token
            if (token != null) {
                Result.success(token)
            } else {
                Result.failure(Exception("Failed to get token"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /** Create account with email and password */
    suspend fun createAccount(email: String, password: String): Result<String> {
        return try {
            val result = auth.createUserWithEmailAndPassword(email, password).await()
            val idToken = result.user?.getIdToken(false)?.await()?.token
            if (idToken != null) {
                Result.success(idToken)
            } else {
                Result.failure(Exception("Failed to get token"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /** Sign out */
    fun signOut() {
        auth.signOut()
    }

    /** Get current user ID */
    fun getCurrentUserId(): String? {
        return auth.currentUser?.uid
    }

    /** Check if user is logged in */
    fun isLoggedIn(): Boolean {
        return auth.currentUser != null
    }

    // ==================== REALTIME DATABASE ====================

    /** Listen to order updates in real-time */
    fun listenToOrder(orderId: String): Flow<Order?> = callbackFlow {
        val orderRef = database.getReference("orders/$orderId")

        val listener =
                object : ValueEventListener {
                    override fun onDataChange(snapshot: DataSnapshot) {
                        val order = snapshot.getValue(Order::class.java)
                        trySend(order)
                    }

                    override fun onCancelled(error: DatabaseError) {
                        close(error.toException())
                    }
                }

        orderRef.addValueEventListener(listener)

        awaitClose { orderRef.removeEventListener(listener) }
    }

    /** Listen to notifications for a user */
    fun listenToNotifications(userId: String, userType: String): Flow<Notification> = callbackFlow {
        val notificationsRef =
                when (userType) {
                    "customer" -> database.getReference("customer_notifications/$userId")
                    "provider" -> database.getReference("provider_notifications/$userId")
                    else -> database.getReference("notifications/$userId")
                }

        val listener =
                object : ValueEventListener {
                    override fun onDataChange(snapshot: DataSnapshot) {
                        snapshot.children.forEach { child ->
                            val notification = child.getValue(Notification::class.java)
                            notification?.let { trySend(it) }
                        }
                    }

                    override fun onCancelled(error: DatabaseError) {
                        close(error.toException())
                    }
                }

        notificationsRef.addValueEventListener(listener)

        awaitClose { notificationsRef.removeEventListener(listener) }
    }

    /** Send a chat message */
    suspend fun sendMessage(orderId: String, message: ChatMessage): Result<Unit> {
        return try {
            val messagesRef = database.getReference("chat_rooms/$orderId")
            messagesRef.push().setValue(message).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /** Listen to chat messages */
    fun listenToChatMessages(orderId: String): Flow<List<ChatMessage>> = callbackFlow {
        val messagesRef = database.getReference("chat_rooms/$orderId")

        val listener =
                object : ValueEventListener {
                    override fun onDataChange(snapshot: DataSnapshot) {
                        val messages = mutableListOf<ChatMessage>()
                        snapshot.children.forEach { child ->
                            val message = child.getValue(ChatMessage::class.java)
                            message?.let { messages.add(it) }
                        }
                        trySend(messages.sortedBy { it.timestamp })
                    }

                    override fun onCancelled(error: DatabaseError) {
                        close(error.toException())
                    }
                }

        messagesRef.addValueEventListener(listener)

        awaitClose { messagesRef.removeEventListener(listener) }
    }

    /** Update order status in real-time */
    suspend fun updateOrderStatus(orderId: String, status: String): Result<Unit> {
        return try {
            val orderRef = database.getReference("orders/$orderId/status")
            orderRef.setValue(status).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /** Update provider location */
    suspend fun updateProviderLocation(
            providerId: String,
            latitude: Double,
            longitude: Double
    ): Result<Unit> {
        return try {
            val locationRef = database.getReference("provider_locations/$providerId")
            val location =
                    mapOf(
                            "latitude" to latitude,
                            "longitude" to longitude,
                            "timestamp" to System.currentTimeMillis()
                    )
            locationRef.setValue(location).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /** Listen to provider location updates */
    fun listenToProviderLocation(providerId: String): Flow<ProviderLocation?> = callbackFlow {
        val locationRef = database.getReference("provider_locations/$providerId")

        val listener =
                object : ValueEventListener {
                    override fun onDataChange(snapshot: DataSnapshot) {
                        val location = snapshot.getValue(ProviderLocation::class.java)
                        trySend(location)
                    }

                    override fun onCancelled(error: DatabaseError) {
                        close(error.toException())
                    }
                }

        locationRef.addValueEventListener(listener)

        awaitClose { locationRef.removeEventListener(listener) }
    }

    // ==================== FIRESTORE ====================

    /** Get user profile from Firestore */
    suspend fun getUserProfile(userId: String): Result<com.smartservicehub.data.models.User> {
        return try {
            val document = firestore.collection("users").document(userId).get().await()
            val profile = document.toObject(com.smartservicehub.data.models.User::class.java)
            if (profile != null) {
                Result.success(profile)
            } else {
                Result.failure(Exception("Profile not found"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /** Update user profile in Firestore */
    suspend fun updateUserProfile(userId: String, updates: Map<String, Any>): Result<Unit> {
        return try {
            firestore.collection("users").document(userId).update(updates).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /** Get all orders for a user */
    suspend fun getUserOrders(userId: String, role: String): Result<List<Order>> {
        return try {
            val field = if (role == "customer") "customerId" else "providerId"
            val query = firestore.collection("orders").whereEqualTo(field, userId).get().await()

            val orders = query.documents.mapNotNull { it.toObject(Order::class.java) }
            Result.success(orders)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
