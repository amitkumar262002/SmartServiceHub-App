package com.smartservicehub.provider.data.repository

import com.smartservicehub.shared.firebase.FirebaseManager
import com.smartservicehub.shared.network.*
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.tasks.await

@Singleton
class ProviderRepository
@Inject
constructor(private val apiService: ApiService, private val firebaseManager: FirebaseManager) {
        suspend fun getDashboardStats(token: String) = apiService.getAdminStats("Bearer $token")

        suspend fun getJobs(token: String) = apiService.getOrders("Bearer $token")

        suspend fun updateJobStatus(token: String, jobId: String, status: String) =
                apiService.updateOrderStatus(
                        "Bearer $token",
                        jobId,
                        UpdateOrderStatusRequest(status)
                )

        suspend fun getUserId() = firebaseManager.getCurrentUserId()

        suspend fun updateLocation(providerId: String, lat: Double, lng: Double) =
                firebaseManager.updateProviderLocation(providerId, lat, lng)

        suspend fun getProvider(providerId: String): com.smartservicehub.data.models.Provider? {
                val snapshot =
                        firebaseManager
                                .firestore
                                .collection("providers")
                                .document(providerId)
                                .get()
                                .await()
                return snapshot.toObject(com.smartservicehub.data.models.Provider::class.java)
        }

        suspend fun createProvider(provider: com.smartservicehub.data.models.Provider) {
                firebaseManager
                        .firestore
                        .collection("providers")
                        .document(provider.providerId)
                        .set(provider)
                        .await()
        }

        suspend fun updateProvider(provider: com.smartservicehub.data.models.Provider) {
                firebaseManager
                        .firestore
                        .collection("providers")
                        .document(provider.providerId)
                        .set(provider)
                        .await()
        }

        suspend fun updateProvider(providerId: String, updates: Map<String, Any>) {
                firebaseManager
                        .firestore
                        .collection("providers")
                        .document(providerId)
                        .update(updates)
                        .await()
        }

        suspend fun updateProviderOnlineStatus(providerId: String, isOnline: Boolean) {
                firebaseManager
                        .firestore
                        .collection("providers")
                        .document(providerId)
                        .update("isOnline", isOnline)
                        .await()
        }

        suspend fun incrementCompletedJobs(providerId: String) {
                val docRef = firebaseManager.firestore.collection("providers").document(providerId)
                try {
                        firebaseManager
                                .firestore
                                .runTransaction { transaction ->
                                        val snapshot = transaction.get(docRef)
                                        val newCount = (snapshot.getLong("completedJobs") ?: 0) + 1
                                        transaction.update(docRef, "completedJobs", newCount)
                                }
                                .await()
                } catch (e: Exception) {
                        e.printStackTrace()
                }
        }
}
