package com.smartservicehub.admin.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.smartservicehub.admin.repository.AdminRepository
import com.smartservicehub.admin.model.*
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class AdminProviderManagementUiState(
    val isLoading: Boolean = false,
    val providers: List<AdminProvider> = emptyList(),
    val filteredAdminProviders: List<AdminProvider> = emptyList(),
    val currentFilter: ProviderFilter = ProviderFilter(),
    val showDocumentsDialog: Boolean = false,
    val errorMessage: String? = null
)

@HiltViewModel
class AdminProviderManagementViewModel @Inject constructor(
    private val adminRepository: AdminRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(AdminProviderManagementUiState())
    val uiState: StateFlow<AdminProviderManagementUiState> = _uiState.asStateFlow()

    init {
        loadAdminProviders()
    }

    fun loadAdminProviders() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            
            try {
                val result = adminRepository.getAllProviders()
                result.onSuccess { providers ->
                    _uiState.value = _uiState.value.copy(
                        providers = providers,
                        filteredAdminProviders = providers,
                        isLoading = false
                    )
                }.onFailure { exception ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        errorMessage = "Failed to load providers: ${exception.message}"
                    )
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = "Failed to load providers: ${e.message}"
                )
            }
        }
    }

    fun searchAdminProviders(query: String) {
        val filteredAdminProviders = if (query.isBlank()) {
            _uiState.value.providers
        } else {
            _uiState.value.providers.filter { provider ->
                provider.name.contains(query, ignoreCase = true) ||
                provider.email.contains(query, ignoreCase = true) ||
                provider.phone.contains(query, ignoreCase = true) ||
                provider.serviceType.contains(query, ignoreCase = true)
            }
        }
        
        _uiState.value = _uiState.value.copy(filteredAdminProviders = filteredAdminProviders)
    }

    fun clearSearch() {
        _uiState.value = _uiState.value.copy(filteredAdminProviders = _uiState.value.providers)
    }

    fun applyFilter(filter: ProviderFilter) {
        val filteredAdminProviders = _uiState.value.providers.filter { provider ->
            // Status filter
            val statusMatch = when (filter.status) {
                "all" -> true
                "approved" -> provider.isApproved && !provider.isBlocked
                "pending" -> !provider.isApproved && !provider.isBlocked
                "suspended" -> provider.isBlocked
                else -> true
            }

            // Service type filter
            val serviceMatch = when (filter.serviceType) {
                "all" -> true
                else -> provider.serviceType.equals(filter.serviceType, ignoreCase = true)
            }

            statusMatch && serviceMatch
        }

        _uiState.value = _uiState.value.copy(
            filteredAdminProviders = filteredAdminProviders,
            currentFilter = filter
        )
    }

    fun approveAdminProvider(providerId: String) {
        viewModelScope.launch {
            try {
                val result = adminRepository.approveProvider(providerId, true)
                result.onSuccess {
                    // Update local state
                    val updatedAdminProviders = _uiState.value.providers.map { provider ->
                        if (provider.providerId == providerId) {
                            provider.copy(isApproved = true)
                        } else provider
                    }
                    _uiState.value = _uiState.value.copy(
                        providers = updatedAdminProviders,
                        filteredAdminProviders = _uiState.value.filteredAdminProviders.map { provider ->
                            if (provider.providerId == providerId) {
                                provider.copy(isApproved = true)
                            } else provider
                        }
                    )
                }.onFailure { exception ->
                    _uiState.value = _uiState.value.copy(
                        errorMessage = "Failed to approve provider: ${exception.message}"
                    )
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    errorMessage = "Failed to approve provider: ${e.message}"
                )
            }
        }
    }

    fun rejectAdminProvider(providerId: String) {
        viewModelScope.launch {
            try {
                val result = adminRepository.approveProvider(providerId, false)
                result.onSuccess {
                    // Update local state
                    val updatedAdminProviders = _uiState.value.providers.map { provider ->
                        if (provider.providerId == providerId) {
                            provider.copy(isApproved = false)
                        } else provider
                    }
                    _uiState.value = _uiState.value.copy(
                        providers = updatedAdminProviders,
                        filteredAdminProviders = _uiState.value.filteredAdminProviders.map { provider ->
                            if (provider.providerId == providerId) {
                                provider.copy(isApproved = false)
                            } else provider
                        }
                    )
                }.onFailure { exception ->
                    _uiState.value = _uiState.value.copy(
                        errorMessage = "Failed to reject provider: ${exception.message}"
                    )
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    errorMessage = "Failed to reject provider: ${e.message}"
                )
            }
        }
    }

    fun suspendAdminProvider(providerId: String, isSuspended: Boolean) {
        viewModelScope.launch {
            try {
                val result = adminRepository.blockUser(providerId, isSuspended)
                result.onSuccess {
                    // Update local state
                    val updatedAdminProviders = _uiState.value.providers.map { provider ->
                        if (provider.providerId == providerId) {
                            provider.copy(isBlocked = isSuspended)
                        } else provider
                    }
                    _uiState.value = _uiState.value.copy(
                        providers = updatedAdminProviders,
                        filteredAdminProviders = _uiState.value.filteredAdminProviders.map { provider ->
                            if (provider.providerId == providerId) {
                                provider.copy(isBlocked = isSuspended)
                            } else provider
                        }
                    )
                }.onFailure { exception ->
                    _uiState.value = _uiState.value.copy(
                        errorMessage = "Failed to update provider status: ${exception.message}"
                    )
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    errorMessage = "Failed to update provider status: ${e.message}"
                )
            }
        }
    }

    fun viewAdminProviderDocuments(providerId: String) {
        // This would load actual documents from Firebase
        _uiState.value = _uiState.value.copy(showDocumentsDialog = true)
    }

    fun closeDocumentsDialog() {
        _uiState.value = _uiState.value.copy(showDocumentsDialog = false)
    }

    fun clearError() {
        _uiState.value = _uiState.value.copy(errorMessage = null)
    }
}

// Data classes

