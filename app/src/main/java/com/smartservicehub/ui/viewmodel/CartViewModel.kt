package com.smartservicehub.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import com.smartservicehub.data.model.Cart
import com.smartservicehub.data.model.CartItem
import com.smartservicehub.data.repository.CartRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class CartUiState(
    val cart: Cart = Cart(),
    val isLoading: Boolean = false,
    val error: String? = null
)

@HiltViewModel
class CartViewModel @Inject constructor(
    private val repository: CartRepository,
    private val auth: FirebaseAuth
) : ViewModel() {

    private val _uiState = MutableStateFlow(CartUiState())
    val uiState: StateFlow<CartUiState> = _uiState.asStateFlow()

    init {
        val userId = auth.currentUser?.uid
        if (userId != null) {
            viewModelScope.launch {
                _uiState.update { it.copy(isLoading = true) }
                repository.getCart(userId)
                    .catch { e -> _uiState.update { it.copy(isLoading = false, error = e.message) } }
                    .collect { cart ->
                        _uiState.update { it.copy(cart = cart, isLoading = false) }
                    }
            }
        }
    }

    fun addToCart(item: CartItem) {
        val userId = auth.currentUser?.uid ?: return
        viewModelScope.launch {
            repository.addToCart(userId, item)
        }
    }

    fun removeFromCart(serviceId: String) {
        val userId = auth.currentUser?.uid ?: return
        viewModelScope.launch {
            repository.removeFromCart(userId, serviceId)
        }
    }

    fun updateQuantity(serviceId: String, newQuantity: Int) {
        val userId = auth.currentUser?.uid ?: return
        viewModelScope.launch {
            if (newQuantity <= 0) {
                repository.removeFromCart(userId, serviceId)
            } else {
                repository.updateQuantity(userId, serviceId, newQuantity)
            }
        }
    }
}
