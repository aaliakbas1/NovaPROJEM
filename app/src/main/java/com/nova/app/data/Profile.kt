package com.nova.app.data

import kotlinx.serialization.Serializable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

@Serializable
data class Profile(
    val id: String,
    val name: String,
    val age: Int,
    val bio: String,
    val jobTitle: String? = null,
    val matchPercentage: Int,
    val commonValues: List<String>,
    val imageUrl: String? = null,
    val voiceIntroUrl: String? = null,
    val videoUrl: String? = null,
    val gender: String? = null,
    val birthDate: String? = null,
    // Niche Fields
    val zodiac_sign: String? = null,
    val sleep_chronotype: String? = null, // "Early Bird", "Night Owl"
    val love_language: String? = null,
    val communication_style: String? = null,
    // Location
    val latitude: Double? = null,
    val longitude: Double? = null
)

// Mock Data
val mockProfiles = listOf(
    Profile("1", "Ayşe", 24, "Sanat ve kahve tutkunu. 🎨☕", "Grafik Tasarımcı", 94, listOf("Sanat", "Doğa", "Sakinlik"), voiceIntroUrl = "dummy_voice"),
    Profile("2", "Mehmet", 27, "Girişimci, teknoloji meraklısı. 🚀", "Yazılım Geliştirici", 88, listOf("Kariyer", "Teknoloji", "Gelişim")),
    Profile("3", "Zeynep", 25, "Kitaplar ve kediler. 📚🐈", "Editör", 91, listOf("Edebiyat", "Hayvanlar", "Huzur"), videoUrl = "dummy_video"),
    Profile("4", "Can", 26, "Müzik ruhun gıdasıdır. 🎸", "Müzisyen", 85, listOf("Müzik", "Eğlence", "Arkadaşlık"), voiceIntroUrl = "dummy_voice"),
    Profile("5", "Elif", 23, "Dünyayı gezmek istiyorum. ✈️", "Öğrenci", 82, listOf("Seyahat", "Macera", "Özgürlük"))
)

object CurrentUser {
    var name by mutableStateOf("Burak")
    var age by mutableStateOf(27)
    var bio by mutableStateOf("Gezmeyi, fotoğraf çekmeyi ve yeni yerler keşfetmeyi severim. 📸✈️\nKapadokya favorim!")
    var values by mutableStateOf(listOf("Seyahat", "Fotoğrafçılık", "Kamp", "Müzik", "Kahve"))
    var isVerified by mutableStateOf(true)
    var isPremium by mutableStateOf(false)
    var isAiSubscriber by mutableStateOf(false)
    var imageUrl by mutableStateOf<String?>(null)
    var location by mutableStateOf("İstanbul")
    var height by mutableStateOf("")
    var education by mutableStateOf("")
    var jobTitle by mutableStateOf("")
    var zodiac by mutableStateOf("")
    var createdAt by mutableStateOf(java.time.LocalDate.now()) // Default to today for new users
}
