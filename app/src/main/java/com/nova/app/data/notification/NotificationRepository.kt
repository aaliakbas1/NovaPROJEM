package com.nova.app.data.notification

import kotlinx.coroutines.flow.Flow

interface NotificationRepository {
    fun getNotifications(): Flow<List<Notification>>
    suspend fun markAsRead(notificationId: String)
    suspend fun markAllAsRead()
    suspend fun createNotification(type: NotificationType, content: String, relatedUserId: String? = null)
}
