package com.smartservicehub.provider.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import com.smartservicehub.data.models.Order
import com.smartservicehub.data.models.OrderStatus
import com.smartservicehub.data.repository.OrderRepository
import com.smartservicehub.provider.data.repository.ProviderRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

data class OrdersUiState(
        val isLoading: Boolean = false,
        val incomingOrders: List<Order> = emptyList(),
        val activeOrders: List<Order> = emptyList(),
        val completedOrders: List<Order> = emptyList(),
        val cancelledOrders: List<Order> = emptyList(),
        val errorMessage: String? = null
)

@HiltViewModel
class OrdersViewModel
@Inject
constructor(
        private val auth: FirebaseAuth,
        private val orderRepository: OrderRepository,
        private val providerRepository: ProviderRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(OrdersUiState())
    val uiState: StateFlow<OrdersUiState> = _uiState.asStateFlow()

    init {
        loadOrders()
    }

    fun loadOrders() {
        val userId = auth.currentUser?.uid ?: return
        viewModelScope.launch {
            try {
                _uiState.value = _uiState.value.copy(isLoading = true)

                val provider = providerRepository.getProvider(userId)
                combine(
                                orderRepository.getAvailableOrdersFlow(),
                                orderRepository.getProviderOrdersFlow(userId)
                        ) { availableOrders, providerOrders ->
                    val incoming =
                            availableOrders.filter { order ->
                                provider?.serviceType == order.serviceType &&
                                        order.status == OrderStatus.PENDING
                            }
                    val active =
                            providerOrders.filter {
                                it.status == OrderStatus.ACCEPTED ||
                                        it.status == OrderStatus.IN_PROGRESS ||
                                        it.status == OrderStatus.ON_THE_WAY
                            }
                    val completed = providerOrders.filter { it.status == OrderStatus.COMPLETED }
                    val cancelled =
                            providerOrders.filter {
                                it.status == OrderStatus.CANCELLED ||
                                        it.status == OrderStatus.REJECTED
                            }

                    OrdersUiState(
                            incomingOrders = incoming,
                            activeOrders = active,
                            completedOrders = completed,
                            cancelledOrders = cancelled,
                            isLoading = false
                    )
                }
                        .collect { newState -> _uiState.value = newState }
            } catch (e: Exception) {
                _uiState.value =
                        _uiState.value.copy(
                                isLoading = false,
                                errorMessage = "Failed to load orders: ${e.message}"
                        )
            }
        }
    }

    fun acceptOrder(orderId: String) {
        val userId = auth.currentUser?.uid ?: return
        viewModelScope.launch {
            try {
                _uiState.value = _uiState.value.copy(isLoading = true)

                val result = orderRepository.acceptOrder(orderId, userId)
                if (result.isFailure) {
                    _uiState.value =
                            _uiState.value.copy(
                                    errorMessage =
                                            "Failed to accept order: ${result.exceptionOrNull()?.message}"
                            )
                }

                _uiState.value = _uiState.value.copy(isLoading = false)
            } catch (e: Exception) {
                _uiState.value =
                        _uiState.value.copy(
                                isLoading = false,
                                errorMessage = "Failed to accept order: ${e.message}"
                        )
            }
        }
    }

    fun rejectOrder(orderId: String) {
        val userId = auth.currentUser?.uid ?: return
        viewModelScope.launch {
            try {
                _uiState.value = _uiState.value.copy(isLoading = true)

                val result = orderRepository.rejectOrder(orderId, userId, "Provider rejected")
                if (result.isFailure) {
                    _uiState.value =
                            _uiState.value.copy(
                                    errorMessage =
                                            "Failed to reject order: ${result.exceptionOrNull()?.message}"
                            )
                }

                _uiState.value = _uiState.value.copy(isLoading = false)
            } catch (e: Exception) {
                _uiState.value =
                        _uiState.value.copy(
                                isLoading = false,
                                errorMessage = "Failed to reject order: ${e.message}"
                        )
            }
        }
    }

    fun updateOrderStatus(orderId: String, status: OrderStatus) {
        val userId = auth.currentUser?.uid ?: return
        viewModelScope.launch {
            try {
                _uiState.value = _uiState.value.copy(isLoading = true)

                val result = orderRepository.updateOrderStatus(orderId, status)
                if (result.isFailure) {
                    _uiState.value =
                            _uiState.value.copy(
                                    errorMessage =
                                            "Failed to update order status: ${result.exceptionOrNull()?.message}"
                            )
                }

                // Update provider stats if order is completed
                if (status == OrderStatus.COMPLETED) {
                    providerRepository.incrementCompletedJobs(userId)
                }

                _uiState.value = _uiState.value.copy(isLoading = false)
            } catch (e: Exception) {
                _uiState.value =
                        _uiState.value.copy(
                                isLoading = false,
                                errorMessage = "Failed to update order status: ${e.message}"
                        )
            }
        }
    }

    fun clearError() {
        _uiState.value = _uiState.value.copy(errorMessage = null)
    }
}
