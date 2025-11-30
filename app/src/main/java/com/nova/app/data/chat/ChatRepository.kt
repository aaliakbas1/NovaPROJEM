package com.nova.app.data.chat

import kotlinx.coroutines.flow.Flow

data class Conversation(
    val id: String,
    val otherUserId: String,
    val otherUserName: String,
    val otherUserAvatar: String?,
    val lastMessage: String?,
    val lastMessageTime: Long
)

data class Message(
    val id: String,
    val senderId: String,
    val content: String,
    val timestamp: Long,
    val isRead: Boolean
)

interface ChatRepository {
    fun getConversations(): Flow<List<Conversation>>
    fun getMessages(conversationId: String): Flow<List<Message>>
    suspend fun sendMessage(conversationId: String, content: String): Result<Message>
    suspend fun createConversation(otherUserId: String): Result<String>
}
