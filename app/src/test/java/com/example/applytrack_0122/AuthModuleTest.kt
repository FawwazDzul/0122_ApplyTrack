package com.example.applytrack_0122

import com.example.applytrack_0122.core.network.ApiErrorParser
import com.example.applytrack_0122.core.session.SessionSnapshot
import com.example.applytrack_0122.core.session.SessionStore
import com.example.applytrack_0122.core.session.UserRole
import com.example.applytrack_0122.data.remote.AuthApiService
import com.example.applytrack_0122.data.remote.dto.AuthTokenResponse
import com.example.applytrack_0122.data.remote.dto.AuthUserDto
import com.example.applytrack_0122.data.remote.dto.LoginRequest
import com.example.applytrack_0122.data.remote.dto.LogoutRequest
import com.example.applytrack_0122.data.remote.dto.MessageResponse
import com.example.applytrack_0122.data.remote.dto.RefreshRequest
import com.example.applytrack_0122.data.remote.dto.RegisterRequest
import com.example.applytrack_0122.data.remote.dto.RegisterResponse
import com.example.applytrack_0122.data.repository.AuthRepositoryImpl
import com.example.applytrack_0122.data.repository.AuthResult
import com.example.applytrack_0122.ui.auth.AuthFormValidator
import kotlinx.coroutines.runBlocking
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import retrofit2.Call
import retrofit2.Response

class AuthModuleTest {

    private class InMemorySessionStore : SessionStore {
        private var accessToken: String? = null
        private var refreshToken: String? = null
        private var snapshot: SessionSnapshot? = null

        override fun saveSession(
            accessToken: String,
            refreshToken: String,
            role: UserRole,
            userId: Long,
            userName: String,
            userEmail: String
        ) {
            this.accessToken = accessToken
            this.refreshToken = refreshToken
            this.snapshot = SessionSnapshot(userId, userName, userEmail, role)
        }

        override fun getAccessToken(): String? = accessToken
        override fun getRefreshToken(): String? = refreshToken
        override fun getUserRole(): UserRole? = snapshot?.role
        override fun getSessionSnapshot(): SessionSnapshot? = snapshot
        override fun isLoggedIn(): Boolean = !accessToken.isNullOrBlank() && snapshot != null
        override fun clearSession() {
            accessToken = null
            refreshToken = null
            snapshot = null
        }
    }

    private class FakeAuthApi(
        private val onLogin: (LoginRequest) -> Response<AuthTokenResponse> = {
            Response.success(
                AuthTokenResponse(
                    message = "Login berhasil.",
                    accessToken = "access-jwt-token",
                    refreshToken = "refresh-jwt-token",
                    tokenType = "bearer",
                    expiresIn = 1800,
                    user = AuthUserDto(1L, "Fawwaz", it.email, "STUDENT")
                )
            )
        },
        private val onRegister: (RegisterRequest) -> Response<RegisterResponse> = {
            Response.success(
                201,
                RegisterResponse(
                    message = "Registrasi akun Student berhasil.",
                    user = AuthUserDto(2L, it.name, it.email, "STUDENT")
                )
            )
        }
    ) : AuthApiService {
        var lastLogoutRefreshToken: String? = null

        override suspend fun register(request: RegisterRequest): Response<RegisterResponse> = onRegister(request)
        override suspend fun login(request: LoginRequest): Response<AuthTokenResponse> = onLogin(request)
        override fun refreshSync(request: RefreshRequest): Call<AuthTokenResponse> {
            throw UnsupportedOperationException("Not used in repository unit test")
        }
        override suspend fun logout(request: LogoutRequest): Response<MessageResponse> {
            lastLogoutRefreshToken = request.refreshToken
            return Response.success(MessageResponse("Logout berhasil."))
        }
    }

    @Test
    fun validatorRejectsInvalidRegisterAndLoginInputs() {
        val badLogin = AuthFormValidator.validateLogin("bukan-email", "")
        assertFalse(badLogin.isValid)
        assertTrue(badLogin.emailError != null)
        assertTrue(badLogin.passwordError != null)

        val badRegister = AuthFormValidator.validateRegister("Ab", "test@umy.ac.id", "1234", "5678")
        assertFalse(badRegister.isValid)
        assertTrue(badRegister.nameError != null)
        assertNull(badRegister.emailError)
        assertTrue(badRegister.passwordError != null)
        assertTrue(badRegister.confirmError != null)

        val goodRegister = AuthFormValidator.validateRegister("Muhammad Fawwaz", "fawwaz@umy.ac.id", "password123", "password123")
        assertTrue(goodRegister.isValid)
    }

    @Test
    fun apiErrorParserExtractsLaravelValidationErrors() {
        val raw = """{"message":"The email has already been taken.","errors":{"email":["Email sudah terdaftar."]}}"""
        val parsed = ApiErrorParser.parseErrorBody(raw, "Fallback")
        assertEquals("Email sudah terdaftar.", parsed.message)
        assertEquals("Email sudah terdaftar.", parsed.fieldErrors["email"])
    }

    @Test
    fun repositoryLoginPersistsSessionAndLogoutRevokesAndClears() = runBlocking {
        val store = InMemorySessionStore()
        val api = FakeAuthApi()
        val repo = AuthRepositoryImpl(api, store)

        val loginResult = repo.login("student@applytrack.test", "password123")
        assertTrue(loginResult is AuthResult.Success)
        assertTrue(store.isLoggedIn())
        assertEquals("access-jwt-token", store.getAccessToken())
        assertEquals("refresh-jwt-token", store.getRefreshToken())
        assertEquals(UserRole.STUDENT, store.getUserRole())

        val logoutResult = repo.logout()
        assertTrue(logoutResult is AuthResult.Success)
        assertEquals("refresh-jwt-token", api.lastLogoutRefreshToken)
        assertFalse(store.isLoggedIn())
        assertNull(store.getAccessToken())
    }

    @Test
    fun repositoryHandles401LoginFailureWithoutSavingSession() = runBlocking {
        val store = InMemorySessionStore()
        val api = FakeAuthApi(
            onLogin = {
                Response.error(
                    401,
                    """{"message":"Email atau kata sandi salah."}""".toResponseBody("application/json".toMediaType())
                )
            }
        )
        val repo = AuthRepositoryImpl(api, store)

        val result = repo.login("wrong@applytrack.test", "badpass")
        assertTrue(result is AuthResult.Error)
        assertEquals("Email atau kata sandi salah.", (result as AuthResult.Error).message)
        assertFalse(store.isLoggedIn())
    }
}
