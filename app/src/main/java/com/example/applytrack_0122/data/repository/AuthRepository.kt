package com.example.applytrack_0122.data.repository

import com.example.applytrack_0122.core.network.ApiErrorParser
import com.example.applytrack_0122.core.session.SessionSnapshot
import com.example.applytrack_0122.core.session.SessionStore
import com.example.applytrack_0122.core.session.UserRole
import com.example.applytrack_0122.data.remote.AuthApiService
import com.example.applytrack_0122.data.remote.dto.LoginRequest
import com.example.applytrack_0122.data.remote.dto.LogoutRequest
import com.example.applytrack_0122.data.remote.dto.RegisterRequest
import kotlinx.coroutines.withTimeoutOrNull

sealed interface AuthResult<out T> {
    data class Success<T>(val data: T) : AuthResult<T>
    data class Error(
        val message: String,
        val fieldErrors: Map<String, String> = emptyMap()
    ) : AuthResult<Nothing>
}

interface AuthRepository {
    suspend fun register(
        name: String,
        email: String,
        password: String,
        passwordConfirmation: String,
        phone: String? = null
    ): AuthResult<String>

    suspend fun login(email: String, password: String): AuthResult<SessionSnapshot>

    suspend fun logout(): AuthResult<String>

    fun getCurrentSession(): SessionSnapshot?

    fun getLastLoginEmail(): String? = null
}

class AuthRepositoryImpl(
    private val authApi: AuthApiService,
    private val sessionStore: SessionStore
) : AuthRepository {

    override suspend fun register(
        name: String,
        email: String,
        password: String,
        passwordConfirmation: String,
        phone: String?
    ): AuthResult<String> {
        return try {
            val response = authApi.register(
                RegisterRequest(
                    name = name.trim(),
                    email = email.trim(),
                    password = password,
                    passwordConfirmation = passwordConfirmation,
                    phone = phone?.trim()?.takeIf { it.isNotBlank() }
                )
            )
            if (response.isSuccessful) {
                val msg = response.body()?.message ?: "Registrasi akun Student berhasil."
                AuthResult.Success(msg)
            } else {
                val parsed = ApiErrorParser.parseErrorBody(
                    rawBody = response.errorBody()?.string(),
                    fallbackMessage = "Registrasi gagal. Periksa kembali data yang diisi."
                )
                AuthResult.Error(parsed.message, parsed.fieldErrors)
            }
        } catch (t: Throwable) {
            val parsed = ApiErrorParser.fromThrowable(t)
            AuthResult.Error(parsed.message)
        }
    }

    override suspend fun login(email: String, password: String): AuthResult<SessionSnapshot> {
        return try {
            val response = authApi.login(
                LoginRequest(
                    email = email.trim(),
                    password = password
                )
            )
            val body = response.body()
            if (response.isSuccessful && body != null) {
                val role = UserRole.fromApiValue(body.user.role)
                    ?: return AuthResult.Error("Peran pengguna tidak dikenali oleh aplikasi.")

                sessionStore.saveSession(
                    accessToken = body.accessToken,
                    refreshToken = body.refreshToken,
                    role = role,
                    userId = body.user.id,
                    userName = body.user.name,
                    userEmail = body.user.email
                )

                AuthResult.Success(
                    SessionSnapshot(
                        userId = body.user.id,
                        name = body.user.name,
                        email = body.user.email,
                        role = role
                    )
                )
            } else {
                val parsed = ApiErrorParser.parseErrorBody(
                    rawBody = response.errorBody()?.string(),
                    fallbackMessage = "Email atau kata sandi salah."
                )
                AuthResult.Error(parsed.message, parsed.fieldErrors)
            }
        } catch (t: Throwable) {
            val parsed = ApiErrorParser.fromThrowable(t)
            AuthResult.Error(parsed.message)
        }
    }

    override suspend fun logout(): AuthResult<String> {
        val refreshToken = sessionStore.getRefreshToken()
        return try {
            val response = withTimeoutOrNull(4_000L) {
                authApi.logout(LogoutRequest(refreshToken = refreshToken))
            }
            val msg = response?.body()?.message ?: "Logout berhasil."
            AuthResult.Success(msg)
        } catch (_: Throwable) {
            // Even when network is unavailable, local session is cleared safely
            AuthResult.Success("Sesi lokal berhasil dihapus.")
        } finally {
            sessionStore.clearSession()
        }
    }

    override fun getCurrentSession(): SessionSnapshot? = sessionStore.getSessionSnapshot()

    override fun getLastLoginEmail(): String? = sessionStore.getLastLoginEmail()
}
