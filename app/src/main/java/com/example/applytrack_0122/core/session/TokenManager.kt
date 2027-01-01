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

    // Senior UX Edge Case (#04 @ux.kia): remember last email safely across logout
    fun getLastLoginEmail(): String? = null

    // Accessibility (#08 @dimslv2): user-controlled Reduced Motion preference
    fun isReducedMotionEnabled(): Boolean = false
    fun setReducedMotionEnabled(enabled: Boolean) {}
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
        val editor = prefs.edit()
            .putString(KEY_ACCESS_TOKEN, accessToken)
            .putString(KEY_REFRESH_TOKEN, refreshToken)
            .putString(KEY_USER_ROLE, role.name)
            .putLong(KEY_USER_ID, userId)
            .putString(KEY_USER_NAME, userName)
            .putString(KEY_USER_EMAIL, userEmail)

        if (userEmail.isNotBlank()) {
            editor.putString(KEY_LAST_LOGIN_EMAIL, userEmail.trim())
        }
        editor.apply()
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
        // Clear sensitive tokens/session while preserving non-sensitive UX preferences (last email & reduced motion)
        prefs.edit()
            .remove(KEY_ACCESS_TOKEN)
            .remove(KEY_REFRESH_TOKEN)
            .remove(KEY_USER_ROLE)
            .remove(KEY_USER_ID)
            .remove(KEY_USER_NAME)
            .remove(KEY_USER_EMAIL)
            .apply()
    }

    override fun getLastLoginEmail(): String? =
        prefs.getString(KEY_LAST_LOGIN_EMAIL, null)?.takeIf { it.isNotBlank() }

    override fun isReducedMotionEnabled(): Boolean =
        prefs.getBoolean(KEY_REDUCED_MOTION, false)

    override fun setReducedMotionEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_REDUCED_MOTION, enabled).apply()
    }

    companion object {
        private const val PREFS_NAME = "applytrack_session"
        private const val KEY_ACCESS_TOKEN = "access_token"
        private const val KEY_REFRESH_TOKEN = "refresh_token"
        private const val KEY_USER_ROLE = "user_role"
        private const val KEY_USER_ID = "user_id"
        private const val KEY_USER_NAME = "user_name"
        private const val KEY_USER_EMAIL = "user_email"
        private const val KEY_LAST_LOGIN_EMAIL = "last_login_email"
        private const val KEY_REDUCED_MOTION = "reduced_motion_enabled"
    }
}
