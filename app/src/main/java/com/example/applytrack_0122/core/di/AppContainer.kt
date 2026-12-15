package com.example.applytrack_0122.core.di

import android.content.Context
import com.example.applytrack_0122.core.network.ApiClient
import com.example.applytrack_0122.core.session.SessionStore
import com.example.applytrack_0122.core.session.TokenManager
import com.example.applytrack_0122.data.remote.AuthApiService
import com.example.applytrack_0122.data.repository.AuthRepository
import com.example.applytrack_0122.data.repository.AuthRepositoryImpl
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow

class AppContainer(context: Context) {

    private val _sessionExpiredEvents = MutableSharedFlow<Unit>(extraBufferCapacity = 1)
    val sessionExpiredEvents: SharedFlow<Unit> = _sessionExpiredEvents.asSharedFlow()

    val sessionStore: SessionStore = TokenManager(context.applicationContext)

    private val retrofit = ApiClient.createAuthenticatedRetrofit(
        sessionStore = sessionStore,
        onSessionExpired = { _sessionExpiredEvents.tryEmit(Unit) }
    )

    val authApiService: AuthApiService = retrofit.create(AuthApiService::class.java)

    val authRepository: AuthRepository = AuthRepositoryImpl(
        authApi = authApiService,
        sessionStore = sessionStore
    )
}
