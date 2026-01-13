package com.smartservicehub.shared.payment.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import com.smartservicehub.data.models.Order
import com.smartservicehub.data.repository.OrderRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class PaymentViewModel @Inject constructor(
    private val orderRepository: OrderRepository,
    private val auth: FirebaseAuth
) : ViewModel() {

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _paymentResult = MutableStateFlow<String?>(null)
    val paymentResult: StateFlow<String?> = _paymentResult.asStateFlow()

    private val _currentOrder = MutableStateFlow<Order?>(null)
    val currentOrder: StateFlow<Order?> = _currentOrder.asStateFlow()

    fun setOrder(order: Order) {
        _currentOrder.value = order
    }

    fun processPayment(
        paymentMethod: String,
        cardNumber: String? = null,
        upiId: String? = null
    ) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val order = _currentOrder.value ?: return@launch
                val userId = auth.currentUser?.uid ?: return@launch

                // Update order with payment information
                val updates = mapOf(
                    "paymentMethod" to paymentMethod,
                    "paymentStatus" to com.smartservicehub.data.models.PaymentStatus.PENDING
                )

                // Save updated order
                orderRepository.updateOrder(order.orderId, updates)

                _paymentResult.value = "Payment processed successfully"
                
                // Simulate payment processing delay
                kotlinx.coroutines.delay(2000)
                
                _paymentResult.value = "Payment completed for order ${order.orderId}"
                
            } catch (e: Exception) {
                _paymentResult.value = "Payment failed: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun resetPayment() {
        _paymentResult.value = null
        _currentOrder.value = null
    }
}
