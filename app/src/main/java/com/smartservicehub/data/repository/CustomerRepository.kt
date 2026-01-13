package com.smartservicehub.data.repository

import android.net.Uri
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.storage.FirebaseStorage
import com.smartservicehub.data.model.User
import com.smartservicehub.data.model.Address
import com.smartservicehub.data.model.PaymentMethod
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

data class BookingStats(
    val totalBookings: Int = 0,
    val completedBookings: Int = 0,
    val cancelledBookings: Int = 0,
    val totalSpent: Double = 0.0,
    val averageRating: Float = 0f
)

@Singleton
class CustomerRepository @Inject constructor(
    private val firestore: FirebaseFirestore,
    private val firebaseAuth: FirebaseAuth,
    private val storage: FirebaseStorage
) {
    
    private val usersCollection = firestore.collection("users")
    
    /**
     * Get current user profile
     */
    suspend fun getUserProfile(): Result<User?> {
        return try {
            val userId = firebaseAuth.currentUser?.uid 
                ?: return Result.success(null)
            
            val doc = usersCollection.document(userId).get().await()
            val user = doc.toObject(User::class.java)
            Result.success(user)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * Get user profile with real-time updates
     */
    fun getUserProfileFlow(): Flow<User?> = callbackFlow {
        val userId = firebaseAuth.currentUser?.uid
        if (userId == null) {
            trySend(null)
            close()
            return@callbackFlow
        }
        
        val listener = usersCollection
            .document(userId)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                
                val user = snapshot?.toObject(User::class.java)
                trySend(user)
            }
        
        awaitClose { listener.remove() }
    }
    
    /**
     * Update user profile
     */
    suspend fun updateUserProfile(user: User): Result<Unit> {
        return try {
            val userId = firebaseAuth.currentUser?.uid 
                ?: return Result.failure(Exception("User not logged in"))
            
            usersCollection.document(userId).set(user).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * Upload profile photo
     */
    suspend fun uploadProfilePhoto(uri: Uri): Result<String> {
        return try {
            val userId = firebaseAuth.currentUser?.uid 
                ?: return Result.failure(Exception("User not logged in"))
            
            val filename = "profile_photos/${userId}_${UUID.randomUUID()}.jpg"
            val ref = storage.reference.child(filename)
            
            ref.putFile(uri).await()
            val downloadUrl = ref.downloadUrl.await().toString()
            
            // Update user profile with new photo URL
            usersCollection.document(userId)
                .update("photoUrl", downloadUrl)
                .await()
            
            Result.success(downloadUrl)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * Get user addresses
     */
    suspend fun getUserAddresses(): Result<List<Address>> {
        return try {
            val userId = firebaseAuth.currentUser?.uid 
                ?: return Result.failure(Exception("User not logged in"))
            
            val snapshot = usersCollection
                .document(userId)
                .collection("addresses")
                .get()
                .await()
            
            val addresses = snapshot.documents.mapNotNull { doc ->
                doc.toObject(Address::class.java)?.copy(id = doc.id)
            }
            
            Result.success(addresses)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * Add new address
     */
    suspend fun addAddress(address: Address): Result<String> {
        return try {
            val userId = firebaseAuth.currentUser?.uid 
                ?: return Result.failure(Exception("User not logged in"))
            
            val docRef = usersCollection
                .document(userId)
                .collection("addresses")
                .add(address)
                .await()
            
            Result.success(docRef.id)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * Update address
     */
    suspend fun updateAddress(addressId: String, address: Address): Result<Unit> {
        return try {
            val userId = firebaseAuth.currentUser?.uid 
                ?: return Result.failure(Exception("User not logged in"))
            
            usersCollection
                .document(userId)
                .collection("addresses")
                .document(addressId)
                .set(address)
                .await()
            
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * Delete address
     */
    suspend fun deleteAddress(addressId: String): Result<Unit> {
        return try {
            val userId = firebaseAuth.currentUser?.uid 
                ?: return Result.failure(Exception("User not logged in"))
            
            usersCollection
                .document(userId)
                .collection("addresses")
                .document(addressId)
                .delete()
                .await()
            
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * Get payment methods
     */
    suspend fun getPaymentMethods(): Result<List<PaymentMethod>> {
        return try {
            val userId = firebaseAuth.currentUser?.uid 
                ?: return Result.failure(Exception("User not logged in"))
            
            val snapshot = usersCollection
                .document(userId)
                .collection("paymentMethods")
                .get()
                .await()
            
            val methods = snapshot.documents.mapNotNull { doc ->
                doc.toObject(PaymentMethod::class.java)?.copy(id = doc.id)
            }
            
            Result.success(methods)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * Add payment method
     */
    suspend fun addPaymentMethod(method: PaymentMethod): Result<String> {
        return try {
            val userId = firebaseAuth.currentUser?.uid 
                ?: return Result.failure(Exception("User not logged in"))
            
            val docRef = usersCollection
                .document(userId)
                .collection("paymentMethods")
                .add(method)
                .await()
            
            Result.success(docRef.id)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * Get loyalty points
     */
    suspend fun getLoyaltyPoints(): Result<Int> {
        return try {
            val userId = firebaseAuth.currentUser?.uid 
                ?: return Result.failure(Exception("User not logged in"))
            
            val doc = usersCollection.document(userId).get().await()
            val points = doc.getLong("loyaltyPoints")?.toInt() ?: 0
            
            Result.success(points)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * Add loyalty points
     */
    suspend fun addLoyaltyPoints(points: Int): Result<Unit> {
        return try {
            val userId = firebaseAuth.currentUser?.uid 
                ?: return Result.failure(Exception("User not logged in"))
            
            val currentPoints = getLoyaltyPoints().getOrNull() ?: 0
            usersCollection
                .document(userId)
                .update("loyaltyPoints", currentPoints + points)
                .await()
            
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * Get referral code
     */
    suspend fun getReferralCode(): Result<String> {
        return try {
            val userId = firebaseAuth.currentUser?.uid 
                ?: return Result.failure(Exception("User not logged in"))
            
            val doc = usersCollection.document(userId).get().await()
            var code = doc.getString("referralCode")
            
            // Generate if doesn't exist
            if (code == null) {
                code = generateReferralCode(userId)
                usersCollection.document(userId)
                    .update("referralCode", code)
                    .await()
            }
            
            Result.success(code)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * Apply referral code
     */
    suspend fun applyReferralCode(code: String): Result<Unit> {
        return try {
            val userId = firebaseAuth.currentUser?.uid 
                ?: return Result.failure(Exception("User not logged in"))
            
            // Check if user already used a referral
            val userDoc = usersCollection.document(userId).get().await()
            if (userDoc.getBoolean("usedReferral") == true) {
                return Result.failure(Exception("You have already used a referral code"))
            }
            
            // Find user with this referral code
            val referrerSnapshot = usersCollection
                .whereEqualTo("referralCode", code)
                .limit(1)
                .get()
                .await()
            
            if (referrerSnapshot.isEmpty) {
                return Result.failure(Exception("Invalid referral code"))
            }
            
            val referrerId = referrerSnapshot.documents[0].id
            
            if (referrerId == userId) {
                return Result.failure(Exception("You cannot use your own referral code"))
            }
            
            // Award points to both users
            val batch = firestore.batch()
            
            // Award referrer
            val referrerRef = usersCollection.document(referrerId)
            batch.update(referrerRef, "loyaltyPoints", com.google.firebase.firestore.FieldValue.increment(100))
            
            // Award new user
            val userRef = usersCollection.document(userId)
            batch.update(userRef, "loyaltyPoints", com.google.firebase.firestore.FieldValue.increment(50))
            batch.update(userRef, "usedReferral", true)
            
            batch.commit().await()
            
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * Get booking statistics
     */
    suspend fun getBookingStats(): Result<BookingStats> {
        return try {
            val userId = firebaseAuth.currentUser?.uid 
                ?: return Result.failure(Exception("User not logged in"))
            
            val bookingsSnapshot = firestore.collection("bookings")
                .whereEqualTo("userId", userId)
                .get()
                .await()
            
            val bookings = bookingsSnapshot.documents.mapNotNull { doc ->
                doc.toObject(com.smartservicehub.data.model.Booking::class.java)
            }
            
            val stats = BookingStats(
                totalBookings = bookings.size,
                completedBookings = bookings.count { it.status == com.smartservicehub.data.model.BookingStatus.COMPLETED },
                cancelledBookings = bookings.count { it.status == com.smartservicehub.data.model.BookingStatus.CANCELLED },
                totalSpent = bookings
                    .filter { it.status == com.smartservicehub.data.model.BookingStatus.COMPLETED }
                    .sumOf { it.totalAmount },
                averageRating = bookings
                    .mapNotNull { it.rating }
                    .average()
                    .toFloat()
            )
            
            Result.success(stats)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    private fun generateReferralCode(userId: String): String {
        // Generate a 6-character alphanumeric code
        val chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789"
        val prefix = userId.take(2).uppercase()
        val random = (1..4).map { chars.random() }.joinToString("")
        return prefix + random
    }
}
