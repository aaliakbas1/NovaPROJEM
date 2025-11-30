package com.nova.app.ui.chat

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nova.app.data.chat.ChatRepository
import com.nova.app.data.chat.Message
import com.nova.app.data.chat.SupabaseChatRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import androidx.compose.ui.graphics.Color
import com.nova.app.ui.theme.NovaElectricPurple
import com.nova.app.ui.theme.NovaNeonPink

class ChatViewModel(
    private val repository: ChatRepository = SupabaseChatRepository()
) : ViewModel() {

    private val _messages = MutableStateFlow<List<Message>>(emptyList())
    val messages: StateFlow<List<Message>> = _messages.asStateFlow()

    private val _currentConversationId = MutableStateFlow<String?>(null)
    val currentConversationId: StateFlow<String?> = _currentConversationId.asStateFlow()

    private val _currentConversationName = MutableStateFlow<String>("Aras")
    val currentConversationName: StateFlow<String> = _currentConversationName.asStateFlow()

    // Feature States
    private val _isMuted = MutableStateFlow(false)
    val isMuted: StateFlow<Boolean> = _isMuted.asStateFlow()

    private val _isBlocked = MutableStateFlow(false)
    val isBlocked: StateFlow<Boolean> = _isBlocked.asStateFlow()

    // Wallpaper state moved to index-based system below

    init {
        try {
            // Mock messages for "Wow" factor demo
            val mockMessages = listOf(
                Message(
                    id = "1",
                    senderId = "other",
                    content = "Selam! Profilindeki o son fotoğraf çok iyi, nerede çekildi o?",
                    timestamp = System.currentTimeMillis() - 3600000, // 1 hour ago
                    isRead = true
                ),
                Message(
                    id = "2",
                    senderId = "other", // Changed to 'other' to trigger AI Smart Reply
                    content = "Selam Aras! Kapadokya fotoğrafların harika, özellikle balon turuna katıldın mı?",
                    timestamp = System.currentTimeMillis(),
                    isRead = true
                )
            )
            _messages.value = mockMessages
            
            // Safely check for smart reply
            try {
                checkForSmartReply()
            } catch (e: Exception) {
                e.printStackTrace()
            }
            
            // For testing, we'll try to find an existing conversation or create a dummy one
            // In a real app, this ID would be passed via navigation arguments
            // initializeChat() // Commented out to show mock data first
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun initializeChat() {
        viewModelScope.launch {
            // Fetch conversations to see if we have any
            try {
                repository.getConversations().collect { conversations ->
                    if (conversations.isNotEmpty()) {
                        loadConversation(conversations.first().id)
                    } else {
                        // Auto-create conversation with Nova Bot
                        val botId = "e52b819c-39a4-44d7-9dca-36f4e427f605"
                        val result = repository.createConversation(botId)
                        result.onSuccess { conversationId ->
                            loadConversation(conversationId)
                        }.onFailure {
                            it.printStackTrace()
                        }
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun loadConversation(conversationId: String) {
        _currentConversationId.value = conversationId
        
        // Find conversation to get name
        viewModelScope.launch {
            repository.getConversations().collect { conversations ->
                val conversation = conversations.find { it.id == conversationId }
                if (conversation != null) {
                    _currentConversationName.value = if (conversation.otherUserId == "e52b819c-39a4-44d7-9dca-36f4e427f605") "Nova Bot 🤖" else "Kullanıcı"
                }
            }
        }

        viewModelScope.launch {
            try {
                repository.getMessages(conversationId).collect { msgList ->
                    _messages.value = msgList
                    checkForSmartReply()
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    // AI Suggestion State
    private val _aiSuggestion = MutableStateFlow<String?>(null)
    val aiSuggestion: StateFlow<String?> = _aiSuggestion.asStateFlow()

    fun sendMessage(content: String) {
        val conversationId = _currentConversationId.value ?: "demo" // Default to demo if null
        
        if (conversationId == "demo") {
            // Local demo logic
            val newMessage = Message(
                id = System.currentTimeMillis().toString(),
                senderId = "current_user_id",
                content = content,
                timestamp = System.currentTimeMillis(),
                isRead = true
            )
            val currentList = _messages.value.toMutableList()
            currentList.add(newMessage)
            _messages.value = currentList
            
            // Clear suggestion after sending
            _aiSuggestion.value = null
            return
        }

        viewModelScope.launch {
            val result = repository.sendMessage(conversationId, content)
            result.onSuccess { sentMessage ->
                // Optimistic update: Add message to list immediately
                val currentList = _messages.value.toMutableList()
                currentList.add(sentMessage)
                _messages.value = currentList
                
                // Clear suggestion after sending
                _aiSuggestion.value = null
            }.onFailure {
                it.printStackTrace()
            }
        }
    }

    // Call this when messages are loaded or updated
    private fun checkForSmartReply() {
        val lastMessage = _messages.value.lastOrNull()
        if (lastMessage != null && lastMessage.senderId != "current_user_id") {
            viewModelScope.launch {
                val suggestion = com.nova.app.data.ai.GeminiService.generateSmartReply(lastMessage.content)
                _aiSuggestion.value = suggestion
            }
        } else {
            _aiSuggestion.value = null
        }
    }

    // Feature Actions
    fun toggleMute() {
        _isMuted.value = !_isMuted.value
    }

    fun blockUser() {
        _isBlocked.value = true
        // In real app: repository.blockUser(userId)
    }

    fun reportUser(reason: String, details: String) {
        // In real app: repository.reportUser(userId, reason, details)
        println("Reported User: Reason=$reason, Details=$details")
    }

    // Wallpaper Data
    val availableWallpapers = listOf(
        listOf(Color(0xFF1A0526), Color(0xFF1A0526)), // Default Dark
        listOf(Color(0xFF2D1B36), Color(0xFF000000)), // Deep Purple
        listOf(NovaElectricPurple, Color.Black), // Electric
        listOf(NovaNeonPink, Color.Black), // Neon
        listOf(Color(0xFF0F172A), Color(0xFF1E293B)), // Slate
        listOf(Color(0xFF4C1D95), Color(0xFF2E1065)), // Violet
        listOf(Color(0xFF831843), Color(0xFF500724)), // Pink Dark
        listOf(Color(0xFF14532D), Color(0xFF052E16))  // Green Dark
    )

    private val _currentWallpaperIndex = MutableStateFlow(0) // Default to 0
    val currentWallpaperIndex: StateFlow<Int> = _currentWallpaperIndex.asStateFlow()

    // ...

    fun setWallpaper(index: Int) {
        _currentWallpaperIndex.value = index
    }
}
