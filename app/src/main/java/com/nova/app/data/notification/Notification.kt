package com.nova.app.data.notification

import kotlinx.serialization.Serializable

@Serializable
data class Notification(
    val id: String,
    val userId: String,
    val type: NotificationType,
    val content: String,
    val relatedUserId: String? = null,
    val isRead: Boolean = false,
    val createdAt: Long
)

enum class NotificationType {
    LIKE,
    VISIT,
    SYSTEM,
    SUPER_LIKE
}
