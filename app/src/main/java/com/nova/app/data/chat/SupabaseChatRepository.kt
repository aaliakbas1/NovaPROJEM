package com.nova.app.data.chat

import android.util.Log
import com.nova.app.data.SupabaseClient
import io.github.jan.supabase.gotrue.auth
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.realtime.RealtimeChannel
import io.github.jan.supabase.realtime.PostgresAction
import io.github.jan.supabase.realtime.channel
import io.github.jan.supabase.realtime.postgresChangeFlow
import io.github.jan.supabase.realtime.realtime
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonElement

@Serializable
data class MessageDto(
    val id: String,
    val conversation_id: String,
    val sender_id: String,
    val content: String,
    val created_at: String? = null,
    val is_read: Boolean
)

@Serializable
data class ConversationDto(
    val id: String,
    val user1_id: String,
    val user2_id: String,
    val last_message: String?,
    val last_message_time: String?,
    val created_at: String? = null
)

class SupabaseChatRepository : ChatRepository {
    private val client get() = SupabaseClient.client
    private val currentUserId get() = client.auth.currentUserOrNull()?.id ?: ""

    override fun getConversations(): Flow<List<Conversation>> = flow {
        try {
            Log.d("ChatRepo", "Fetching conversations for user: $currentUserId")
            val conversations = client.postgrest["conversations"]
                .select()
                .decodeList<ConversationDto>()
            
            Log.d("ChatRepo", "Fetched ${conversations.size} conversations")
            
            // Map DTOs to Domain models (fetching user details would be needed here in a real app)
            // For now, we'll use placeholder names/avatars or fetch from profiles if possible
            val domainConversations = conversations.map { dto ->
                val otherUserId = if (dto.user1_id == currentUserId) dto.user2_id else dto.user1_id
                Conversation(
                    id = dto.id,
                    otherUserId = otherUserId,
                    otherUserName = "User", // Placeholder, ideally fetch from profiles
                    otherUserAvatar = null,
                    lastMessage = dto.last_message,
                    lastMessageTime = 0L // Parse timestamp
                )
            }
            emit(domainConversations)
        } catch (e: Exception) {
            Log.e("ChatRepo", "Error fetching conversations", e)
            e.printStackTrace()
            emit(emptyList())
        }
    }

    override fun getMessages(conversationId: String): Flow<List<Message>> {
        return client.realtime.channel("room_$conversationId")
            .postgresChangeFlow<PostgresAction.Insert>(schema = "public") {
                table = "messages"
                filter = "conversation_id=eq.$conversationId"
            }
            .map {
                fetchMessages(conversationId)
            }
            .onStart {
                emit(fetchMessages(conversationId))
            }
    }

    private suspend fun fetchMessages(conversationId: String): List<Message> {
        return try {
            val messages = client.postgrest["messages"]
                .select {
                    filter {
                        eq("conversation_id", conversationId)
                    }
                    order("created_at", io.github.jan.supabase.postgrest.query.Order.ASCENDING)
                }
                .decodeList<MessageDto>()
            
            messages.map { dto ->
                Message(
                    id = dto.id,
                    senderId = dto.sender_id,
                    content = dto.content,
                    timestamp = 0L, // Parse timestamp
                    isRead = dto.is_read
                )
            }
        } catch (e: Exception) {
            Log.e("ChatRepo", "Error fetching messages", e)
            emptyList()
        }
    }

    override suspend fun sendMessage(conversationId: String, content: String): Result<Message> {
        return try {
            // We need a separate insert DTO or just use a map/json because ID and created_at are generated
            // Using a map for insertion is often easier to avoid sending null/empty ID
            val messageMap = mapOf(
                "conversation_id" to conversationId,
                "sender_id" to currentUserId,
                "content" to content
            )
            
            val insertedDto = client.postgrest["messages"].insert(messageMap) {
                select()
            }.decodeSingle<MessageDto>()
            
            // Also update conversation last_message
            val conversationMap = mapOf(
                "last_message" to content,
                "last_message_time" to "now()" // Let Postgres handle time
            )
            client.postgrest["conversations"].update(conversationMap) {
                filter { eq("id", conversationId) }
            }
            
            val domainMessage = Message(
                id = insertedDto.id,
                senderId = insertedDto.sender_id,
                content = insertedDto.content,
                timestamp = System.currentTimeMillis(), // Use local time for immediate display
                isRead = insertedDto.is_read
            )
            
            Result.success(domainMessage)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun createConversation(otherUserId: String): Result<String> {
        return try {
            // Check if conversation exists
            // This logic is complex in client-side, ideally done via RPC or Edge Function
            // For MVP: Just create a new one or return existing if we can find it
            
            // Insert new conversation
            val conversationMap = mapOf(
                "user1_id" to currentUserId,
                "user2_id" to otherUserId
            )
            val result = client.postgrest["conversations"].insert(conversationMap) {
                select()
            }.decodeSingle<ConversationDto>()
            
            Result.success(result.id)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
