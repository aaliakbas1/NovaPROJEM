package com.nova.app.data.ai

import io.ktor.client.*
import io.ktor.client.call.*
import io.ktor.client.engine.cio.*
import io.ktor.client.plugins.contentnegotiation.*
import io.ktor.client.request.*
import io.ktor.client.statement.*
import io.ktor.http.*
import io.ktor.serialization.kotlinx.json.*
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import com.nova.app.data.CurrentUser

@Serializable
data class GeminiRequest(
    val contents: List<Content>
)

@Serializable
data class Content(
    val parts: List<Part>
)

@Serializable
data class Part(
    val text: String
)

@Serializable
data class GeminiResponse(
    val candidates: List<Candidate>? = null
)

@Serializable
data class Candidate(
    val content: Content,
    val finishReason: String? = null
)

object GeminiService {
    // Google AI Studio'dan (https://aistudio.google.com/) ücretsiz key alabilirsiniz.
    private const val API_KEY = "AIzaSyDStFk52PAU7rECTlk9C02D4YwUQNg6oW4" 
    private const val BASE_URL = "https://generativelanguage.googleapis.com/v1beta/models/gemini-2.0-flash:generateContent"

    private val client = HttpClient(CIO) {
        install(ContentNegotiation) {
            json(Json {
                ignoreUnknownKeys = true
                encodeDefaults = true
                isLenient = true
            })
        }
    }

    suspend fun analyzeProfile(): String {
        val prompt = """
            Aşağıdaki flört uygulaması profili için kısa, eğlenceli ve yapıcı bir analiz yap. 
            Profil sahibine hitaben konuş. Emojiler kullan.
            
            İsim: ${CurrentUser.name}
            Yaş: ${CurrentUser.age}
            Biyografi: ${CurrentUser.bio}
            İlgi Alanları: ${CurrentUser.values.joinToString(", ")}
            Meslek: ${CurrentUser.jobTitle ?: "Belirtilmemiş"}
            Burç: ${CurrentUser.zodiac}
            
            Analiz şunları içermeli:
            1. Profilin güçlü yanları
            2. Dikkat çeken özellikler
            3. Kısa bir tavsiye
        """.trimIndent()

        return callGemini(prompt)
    }

    suspend fun generateBio(name: String, age: Int, job: String, interests: List<String>): String {
        val prompt = """
            Bir flört uygulaması için kısa, ilgi çekici ve samimi bir biyografi yaz.
            Kişi Bilgileri:
            İsim: $name
            Yaş: $age
            Meslek: $job
            İlgi Alanları: ${interests.joinToString(", ")}
            
            Biyografi 1. şahıs ağzından yazılmalı. Emojiler kullan. Maksimum 3 cümle olsun.
        """.trimIndent()

        return callGemini(prompt)
    }

    suspend fun generateMatchSummary(name: String, bio: String, interests: List<String>): String {
        val prompt = """
            Kullanıcı Adı: $name
            Biyografi: $bio
            İlgi Alanları: ${interests.joinToString(", ")}
            
            Bu profil ile benim aramdaki uyumu analiz et ve 1 cümlelik çok kısa, vurucu bir özet yaz.
            Özet, "X ve Y konularında %Z uyumlusunuz" formatında olsun.
        """.trimIndent()

        return callGemini(prompt)
    }

    suspend fun generateIcebreaker(interests: List<String>): String {
        val prompt = """
            Bir flört uygulamasında yeni eşleştiğim biriyle sohbeti başlatmak için eğlenceli, yaratıcı ve kısa bir "buz kırıcı" mesaj yaz.
            Karşı tarafın ilgi alanları: ${interests.joinToString(", ")}
            
            Sadece mesajı yaz. Tırnak işareti kullanma.
        """.trimIndent()

        return callGemini(prompt)
    }

    suspend fun generateSmartReply(lastMessage: String): String {
        val prompt = """
            Flört uygulamasındaki bir sohbette karşı taraftan gelen son mesaj şu:
            "$lastMessage"
            
            Bu mesaja verilebilecek flörtöz, esprili veya ilgili tek bir cevap önerisi yaz.
            Sadece cevabı yaz.
        """.trimIndent()

        return callGemini(prompt)
    }

    suspend fun generateChatSuggestions(tone: String): List<String> {
        val prompt = """
            Bir flört uygulamasında karşı tarafa gönderilebilecek 3 adet mesaj önerisi yaz.
            Ton: $tone
            
            Sadece mesajları listele. Her satıra bir mesaj gelecek şekilde. Başka bir şey yazma.
        """.trimIndent()

        val response = callGemini(prompt)
        return response.split("\n").filter { it.isNotBlank() }.map { it.trim().removePrefix("- ").removePrefix("1. ").removePrefix("2. ").removePrefix("3. ") }
    }

    private suspend fun callGemini(prompt: String): String {
        val cleanKey = API_KEY.trim()
        if (cleanKey == "YOUR_GEMINI_API_KEY") return "API Key eksik."

        try {
            val response = client.post("$BASE_URL?key=$cleanKey") {
                contentType(ContentType.Application.Json)
                setBody(GeminiRequest(
                    contents = listOf(
                        Content(parts = listOf(Part(text = prompt)))
                    )
                ))
            }

            if (response.status.isSuccess()) {
                val responseBody: GeminiResponse = response.body()
                return responseBody.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text 
                    ?: "AI yanıt veremedi (Boş yanıt)."
            } else {
                val errorBody = response.bodyAsText()
                return "API Hatası (${response.status.value}): $errorBody"
            }
        } catch (e: Exception) {
            e.printStackTrace()
            return "Bağlantı hatası: ${e.message}"
        }
    }
}