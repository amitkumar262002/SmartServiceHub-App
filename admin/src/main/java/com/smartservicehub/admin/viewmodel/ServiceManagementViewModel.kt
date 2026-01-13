package com.smartservicehub.admin.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.smartservicehub.admin.model.*
import com.smartservicehub.data.repository.ServiceRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ServiceManagementUiState(
    val isLoading: Boolean = false,
    val services: List<AdminService> = emptyList(),
    val filteredServices: List<AdminService> = emptyList(),
    val currentFilter: ServiceFilter = ServiceFilter(),
    val showEditDialog: Boolean = false,
    val selectedService: AdminService? = null,
    val errorMessage: String? = null
)

@HiltViewModel
class ServiceManagementViewModel @Inject constructor(
    private val serviceRepository: ServiceRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ServiceManagementUiState())
    val uiState: StateFlow<ServiceManagementUiState> = _uiState.asStateFlow()

    init {
        loadServices()
    }

    fun loadServices() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            
            try {
                val result = serviceRepository.getAllServices()
                result.onSuccess { services: List<com.smartservicehub.data.models.Service> ->
                    _uiState.value = _uiState.value.copy(
                        services = services.map { 
                              AdminService(
                                  serviceId = it.id,
                                  name = it.name,
                                  description = it.description,
                                  category = it.category,
                                  basePrice = it.basePrice,
                                  rating = it.rating,
                                  totalBookings = it.reviewCount,
                                  isActive = it.active,
                                  isApproved = it.isApproved,
                                  isFeatured = it.isFeatured,
                                  providerName = it.providerName,
                                  createdAt = it.createdAt
                              )
                        },
                        filteredServices = services.map {  
                              AdminService(
                                  serviceId = it.id,
                                  name = it.name,
                                  description = it.description,
                                  category = it.category,
                                  basePrice = it.basePrice,
                                  rating = it.rating, 
                                  totalBookings = it.reviewCount,
                                  isActive = it.active,
                                  isApproved = it.isApproved,
                                  isFeatured = it.isFeatured,
                                  providerName = it.providerName,
                                  createdAt = it.createdAt
                              )
                        },
                        isLoading = false
                    )
                }.onFailure { exception: Throwable ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        errorMessage = "Failed to load services: ${exception.message}"
                    )
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = "Failed to load services: ${e.message}"
                )
            }
        }
    }

    fun searchServices(query: String) {
        val filteredServices = if (query.isBlank()) {
            _uiState.value.services
        } else {
            _uiState.value.services.filter { service ->
                service.name.contains(query, ignoreCase = true) ||
                service.description.contains(query, ignoreCase = true) ||
                service.category.contains(query, ignoreCase = true) ||
                service.providerName.contains(query, ignoreCase = true)
            }
        }
        
        _uiState.value = _uiState.value.copy(filteredServices = filteredServices)
    }

    fun clearSearch() {
        _uiState.value = _uiState.value.copy(filteredServices = _uiState.value.services)
    }

    fun applyFilter(filter: ServiceFilter) {
        val filteredServices = _uiState.value.services.filter { service ->
            // Status filter
            val statusMatch = when (filter.status) {
                "all" -> true
                "active" -> service.isActive && service.isApproved
                "inactive" -> !service.isActive
                "pending" -> !service.isApproved && !service.isActive
                else -> true
            }

            // Category filter
            val categoryMatch = when (filter.category) {
                "all" -> true
                else -> service.category.equals(filter.category, ignoreCase = true)
            }

            // Featured filter
            val featuredMatch = when (filter.featured) {
                "all" -> true
                "featured" -> service.isFeatured
                "regular" -> !service.isFeatured
                else -> true
            }

            statusMatch && categoryMatch && featuredMatch
        }

        _uiState.value = _uiState.value.copy(
            filteredServices = filteredServices,
            currentFilter = filter
        )
    }

    fun editService(service: AdminService) {
        _uiState.value = _uiState.value.copy(
            selectedService = service,
            showEditDialog = true
        )
    }

    fun updateService(serviceId: String, name: String, description: String, category: String, price: Double) {
        viewModelScope.launch {
            try {
                val updates = mapOf(
                    "name" to name,
                    "description" to description,
                    "category" to category,
                    "basePrice" to price,
                    "updatedAt" to System.currentTimeMillis()
                )
                
                val result = serviceRepository.updateService(serviceId, updates)
                result.onSuccess {
                    // Update local state
                    val updatedServices = _uiState.value.services.map { service ->
                        if (service.serviceId == serviceId) {
                            service.copy(
                                name = name,
                                description = description,
                                category = category,
                                basePrice = price
                            )
                        } else service
                    }
                    _uiState.value = _uiState.value.copy(
                        services = updatedServices,
                        filteredServices = _uiState.value.filteredServices.map { service ->
                            if (service.serviceId == serviceId) {
                                service.copy(
                                    name = name,
                                    description = description,
                                    category = category,
                                    basePrice = price
                                )
                            } else service
                        },
                        showEditDialog = false,
                        selectedService = null
                    )
                }.onFailure { exception ->
                    _uiState.value = _uiState.value.copy(
                        errorMessage = "Failed to update service: ${exception.message}"
                    )
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    errorMessage = "Failed to update service: ${e.message}"
                )
            }
        }
    }

    fun toggleServiceStatus(serviceId: String, isActive: Boolean) {
        viewModelScope.launch {
            try {
                val result = serviceRepository.updateServiceStatus(serviceId, isActive)
                result.onSuccess {
                    // Update local state
                    val updatedServices = _uiState.value.services.map { service ->
                        if (service.serviceId == serviceId) {
                            service.copy(isActive = isActive)
                        } else service
                    }
                    _uiState.value = _uiState.value.copy(
                        services = updatedServices,
                        filteredServices = _uiState.value.filteredServices.map { service ->
                            if (service.serviceId == serviceId) {
                                service.copy(isActive = isActive)
                            } else service
                        }
                    )
                }.onFailure { exception ->
                    _uiState.value = _uiState.value.copy(
                        errorMessage = "Failed to update service status: ${exception.message}"
                    )
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    errorMessage = "Failed to update service status: ${e.message}"
                )
            }
        }
    }

    fun approveService(serviceId: String) {
        viewModelScope.launch {
            try {
                val result = serviceRepository.approveService(serviceId, true)
                result.onSuccess {
                    // Update local state
                    val updatedServices = _uiState.value.services.map { service ->
                        if (service.serviceId == serviceId) {
                            service.copy(isApproved = true)
                        } else service
                    }
                    _uiState.value = _uiState.value.copy(
                        services = updatedServices,
                        filteredServices = _uiState.value.filteredServices.map { service ->
                            if (service.serviceId == serviceId) {
                                service.copy(isApproved = true)
                            } else service
                        }
                    )
                }.onFailure { exception ->
                    _uiState.value = _uiState.value.copy(
                        errorMessage = "Failed to approve service: ${exception.message}"
                    )
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    errorMessage = "Failed to approve service: ${e.message}"
                )
            }
        }
    }

    fun rejectService(serviceId: String) {
        viewModelScope.launch {
            try {
                val result = serviceRepository.approveService(serviceId, false)
                result.onSuccess {
                    // Update local state
                    val updatedServices = _uiState.value.services.map { service ->
                        if (service.serviceId == serviceId) {
                            service.copy(isApproved = false)
                        } else service
                    }
                    _uiState.value = _uiState.value.copy(
                        services = updatedServices,
                        filteredServices = _uiState.value.filteredServices.map { service ->
                            if (service.serviceId == serviceId) {
                                service.copy(isApproved = false)
                            } else service
                        }
                    )
                }.onFailure { exception ->
                    _uiState.value = _uiState.value.copy(
                        errorMessage = "Failed to reject service: ${exception.message}"
                    )
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    errorMessage = "Failed to reject service: ${e.message}"
                )
            }
        }
    }

    fun toggleFeatured(serviceId: String, isFeatured: Boolean) {
        viewModelScope.launch {
            try {
                // This would need to be implemented in ServiceRepository
                // For now, just update local state
                val updatedServices = _uiState.value.services.map { service ->
                    if (service.serviceId == serviceId) {
                        service.copy(isFeatured = isFeatured)
                    } else service
                }
                _uiState.value = _uiState.value.copy(
                    services = updatedServices,
                    filteredServices = _uiState.value.filteredServices.map { service ->
                        if (service.serviceId == serviceId) {
                            service.copy(isFeatured = isFeatured)
                        } else service
                    }
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    errorMessage = "Failed to update featured status: ${e.message}"
                )
            }
        }
    }

    fun closeEditDialog() {
        _uiState.value = _uiState.value.copy(
            showEditDialog = false,
            selectedService = null
        )
    }

    fun clearError() {
        _uiState.value = _uiState.value.copy(errorMessage = null)
    }
}

// Data classes

