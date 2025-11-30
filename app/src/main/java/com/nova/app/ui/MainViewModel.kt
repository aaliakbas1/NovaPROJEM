package com.nova.app.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nova.app.data.notification.Notification
import com.nova.app.data.notification.NotificationRepository
import com.nova.app.data.notification.SupabaseNotificationRepository
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.launch

class MainViewModel(
    private val repository: NotificationRepository = SupabaseNotificationRepository()
) : ViewModel() {

    private val _toastEvent = MutableSharedFlow<Notification>()
    val toastEvent: SharedFlow<Notification> = _toastEvent.asSharedFlow()

    init {
        viewModelScope.launch {
            repository.getNotifications().collect { list ->
                // Simple logic: if a new unread notification arrives, trigger toast
                // In a real app, we'd diff the list or listen to specific INSERT events more carefully
                val latest = list.firstOrNull()
                if (latest != null && !latest.isRead && (System.currentTimeMillis() - latest.createdAt < 10000)) { // Only if recent
                    _toastEvent.emit(latest)
                }
            }
        }
    }
}
