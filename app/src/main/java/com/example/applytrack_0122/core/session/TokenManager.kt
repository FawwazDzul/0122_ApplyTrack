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

data class SessionSnapshot(
    val userId: Long,
    val name: String,
    val email: String,
    val role: UserRole
)

interface SessionStore {
    fun saveSession(
        accessToken: String,
        refreshToken: String,
        role: UserRole,
        userId: Long = 0L,
        userName: String = "",
        userEmail: String = ""
    )

    fun getAccessToken(): String?
    fun getRefreshToken(): String?
    fun getUserRole(): UserRole?
    fun getSessionSnapshot(): SessionSnapshot?
    fun isLoggedIn(): Boolean
    fun clearSession()
}

class TokenManager(context: Context) : SessionStore {

    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    override fun saveSession(
        accessToken: String,
        refreshToken: String,
        role: UserRole,
        userId: Long,
        userName: String,
        userEmail: String
    ) {
        prefs.edit()
            .putString(KEY_ACCESS_TOKEN, accessToken)
            .putString(KEY_REFRESH_TOKEN, refreshToken)
            .putString(KEY_USER_ROLE, role.name)
            .putLong(KEY_USER_ID, userId)
            .putString(KEY_USER_NAME, userName)
            .putString(KEY_USER_EMAIL, userEmail)
            .apply()
    }

    override fun getAccessToken(): String? = prefs.getString(KEY_ACCESS_TOKEN, null)

    override fun getRefreshToken(): String? = prefs.getString(KEY_REFRESH_TOKEN, null)

    override fun getUserRole(): UserRole? = UserRole.fromApiValue(prefs.getString(KEY_USER_ROLE, null))

    override fun getSessionSnapshot(): SessionSnapshot? {
        val role = getUserRole() ?: return null
        if (getAccessToken().isNullOrBlank()) return null
        return SessionSnapshot(
            userId = prefs.getLong(KEY_USER_ID, 0L),
            name = prefs.getString(KEY_USER_NAME, "").orEmpty(),
            email = prefs.getString(KEY_USER_EMAIL, "").orEmpty(),
            role = role
        )
    }

    override fun isLoggedIn(): Boolean = !getAccessToken().isNullOrBlank() && getUserRole() != null

    override fun clearSession() {
        prefs.edit().clear().apply()
    }

    companion object {
        private const val PREFS_NAME = "applytrack_session"
        private const val KEY_ACCESS_TOKEN = "access_token"
        private const val KEY_REFRESH_TOKEN = "refresh_token"
        private const val KEY_USER_ROLE = "user_role"
        private const val KEY_USER_ID = "user_id"
        private const val KEY_USER_NAME = "user_name"
        private const val KEY_USER_EMAIL = "user_email"
    }
}
