package com.smartservicehub.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

@HiltViewModel
class SignUpViewModel @Inject constructor(
    private val firebaseAuth: FirebaseAuth,
    private val firestore: FirebaseFirestore
) : ViewModel() {

    private val _uiState = MutableStateFlow(SignUpUiState())
    val uiState: StateFlow<SignUpUiState> = _uiState.asStateFlow()

    fun signUp(
        email: String,
        password: String,
        fullName: String,
        phone: String,
        address: String,
        city: String,
        state: String,
        pinCode: String
    ) {
        _uiState.value = _uiState.value.copy(isLoading = true, error = null)

        viewModelScope.launch {
            try {
                // Create Firebase Auth user
                val authResult = firebaseAuth.createUserWithEmailAndPassword(email, password).await()
                val user = authResult.user

                if (user != null) {
                    // Create user profile in Firestore
                    val userProfile = hashMapOf(
                        "uid" to user.uid,
                        "email" to email,
                        "fullName" to fullName,
                        "phone" to phone,
                        "address" to address,
                        "city" to city,
                        "state" to state,
                        "pinCode" to pinCode,
                        "role" to "customer",
                        "createdAt" to System.currentTimeMillis(),
                        "isActive" to true,
                        "isEmailVerified" to false
                    )

                    firestore.collection("users")
                        .document(user.uid)
                        .set(userProfile)
                        .await()

                    // Send email verification
                    user.sendEmailVerification().await()

                    Log.d("SignUpViewModel", "User created successfully: ${user.uid}")

                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        isSignUpSuccess = true,
                        error = null
                    )
                } else {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = "Failed to create user account"
                    )
                }
            } catch (e: Exception) {
                Log.e("SignUpViewModel", "Sign up failed", e)
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = when {
                        e.message?.contains("email address is already in use") == true ->
                            "This email is already registered. Please login."
                        e.message?.contains("network") == true ->
                            "Network error. Please check your internet connection."
                        e.message?.contains("password") == true ->
                            "Password must be at least 6 characters."
                        else -> "Sign up failed: ${e.localizedMessage}"
                    }
                )
            }
        }
    }

    fun setError(message: String) {
        _uiState.value = _uiState.value.copy(error = message)
    }

    fun clearError() {
        _uiState.value = _uiState.value.copy(error = null)
    }
}

data class SignUpUiState(
    val isLoading: Boolean = false,
    val isSignUpSuccess: Boolean = false,
    val error: String? = null
)
