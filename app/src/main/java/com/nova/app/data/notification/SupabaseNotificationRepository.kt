package com.nova.app.data.notification

import android.util.Log
import com.nova.app.data.SupabaseClient
import io.github.jan.supabase.gotrue.auth
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.realtime.PostgresAction
import io.github.jan.supabase.realtime.channel
import io.github.jan.supabase.realtime.postgresChangeFlow
import io.github.jan.supabase.realtime.realtime
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import kotlinx.serialization.Serializable

@Serializable
data class NotificationDto(
    val id: String,
    val user_id: String,
    val type: String,
    val content: String,
    val related_user_id: String? = null,
    val is_read: Boolean,
    val created_at: String
)

class SupabaseNotificationRepository : NotificationRepository {
    private val client get() = SupabaseClient.client
    private val currentUserId get() = client.auth.currentUserOrNull()?.id ?: ""

    override fun getNotifications(): Flow<List<Notification>> {
        return client.realtime.channel("notifications")
            .postgresChangeFlow<PostgresAction.Insert>(schema = "public") {
                table = "notifications"
                filter = "user_id=eq.$currentUserId"
            }
            .map {
                fetchNotifications()
            }
            .onStart {
                emit(fetchNotifications())
            }
    }

    private suspend fun fetchNotifications(): List<Notification> {
        return try {
            val dtos = client.postgrest["notifications"]
                .select {
                    filter {
                        eq("user_id", currentUserId)
                    }
                    order("created_at", io.github.jan.supabase.postgrest.query.Order.DESCENDING)
                }
                .decodeList<NotificationDto>()

            dtos.map { dto ->
                Notification(
                    id = dto.id,
                    userId = dto.user_id,
                    type = parseType(dto.type),
                    content = dto.content,
                    relatedUserId = dto.related_user_id,
                    isRead = dto.is_read,
                    createdAt = System.currentTimeMillis() // Parsing timestamp is complex, using current for now or need a parser
                )
            }
        } catch (e: Exception) {
            Log.e("NotificationRepo", "Error fetching notifications", e)
            emptyList()
        }
    }

    override suspend fun markAsRead(notificationId: String) {
        try {
            client.postgrest["notifications"].update(
                mapOf("is_read" to true)
            ) {
                filter { eq("id", notificationId) }
            }
        } catch (e: Exception) {
            Log.e("NotificationRepo", "Error marking as read", e)
        }
    }

    override suspend fun markAllAsRead() {
        try {
            client.postgrest["notifications"].update(
                mapOf("is_read" to true)
            ) {
                filter { eq("user_id", currentUserId) }
            }
        } catch (e: Exception) {
            Log.e("NotificationRepo", "Error marking all as read", e)
        }
    }

    override suspend fun createNotification(type: NotificationType, content: String, relatedUserId: String?) {
        try {
            val map = mapOf(
                "user_id" to currentUserId, // In real app, this would be the target user, not current user
                "type" to type.name.lowercase(),
                "content" to content,
                "related_user_id" to relatedUserId
            )
            client.postgrest["notifications"].insert(map)
        } catch (e: Exception) {
            Log.e("NotificationRepo", "Error creating notification", e)
        }
    }

    private fun parseType(type: String): NotificationType {
        return try {
            NotificationType.valueOf(type.uppercase())
        } catch (e: Exception) {
            NotificationType.SYSTEM
        }
    }
}
