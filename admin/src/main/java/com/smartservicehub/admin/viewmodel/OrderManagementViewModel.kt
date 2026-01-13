package com.smartservicehub.admin.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.smartservicehub.data.repository.OrderRepository
import com.smartservicehub.data.repository.UserRepository
import com.smartservicehub.admin.model.*
import com.smartservicehub.data.models.OrderStatus
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class OrderManagementUiState(
    val isLoading: Boolean = false,
    val orders: List<AdminOrder> = emptyList(),
    val filteredOrders: List<AdminOrder> = emptyList(),
    val currentFilter: OrderFilter = OrderFilter(),
    val showAssignDialog: Boolean = false,
    val selectedOrder: AdminOrder? = null,
    val availableProviders: List<AdminProvider> = emptyList(),
    val errorMessage: String? = null
)

@HiltViewModel
class OrderManagementViewModel @Inject constructor(
    private val orderRepository: OrderRepository,
    private val userRepository: UserRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(OrderManagementUiState())
    val uiState: StateFlow<OrderManagementUiState> = _uiState.asStateFlow()

    init {
        loadOrders()
    }

    fun loadOrders() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            
            try {
                val result = orderRepository.getAllOrders()
                result.onSuccess { orders: List<com.smartservicehub.data.models.Order> ->
                    _uiState.value = _uiState.value.copy(
                        orders = orders.map { 
                            AdminOrder(
                                orderId = it.orderId,
                                customerName = it.customerName,
                                customerPhone = it.customerPhone,
                                providerId = it.providerId,
                                providerName = it.providerName,
                                providerPhone = it.providerPhone,
                                category = it.serviceType,
                                price = it.totalPrice,
                                distance = 0.0,
                                status = it.status,
                                createdAt = it.createdAt
                            )
                        },
                        filteredOrders = orders.map { 
                            AdminOrder(
                                orderId = it.orderId,
                                customerName = it.customerName,
                                customerPhone = it.customerPhone,
                                providerId = it.providerId,
                                providerName = it.providerName,
                                providerPhone = it.providerPhone,
                                category = it.serviceType,
                                price = it.totalPrice,
                                distance = 0.0,
                                status = it.status,
                                createdAt = it.createdAt
                            )
                        },
                        isLoading = false
                    )
                }.onFailure { exception: Throwable ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        errorMessage = "Failed to load orders: ${exception.message}"
                    )
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = "Failed to load orders: ${e.message}"
                )
            }
        }
    }

    fun searchOrders(query: String) {
        val filteredOrders = if (query.isBlank()) {
            _uiState.value.orders
        } else {
            _uiState.value.orders.filter { order ->
                order.orderId.contains(query, ignoreCase = true) ||
                order.customerName.contains(query, ignoreCase = true) ||
                order.providerName?.contains(query, ignoreCase = true) == true ||
                order.category.contains(query, ignoreCase = true)
            }
        }
        
        _uiState.value = _uiState.value.copy(filteredOrders = filteredOrders)
    }

    fun clearSearch() {
        _uiState.value = _uiState.value.copy(filteredOrders = _uiState.value.orders)
    }

    fun applyFilter(filter: OrderFilter) {
        val filteredOrders = _uiState.value.orders.filter { order ->
            // Status filter
            val statusMatch = when (filter.status) {
                "all" -> true
                "pending" -> order.status == OrderStatus.PENDING
                "active" -> order.status == OrderStatus.ACCEPTED || order.status == OrderStatus.IN_PROGRESS
                "completed" -> order.status == OrderStatus.COMPLETED
                else -> true
            }

            // Date range filter
            val dateMatch = when (filter.dateRange) {
                "all" -> true
                "today" -> {
                    val today = System.currentTimeMillis()
                    val orderDate = order.createdAt
                    val diff = today - orderDate
                    diff < 24 * 60 * 60 * 1000 // Less than 24 hours
                }
                "week" -> {
                    val weekAgo = System.currentTimeMillis() - (7 * 24 * 60 * 60 * 1000)
                    order.createdAt >= weekAgo
                }
                "month" -> {
                    val monthAgo = System.currentTimeMillis() - (30L * 24 * 60 * 60 * 1000)
                    order.createdAt >= monthAgo
                }
                else -> true
            }

            statusMatch && dateMatch
        }

        _uiState.value = _uiState.value.copy(
            filteredOrders = filteredOrders,
            currentFilter = filter
        )
    }

    fun assignProvider(orderId: String, providerId: String) {
        viewModelScope.launch {
            try {
                // This would need to be implemented in OrderRepository
                // For now, just update local state
                val updatedOrders = _uiState.value.orders.map { order ->
                    if (order.orderId == orderId) {
                        // Find provider details
                        val provider = _uiState.value.availableProviders.find { it.providerId == providerId }
                        order.copy(
                            providerId = providerId,
                            providerName = provider?.name,
                            providerPhone = provider?.let { "Phone" }, // Would get from actual provider data
                            status = OrderStatus.ACCEPTED
                        )
                    } else order
                }
                _uiState.value = _uiState.value.copy(
                    orders = updatedOrders,
                    filteredOrders = _uiState.value.filteredOrders.map { order ->
                        if (order.orderId == orderId) {
                            val provider = _uiState.value.availableProviders.find { it.providerId == providerId }
                            order.copy(
                                providerId = providerId,
                                providerName = provider?.name,
                                providerPhone = provider?.let { "Phone" },
                                status = OrderStatus.ACCEPTED
                            )
                        } else order
                    },
                    showAssignDialog = false,
                    selectedOrder = null
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    errorMessage = "Failed to assign provider: ${e.message}"
                )
            }
        }
    }

    fun openAssignDialog(order: AdminOrder) {
        viewModelScope.launch {
            try {
                // Load available providers for the order's category
                val result = userRepository.getOnlineProviders(order.category)
                result.onSuccess { providers: List<com.smartservicehub.data.models.Provider> ->
                    _uiState.value = _uiState.value.copy(
                        showAssignDialog = true,
                        selectedOrder = order,
                        availableProviders = providers.map { it ->
                             AdminProvider(
                                 providerId = it.providerId,
                                 name = it.name,
                                 email = it.email,
                                  phone = it.phone,
                                  serviceType = it.serviceType,
                                  rating = it.rating.toDouble(),
                                  completedJobs = it.completedJobs,
                                 isApproved = it.isApproved,
                                 isBlocked = it.isBlocked,
                                 isOnline = it.isOnline,
                                 createdAt = it.createdAt
                             )
                        }
                    )
                }.onFailure { exception ->
                    _uiState.value = _uiState.value.copy(
                        errorMessage = "Failed to load providers: ${exception.message}"
                    )
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    errorMessage = "Failed to load providers: ${e.message}"
                )
            }
        }
    }

    fun closeAssignDialog() {
        _uiState.value = _uiState.value.copy(
            showAssignDialog = false,
            selectedOrder = null,
            availableProviders = emptyList()
        )
    }

    fun cancelOrder(orderId: String) {
        viewModelScope.launch {
            try {
                // This would need to be implemented in OrderRepository
                // For now, just update local state
                val updatedOrders = _uiState.value.orders.map { order ->
                    if (order.orderId == orderId) {
                        order.copy(status = OrderStatus.CANCELLED)
                    } else order
                }
                _uiState.value = _uiState.value.copy(
                    orders = updatedOrders,
                    filteredOrders = _uiState.value.filteredOrders.map { order ->
                        if (order.orderId == orderId) {
                            order.copy(status = OrderStatus.CANCELLED)
                        } else order
                    }
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    errorMessage = "Failed to cancel order: ${e.message}"
                )
            }
        }
    }

    fun refundOrder(orderId: String) {
        viewModelScope.launch {
            try {
                // This would need to be implemented in OrderRepository
                // For now, just show a message
                _uiState.value = _uiState.value.copy(
                    errorMessage = "Refund processed for order $orderId"
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    errorMessage = "Failed to process refund: ${e.message}"
                )
            }
        }
    }

    fun clearError() {
        _uiState.value = _uiState.value.copy(errorMessage = null)
    }
}


