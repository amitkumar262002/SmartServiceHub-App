package com.smartservicehub.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import com.smartservicehub.data.models.Notification
import com.smartservicehub.data.models.NotificationType
import com.smartservicehub.data.repository.NotificationRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class NotificationViewModel @Inject constructor(
    private val notificationRepository: NotificationRepository,
    private val auth: FirebaseAuth
) : ViewModel() {

    private val _notifications = MutableStateFlow<List<Notification>>(emptyList())
    val notifications: StateFlow<List<Notification>> = _notifications.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    init {
        loadNotifications()
    }

    private fun loadNotifications() {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val userId = auth.currentUser?.uid
                if (userId != null) {
                    notificationRepository.getNotificationsFlow(userId).collect { notificationList ->
                        _notifications.value = notificationList
                    }
                }
            } catch (e: Exception) {
                // Handle error
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun markAsRead(notificationId: String) {
        viewModelScope.launch {
            try {
                notificationRepository.markAsRead(notificationId)
                // Update local state
                val currentNotifications = _notifications.value.toMutableList()
                val index = currentNotifications.indexOfFirst { it.notificationId == notificationId }
                if (index != -1) {
                    currentNotifications[index] = currentNotifications[index].copy(isRead = true)
                    _notifications.value = currentNotifications
                }
            } catch (e: Exception) {
                // Handle error
            }
        }
    }

    fun clearAll() {
        viewModelScope.launch {
            try {
                val userId = auth.currentUser?.uid
                if (userId != null) {
                    notificationRepository.clearNotifications(userId)
                    _notifications.value = emptyList()
                }
            } catch (e: Exception) {
                // Handle error
            }
        }
    }

    fun refreshNotifications() {
        loadNotifications()
    }
}
