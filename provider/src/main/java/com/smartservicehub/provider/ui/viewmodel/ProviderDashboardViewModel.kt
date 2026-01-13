package com.smartservicehub.provider.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import com.smartservicehub.data.models.Order
import com.smartservicehub.data.models.Provider
import com.smartservicehub.data.repository.OrderRepository
import com.smartservicehub.provider.data.repository.ProviderRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

@HiltViewModel
class ProviderDashboardViewModel
@Inject
constructor(
        private val orderRepository: OrderRepository,
        private val providerRepository: ProviderRepository,
        private val auth: FirebaseAuth
) : ViewModel() {

    private val _isOnline = MutableStateFlow(false)
    val isOnline: StateFlow<Boolean> = _isOnline.asStateFlow()

    private val _providerProfile = MutableStateFlow<Provider?>(null)

    private val _availableOrders = MutableStateFlow<List<Order>>(emptyList())
    val availableOrders: StateFlow<List<Order>> = _availableOrders.asStateFlow()

    private var ordersJob: Job? = null

    init {
        loadProviderProfile()
        observeOrders()
    }

    private fun loadProviderProfile() {
        val uid = auth.currentUser?.uid ?: return
        viewModelScope.launch {
            val profile = providerRepository.getProvider(uid)
            _providerProfile.value = profile
            _isOnline.value = profile?.isOnline ?: false
        }
    }

    private fun observeOrders() {
        ordersJob?.cancel()
        ordersJob =
                viewModelScope.launch {
                    // Combine online status and available orders from DB
                    combine(_isOnline, orderRepository.getAvailableOrdersFlow()) { online, orders ->
                        if (online) {
                            val profile = _providerProfile.value
                            // Filter by service matches
                            orders.filter { order -> profile?.serviceType == order.serviceType }
                        } else {
                            emptyList()
                        }
                    }
                            .collect { filteredOrders -> _availableOrders.value = filteredOrders }
                }
    }

    fun toggleOnline() {
        val newState = !_isOnline.value
        _isOnline.value = newState

        val uid = auth.currentUser?.uid ?: return
        viewModelScope.launch {
            try {
                providerRepository.updateProviderOnlineStatus(uid, newState)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
}
