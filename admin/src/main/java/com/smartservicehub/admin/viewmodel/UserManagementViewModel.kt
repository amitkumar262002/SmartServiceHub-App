package com.smartservicehub.admin.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.smartservicehub.admin.repository.AdminRepository
import com.smartservicehub.admin.model.*
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class UserManagementUiState(
    val isLoading: Boolean = false,
    val users: List<AdminUser> = emptyList(),
    val filteredUsers: List<AdminUser> = emptyList(),
    val currentFilter: UserFilter = UserFilter(),
    val errorMessage: String? = null
)

@HiltViewModel
class UserManagementViewModel @Inject constructor(
    private val adminRepository: AdminRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(UserManagementUiState())
    val uiState: StateFlow<UserManagementUiState> = _uiState.asStateFlow()

    init {
        loadUsers()
    }

    fun loadUsers() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            
            try {
                val result = adminRepository.getAllUsers()
                result.onSuccess { users ->
                    _uiState.value = _uiState.value.copy(
                        users = users,
                        filteredUsers = users,
                        isLoading = false
                    )
                }.onFailure { exception ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        errorMessage = "Failed to load users: ${exception.message}"
                    )
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = "Failed to load users: ${e.message}"
                )
            }
        }
    }

    fun searchUsers(query: String) {
        val filteredUsers = if (query.isBlank()) {
            _uiState.value.users
        } else {
            _uiState.value.users.filter { user ->
                user.name.contains(query, ignoreCase = true) ||
                user.email.contains(query, ignoreCase = true) ||
                user.phone.contains(query, ignoreCase = true)
            }
        }
        
        _uiState.value = _uiState.value.copy(filteredUsers = filteredUsers)
    }

    fun clearSearch() {
        _uiState.value = _uiState.value.copy(filteredUsers = _uiState.value.users)
    }

    fun applyFilter(filter: UserFilter) {
        val filteredUsers = _uiState.value.users.filter { user ->
            // Status filter
            val statusMatch = when (filter.status) {
                "all" -> true
                "active" -> !user.isBlocked
                "blocked" -> user.isBlocked
                else -> true
            }

            // Verification filter
            val verificationMatch = when (filter.verification) {
                "all" -> true
                "verified" -> user.isEmailVerified
                "unverified" -> !user.isEmailVerified
                else -> true
            }

            // Date range filter
            val dateMatch = when (filter.dateRange) {
                "all" -> true
                "week" -> {
                    val weekAgo = System.currentTimeMillis() - (7 * 24 * 60 * 60 * 1000)
                    user.createdAt >= weekAgo
                }
                "month" -> {
                    val monthAgo = System.currentTimeMillis() - (30L * 24 * 60 * 60 * 1000)
                    user.createdAt >= monthAgo
                }
                else -> true
            }

            statusMatch && verificationMatch && dateMatch
        }

        _uiState.value = _uiState.value.copy(
            filteredUsers = filteredUsers,
            currentFilter = filter
        )
    }

    fun blockUser(userId: String, isBlocked: Boolean) {
        viewModelScope.launch {
            try {
                val result = adminRepository.blockUser(userId, isBlocked)
                result.onSuccess {
                    // Update local state
                    val updatedUsers = _uiState.value.users.map { user ->
                        if (user.userId == userId) {
                            user.copy(isBlocked = isBlocked)
                        } else user
                    }
                    _uiState.value = _uiState.value.copy(
                        users = updatedUsers,
                        filteredUsers = _uiState.value.filteredUsers.map { user ->
                            if (user.userId == userId) {
                                user.copy(isBlocked = isBlocked)
                            } else user
                        }
                    )
                }.onFailure { exception ->
                    _uiState.value = _uiState.value.copy(
                        errorMessage = "Failed to update user status: ${exception.message}"
                    )
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    errorMessage = "Failed to update user status: ${e.message}"
                )
            }
        }
    }

    fun deleteUser(userId: String) {
        viewModelScope.launch {
            try {
                // This would need to be implemented in UserRepository
                // For now, just remove from local state
                val updatedUsers = _uiState.value.users.filter { it.userId != userId }
                val updatedFilteredUsers = _uiState.value.filteredUsers.filter { it.userId != userId }
                
                _uiState.value = _uiState.value.copy(
                    users = updatedUsers,
                    filteredUsers = updatedFilteredUsers
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    errorMessage = "Failed to delete user: ${e.message}"
                )
            }
        }
    }

    fun clearError() {
        _uiState.value = _uiState.value.copy(errorMessage = null)
    }
}


