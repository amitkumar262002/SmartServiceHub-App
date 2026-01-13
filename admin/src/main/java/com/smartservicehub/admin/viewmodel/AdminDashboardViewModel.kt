package com.smartservicehub.admin.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.smartservicehub.data.repository.UserRepository
import com.smartservicehub.data.repository.OrderRepository
import com.smartservicehub.data.repository.ServiceRepository
import com.smartservicehub.data.repository.EarningsRepository
import com.smartservicehub.admin.model.*
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class AdminDashboardUiState(
    val isLoading: Boolean = false,
    val stats: AdminStats = AdminStats(),
    val monthlyOrders: List<Pair<String, Int>> = emptyList(),
    val revenueTrend: List<Pair<String, Double>> = emptyList(),
    val recentActivities: List<AdminActivity> = emptyList(),
    val errorMessage: String? = null
)

@HiltViewModel
class AdminDashboardViewModel @Inject constructor(
    private val userRepository: UserRepository,
    private val orderRepository: OrderRepository,
    private val serviceRepository: ServiceRepository,
    private val earningsRepository: EarningsRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(AdminDashboardUiState())
    val uiState: StateFlow<AdminDashboardUiState> = _uiState.asStateFlow()

    init {
        loadDashboardData()
    }

    fun loadDashboardData() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            
            try {
                // Load stats
                val usersResult = userRepository.getAllUsers()
                val providersResult = userRepository.getAllProviders()
                val servicesResult = serviceRepository.getAllServices()
                val ordersResult = orderRepository.getAllOrders()
                
                usersResult.onSuccess { users: List<com.smartservicehub.data.models.User> ->
                    providersResult.onSuccess { providers: List<com.smartservicehub.data.models.Provider> ->
                        servicesResult.onSuccess { services: List<com.smartservicehub.data.models.Service> ->
                            ordersResult.onSuccess { orders: List<com.smartservicehub.data.models.Order> ->
                                val stats = AdminStats(
                                    totalUsers = users.size,
                                    totalProviders = providers.size,
                                    totalServices = services.size,
                                    totalOrders = orders.size
                                )
                                
                                _uiState.value = _uiState.value.copy(
                                    stats = stats,
                                    isLoading = false
                                )
                            }.onFailure { e: Throwable ->
                                _uiState.value = _uiState.value.copy(
                                    isLoading = false,
                                    errorMessage = "Failed to load orders: ${e.message}"
                                )
                            }
                        }.onFailure { e: Throwable ->
                            _uiState.value = _uiState.value.copy(
                                isLoading = false,
                                errorMessage = "Failed to load services: ${e.message}"
                            )
                        }
                    }.onFailure { e: Throwable ->
                        _uiState.value = _uiState.value.copy(
                            isLoading = false,
                            errorMessage = "Failed to load providers: ${e.message}"
                        )
                    }
                }.onFailure { e: Throwable ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        errorMessage = "Failed to load users: ${e.message}"
                    )
                }
                
                // Load monthly orders data
                loadMonthlyOrdersData()
                
                // Load revenue trend
                loadRevenueTrend()
                
                // Load recent activities
                loadRecentActivities()
                
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = "Failed to load dashboard data: ${e.message}"
                )
            }
        }
    }
    
    private suspend fun loadMonthlyOrdersData() {
        try {
            val monthlyData = mutableListOf<Pair<String, Int>>()
            val calendar = java.util.Calendar.getInstance()
            val monthNames = listOf("Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec")
            
            // Get last 6 months of data
            repeat(6) {
                calendar.add(java.util.Calendar.MONTH, -1)
                val year = calendar.get(java.util.Calendar.YEAR)
                val month = calendar.get(java.util.Calendar.MONTH)
                
                val startOfMonth = calendar.apply {
                    set(java.util.Calendar.DAY_OF_MONTH, 1)
                    set(java.util.Calendar.HOUR_OF_DAY, 0)
                    set(java.util.Calendar.MINUTE, 0)
                    set(java.util.Calendar.SECOND, 0)
                }.timeInMillis
                
                val endOfMonth = calendar.apply {
                    set(java.util.Calendar.DAY_OF_MONTH, calendar.getActualMaximum(java.util.Calendar.DAY_OF_MONTH))
                    set(java.util.Calendar.HOUR_OF_DAY, 23)
                    set(java.util.Calendar.MINUTE, 59)
                    set(java.util.Calendar.SECOND, 59)
                }.timeInMillis
                
                // This would need to be implemented in OrderRepository
                val monthlyOrders = 0 // Placeholder - would query Firebase
                
                monthlyData.add(0, Pair(monthNames[month], monthlyOrders))
            }
            
            _uiState.value = _uiState.value.copy(monthlyOrders = monthlyData)
        } catch (e: Exception) {
            // Handle error silently for now
        }
    }
    
    private suspend fun loadRevenueTrend() {
        try {
            val revenueData = mutableListOf<Pair<String, Double>>()
            val calendar = java.util.Calendar.getInstance()
            val monthNames = listOf("Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec")
            
            // Get last 6 months of revenue data
            repeat(6) {
                calendar.add(java.util.Calendar.MONTH, -1)
                val month = calendar.get(java.util.Calendar.MONTH)
                
                // This would need to be implemented in EarningsRepository
                val monthlyRevenue = 0.0 // Placeholder - would query Firebase
                
                revenueData.add(0, Pair(monthNames[month], monthlyRevenue))
            }
            
            _uiState.value = _uiState.value.copy(revenueTrend = revenueData)
        } catch (e: Exception) {
            // Handle error silently for now
        }
    }
    
    private suspend fun loadRecentActivities() {
        try {
            val activities = listOf(
                AdminActivity(
                    id = "1",
                    type = "user",
                    description = "New user registered",
                    timestamp = System.currentTimeMillis() - 3600000
                ),
                AdminActivity(
                    id = "2",
                    type = "provider",
                    description = "Provider verification requested",
                    timestamp = System.currentTimeMillis() - 7200000
                ),
                AdminActivity(
                    id = "3",
                    type = "order",
                    description = "New order placed",
                    timestamp = System.currentTimeMillis() - 10800000
                )
            )
            
            _uiState.value = _uiState.value.copy(recentActivities = activities)
        } catch (e: Exception) {
            // Handle error silently for now
        }
    }

    fun refreshData() {
        loadDashboardData()
    }

    fun clearError() {
        _uiState.value = _uiState.value.copy(errorMessage = null)
    }
}

// Data classes

