package com.smartservicehub.data.repository

import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.smartservicehub.data.models.Order
import com.smartservicehub.data.models.OrderStatus
import java.util.Calendar
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

@Singleton
class OrderRepository @Inject constructor(private val firestore: FirebaseFirestore) {

    private val ordersCollection = firestore.collection("orders")
    private val providersCollection = firestore.collection("providers")

    suspend fun createOrder(order: Order): Result<Unit> {
        return try {
            ordersCollection.document(order.orderId).set(order).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun getOrderFlow(orderId: String): Flow<Order?> = callbackFlow {
        val listener =
                ordersCollection.document(orderId).addSnapshotListener { snapshot, error ->
                    if (error != null) {
                        close(error)
                        return@addSnapshotListener
                    }
                    trySend(snapshot?.toObject(Order::class.java))
                }
        awaitClose { listener.remove() }
    }

    fun getAvailableOrdersFlow(): Flow<List<Order>> = callbackFlow {
        val listener =
                ordersCollection
                        .whereEqualTo("status", OrderStatus.PENDING)
                        .orderBy("createdAt", Query.Direction.DESCENDING)
                        .addSnapshotListener { snapshot, error ->
                            if (error != null) {
                                close(error)
                                return@addSnapshotListener
                            }
                            val orders =
                                    snapshot?.documents?.mapNotNull {
                                        it.toObject(Order::class.java)
                                    }
                                            ?: emptyList()
                            trySend(orders)
                        }
        awaitClose { listener.remove() }
    }

    fun getCustomerOrdersFlow(customerId: String): Flow<List<Order>> = callbackFlow {
        val listener =
                ordersCollection
                        .whereEqualTo("customerId", customerId)
                        .orderBy("createdAt", Query.Direction.DESCENDING)
                        .addSnapshotListener { snapshot, error ->
                            if (error != null) {
                                close(error)
                                return@addSnapshotListener
                            }
                            val orders =
                                    snapshot?.documents?.mapNotNull {
                                        it.toObject(Order::class.java)
                                    }
                                            ?: emptyList()
                            trySend(orders)
                        }
        awaitClose { listener.remove() }
    }

    suspend fun acceptOrder(orderId: String, providerId: String): Result<Unit> {
        return try {
            val updates =
                    mapOf(
                            "providerId" to providerId,
                            "status" to OrderStatus.ACCEPTED,
                            "acceptedAt" to System.currentTimeMillis()
                    )
            ordersCollection.document(orderId).update(updates).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun rejectOrder(orderId: String, providerId: String, reason: String): Result<Unit> {
        return try {
            val updates =
                    mapOf(
                            "status" to OrderStatus.REJECTED,
                            "cancelledBy" to providerId,
                            "cancellationReason" to reason,
                            "cancelledAt" to System.currentTimeMillis()
                    )
            ordersCollection.document(orderId).update(updates).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun updateOrderStatus(orderId: String, status: OrderStatus): Result<Unit> {
        return try {
            val updates =
                    mutableMapOf<String, Any>(
                            "status" to status,
                            "updatedAt" to System.currentTimeMillis()
                    )

            when (status) {
                OrderStatus.IN_PROGRESS -> updates["startedAt"] = System.currentTimeMillis()
                OrderStatus.COMPLETED -> updates["completedAt"] = System.currentTimeMillis()
                else -> {}
            }

            ordersCollection.document(orderId).update(updates).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun updateProviderLocation(
            orderId: String,
            latitude: Double,
            longitude: Double
    ): Result<Unit> {
        return try {
            val updates =
                    mapOf(
                            "latitude" to latitude,
                            "longitude" to longitude,
                            "updatedAt" to System.currentTimeMillis()
                    )
            ordersCollection.document(orderId).update(updates).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun updateOrder(orderId: String, updates: Map<String, Any>): Result<Unit> {
        return try {
            ordersCollection.document(orderId).update(updates).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun getProviderEarningsFlow(providerId: String): Flow<Double> = callbackFlow {
        val listener =
                ordersCollection
                        .whereEqualTo("providerId", providerId)
                        .whereEqualTo("status", OrderStatus.COMPLETED)
                        .addSnapshotListener { snapshot, error ->
                            if (error != null) {
                                close(error)
                                return@addSnapshotListener
                            }
                            val totalEarnings =
                                    snapshot?.documents
                                            ?.mapNotNull { it.toObject(Order::class.java) }
                                            ?.sumOf { it.totalPrice }
                                            ?: 0.0
                            trySend(totalEarnings)
                        }
        awaitClose { listener.remove() }
    }

    fun getProviderOrdersFlow(providerId: String): Flow<List<Order>> = callbackFlow {
        val listener =
                ordersCollection
                        .whereEqualTo("providerId", providerId)
                        .orderBy("createdAt", Query.Direction.DESCENDING)
                        .addSnapshotListener { snapshot, error ->
                            if (error != null) {
                                close(error)
                                return@addSnapshotListener
                            }
                            val orders =
                                    snapshot?.documents?.mapNotNull {
                                        it.toObject(Order::class.java)
                                    }
                                            ?: emptyList()
                            trySend(orders)
                        }
        awaitClose { listener.remove() }
    }
    suspend fun getMonthlyEarnings(providerId: String): List<Pair<String, Double>> {
        return try {
            val snapshot =
                    ordersCollection
                            .whereEqualTo("providerId", providerId)
                            .whereEqualTo("status", OrderStatus.COMPLETED)
                            .get()
                            .await()

            val orders = snapshot.documents.mapNotNull { it.toObject(Order::class.java) }
            val monthlyMap = mutableMapOf<String, Double>()
            val months =
                    listOf(
                            "Jan",
                            "Feb",
                            "Mar",
                            "Apr",
                            "May",
                            "Jun",
                            "Jul",
                            "Aug",
                            "Sep",
                            "Oct",
                            "Nov",
                            "Dec"
                    )

            orders.forEach { order ->
                val cal = Calendar.getInstance().apply { timeInMillis = order.createdAt }
                val monthName = months[cal.get(Calendar.MONTH)]
                monthlyMap[monthName] = (monthlyMap[monthName] ?: 0.0) + order.totalPrice
            }

            monthlyMap.toList().take(6)
        } catch (e: Exception) {
            emptyList()
        }
    }
}
