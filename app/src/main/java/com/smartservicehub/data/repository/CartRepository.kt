package com.smartservicehub.data.repository

import com.google.firebase.firestore.FirebaseFirestore
import com.smartservicehub.data.model.Cart
import com.smartservicehub.data.model.CartItem
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CartRepository @Inject constructor(
    private val firestore: FirebaseFirestore
) {
    fun getCart(userId: String): Flow<Cart> = callbackFlow {
        val subscription = firestore.collection("carts").document(userId)
            .addSnapshotListener { snapshot, _ ->
                val cart = snapshot?.toObject(Cart::class.java) ?: Cart(userId = userId)
                trySend(cart)
            }
        awaitClose { subscription.remove() }
    }

    suspend fun addToCart(userId: String, item: CartItem) {
        val cartRef = firestore.collection("carts").document(userId)
        val currentCart = cartRef.get().await().toObject(Cart::class.java) ?: Cart(userId = userId)
        
        val updatedItems = currentCart.items.toMutableList()
        val existingItem = updatedItems.find { it.serviceId == item.serviceId }
        
        if (existingItem != null) {
            val index = updatedItems.indexOf(existingItem)
            updatedItems[index] = existingItem.copy(quantity = existingItem.quantity + 1)
        } else {
            updatedItems.add(item)
        }
        
        cartRef.set(currentCart.copy(items = updatedItems)).await()
    }

    suspend fun removeFromCart(userId: String, serviceId: String) {
        val cartRef = firestore.collection("carts").document(userId)
        val currentCart = cartRef.get().await().toObject(Cart::class.java) ?: return
        
        val updatedItems = currentCart.items.filter { it.serviceId != serviceId }
        cartRef.set(currentCart.copy(items = updatedItems)).await()
    }

    suspend fun clearCart(userId: String) {
        firestore.collection("carts").document(userId).delete().await()
    }

    suspend fun updateQuantity(userId: String, serviceId: String, newQuantity: Int) {
        val cartRef = firestore.collection("carts").document(userId)
        val currentCart = cartRef.get().await().toObject(Cart::class.java) ?: return
        
        val updatedItems = currentCart.items.map { 
            if (it.serviceId == serviceId) it.copy(quantity = newQuantity) else it 
        }
        cartRef.set(currentCart.copy(items = updatedItems)).await()
    }
}
