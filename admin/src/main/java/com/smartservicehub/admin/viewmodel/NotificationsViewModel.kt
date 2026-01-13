package com.smartservicehub.admin.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.smartservicehub.data.repository.NotificationRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class NotificationsUiState(
    val isLoading: Boolean = false,
    val notifications: List<Notification> = emptyList(),
    val errorMessage: String? = null
)

@HiltViewModel
class NotificationsViewModel @Inject constructor(
    private val notificationRepository: NotificationRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(NotificationsUiState())
    val uiState: StateFlow<NotificationsUiState> = _uiState.asStateFlow()

    init {
        loadNotifications()
    }

    fun loadNotifications() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            
            try {
                // This would need to be implemented in NotificationRepository
                // For now, using mock data
                val mockNotifications = listOf(
                    Notification(
                        id = "1",
                        title = "New Feature Available",
                        message = "Check out our latest features for better service management",
                        targetType = "All Users",
                        recipientCount = 1250,
                        status = "sent",
                        createdAt = System.currentTimeMillis() - 3600000
                    ),
                    Notification(
                        id = "2",
                        title = "Maintenance Notice",
                        message = "Scheduled maintenance on Sunday 2AM - 4AM",
                        targetType = "All Users",
                        recipientCount = 1250,
                        status = "sent",
                        createdAt = System.currentTimeMillis() - 7200000
                    ),
                    Notification(
                        id = "3",
                        title = "Provider Update",
                        message = "New verification requirements for service providers",
                        targetType = "All Providers",
                        recipientCount = 150,
                        status = "sent",
                        createdAt = System.currentTimeMillis() - 10800000
                    )
                )
                
                _uiState.value = _uiState.value.copy(
                    notifications = mockNotifications.sortedByDescending { it.createdAt },
                    isLoading = false
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = "Failed to load notifications: ${e.message}"
                )
            }
        }
    }

    fun sendNotification(title: String, message: String, targetUsers: String) {
        viewModelScope.launch {
            try {
                // This would need to be implemented in NotificationRepository
                // For now, just add to local state
                val newNotification = Notification(
                    id = System.currentTimeMillis().toString(),
                    title = title,
                    message = message,
                    targetType = targetUsers,
                    recipientCount = when (targetUsers) {
                        "All Users" -> 1250
                        "All Customers" -> 1100
                        "All Providers" -> 150
                        else -> 0
                    },
                    status = "sent",
                    createdAt = System.currentTimeMillis()
                )
                
                val updatedNotifications = listOf(newNotification) + _uiState.value.notifications
                _uiState.value = _uiState.value.copy(
                    notifications = updatedNotifications
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    errorMessage = "Failed to send notification: ${e.message}"
                )
            }
        }
    }

    fun deleteNotification(notificationId: String) {
        viewModelScope.launch {
            try {
                // This would need to be implemented in NotificationRepository
                // For now, just remove from local state
                val updatedNotifications = _uiState.value.notifications.filter { it.id != notificationId }
                _uiState.value = _uiState.value.copy(
                    notifications = updatedNotifications
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    errorMessage = "Failed to delete notification: ${e.message}"
                )
            }
        }
    }

    fun clearError() {
        _uiState.value = _uiState.value.copy(errorMessage = null)
    }
}

// Data classes
data class Notification(
    val id: String = "",
    val title: String = "",
    val message: String = "",
    val targetType: String = "",
    val recipientCount: Int = 0,
    val status: String = "sent",
    val createdAt: Long = System.currentTimeMillis()
)
