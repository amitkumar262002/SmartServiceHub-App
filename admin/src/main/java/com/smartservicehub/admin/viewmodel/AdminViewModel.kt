package com.smartservicehub.admin.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.smartservicehub.admin.repository.AdminRepository
import com.smartservicehub.admin.model.*
import com.smartservicehub.data.models.Order
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AdminViewModel @Inject constructor(
    private val adminRepository: AdminRepository
) : ViewModel() {
    
    private val _dashboardStats = MutableStateFlow(DashboardStats())
    val dashboardStats: StateFlow<DashboardStats> = _dashboardStats.asStateFlow()
    
    private val _allOrders = MutableStateFlow<List<Order>>(emptyList())
    val allOrders: StateFlow<List<Order>> = _allOrders.asStateFlow()
    
    private val _allUsers = MutableStateFlow<List<AdminUser>>(emptyList())
    val allUsers: StateFlow<List<AdminUser>> = _allUsers.asStateFlow()
    
    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()
    
    private val _message = MutableStateFlow<String?>(null)
    val message: StateFlow<String?> = _message.asStateFlow()
    
    init {
        loadDashboardStats()
        loadOrders()
        loadUsers()
    }
    
    fun loadDashboardStats() {
        viewModelScope.launch {
            _isLoading.value = true
            
            val totalUsers = adminRepository.getTotalUsers().getOrDefault(0)
            val totalOrders = adminRepository.getTotalOrders().getOrDefault(0)
            val totalRevenue = adminRepository.getTotalRevenue().getOrDefault(0.0)
            val activeProviders = adminRepository.getActiveProviders().getOrDefault(0)
            
            _dashboardStats.value = DashboardStats(
                totalUsers = totalUsers,
                totalOrders = totalOrders,
                totalRevenue = totalRevenue,
                activeProviders = activeProviders
            )
            
            _isLoading.value = false
        }
    }
    
    fun loadOrders() {
        viewModelScope.launch {
            adminRepository.getAllOrdersFlow()
                .catch { e ->
                    _message.value = "Error loading orders: ${e.message}"
                }
                .collect { orders ->
                    _allOrders.value = orders
                }
        }
    }
    
    fun loadUsers() {
        viewModelScope.launch {
            adminRepository.getAllUsers()
                .onSuccess { users ->
                    _allUsers.value = users
                }
                .onFailure { e ->
                    _message.value = "Error loading users: ${e.message}"
                }
        }
    }
    
    fun banUser(userId: String) {
        viewModelScope.launch {
            adminRepository.blockUser(userId, true)
                .onSuccess {
                    _message.value = "User banned successfully"
                    loadUsers()
                }
                .onFailure { e ->
                    _message.value = "Error banning user: ${e.message}"
                }
        }
    }
    
    fun unbanUser(userId: String) {
        viewModelScope.launch {
            adminRepository.blockUser(userId, false)
                .onSuccess {
                    _message.value = "User unbanned successfully"
                    loadUsers()
                }
                .onFailure { e ->
                    _message.value = "Error unbanning user: ${e.message}"
                }
        }
    }
    
    fun approveProvider(providerId: String) {
        viewModelScope.launch {
            adminRepository.approveProvider(providerId, true)
                .onSuccess {
                    _message.value = "Provider approved successfully"
                    loadUsers()
                }
                .onFailure { e ->
                    _message.value = "Error approving provider: ${e.message}"
                }
        }
    }
    
    fun rejectProvider(providerId: String, reason: String) {
        viewModelScope.launch {
            adminRepository.rejectProvider(providerId, reason)
                .onSuccess {
                    _message.value = "Provider rejected"
                    loadUsers()
                }
                .onFailure { e ->
                    _message.value = "Error rejecting provider: ${e.message}"
                }
        }
    }
    
    fun assignProviderToOrder(orderId: String, providerId: String) {
        viewModelScope.launch {
            adminRepository.assignProviderToOrder(orderId, providerId)
                .onSuccess {
                    _message.value = "Provider assigned successfully"
                    loadOrders()
                }
                .onFailure { e ->
                    _message.value = "Error assigning provider: ${e.message}"
                }
        }
    }
    
    fun cancelOrder(orderId: String, reason: String) {
        viewModelScope.launch {
            adminRepository.cancelOrder(orderId, reason)
                .onSuccess {
                    _message.value = "Order cancelled successfully"
                    loadOrders()
                }
                .onFailure { e ->
                    _message.value = "Error cancelling order: ${e.message}"
                }
        }
    }
    
    fun sendBroadcastNotification(title: String, message: String) {
        viewModelScope.launch {
            _isLoading.value = true
            adminRepository.sendBroadcastNotification(title, message)
                .onSuccess {
                    _message.value = "Notification sent to all users"
                }
                .onFailure { e ->
                    _message.value = "Error sending notification: ${e.message}"
                }
            _isLoading.value = false
        }
    }
    
    fun clearMessage() {
        _message.value = null
    }
}
