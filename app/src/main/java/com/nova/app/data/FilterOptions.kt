package com.nova.app.data

data class FilterOptions(
    // Basic
    val ageRange: ClosedFloatingPointRange<Float> = 18f..50f,
    val maxDistance: Float = 50f, // km
    val genderPreference: String = "All", // Male, Female, All
    val isAiEnabled: Boolean = true, // New field

    // Lifestyle
    val smoking: String? = null, // Yes, No, Socially
    val drinking: String? = null,
    val workout: String? = null, // Often, Sometimes, Never

    // Niche / Vibe
    val zodiacSign: List<String> = emptyList(),
    val sleepChronotype: String? = null, // "Early Bird", "Night Owl"
    val loveLanguage: String? = null, // "Words", "Touch", "Gifts", etc.
    val communicationStyle: String? = null // "Texter", "Caller", "Face2Face"
)
