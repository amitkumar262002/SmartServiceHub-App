package com.smartservicehub.data.repository

import com.google.firebase.firestore.FirebaseFirestore
import com.smartservicehub.data.models.Provider
import com.smartservicehub.data.models.User
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.tasks.await

@Singleton
class UserRepository @Inject constructor(private val firestore: FirebaseFirestore) {
    private val usersCollection = firestore.collection("users")

    suspend fun getUser(uid: String): Result<User?> {
        return try {
            val doc = usersCollection.document(uid).get().await()
            val user = doc.toObject(User::class.java)
            Result.success(user)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getAllUsers(): Result<List<User>> {
        return try {
            val snapshot = usersCollection.get().await()
            val users = snapshot.documents.mapNotNull { it.toObject(User::class.java) }
            Result.success(users)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun blockUser(uid: String, block: Boolean): Result<Unit> {
        return try {
            usersCollection.document(uid).update("isActive", !block).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // Additional methods needed by Admin
    suspend fun getAllProviders(): Result<List<Provider>> {
        return try {
            val snapshot = firestore.collection("providers").get().await()
            val providers = snapshot.documents.mapNotNull { it.toObject(Provider::class.java) }
            Result.success(providers)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getProvider(uid: String): Provider? {
        return try {
            val doc = firestore.collection("providers").document(uid).get().await()
            doc.toObject(Provider::class.java)
        } catch (e: Exception) {
            null
        }
    }

    suspend fun updateProviderOnlineStatus(uid: String, isOnline: Boolean): Result<Unit> {
        return try {
            firestore.collection("providers").document(uid).update("isOnline", isOnline).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getOnlineProviders(category: String): Result<List<Provider>> {
        return try {
            val snapshot =
                    firestore
                            .collection("providers")
                            .whereEqualTo("isOnline", true)
                            // .whereEqualTo("serviceType", category) // Assuming serviceType is
                            // supported
                            .get()
                            .await()
            val providers = snapshot.documents.mapNotNull { it.toObject(Provider::class.java) }
            Result.success(providers)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
