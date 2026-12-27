package com.example.applytrack_0122.core.di

import android.content.Context
import com.example.applytrack_0122.core.network.ApiClient
import com.example.applytrack_0122.core.session.SessionStore
import com.example.applytrack_0122.core.session.TokenManager
import com.example.applytrack_0122.data.local.LocalPdfStorage
import com.example.applytrack_0122.data.remote.ApplyTrackApiService
import com.example.applytrack_0122.data.remote.AuthApiService
import com.example.applytrack_0122.data.repository.ApplyTrackRepository
import com.example.applytrack_0122.data.repository.AuthRepository
import com.example.applytrack_0122.data.repository.AuthRepositoryImpl
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow

class AppContainer(context: Context) {

    private val appContext = context.applicationContext

    private val _sessionExpiredEvents = MutableSharedFlow<Unit>(extraBufferCapacity = 1)
    val sessionExpiredEvents: SharedFlow<Unit> = _sessionExpiredEvents.asSharedFlow()

    val sessionStore: SessionStore = TokenManager(appContext)

    private val retrofit = ApiClient.createAuthenticatedRetrofit(
        sessionStore = sessionStore,
        onSessionExpired = { _sessionExpiredEvents.tryEmit(Unit) }
    )

    val authApiService: AuthApiService = retrofit.create(AuthApiService::class.java)
    val apiService: ApplyTrackApiService = retrofit.create(ApplyTrackApiService::class.java)
    val localPdfStorage: LocalPdfStorage = LocalPdfStorage(appContext)

    val authRepository: AuthRepository = AuthRepositoryImpl(
        authApi = authApiService,
        sessionStore = sessionStore
    )

    val repository: ApplyTrackRepository = ApplyTrackRepository(
        api = apiService,
        localPdfStorage = localPdfStorage
    )
}
