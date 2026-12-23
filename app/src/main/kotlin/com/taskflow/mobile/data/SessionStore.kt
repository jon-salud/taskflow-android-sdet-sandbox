package com.taskflow.mobile.data

import android.content.Context

class SessionStore(context: Context) {
    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    var sessionId: String
        get() = prefs.getString(KEY_SESSION_ID, DEFAULT_SESSION_ID).orEmpty().ifBlank { DEFAULT_SESSION_ID }
        set(value) {
            prefs.edit().putString(KEY_SESSION_ID, value.ifBlank { DEFAULT_SESSION_ID }).apply()
        }

    var currentRole: String?
        get() = prefs.getString(KEY_ROLE, null)
        set(value) {
            prefs.edit().putString(KEY_ROLE, value).apply()
        }

    fun clearAll() {
        prefs.edit().clear().commit()
    }

    companion object {
        private const val PREFS_NAME = "taskflow_prefs"
        private const val KEY_SESSION_ID = "session_id"
        private const val KEY_ROLE = "current_role"
        const val DEFAULT_SESSION_ID = "mobile-local-demo"
    }
}
