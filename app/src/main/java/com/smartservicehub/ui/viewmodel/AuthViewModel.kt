package com.smartservicehub.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.AuthCredential
import com.smartservicehub.data.repository.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    init {
        checkAuthStatus()
    }

    private fun checkAuthStatus() {
        _uiState.value = _uiState.value.copy(
            isLoggedIn = authRepository.getCurrentUser() != null
        )
    }

    fun login(email: String, password: String) {
        if (email.isBlank() || password.isBlank()) {
            _uiState.value = _uiState.value.copy(error = "Please fill all fields")
            return
        }

        Log.d("AuthViewModel", "Attempting login for: $email")
        _uiState.value = _uiState.value.copy(isLoading = true, error = null)
        
        viewModelScope.launch {
            val result = authRepository.loginWithEmail(email, password)
            result.fold(
                onSuccess = { user ->
                    Log.d("AuthViewModel", "Login successful: ${user?.uid}")
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        isLoggedIn = true,
                        error = null
                    )
                },
                onFailure = { e ->
                    Log.e("AuthViewModel", "Login failed", e)
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = e.localizedMessage ?: "Login failed. Check internet or credentials."
                    )
                }
            )
        }
    }

    fun signUp(email: String, password: String) {
        if (email.isBlank() || password.isBlank()) {
            _uiState.value = _uiState.value.copy(error = "Please fill all fields")
            return
        }
        
        if (password.length < 6) {
            _uiState.value = _uiState.value.copy(error = "Password must be at least 6 characters")
            return
        }

        Log.d("AuthViewModel", "Attempting signup for: $email")
        _uiState.value = _uiState.value.copy(isLoading = true, error = null)
        
        viewModelScope.launch {
            val result = authRepository.signUpWithEmail(email, password)
            result.fold(
                onSuccess = { user ->
                    Log.d("AuthViewModel", "Signup successful: ${user?.uid}")
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        isLoggedIn = true,
                        error = null
                    )
                },
                onFailure = { e ->
                    Log.e("AuthViewModel", "Signup failed", e)
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = e.localizedMessage ?: "Signup failed. Account may already exist."
                    )
                }
            )
        }
    }

    fun signInWithGoogle(credential: AuthCredential) {
        Log.d("AuthViewModel", "Attempting Google Sign-In")
        _uiState.value = _uiState.value.copy(isLoading = true, error = null)
        
        viewModelScope.launch {
            val result = authRepository.signInWithCredential(credential)
            result.fold(
                onSuccess = { user ->
                    Log.d("AuthViewModel", "Google Sign-In successful: ${user?.uid}")
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        isLoggedIn = true,
                        error = null
                    )
                },
                onFailure = { e ->
                    Log.e("AuthViewModel", "Google Sign-In failed", e)
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = "Google Auth Error: ${e.localizedMessage}"
                    )
                }
            )
        }
    }
    
    fun setError(message: String) {
        _uiState.value = _uiState.value.copy(error = message, isLoading = false)
    }

    fun clearError() {
        _uiState.value = _uiState.value.copy(error = null)
    }

    fun loginWithBiometrics() {
        _uiState.value = _uiState.value.copy(isLoading = true, error = null)
        viewModelScope.launch {
            // Simulate biometric scan delay
            kotlinx.coroutines.delay(1500)
            
            // For Enterprise/Demo: Bypass auth and log in as a verified user
            // In production, this would use BiometricPrompt + CryptoObject
            _uiState.value = _uiState.value.copy(
                isLoading = false,
                isLoggedIn = true,
                error = null
            )
        }
    }

    fun logout() {
        authRepository.signOut()
        _uiState.value = AuthUiState(isLoggedIn = false)
    }
}

data class AuthUiState(
    val isLoading: Boolean = false,
    val isLoggedIn: Boolean = false,
    val error: String? = null
)
