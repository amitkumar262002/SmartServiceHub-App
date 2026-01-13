package com.smartservicehub.data.repository

import com.google.firebase.firestore.FirebaseFirestore
import com.smartservicehub.data.models.Service
import com.smartservicehub.data.models.SubService
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

@Singleton
class ServiceRepository @Inject constructor(private val firestore: FirebaseFirestore) {
    private val servicesCollection = firestore.collection("services")

    suspend fun getAllServices(onlyActive: Boolean = true): Result<List<Service>> {
        return try {
            val query = if (onlyActive) {
                servicesCollection.whereEqualTo("active", true)
            } else {
                servicesCollection
            }
            val snapshot = query.get().await()
            val services = snapshot.documents.mapNotNull { doc ->
                doc.toObject(Service::class.java)?.apply { id = doc.id }
            }
            Result.success(services)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getServiceById(serviceId: String): Result<Service> {
        return try {
            val doc = servicesCollection.document(serviceId).get().await()
            if (doc.exists()) {
                val service = doc.toObject(Service::class.java)?.apply { id = doc.id } ?: Service()
                Result.success(service)
            } else {
                Result.failure(Exception("Service not found"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getServicesByCategory(category: String): Result<List<Service>> {
        return try {
            val snapshot = servicesCollection
                .whereEqualTo("category", category)
                .whereEqualTo("active", true)
                .get()
                .await()
            
            val services = snapshot.documents.mapNotNull { doc ->
                doc.toObject(Service::class.java)?.apply { id = doc.id }
            }
            Result.success(services)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getSubServices(serviceId: String): Result<List<SubService>> {
        return try {
            val snapshot = servicesCollection.document(serviceId)
                .collection("subServices")
                .get()
                .await()
            
            val subServices = snapshot.documents.mapNotNull { doc ->
                doc.toObject(SubService::class.java)?.copy(id = doc.id, serviceId = serviceId)
            }
            Result.success(subServices)
        } catch (e: Exception) {
            Result.success(emptyList())
        }
    }

    suspend fun updateService(serviceId: String, updates: Map<String, Any>): Result<Unit> {
        return try {
            servicesCollection.document(serviceId).update(updates).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun updateServiceStatus(serviceId: String, isActive: Boolean): Result<Unit> {
        return try {
            servicesCollection.document(serviceId).update("active", isActive).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun approveService(serviceId: String, approve: Boolean): Result<Unit> {
        return try {
            servicesCollection.document(serviceId).update("isApproved", approve).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun getProviderServicesFlow(providerId: String): Flow<List<Service>> = callbackFlow {
        val registration = servicesCollection.whereEqualTo("providerId", providerId)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                val services = snapshot?.documents?.mapNotNull {
                    it.toObject(Service::class.java)?.apply { id = it.id }
                } ?: emptyList()
                trySend(services)
            }
        awaitClose { registration.remove() }
    }

    suspend fun createService(service: Service): Result<Unit> {
        return try {
            val id = if (service.id.isEmpty()) servicesCollection.document().id else service.id
            service.id = id
            servicesCollection.document(id).set(service).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deleteService(serviceId: String): Result<Unit> {
        return try {
            servicesCollection.document(serviceId).delete().await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
