package com.smartservicehub.provider.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import com.smartservicehub.data.models.Provider
import com.smartservicehub.data.repository.OrderRepository
import com.smartservicehub.data.repository.UserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class ProfileUiState(
        val isLoading: Boolean = false,
        val provider: Provider? = null,
        val errorMessage: String? = null
)

@HiltViewModel
class ProfileViewModel
@Inject
constructor(
        private val auth: FirebaseAuth,
        private val userRepository: UserRepository,
        private val orderRepository: OrderRepository,
        private val providerRepository:
                com.smartservicehub.provider.data.repository.ProviderRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProfileUiState())
    val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()

    init {
        loadProfile()
    }

    fun loadProfile() {
        val userId = auth.currentUser?.uid ?: return
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)

            try {
                val provider = userRepository.getProvider(userId)
                _uiState.value = _uiState.value.copy(provider = provider, isLoading = false)
            } catch (e: Exception) {
                _uiState.value =
                        _uiState.value.copy(
                                isLoading = false,
                                errorMessage = "Failed to load profile: ${e.message}"
                        )
            }
        }
    }

    fun updateProfile(name: String, phone: String, email: String) {
        val userId = auth.currentUser?.uid ?: return
        viewModelScope.launch {
            try {
                _uiState.value = _uiState.value.copy(isLoading = true)

                val updates =
                        mapOf(
                                "name" to name,
                                "phone" to phone,
                                "updatedAt" to System.currentTimeMillis()
                        )

                providerRepository.updateProvider(userId, updates)

                // Reload profile to get updated data
                loadProfile()

                _uiState.value = _uiState.value.copy(isLoading = false)
            } catch (e: Exception) {
                _uiState.value =
                        _uiState.value.copy(
                                isLoading = false,
                                errorMessage = "Failed to update profile: ${e.message}"
                        )
            }
        }
    }

    fun toggleOnlineStatus() {
        val userId = auth.currentUser?.uid ?: return
        viewModelScope.launch {
            try {
                val currentStatus = _uiState.value.provider?.isOnline ?: false
                providerRepository.updateProviderOnlineStatus(userId, !currentStatus)

                // Reload profile to get updated data
                loadProfile()
            } catch (e: Exception) {
                _uiState.value =
                        _uiState.value.copy(
                                errorMessage = "Failed to update availability status: ${e.message}"
                        )
            }
        }
    }

    fun logout() {
        auth.signOut()
        _uiState.value = ProfileUiState()
    }

    fun clearError() {
        _uiState.value = _uiState.value.copy(errorMessage = null)
    }
}
