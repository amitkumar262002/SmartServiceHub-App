package com.smartservicehub.provider.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import com.smartservicehub.data.models.Order
import com.smartservicehub.data.models.OrderStatus
import com.smartservicehub.data.models.Provider
import com.smartservicehub.data.repository.OrderRepository
import com.smartservicehub.data.repository.UserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import java.util.*
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

data class ProviderDashboardUiState(
        val isLoading: Boolean = false,
        val provider: Provider? = null,
        val isOnline: Boolean = false,
        val totalEarnings: Double = 0.0,
        val activeOrders: Int = 0,
        val rating: Double = 0.0,
        val totalReviews: Int = 0,
        val completedJobs: Int = 0,
        val monthlyEarnings: List<Pair<String, Double>> = emptyList(),
        val recentOrders: List<Order> = emptyList(),
        val errorMessage: String? = null
)

@HiltViewModel
class ProviderDashboardViewModel
@Inject
constructor(
        private val auth: FirebaseAuth,
        private val userRepository: UserRepository,
        private val orderRepository: OrderRepository,
        private val providerRepository:
                com.smartservicehub.provider.data.repository.ProviderRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProviderDashboardUiState())
    val uiState: StateFlow<ProviderDashboardUiState> = _uiState.asStateFlow()

    init {
        loadDashboardData()
    }

    fun loadDashboardData() {
        val userId = auth.currentUser?.uid ?: return
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)

            try {
                // Load provider data
                val provider = userRepository.getProvider(userId)
                _uiState.value =
                        _uiState.value.copy(
                                provider = provider,
                                isOnline = provider?.isOnline ?: false,
                                rating = provider?.rating?.toDouble() ?: 0.0,
                                completedJobs = provider?.completedJobs ?: 0
                        )

                // Load orders data
                combine(
                        orderRepository.getProviderOrdersFlow(userId),
                        orderRepository.getProviderEarningsFlow(userId)
                ) { orders, earnings ->
                    val activeOrders =
                            orders.count {
                                it.status == OrderStatus.ACCEPTED ||
                                        it.status == OrderStatus.IN_PROGRESS
                            }
                    val recentOrders = orders.sortedByDescending { it.createdAt }.take(5)

                    _uiState.value =
                            _uiState.value.copy(
                                    activeOrders = activeOrders,
                                    recentOrders = recentOrders,
                                    totalEarnings = earnings,
                                    isLoading = false
                            )
                }

                // Load monthly earnings data
                loadMonthlyEarnings(userId)
            } catch (e: Exception) {
                _uiState.value =
                        _uiState.value.copy(
                                isLoading = false,
                                errorMessage = "Failed to load dashboard data: ${e.message}"
                        )
            }
        }
    }

    private fun loadMonthlyEarnings(providerId: String) {
        viewModelScope.launch {
            try {
                val monthlyData = orderRepository.getMonthlyEarnings(providerId)
                _uiState.value = _uiState.value.copy(monthlyEarnings = monthlyData)
            } catch (e: Exception) {
                // Handle error silently for now
            }
        }
    }

    fun toggleOnlineStatus() {
        val userId = auth.currentUser?.uid ?: return
        viewModelScope.launch {
            try {
                val newStatus = !_uiState.value.isOnline
                providerRepository.updateProviderOnlineStatus(userId, newStatus)
                _uiState.value = _uiState.value.copy(isOnline = newStatus)
            } catch (e: Exception) {
                _uiState.value =
                        _uiState.value.copy(
                                errorMessage = "Failed to update online status: ${e.message}"
                        )
            }
        }
    }

    fun clearError() {
        _uiState.value = _uiState.value.copy(errorMessage = null)
    }
}
