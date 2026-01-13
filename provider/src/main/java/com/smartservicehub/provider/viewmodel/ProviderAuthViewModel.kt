package com.smartservicehub.provider.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthException
import com.smartservicehub.data.models.Provider
import com.smartservicehub.provider.data.repository.ProviderRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

data class ProviderAuthUiState(
        val isLoading: Boolean = false,
        val isLoggedIn: Boolean = false,
        val errorMessage: String? = null,
        val currentUser: Provider? = null
)

@HiltViewModel
class ProviderAuthViewModel
@Inject
constructor(private val auth: FirebaseAuth, private val providerRepository: ProviderRepository) :
        ViewModel() {

    private val _uiState = MutableStateFlow(ProviderAuthUiState())
    val uiState: StateFlow<ProviderAuthUiState> = _uiState.asStateFlow()

    init {
        checkAuthStatus()
    }

    private fun checkAuthStatus() {
        val currentUser = auth.currentUser
        if (currentUser != null) {
            viewModelScope.launch {
                try {
                    val provider = providerRepository.getProvider(currentUser.uid)
                    if (provider != null && provider.isApproved) {
                        _uiState.value =
                                _uiState.value.copy(isLoggedIn = true, currentUser = provider)
                    } else if (provider != null) {
                        _uiState.value =
                                _uiState.value.copy(
                                        errorMessage = "Your account is not approved yet"
                                )
                        auth.signOut()
                    }
                } catch (e: Exception) {
                    _uiState.value = _uiState.value.copy(errorMessage = "Failed to load user data")
                }
            }
        }
    }

    fun login(email: String, password: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)

            try {
                auth.signInWithEmailAndPassword(email, password).await()

                val currentUser = auth.currentUser
                if (currentUser != null) {
                    val provider = providerRepository.getProvider(currentUser.uid)
                    if (provider != null) {
                        if (provider.isApproved) {
                            _uiState.value =
                                    _uiState.value.copy(
                                            isLoading = false,
                                            isLoggedIn = true,
                                            currentUser = provider
                                    )
                        } else {
                            _uiState.value =
                                    _uiState.value.copy(
                                            isLoading = false,
                                            errorMessage =
                                                    "Your account is not approved yet. Please wait for admin approval."
                                    )
                            auth.signOut()
                        }
                    } else {
                        _uiState.value =
                                _uiState.value.copy(
                                        isLoading = false,
                                        errorMessage = "No provider account found with this email"
                                )
                        auth.signOut()
                    }
                }
            } catch (e: FirebaseAuthException) {
                _uiState.value =
                        _uiState.value.copy(
                                isLoading = false,
                                errorMessage = getAuthErrorMessage(e)
                        )
            } catch (e: Exception) {
                _uiState.value =
                        _uiState.value.copy(
                                isLoading = false,
                                errorMessage = "Login failed: ${e.message}"
                        )
            }
        }
    }

    fun signup(name: String, email: String, password: String, phone: String, serviceType: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)

            try {
                // Create auth account
                auth.createUserWithEmailAndPassword(email, password).await()

                val currentUser = auth.currentUser
                if (currentUser != null) {
                    // Create provider profile
                    val provider =
                            Provider(
                                    providerId = currentUser.uid,
                                    uid = currentUser.uid,
                                    name = name,
                                    email = email,
                                    phone = phone,
                                    serviceType = serviceType,
                                    isOnline = false,
                                    isApproved = false, // Needs admin approval
                                    isBlocked = false,
                                    createdAt = System.currentTimeMillis()
                            )

                    providerRepository.createProvider(provider)

                    _uiState.value = _uiState.value.copy(isLoading = false, errorMessage = null)
                }
            } catch (e: FirebaseAuthException) {
                _uiState.value =
                        _uiState.value.copy(
                                isLoading = false,
                                errorMessage = getAuthErrorMessage(e)
                        )
            } catch (e: Exception) {
                _uiState.value =
                        _uiState.value.copy(
                                isLoading = false,
                                errorMessage = "Signup failed: ${e.message}"
                        )
            }
        }
    }

    fun logout() {
        auth.signOut()
        _uiState.value = ProviderAuthUiState()
    }

    fun clearError() {
        _uiState.value = _uiState.value.copy(errorMessage = null)
    }

    private fun getAuthErrorMessage(exception: FirebaseAuthException): String {
        return when (exception.errorCode) {
            "ERROR_INVALID_EMAIL" -> "Invalid email address"
            "ERROR_WRONG_PASSWORD" -> "Incorrect password"
            "ERROR_USER_NOT_FOUND" -> "No account found with this email"
            "ERROR_EMAIL_ALREADY_IN_USE" -> "Email already registered"
            "ERROR_WEAK_PASSWORD" -> "Password is too weak"
            "ERROR_USER_DISABLED" -> "Account has been disabled"
            "ERROR_TOO_MANY_REQUESTS" -> "Too many failed attempts. Try again later"
            "ERROR_NETWORK_REQUEST_FAILED" -> "Network error. Check your connection"
            else -> "Authentication failed: ${exception.message}"
        }
    }
}
