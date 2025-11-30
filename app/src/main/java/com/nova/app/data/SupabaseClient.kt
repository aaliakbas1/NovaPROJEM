package com.nova.app.data

import android.content.Context
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.gotrue.Auth
import io.github.jan.supabase.gotrue.FlowType
import io.github.jan.supabase.postgrest.Postgrest
import io.github.jan.supabase.gotrue.auth
import io.github.jan.supabase.gotrue.SessionManager
import io.github.jan.supabase.gotrue.user.UserSession
import io.github.jan.supabase.realtime.Realtime
import io.github.jan.supabase.realtime.realtime
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.serialization.encodeToString
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.json.Json
import io.github.jan.supabase.serializer.KotlinXSerializer

object SupabaseClient {
    private const val SUPABASE_URL = "https://mmhdxxldxtrakeodlcoe.supabase.co"
    private const val SUPABASE_KEY = "sb_publishable_g2JvPexc-JnSYpepNsZBdw_P9iREoO0"

    // Initialize this in your Application class or MainActivity
    lateinit var client: io.github.jan.supabase.SupabaseClient

    fun initialize(context: Context) {
        client = createSupabaseClient(
            supabaseUrl = SUPABASE_URL,
            supabaseKey = SUPABASE_KEY
        ) {
            defaultSerializer = KotlinXSerializer(Json { 
                ignoreUnknownKeys = true 
                encodeDefaults = true
            })

            install(Auth) {
                flowType = FlowType.PKCE
                scheme = "app"
                host = "supabase.com"
                sessionManager = AndroidSessionManager(context)
            }
            install(Postgrest)
            install(Realtime)
        }
        
        CoroutineScope(Dispatchers.IO).launch {
            try {
                client.realtime.connect()
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
}

class AndroidSessionManager(context: Context) : SessionManager {
    private val prefs = context.getSharedPreferences("supabase_session", Context.MODE_PRIVATE)

    override suspend fun saveSession(session: UserSession) {
        val json = Json.encodeToString(session)
        prefs.edit().putString("session", json).apply()
    }

    override suspend fun loadSession(): UserSession? {
        val json = prefs.getString("session", null) ?: return null
        return try {
            Json.decodeFromString(json)
        } catch (e: Exception) {
            null
        }
    }

    override suspend fun deleteSession() {
        prefs.edit().remove("session").apply()
    }
}
