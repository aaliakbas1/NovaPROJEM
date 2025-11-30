package com.nova.app.domain

import java.time.LocalDateTime
import java.time.temporal.ChronoUnit

object RetentionManager {
    private var lastLoginTime: LocalDateTime = LocalDateTime.now()

    fun updateLastLogin() {
        lastLoginTime = LocalDateTime.now()
    }

    fun shouldSendInactivityNotification(): Boolean {
        val hoursSinceLogin = ChronoUnit.HOURS.between(lastLoginTime, LocalDateTime.now())
        // Simulate: If 24 hours passed (in reality we might test with seconds for demo)
        return hoursSinceLogin >= 24
    }
    
    // For simulation purposes
    fun simulateTimePassing() {
        lastLoginTime = lastLoginTime.minusDays(2)
    }
}
