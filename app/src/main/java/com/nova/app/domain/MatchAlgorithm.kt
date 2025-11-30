package com.nova.app.domain

import java.time.LocalDate
import java.time.temporal.ChronoUnit
import com.nova.app.data.CurrentUser

object MatchAlgorithm {

    // Simulating user registration date (For demo purposes, assume registered today)
    private val registrationDate = LocalDate.now()

    fun getDailySwipeLimit(): Int {
        if (CurrentUser.isPremium) {
            return Int.MAX_VALUE
        }
        
        val daysSinceRegistration = ChronoUnit.DAYS.between(CurrentUser.createdAt, LocalDate.now())
        
        // New Logic: First 7 days -> 50 limit, then -> 15 limit
        return if (daysSinceRegistration <= 7) {
            50
        } else {
            15
        }
    }

    fun shouldExpandSearchRadius(activeUserCount: Int): Boolean {
        // Anti-Ghost Town Logic
        // If fewer than 10 active users found, expand radius
        return activeUserCount < 10
    }
}
