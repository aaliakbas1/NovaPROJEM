package com.nova.app.data

import java.time.LocalDateTime

data class Message(
    val id: String,
    val content: String,
    val isFromUser: Boolean,
    val timestamp: LocalDateTime = LocalDateTime.now(),
    val isToxic: Boolean = false
)
