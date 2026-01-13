package com.smartservicehub.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import com.smartservicehub.data.models.Service
import com.smartservicehub.data.repository.ServiceRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class HomeUiState(
    val services: List<Service> = emptyList(),
    val categories: List<String> = emptyList(),
    val flashDeals: List<Service> = emptyList(),
    val recommendations: List<Service> = emptyList(),
    val recentlyViewed: List<Service> = emptyList(),
    val trendingServices: List<Service> = emptyList(),
    val searchQuery: String = "",
    val selectedCategory: String = "All",
    val isLoading: Boolean = false,
    val error: String? = null
)

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val serviceRepository: ServiceRepository,
    private val firebaseAuth: FirebaseAuth
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    private val viewedServices = mutableSetOf<String>()

    init {
        loadServices()
    }

    fun loadServices() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            
            val result = serviceRepository.getAllServices()
            result.fold(
                onSuccess = { services ->
                    val categories = listOf("All") + services.map { it.category }.distinct().sorted()
                    val flashDeals = services.filter { it.basePrice < 500 }.take(5)
                    val trending = services.sortedByDescending { it.rating }.take(10)
                    
                    _uiState.value = _uiState.value.copy(
                        services = services,
                        categories = categories,
                        flashDeals = flashDeals,
                        trendingServices = trending,
                        isLoading = false
                    )
                    
                    // Generate recommendations based on user history
                    generateRecommendations()
                },
                onFailure = { e ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = e.message ?: "Failed to load services"
                    )
                }
            )
        }
    }

    fun searchServices(query: String) {
        _uiState.value = _uiState.value.copy(searchQuery = query)
        filterServices()
    }

    fun filterByCategory(category: String) {
        _uiState.value = _uiState.value.copy(selectedCategory = category)
        filterServices()
    }

    private fun filterServices() {
        viewModelScope.launch {
            val allServices = serviceRepository.getAllServices().getOrNull() ?: emptyList()
            val query = _uiState.value.searchQuery.lowercase()
            val category = _uiState.value.selectedCategory
            
            val filtered = allServices.filter { service ->
                val matchesSearch = query.isEmpty() || 
                    service.name.lowercase().contains(query) ||
                    service.category.lowercase().contains(query) ||
                    service.description.lowercase().contains(query)
                
                val matchesCategory = category == "All" || service.category == category
                
                matchesSearch && matchesCategory
            }
            
            _uiState.value = _uiState.value.copy(services = filtered)
        }
    }

    fun trackServiceView(serviceId: String) {
        viewedServices.add(serviceId)
        updateRecentlyViewed()
    }

    private fun updateRecentlyViewed() {
        viewModelScope.launch {
            val allServices = serviceRepository.getAllServices().getOrNull() ?: emptyList()
            val recent = allServices.filter { it.id in viewedServices }.takeLast(5).reversed()
            _uiState.value = _uiState.value.copy(recentlyViewed = recent)
        }
    }

    private fun generateRecommendations() {
        viewModelScope.launch {
            val allServices = serviceRepository.getAllServices().getOrNull() ?: emptyList()
            
            // Simple recommendation algorithm:
            // 1. Services from categories user has viewed
            // 2. Highly rated services
            // 3. Popular services (based on rating and price)
            
            val viewedCategories = allServices
                .filter { it.id in viewedServices }
                .map { it.category }
                .distinct()
            
            val recommendations = if (viewedCategories.isNotEmpty()) {
                allServices
                    .filter { it.category in viewedCategories && it.id !in viewedServices }
                    .sortedByDescending { it.rating }
                    .take(6)
            } else {
                // For new users, show top-rated services
                allServices
                    .sortedByDescending { it.rating }
                    .take(6)
            }
            
            _uiState.value = _uiState.value.copy(recommendations = recommendations)
        }
    }

    fun clearSearch() {
        _uiState.value = _uiState.value.copy(searchQuery = "")
        filterServices()
    }

    fun clearError() {
        _uiState.value = _uiState.value.copy(error = null)
    }

    fun refresh() {
        loadServices()
    }

    // Get service by ID
    suspend fun getServiceById(serviceId: String): Service? {
        return serviceRepository.getServiceById(serviceId).getOrNull()
    }

    // Get sub-services for a service
    suspend fun getSubServices(serviceId: String) = serviceRepository.getSubServices(serviceId)
}
