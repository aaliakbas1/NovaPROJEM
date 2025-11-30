package com.nova.app.data.auth

import com.nova.app.data.SupabaseClient
import io.github.jan.supabase.gotrue.auth
import io.github.jan.supabase.gotrue.providers.builtin.Email
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class SupabaseAuthRepository : AuthRepository {
    private val auth = SupabaseClient.client.auth

    override val currentUser: Flow<String?> = auth.sessionStatus.map { status ->
        when (status) {
            is io.github.jan.supabase.gotrue.SessionStatus.Authenticated -> status.session.user?.id
            else -> null
        }
    }

    override suspend fun signIn(email: String, pass: String): Result<Unit> {
        return try {
            auth.signInWith(Email) {
                this.email = email
                this.password = pass
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun signUp(email: String, pass: String): Result<Unit> {
        return try {
            auth.signUpWith(Email) {
                this.email = email
                this.password = pass
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun signOut() {
        auth.signOut()
    }

    suspend fun resetPassword(email: String): Result<Unit> {
        return try {
            auth.resetPasswordForEmail(email)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
