package com.smartservicehub.ui.viewmodel

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.smartservicehub.data.model.Address
import com.smartservicehub.data.model.PaymentMethod
import com.smartservicehub.data.model.User
import com.smartservicehub.data.repository.BookingStats
import com.smartservicehub.data.repository.CustomerRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ProfileUiState(
    val user: User? = null,
    val firebaseUser: FirebaseUser? = null,
    val addresses: List<Address> = emptyList(),
    val paymentMethods: List<PaymentMethod> = emptyList(),
    val loyaltyPoints: Int = 0,
    val bookingStats: BookingStats = BookingStats(),
    val referralCode: String = "",
    val isLoading: Boolean = false,
    val error: String? = null,
    val successMessage: String? = null
)

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val userRepository: CustomerRepository,
    private val firebaseAuth: FirebaseAuth
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProfileUiState())
    val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()

    init {
        loadUserProfile()
        loadUserData()
    }

    private fun loadUserProfile() {
        viewModelScope.launch {
            // Get Firebase user
            val firebaseUser = firebaseAuth.currentUser
            _uiState.value = _uiState.value.copy(firebaseUser = firebaseUser)
            
            // Get user profile from Firestore
            val result = userRepository.getUserProfile()
            result.fold(
                onSuccess = { user ->
                    _uiState.value = _uiState.value.copy(user = user)
                },
                onFailure = { e ->
                    _uiState.value = _uiState.value.copy(
                        error = e.message ?: "Failed to load profile"
                    )
                }
            )
        }
    }

    private fun loadUserData() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            
            // Load all user data in parallel
            try {
                val addressesResult = userRepository.getUserAddresses()
                val paymentMethodsResult = userRepository.getPaymentMethods()
                val loyaltyPointsResult = userRepository.getLoyaltyPoints()
                val bookingStatsResult = userRepository.getBookingStats()
                val referralCodeResult = userRepository.getReferralCode()
                
                _uiState.value = _uiState.value.copy(
                    addresses = addressesResult.getOrNull() ?: emptyList(),
                    paymentMethods = paymentMethodsResult.getOrNull() ?: emptyList(),
                    loyaltyPoints = loyaltyPointsResult.getOrNull() ?: 0,
                    bookingStats = bookingStatsResult.getOrNull() ?: BookingStats(),
                    referralCode = referralCodeResult.getOrNull() ?: "",
                    isLoading = false
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = e.message ?: "Failed to load user data"
                )
            }
        }
    }

    fun updateProfile(user: User) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            
            val result = userRepository.updateUserProfile(user)
            result.fold(
                onSuccess = {
                    _uiState.value = _uiState.value.copy(
                        user = user,
                        isLoading = false,
                        successMessage = "Profile updated successfully"
                    )
                },
                onFailure = { e ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = e.message ?: "Failed to update profile"
                    )
                }
            )
        }
    }

    fun uploadProfilePhoto(uri: Uri) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            
            val result = userRepository.uploadProfilePhoto(uri)
            result.fold(
                onSuccess = { photoUrl ->
                    val updatedUser = _uiState.value.user?.copy(photoUrl = photoUrl)
                    _uiState.value = _uiState.value.copy(
                        user = updatedUser,
                        isLoading = false,
                        successMessage = "Profile photo updated"
                    )
                },
                onFailure = { e ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = e.message ?: "Failed to upload photo"
                    )
                }
            )
        }
    }

    fun addAddress(address: Address) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            
            val result = userRepository.addAddress(address)
            result.fold(
                onSuccess = { addressId ->
                    val updatedAddresses = _uiState.value.addresses + address.copy(id = addressId)
                    _uiState.value = _uiState.value.copy(
                        addresses = updatedAddresses,
                        isLoading = false,
                        successMessage = "Address added successfully"
                    )
                },
                onFailure = { e ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = e.message ?: "Failed to add address"
                    )
                }
            )
        }
    }

    fun updateAddress(addressId: String, address: Address) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            
            val result = userRepository.updateAddress(addressId, address)
            result.fold(
                onSuccess = {
                    val updatedAddresses = _uiState.value.addresses.map {
                        if (it.id == addressId) address.copy(id = addressId) else it
                    }
                    _uiState.value = _uiState.value.copy(
                        addresses = updatedAddresses,
                        isLoading = false,
                        successMessage = "Address updated"
                    )
                },
                onFailure = { e ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = e.message ?: "Failed to update address"
                    )
                }
            )
        }
    }

    fun deleteAddress(addressId: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            
            val result = userRepository.deleteAddress(addressId)
            result.fold(
                onSuccess = {
                    val updatedAddresses = _uiState.value.addresses.filter { it.id != addressId }
                    _uiState.value = _uiState.value.copy(
                        addresses = updatedAddresses,
                        isLoading = false,
                        successMessage = "Address deleted"
                    )
                },
                onFailure = { e ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = e.message ?: "Failed to delete address"
                    )
                }
            )
        }
    }

    fun addPaymentMethod(method: PaymentMethod) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            
            val result = userRepository.addPaymentMethod(method)
            result.fold(
                onSuccess = { methodId ->
                    val updatedMethods = _uiState.value.paymentMethods + method.copy(id = methodId)
                    _uiState.value = _uiState.value.copy(
                        paymentMethods = updatedMethods,
                        isLoading = false,
                        successMessage = "Payment method added"
                    )
                },
                onFailure = { e ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = e.message ?: "Failed to add payment method"
                    )
                }
            )
        }
    }

    fun applyReferralCode(code: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            
            val result = userRepository.applyReferralCode(code)
            result.fold(
                onSuccess = {
                    // Reload loyalty points
                    val pointsResult = userRepository.getLoyaltyPoints()
                    val newPoints = pointsResult.getOrNull() ?: _uiState.value.loyaltyPoints
                    
                    _uiState.value = _uiState.value.copy(
                        loyaltyPoints = newPoints,
                        isLoading = false,
                        successMessage = "Referral code applied! You earned 50 points"
                    )
                },
                onFailure = { e ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = e.message ?: "Failed to apply referral code"
                    )
                }
            )
        }
    }

    fun refresh() {
        loadUserProfile()
        loadUserData()
    }

    fun clearError() {
        _uiState.value = _uiState.value.copy(error = null)
    }

    fun clearSuccessMessage() {
        _uiState.value = _uiState.value.copy(successMessage = null)
    }
}
