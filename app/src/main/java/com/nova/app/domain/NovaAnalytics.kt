package com.nova.app.domain

import android.util.Log

object NovaAnalytics {
    private const val TAG = "NovaAnalytics"

    fun logEvent(eventName: String, params: Map<String, Any> = emptyMap()) {
        val paramString = params.entries.joinToString(", ") { "${it.key}=${it.value}" }
        Log.d(TAG, "EVENT: $eventName { $paramString }")
    }
}
