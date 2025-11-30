package com.nova.app.data

import android.content.Context
import android.content.SharedPreferences

object PreferenceManager {
    private const val PREF_NAME = "nova_prefs"
    private const val KEY_NAME = "key_name"
    private const val KEY_AGE = "key_age"
    private const val KEY_BIO = "key_bio"
    private const val KEY_IS_VERIFIED = "key_is_verified"
    private const val KEY_IS_PREMIUM = "key_is_premium"
    private const val KEY_VALUES = "key_values"

    private fun getPrefs(context: Context): SharedPreferences {
        return context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
    }

    fun saveCurrentUser(context: Context) {
        val editor = getPrefs(context).edit()
        editor.putString(KEY_NAME, CurrentUser.name)
        editor.putInt(KEY_AGE, CurrentUser.age)
        editor.putString(KEY_BIO, CurrentUser.bio)
        editor.putBoolean(KEY_IS_VERIFIED, CurrentUser.isVerified)
        editor.putBoolean(KEY_IS_PREMIUM, CurrentUser.isPremium)
        editor.putStringSet(KEY_VALUES, CurrentUser.values.toSet())
        editor.apply()
    }

    fun loadCurrentUser(context: Context) {
        val prefs = getPrefs(context)
        CurrentUser.name = prefs.getString(KEY_NAME, "Misafir") ?: "Misafir"
        CurrentUser.age = prefs.getInt(KEY_AGE, 24)
        CurrentUser.bio = prefs.getString(KEY_BIO, "Henüz bir biyografi yazılmadı.") ?: ""
        CurrentUser.isVerified = prefs.getBoolean(KEY_IS_VERIFIED, false)
        CurrentUser.isPremium = prefs.getBoolean(KEY_IS_PREMIUM, false)
        
        val savedValues = prefs.getStringSet(KEY_VALUES, emptySet()) ?: emptySet()
        CurrentUser.values = savedValues.toList()
    }
    private const val KEY_HAS_SEEN_ONBOARDING = "key_has_seen_onboarding"

    fun setHasSeenOnboarding(context: Context, hasSeen: Boolean) {
        getPrefs(context).edit().putBoolean(KEY_HAS_SEEN_ONBOARDING, hasSeen).apply()
    }

    fun hasSeenOnboarding(context: Context): Boolean {
        return getPrefs(context).getBoolean(KEY_HAS_SEEN_ONBOARDING, false)
    }

    fun saveQuizAnswer(context: Context, questionId: String, answer: String) {
        getPrefs(context).edit().putString("quiz_$questionId", answer).apply()
    }
}
