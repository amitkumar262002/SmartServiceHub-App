package com.smartservicehub.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.smartservicehub.data.models.Service
import com.smartservicehub.data.repository.ServiceRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ServiceUiState(
    val services: List<Service> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null
)

@HiltViewModel
class ServiceViewModel @Inject constructor(
    private val serviceRepository: ServiceRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ServiceUiState())
    val uiState: StateFlow<ServiceUiState> = _uiState.asStateFlow()

    private val _selectedService = MutableStateFlow<Service?>(null)
    val selectedService: StateFlow<Service?> = _selectedService.asStateFlow()

    fun loadServicesByCategory(category: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            val result = serviceRepository.getServicesByCategory(category)
            if (result.isSuccess) {
                _uiState.update { it.copy(services = result.getOrNull() ?: emptyList(), isLoading = false) }
            } else {
                _uiState.update { it.copy(error = result.exceptionOrNull()?.message, isLoading = false) }
            }
        }
    }

    fun loadServiceDetail(serviceId: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            val result = serviceRepository.getServiceById(serviceId)
            if (result.isSuccess) {
                _selectedService.value = result.getOrNull()
                _uiState.update { it.copy(isLoading = false) }
            } else {
                _uiState.update { it.copy(error = "Service not found", isLoading = false) }
            }
        }
    }

    fun resetServiceDetail() {
        _selectedService.value = null
    }
}
