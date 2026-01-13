package com.smartservicehub.data.repository

import com.google.firebase.firestore.FirebaseFirestore
import com.smartservicehub.data.model.Address
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AddressRepository @Inject constructor(
    private val firestore: FirebaseFirestore
) {
    suspend fun getAddressByPincode(pincode: String): Map<String, String>? {
        // In a real app, use a PinCode API. Here we mock India-based results.
        return when (pincode) {
            "560001" -> mapOf("city" to "Bangalore", "state" to "Karnataka")
            "110001" -> mapOf("city" to "New Delhi", "state" to "Delhi")
            "400001" -> mapOf("city" to "Mumbai", "state" to "Maharashtra")
            else -> null
        }
    }

    suspend fun saveAddress(userId: String, address: Address) {
        val id = if (address.id.isEmpty()) firestore.collection("users").document(userId).collection("addresses").document().id else address.id
        firestore.collection("users").document(userId)
            .collection("addresses").document(id)
            .set(address.copy(id = id))
            .await()
    }

    suspend fun getUserAddresses(userId: String): List<Address> {
        val snapshot = firestore.collection("users").document(userId)
            .collection("addresses")
            .get()
            .await()
        return snapshot.documents.mapNotNull { it.toObject(Address::class.java) }
    }
}
