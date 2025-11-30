package com.nova.app.data.auth

import kotlinx.coroutines.flow.Flow

interface AuthRepository {
    val currentUser: Flow<String?> // Returns user ID or null
    suspend fun signIn(email: String, pass: String): Result<Unit>
    suspend fun signUp(email: String, pass: String): Result<Unit>
    suspend fun signOut()
}
