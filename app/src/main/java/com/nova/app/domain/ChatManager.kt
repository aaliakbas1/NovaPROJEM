package com.nova.app.domain

import com.nova.app.data.Message
import java.util.UUID

object ChatManager {
    private val toxicWords = listOf("aptal", "salak", "gerizekalı", "çirkin")

    fun isMessageToxic(content: String): Boolean {
        return toxicWords.any { content.contains(it, ignoreCase = true) }
    }

    fun getAICoachSuggestions(tone: String): List<String> {
        return when (tone) {
            "Romantik" -> listOf(
                "Gözlerin çok etkileyici, kaybolmamak elde değil. ✨",
                "Seninle konuşmak günümü aydınlattı. 🌹"
            )
            "Mizahlı" -> listOf(
                "Pardon, düşen bir melek gördüm sandım ama sadece senmişsin. 😇",
                "Titanik'i bilir misin? Buzları eritmek için iyi bir konu olabilir. 🧊"
            )
            "Derin" -> listOf(
                "Hayatta seni en çok ne heyecanlandırır?",
                "Bir kitabın içinde yaşayabilsen hangisi olurdu? 📚"
            )
            else -> listOf("Merhaba!", "Nasılsın?")
        }
    }

    fun createMessage(content: String, isFromUser: Boolean): Message {
        return Message(
            id = UUID.randomUUID().toString(),
            content = content,
            isFromUser = isFromUser,
            isToxic = isMessageToxic(content)
        )
    }
}
