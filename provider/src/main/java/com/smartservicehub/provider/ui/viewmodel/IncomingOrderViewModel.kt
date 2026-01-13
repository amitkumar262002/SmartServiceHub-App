package com.smartservicehub.provider.ui.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.smartservicehub.data.models.Order
import com.smartservicehub.data.repository.OrderRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

@HiltViewModel
class IncomingOrderViewModel
@Inject
constructor(private val orderRepository: OrderRepository, savedStateHandle: SavedStateHandle) :
        ViewModel() {

    private val orderId: String = checkNotNull(savedStateHandle["orderId"])

    private val _order = MutableStateFlow<Order?>(null)
    val order: StateFlow<Order?> = _order.asStateFlow()

    private val _acceptState = MutableStateFlow<AcceptState>(AcceptState.Idle)
    val acceptState: StateFlow<AcceptState> = _acceptState.asStateFlow()

    init {
        viewModelScope.launch {
            orderRepository.getOrderFlow(orderId).collect { _order.value = it }
        }
    }

    fun acceptOrder(providerId: String) {
        _acceptState.value = AcceptState.Loading
        viewModelScope.launch {
            val result = orderRepository.acceptOrder(orderId, providerId)
            if (result.isSuccess) {
                _acceptState.value = AcceptState.Success
            } else {
                _acceptState.value =
                        AcceptState.Error(result.exceptionOrNull()?.message ?: "Failed to accept")
            }
        }
    }

    fun rejectOrder() {
        // Logic to ignore this order locally or mark rejected in DB (not implemented in prompt
        // requirements, so just back)
    }
}

sealed class AcceptState {
    object Idle : AcceptState()
    object Loading : AcceptState()
    object Success : AcceptState()
    data class Error(val message: String) : AcceptState()
}
