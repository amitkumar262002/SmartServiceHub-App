package com.smartservicehub.provider.ui.screens.dashboard

import androidx.lifecycle.ViewModel
import com.smartservicehub.provider.data.repository.ProviderRepository
import com.smartservicehub.shared.network.Order
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

@HiltViewModel
class ProviderDashboardViewModel @Inject constructor(private val repository: ProviderRepository) :
        ViewModel() {

    private val _activeJobs = MutableStateFlow<List<Order>>(emptyList())
    val activeJobs: StateFlow<List<Order>> = _activeJobs

    private val _isOnline = MutableStateFlow(false)
    val isOnline: StateFlow<Boolean> = _isOnline

    private val _stats = MutableStateFlow(mapOf<String, String>())
    val stats: StateFlow<Map<String, String>> = _stats

    init {
        // Initial data fetch would happen here
    }

    fun toggleOnlineStatus(status: Boolean) {
        _isOnline.value = status
        // In real app, call repository.updateOnlineStatus()
    }
}
