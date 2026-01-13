package com.smartservicehub.data.repository

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.*
import com.smartservicehub.data.models.*
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.math.*

@Singleton
class FirebaseRepository @Inject constructor(
    private val auth: FirebaseAuth,
    private val database: FirebaseDatabase
) {
    val usersRef = database.getReference("users")
    val providersRef = database.getReference("providers")
    val servicesRef = database.getReference("services")
    val ordersRef = database.getReference("orders")
    val chatsRef = database.getReference("chats")
    val locationsRef = database.getReference("locations")
    val mediaRef = database.getReference("media")

    // ========================================
    // USER MANAGEMENT
    // ========================================

    suspend fun createUser(user: User): Result<Unit> {
        return try {
            usersRef.child(user.uid).setValue(user).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun createProvider(provider: Provider): Result<Unit> {
        return try {
            providersRef.child(provider.uid).setValue(provider).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun getCurrentUser(): String? = auth.currentUser?.uid

    fun getUser(userId: String): Flow<User?> = callbackFlow {
        val listener = usersRef.child(userId).addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                try {
                    val user = snapshot.getValue(User::class.java)
                    trySend(user)
                } catch (e: Exception) {
                    // Handle error
                }
            }

            override fun onCancelled(error: DatabaseError) {
                // Handle error
            }
        })

        awaitClose { usersRef.child(userId).removeEventListener(listener) }
    }

    fun getProvider(providerId: String): Flow<Provider?> = callbackFlow {
        val listener = providersRef.child(providerId).addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                try {
                    val provider = snapshot.getValue(Provider::class.java)
                    trySend(provider)
                } catch (e: Exception) {
                    // Handle error
                }
            }

            override fun onCancelled(error: DatabaseError) {
                // Handle error
            }
        })

        awaitClose { providersRef.child(providerId).removeEventListener(listener) }
    }

    // ========================================
    // SERVICE MANAGEMENT
    // ========================================

    fun getServices(): Flow<List<Service>> = callbackFlow {
        val listener = servicesRef.orderByChild("active").equalTo(true)
            .addValueEventListener(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    try {
                        val services = snapshot.children.mapNotNull { it.getValue(Service::class.java) }
                        trySend(services)
                    } catch (e: Exception) {
                        // Handle error
                    }
                }

                override fun onCancelled(error: DatabaseError) {
                    // Handle error
                }
            })

        awaitClose { servicesRef.removeEventListener(listener) }
    }

    fun getServicesByCategory(category: String): Flow<List<Service>> = callbackFlow {
        val listener = servicesRef.orderByChild("category").equalTo(category)
            .addValueEventListener(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    try {
                        val services = snapshot.children.mapNotNull { it.getValue(Service::class.java) }
                            .filter { it.active }
                        trySend(services)
                    } catch (e: Exception) {
                        // Handle error
                    }
                }

                override fun onCancelled(error: DatabaseError) {
                    // Handle error
                }
            })

        awaitClose { servicesRef.removeEventListener(listener) }
    }

    // ========================================
    // ORDER MANAGEMENT WITH GEO-ASSIGNMENT
    // ========================================

    suspend fun createOrder(order: Order): Result<String> {
        return try {
            val orderId = ordersRef.push().key ?: throw Exception("Failed to generate order ID")
            val orderWithId = order.copy(orderId = orderId)
            ordersRef.child(orderId).setValue(orderWithId).await()
            
            // Trigger geo-assignment
            assignOrderToProviders(orderWithId)
            
            Result.success(orderId)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private suspend fun assignOrderToProviders(order: Order) {
        try {
            // Use latitude and longitude from order
            val customerLat = order.latitude
            val customerLon = order.longitude
            
            // Find eligible providers
            val eligibleProviders = findEligibleProviders(
                serviceId = order.serviceId,
                customerLat = customerLat,
                customerLon = customerLon
            )
            
            // Push order to all eligible providers
            eligibleProviders.forEach { provider ->
                // Create order assignment for provider
                val providerOrderRef = providersRef.child(provider.uid).child("pendingOrders").child(order.orderId)
                providerOrderRef.setValue(mapOf(
                    "orderId" to order.orderId,
                    "customerId" to order.customerId,
                    "serviceId" to order.serviceId,
                    "latitude" to customerLat,
                    "longitude" to customerLon,
                    "createdAt" to order.createdAt,
                    "expiresAt" to (System.currentTimeMillis() + 300000) // 5 minutes
                )).await()
            }
        } catch (e: Exception) {
            // Handle assignment error
        }
    }

    private suspend fun findEligibleProviders(
        serviceId: String,
        customerLat: Double,
        customerLon: Double
    ): List<Provider> {
        return try {
            // Get all online providers
            val snapshot = providersRef.orderByChild("online").equalTo(true).get().await()
            
            val providers = snapshot.children.mapNotNull { it.getValue(Provider::class.java) }
            
            // Filter by service and distance
            providers.filter { provider ->
                provider.services.contains(serviceId) && 
                provider.location?.let { location ->
                    calculateDistance(
                        customerLat,
                        customerLon,
                        location.latitude,
                        location.longitude
                    ) <= 10.0 // 10 km radius
                } == true
            }
        } catch (e: Exception) {
            emptyList()
        }
    }

    private fun calculateDistance(
        lat1: Double, lon1: Double,
        lat2: Double, lon2: Double
    ): Double {
        val r = 6371 // Earth's radius in kilometers
        val dLat = Math.toRadians(lat2 - lat1)
        val dLon = Math.toRadians(lon2 - lon1)
        val a = sin(dLat / 2).pow(2) +
                cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) *
                sin(dLon / 2).pow(2)
        val c = 2 * asin(sqrt(a))
        return r * c
    }

    // Atomic order acceptance
    suspend fun acceptOrder(orderId: String, providerId: String): Result<Boolean> {
        return try {
            val orderRef = ordersRef.child(orderId)
            
            val committed = suspendCancellableCoroutine<Boolean> { continuation ->
                orderRef.runTransaction(object : com.google.firebase.database.Transaction.Handler {
                    override fun doTransaction(currentData: MutableData): com.google.firebase.database.Transaction.Result {
                        val order = currentData.getValue(Order::class.java)
                        
                        if (order?.status == OrderStatus.CREATED && (order.providerId == null || order.providerId.isEmpty())) {
                            val updatedOrder = order.copy(
                                providerId = providerId,
                                status = OrderStatus.ASSIGNED
                            )
                            currentData.setValue(updatedOrder)
                            return com.google.firebase.database.Transaction.success(currentData)
                        }
                        return com.google.firebase.database.Transaction.abort()
                    }

                    override fun onComplete(
                        error: DatabaseError?,
                        committed: Boolean,
                        currentData: DataSnapshot?
                    ) {
                        if (error != null) {
                            continuation.resumeWith(Result.failure(error.toException()))
                        } else {
                            continuation.resume(committed)
                        }
                    }
                })
            }
            Result.success(committed)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun getOrdersForCustomer(customerId: String): Flow<List<Order>> = callbackFlow {
        val listener = ordersRef.orderByChild("customerId").equalTo(customerId)
            .addValueEventListener(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    try {
                        val orders = snapshot.children.mapNotNull { it.getValue(Order::class.java) }
                            .sortedByDescending { it.createdAt }
                        trySend(orders)
                    } catch (e: Exception) {
                        // Handle error
                    }
                }

                override fun onCancelled(error: DatabaseError) {
                    // Handle error
                }
            })

        awaitClose { ordersRef.removeEventListener(listener) }
    }

    fun getOrdersForProvider(providerId: String): Flow<List<Order>> = callbackFlow {
        val listener = ordersRef.orderByChild("providerId").equalTo(providerId)
            .addValueEventListener(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    try {
                        val orders = snapshot.children.mapNotNull { it.getValue(Order::class.java) }
                            .sortedByDescending { it.createdAt }
                        trySend(orders)
                    } catch (e: Exception) {
                        // Handle error
                    }
                }

                override fun onCancelled(error: DatabaseError) {
                    // Handle error
                }
            })

        awaitClose { ordersRef.removeEventListener(listener) }
    }

    // ========================================
    // REAL-TIME LOCATION TRACKING
    // ========================================

    suspend fun updateProviderLocation(orderId: String, location: ProviderLocation): Result<Unit> {
        return try {
            locationsRef.child(orderId).child("providerLocation").setValue(location).await()
            
            // Also update in order
            ordersRef.child(orderId).child("providerLocation").setValue(location).await()
            
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun getProviderLocation(orderId: String): Flow<ProviderLocation?> = callbackFlow {
        val listener = locationsRef.child(orderId).child("providerLocation")
            .addValueEventListener(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    try {
                        val location = snapshot.getValue(ProviderLocation::class.java)
                        trySend(location)
                    } catch (e: Exception) {
                        // Handle error
                    }
                }

                override fun onCancelled(error: DatabaseError) {
                    // Handle error
                }
            })

        awaitClose { locationsRef.child(orderId).child("providerLocation").removeEventListener(listener) }
    }

    // ========================================
    // CHAT FUNCTIONALITY
    // ========================================

    suspend fun sendMessage(message: ChatMessage): Result<String> {
        return try {
            val messageId = chatsRef.child(message.orderId).push().key 
                ?: throw Exception("Failed to generate message ID")
            
            val messageWithId = message.copy(id = messageId)
            chatsRef.child(message.orderId).child(messageId).setValue(messageWithId).await()
            
            // Update chat room
            updateChatRoom(message.orderId, messageWithId)
            
            Result.success(messageId)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private suspend fun updateChatRoom(orderId: String, message: ChatMessage) {
        try {
            val chatRoomRef = database.getReference("chatRooms").child(orderId)
            
            chatRoomRef.updateChildren(mapOf(
                "lastMessage" to message,
                "updatedAt" to System.currentTimeMillis()
            )).await()
        } catch (e: Exception) {
            // Handle error
        }
    }

    fun getChatMessages(orderId: String): Flow<List<ChatMessage>> = callbackFlow {
        val listener = chatsRef.child(orderId).orderByChild("timestamp")
            .addChildEventListener(object : ChildEventListener {
                override fun onChildAdded(snapshot: DataSnapshot, previousChildName: String?) {
                    try {
                        val message = snapshot.getValue(ChatMessage::class.java)
                        message?.let { trySend(listOf(it)) }
                    } catch (e: Exception) {
                        // Handle error
                    }
                }

                override fun onChildChanged(snapshot: DataSnapshot, previousChildName: String?) {
                    try {
                        val message = snapshot.getValue(ChatMessage::class.java)
                        message?.let { trySend(listOf(it)) }
                    } catch (e: Exception) {
                        // Handle error
                    }
                }

                override fun onChildRemoved(snapshot: DataSnapshot) {}
                override fun onChildMoved(snapshot: DataSnapshot, previousChildName: String?) {}
                override fun onCancelled(error: DatabaseError) {}
            })

        awaitClose { chatsRef.child(orderId).removeEventListener(listener) }
    }

    // ========================================
    // PROVIDER ONLINE STATUS
    // ========================================

    suspend fun setProviderOnlineStatus(providerId: String, isOnline: Boolean): Result<Unit> {
        return try {
            providersRef.child(providerId).child("online").setValue(isOnline).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // ========================================
    // MEDIA UPLOAD
    // ========================================

    suspend fun uploadMedia(mediaUpload: MediaUpload): Result<String> {
        return try {
            val mediaId = mediaRef.push().key ?: throw Exception("Failed to generate media ID")
            val mediaWithId = mediaUpload.copy(id = mediaId)
            mediaRef.child(mediaId).setValue(mediaWithId).await()
            Result.success(mediaId)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
