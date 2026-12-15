package com.example.applytrack_0122.core.session

import android.content.Context
import android.content.SharedPreferences

enum class UserRole {
    STUDENT,
    RECRUITER;

    companion object {
        fun fromApiValue(value: String?): UserRole? =
            entries.firstOrNull { it.name.equals(value, ignoreCase = true) }
    }
}

class TokenManager(context: Context) {

    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun saveSession(accessToken: String, refreshToken: String, role: UserRole) {
        prefs.edit()
            .putString(KEY_ACCESS_TOKEN, accessToken)
            .putString(KEY_REFRESH_TOKEN, refreshToken)
            .putString(KEY_USER_ROLE, role.name)
            .apply()
    }

    fun getAccessToken(): String? = prefs.getString(KEY_ACCESS_TOKEN, null)

    fun getRefreshToken(): String? = prefs.getString(KEY_REFRESH_TOKEN, null)

    fun getUserRole(): UserRole? = UserRole.fromApiValue(prefs.getString(KEY_USER_ROLE, null))

    fun isLoggedIn(): Boolean = !getAccessToken().isNullOrBlank() && getUserRole() != null

    fun clearSession() {
        prefs.edit().clear().apply()
    }

    companion object {
        private const val PREFS_NAME = "applytrack_session"
        private const val KEY_ACCESS_TOKEN = "access_token"
        private const val KEY_REFRESH_TOKEN = "refresh_token"
        private const val KEY_USER_ROLE = "user_role"
    }
}
