package com.smartservicehub.provider.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import com.smartservicehub.data.models.Service
import com.smartservicehub.data.repository.ServiceRepository
import com.smartservicehub.provider.data.repository.ProviderRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class ServicesUiState(
        val isLoading: Boolean = false,
        val services: List<Service> = emptyList(),
        val errorMessage: String? = null
)

@HiltViewModel
class ServicesViewModel
@Inject
constructor(
        private val auth: FirebaseAuth,
        private val serviceRepository: ServiceRepository,
        private val providerRepository: ProviderRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ServicesUiState())
    val uiState: StateFlow<ServicesUiState> = _uiState.asStateFlow()

    init {
        loadServices()
    }

    fun loadServices() {
        val userId = auth.currentUser?.uid ?: return
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)

            try {
                serviceRepository.getProviderServicesFlow(userId).collect { services ->
                    _uiState.value = _uiState.value.copy(services = services, isLoading = false)
                }
            } catch (e: Exception) {
                _uiState.value =
                        _uiState.value.copy(
                                isLoading = false,
                                errorMessage = "Failed to load services: ${e.message}"
                        )
            }
        }
    }

    fun addService(name: String, description: String, category: String, basePrice: Double) {
        val userId = auth.currentUser?.uid ?: return
        viewModelScope.launch {
            try {
                _uiState.value = _uiState.value.copy(isLoading = true)

                // Fetch provider name
                val provider = providerRepository.getProvider(userId)
                val providerName = provider?.name ?: "Unknown Provider"

                val service =
                        Service(
                                id = "", // Will be generated
                                name = name,
                                description = description,
                                category = category,
                                basePrice = basePrice,
                                rating = 0.0,
                                reviewCount = 0,
                                timeRequired = "60 mins", // Default duration
                                active = true,
                                isApproved = false,
                                isFeatured = false,
                                providerId = userId,
                                providerName = providerName,
                                createdAt = System.currentTimeMillis()
                        )

                val result = serviceRepository.createService(service)
                if (result.isFailure) {
                    _uiState.value =
                            _uiState.value.copy(
                                    errorMessage =
                                            "Failed to add service: ${result.exceptionOrNull()?.message}"
                            )
                }

                _uiState.value = _uiState.value.copy(isLoading = false)
            } catch (e: Exception) {
                _uiState.value =
                        _uiState.value.copy(
                                isLoading = false,
                                errorMessage = "Failed to add service: ${e.message}"
                        )
            }
        }
    }

    fun updateService(
            serviceId: String,
            name: String,
            description: String,
            category: String,
            basePrice: Double
    ) {
        viewModelScope.launch {
            try {
                _uiState.value = _uiState.value.copy(isLoading = true)

                val updates =
                        mapOf(
                                "name" to name,
                                "description" to description,
                                "category" to category,
                                "basePrice" to basePrice
                                // No updatedAt in shared model currently
                                )

                val result = serviceRepository.updateService(serviceId, updates)
                if (result.isFailure) {
                    _uiState.value =
                            _uiState.value.copy(
                                    errorMessage =
                                            "Failed to update service: ${result.exceptionOrNull()?.message}"
                            )
                }

                _uiState.value = _uiState.value.copy(isLoading = false)
            } catch (e: Exception) {
                _uiState.value =
                        _uiState.value.copy(
                                isLoading = false,
                                errorMessage = "Failed to update service: ${e.message}"
                        )
            }
        }
    }

    fun toggleServiceStatus(serviceId: String) {
        viewModelScope.launch {
            try {
                val service = _uiState.value.services.find { it.id == serviceId }
                if (service != null) {
                    val result = serviceRepository.updateServiceStatus(serviceId, !service.active)
                    if (result.isFailure) {
                        _uiState.value =
                                _uiState.value.copy(
                                        errorMessage =
                                                "Failed to update service status: ${result.exceptionOrNull()?.message}"
                                )
                    }
                }
            } catch (e: Exception) {
                _uiState.value =
                        _uiState.value.copy(
                                errorMessage = "Failed to update service status: ${e.message}"
                        )
            }
        }
    }

    fun deleteService(serviceId: String) {
        viewModelScope.launch {
            try {
                _uiState.value = _uiState.value.copy(isLoading = true)

                val result = serviceRepository.deleteService(serviceId)
                if (result.isFailure) {
                    _uiState.value =
                            _uiState.value.copy(
                                    errorMessage =
                                            "Failed to delete service: ${result.exceptionOrNull()?.message}"
                            )
                }

                _uiState.value = _uiState.value.copy(isLoading = false)
            } catch (e: Exception) {
                _uiState.value =
                        _uiState.value.copy(
                                isLoading = false,
                                errorMessage = "Failed to delete service: ${e.message}"
                        )
            }
        }
    }

    fun clearError() {
        _uiState.value = _uiState.value.copy(errorMessage = null)
    }
}
