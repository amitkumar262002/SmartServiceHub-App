package com.smartservicehub.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import com.smartservicehub.data.models.Order
import com.smartservicehub.data.models.OrderStatus
import com.smartservicehub.data.repository.OrderRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class BookingsViewModel @Inject constructor(
    private val orderRepository: OrderRepository,
    private val auth: FirebaseAuth
) : ViewModel() {

    private val _orders = MutableStateFlow<List<Order>>(emptyList())
    val orders: StateFlow<List<Order>> = _orders.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _isVault = MutableStateFlow(false)
    val isVault: StateFlow<Boolean> = _isVault.asStateFlow()

    init {
        loadOrders()
    }

    private fun loadOrders() {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val userId = auth.currentUser?.uid
                if (userId != null) {
                    orderRepository.getCustomerOrdersFlow(userId).collect { orderList ->
                        _orders.value = orderList
                    }
                }
            } catch (e: Exception) {
                // Handle error
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun toggleVault(orderId: String) {
        viewModelScope.launch {
            try {
                // Toggle vault status for order
                val currentOrders = _orders.value.toMutableList()
                val orderIndex = currentOrders.indexOfFirst { it.orderId == orderId }
                if (orderIndex != -1) {
                    val updatedOrder = currentOrders[orderIndex].copy()
                    // Update vault status logic here
                    currentOrders[orderIndex] = updatedOrder
                    _orders.value = currentOrders
                }
            } catch (e: Exception) {
                // Handle error
            }
        }
    }

    fun cancelOrder(orderId: String) {
        viewModelScope.launch {
            try {
                orderRepository.updateOrderStatus(orderId, OrderStatus.CANCELLED)
            } catch (e: Exception) {
                // Handle error
            }
        }
    }

    fun refreshOrders() {
        loadOrders()
    }
}
