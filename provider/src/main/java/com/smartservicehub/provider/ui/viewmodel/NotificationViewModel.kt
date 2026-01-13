package com.smartservicehub.provider.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import com.smartservicehub.data.models.Notification
import com.smartservicehub.data.repository.NotificationRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

@HiltViewModel
class NotificationViewModel
@Inject
constructor(
        private val notificationRepository: NotificationRepository,
        private val auth: FirebaseAuth
) : ViewModel() {

    private val _notifications = MutableStateFlow<List<Notification>>(emptyList())
    val notifications: StateFlow<List<Notification>> = _notifications.asStateFlow()

    init {
        loadNotifications()
    }

    private fun loadNotifications() {
        val userId = auth.currentUser?.uid ?: return
        viewModelScope.launch {
            notificationRepository.getNotificationsFlow(userId).collect {
                _notifications.value = it
            }
        }
    }

    fun clearAll() {
        val userId = auth.currentUser?.uid ?: return
        viewModelScope.launch { notificationRepository.clearNotifications(userId) }
    }
}
