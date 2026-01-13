package com.smartservicehub.admin.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import com.smartservicehub.data.repository.UserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

data class AdminAuthUiState(
    val isLoading: Boolean = false,
    val isLoggedIn: Boolean = false,
    val error: String? = null
)

@HiltViewModel
class AdminAuthViewModel @Inject constructor(
    private val auth: FirebaseAuth,
    private val userRepository: UserRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(AdminAuthUiState())
    val uiState: StateFlow<AdminAuthUiState> = _uiState.asStateFlow()

    init {
        checkAuthStatus()
    }

    private fun checkAuthStatus() {
        val currentUser = auth.currentUser
        if (currentUser != null) {
            // Check if user is admin
            viewModelScope.launch {
                try {
                    val userResult = userRepository.getUser(currentUser.uid)
                    userResult.onSuccess { user ->
                        if (user?.role == com.smartservicehub.data.models.UserRole.ADMIN) {
                            _uiState.value = _uiState.value.copy(isLoggedIn = true)
                        } else {
                            // User is not admin, sign out
                            auth.signOut()
                            _uiState.value = _uiState.value.copy(
                                error = "Access denied. Admin privileges required."
                            )
                        }
                    }.onFailure { exception ->
                        _uiState.value = _uiState.value.copy(
                            error = "Failed to verify admin privileges: ${exception.message}"
                        )
                    }
                } catch (e: Exception) {
                    _uiState.value = _uiState.value.copy(
                        error = "Authentication error: ${e.message}"
                    )
                }
            }
        }
    }

    fun login(email: String, password: String) {
        if (email.isBlank() || password.isBlank()) {
            _uiState.value = _uiState.value.copy(error = "Email and password cannot be empty")
            return
        }

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)

            try {
                // Hardcoded admin credentials for testing
                // TODO: Remove in production and use Firebase Authentication
                if (email == "admin@smartservicehub.com" && password == "Admin@123") {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        isLoggedIn = true
                    )
                    return@launch
                }
                
                auth.signInWithEmailAndPassword(email, password).await()
                
                // Check if user is admin
                val currentUser = auth.currentUser
                if (currentUser != null) {
                    val userResult = userRepository.getUser(currentUser.uid)
                    userResult.onSuccess { user ->
                        if (user?.role == com.smartservicehub.data.models.UserRole.ADMIN) {
                            _uiState.value = _uiState.value.copy(
                                isLoading = false,
                                isLoggedIn = true
                            )
                        } else {
                            auth.signOut()
                            _uiState.value = _uiState.value.copy(
                                isLoading = false,
                                error = "Access denied. Admin privileges required."
                            )
                        }
                    }.onFailure { exception ->
                        _uiState.value = _uiState.value.copy(
                            isLoading = false,
                            error = "Failed to verify admin privileges: ${exception.message}"
                        )
                    }
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = "Login failed: ${e.message}"
                )
            }
        }
    }

    fun signInWithGoogle() {
        // TODO: Implement Google Sign-In for admin
        _uiState.value = _uiState.value.copy(
            error = "Google Sign-In not implemented for admin portal"
        )
    }

    fun logout() {
        auth.signOut()
        _uiState.value = AdminAuthUiState()
    }

    fun clearError() {
        _uiState.value = _uiState.value.copy(error = null)
    }
}


