package com.example.cyberguard.auth

import android.content.Context
import android.content.SharedPreferences

class SessionManager(context: Context) {

    private val prefs: SharedPreferences = context.getSharedPreferences("CyberGuardPrefs", Context.MODE_PRIVATE)

    fun saveSession(username: String, email: String? = null) {
        prefs.edit().apply {
            putBoolean("isLoggedIn", true)
            putString("username", username)
            putString("email", email)
            apply()
        }
    }

    fun isLoggedIn(): Boolean {
        return prefs.getBoolean("isLoggedIn", false)
    }

    fun getUsername(): String? {
        return prefs.getString("username", null)
    }

    fun getEmail(): String? {
        return prefs.getString("email", null)
    }

    fun logout() {
        prefs.edit().clear().apply()
    }
}