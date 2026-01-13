package com.smartservicehub.provider.ui.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.smartservicehub.data.models.Order
import com.smartservicehub.data.models.OrderStatus
import com.smartservicehub.data.repository.OrderRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

@HiltViewModel
class ActiveJobViewModel
@Inject
constructor(private val orderRepository: OrderRepository, savedStateHandle: SavedStateHandle) :
        ViewModel() {

    private val orderId: String = checkNotNull(savedStateHandle["orderId"])

    private val _order = MutableStateFlow<Order?>(null)
    val order: StateFlow<Order?> = _order.asStateFlow()

    init {
        viewModelScope.launch {
            orderRepository.getOrderFlow(orderId).collect { _order.value = it }
        }
    }

    fun updateStatus(status: OrderStatus) {
        viewModelScope.launch { orderRepository.updateOrderStatus(orderId, status) }
    }
}
