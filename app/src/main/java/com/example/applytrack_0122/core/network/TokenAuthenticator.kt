package com.example.applytrack_0122.core.network

import com.example.applytrack_0122.core.session.SessionStore
import com.example.applytrack_0122.core.session.UserRole
import com.example.applytrack_0122.data.remote.AuthApiService
import com.example.applytrack_0122.data.remote.dto.RefreshRequest
import okhttp3.Authenticator
import okhttp3.Request
import okhttp3.Response
import okhttp3.Route

class TokenAuthenticator(
    private val sessionStore: SessionStore,
    private val refreshApiProvider: () -> AuthApiService,
    private val onSessionExpired: () -> Unit = {}
) : Authenticator {

    override fun authenticate(route: Route?, response: Response): Request? {
        val path = response.request.url.encodedPath
        if (path.endsWith("/login") || path.endsWith("/register") || path.endsWith("/refresh")) {
            return null
        }

        if (responseCount(response) >= MAX_RETRY_COUNT) {
            sessionStore.clearSession()
            onSessionExpired()
            return null
        }

        synchronized(this) {
            val currentAccessToken = sessionStore.getAccessToken()
            val requestAuthHeader = response.request.header("Authorization")

            // If another thread already refreshed the token, retry immediately with the new token
            if (!currentAccessToken.isNullOrBlank() && requestAuthHeader != "Bearer $currentAccessToken") {
                return response.request.newBuilder()
                    .header("Authorization", "Bearer $currentAccessToken")
                    .build()
            }

            val refreshToken = sessionStore.getRefreshToken()
            if (refreshToken.isNullOrBlank()) {
                sessionStore.clearSession()
                onSessionExpired()
                return null
            }

            return try {
                val refreshResponse = refreshApiProvider()
                    .refreshSync(RefreshRequest(refreshToken))
                    .execute()

                val body = refreshResponse.body()
                val role = UserRole.fromApiValue(body?.user?.role)

                if (refreshResponse.isSuccessful && body != null && role != null) {
                    sessionStore.saveSession(
                        accessToken = body.accessToken,
                        refreshToken = body.refreshToken,
                        role = role,
                        userId = body.user.id,
                        userName = body.user.name,
                        userEmail = body.user.email
                    )
                    response.request.newBuilder()
                        .header("Authorization", "Bearer ${body.accessToken}")
                        .build()
                } else {
                    sessionStore.clearSession()
                    onSessionExpired()
                    null
                }
            } catch (_: Exception) {
                sessionStore.clearSession()
                onSessionExpired()
                null
            }
        }
    }

    private fun responseCount(response: Response): Int {
        var count = 1
        var prior = response.priorResponse
        while (prior != null) {
            count++
            prior = prior.priorResponse
        }
        return count
    }

    companion object {
        private const val MAX_RETRY_COUNT = 2
    }
}
