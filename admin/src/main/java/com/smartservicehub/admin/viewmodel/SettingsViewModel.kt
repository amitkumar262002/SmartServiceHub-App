package com.smartservicehub.admin.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.smartservicehub.admin.repository.SettingsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class SettingsUiState(
        val isLoading: Boolean = false,
        val commissionRate: Double = 10.0,
        val categories: List<ServiceCategory> = emptyList(),
        val appSettings: Map<String, String> = emptyMap(),
        val termsContent: String = "",
        val privacyContent: String = "",
        val errorMessage: String? = null
)

@HiltViewModel
class SettingsViewModel @Inject constructor(private val settingsRepository: SettingsRepository) :
        ViewModel() {

    private val _uiState = MutableStateFlow(SettingsUiState())
    val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()

    init {
        loadSettings()
    }

    fun loadSettings() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)

            try {
                // This would need to be implemented in SettingsRepository
                // For now, using mock data
                val mockCategories =
                        listOf(
                                ServiceCategory(id = "1", name = "Plumbing", icon = "plumbing"),
                                ServiceCategory(id = "2", name = "Electrical", icon = "electrical"),
                                ServiceCategory(id = "3", name = "Carpentry", icon = "carpentry")
                        )

                val mockAppSettings =
                        mapOf(
                                "appVersion" to "1.0.0",
                                "maintenanceMode" to "false",
                                "maxUploadSize" to "10MB"
                        )

                val mockTermsContent =
                        """
                    Terms of Service for SmartServiceHub
                    
                    1. Acceptance of Terms
                    By accessing and using SmartServiceHub, you accept and agree to be bound by the terms and provision of this agreement.
                    
                    2. Description of Service
                    SmartServiceHub is a platform that connects customers with service providers for various home and business services.
                    
                    3. User Responsibilities
                    Users must provide accurate information and maintain professional conduct when using the platform.
                    
                    4. Payment Terms
                    All payments are processed through secure payment gateways. Service fees are clearly displayed before booking.
                    
                    5. Privacy Policy
                    We are committed to protecting your privacy. Please review our Privacy Policy for details.
                """.trimIndent()

                val mockPrivacyContent =
                        """
                    Privacy Policy for SmartServiceHub
                    
                    1. Information We Collect
                    We collect information you provide directly to us, such as when you create an account, use our services, or contact us.
                    
                    2. How We Use Your Information
                    We use the information we collect to provide, maintain, and improve our services.
                    
                    3. Information Sharing
                    We do not sell, trade, or otherwise transfer your personal information to third parties.
                    
                    4. Data Security
                    We implement appropriate security measures to protect your personal information.
                    
                    5. Contact Us
                    If you have any questions about this Privacy Policy, please contact us.
                """.trimIndent()

                _uiState.value =
                        _uiState.value.copy(
                                categories = mockCategories,
                                appSettings = mockAppSettings,
                                termsContent = mockTermsContent,
                                privacyContent = mockPrivacyContent,
                                isLoading = false
                        )
            } catch (e: Exception) {
                _uiState.value =
                        _uiState.value.copy(
                                isLoading = false,
                                errorMessage = "Failed to load settings: ${e.message}"
                        )
            }
        }
    }

    fun updateCommissionRate(newRate: Double) {
        viewModelScope.launch {
            try {
                // This would need to be implemented in SettingsRepository
                _uiState.value = _uiState.value.copy(commissionRate = newRate)
            } catch (e: Exception) {
                _uiState.value =
                        _uiState.value.copy(
                                errorMessage = "Failed to update commission rate: ${e.message}"
                        )
            }
        }
    }

    fun addCategory(name: String, icon: String) {
        viewModelScope.launch {
            try {
                // This would need to be implemented in SettingsRepository
                val newCategory =
                        ServiceCategory(
                                id = System.currentTimeMillis().toString(),
                                name = name,
                                icon = icon
                        )

                val updatedCategories = _uiState.value.categories + newCategory
                _uiState.value = _uiState.value.copy(categories = updatedCategories)
            } catch (e: Exception) {
                _uiState.value =
                        _uiState.value.copy(errorMessage = "Failed to add category: ${e.message}")
            }
        }
    }

    fun deleteCategory(categoryId: String) {
        viewModelScope.launch {
            try {
                // This would need to be implemented in SettingsRepository
                val updatedCategories = _uiState.value.categories.filter { it.id != categoryId }
                _uiState.value = _uiState.value.copy(categories = updatedCategories)
            } catch (e: Exception) {
                _uiState.value =
                        _uiState.value.copy(
                                errorMessage = "Failed to delete category: ${e.message}"
                        )
            }
        }
    }

    fun updateAppSetting(key: String, value: String) {
        viewModelScope.launch {
            try {
                // This would need to be implemented in SettingsRepository
                val updatedSettings = _uiState.value.appSettings.toMutableMap()
                updatedSettings[key] = value
                _uiState.value = _uiState.value.copy(appSettings = updatedSettings)
            } catch (e: Exception) {
                _uiState.value =
                        _uiState.value.copy(errorMessage = "Failed to update setting: ${e.message}")
            }
        }
    }

    fun updateTermsAndPrivacy(terms: String, privacy: String) {
        viewModelScope.launch {
            try {
                // This would need to be implemented in SettingsRepository
                _uiState.value = _uiState.value.copy(termsContent = terms, privacyContent = privacy)
            } catch (e: Exception) {
                _uiState.value =
                        _uiState.value.copy(
                                errorMessage = "Failed to update terms and privacy: ${e.message}"
                        )
            }
        }
    }

    fun clearError() {
        _uiState.value = _uiState.value.copy(errorMessage = null)
    }
}

// Data classes
data class ServiceCategory(val id: String = "", val name: String = "", val icon: String = "")
