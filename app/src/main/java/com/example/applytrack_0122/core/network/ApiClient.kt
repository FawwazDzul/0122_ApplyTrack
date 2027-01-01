package com.example.applytrack_0122.core.network

import com.example.applytrack_0122.BuildConfig
import com.example.applytrack_0122.core.session.SessionStore
import com.example.applytrack_0122.data.remote.AuthApiService
import okhttp3.Authenticator
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object ApiClient {

    private const val TIMEOUT_SECONDS = 30L

    fun createRetrofit(
        accessTokenProvider: () -> String? = { null },
        authenticator: Authenticator? = null,
        baseUrl: String = BuildConfig.API_BASE_URL
    ): Retrofit {
        val loggingInterceptor = HttpLoggingInterceptor().apply {
            level = if (BuildConfig.DEBUG) {
                HttpLoggingInterceptor.Level.BASIC
            } else {
                HttpLoggingInterceptor.Level.NONE
            }
        }

        val okHttpBuilder = OkHttpClient.Builder()
            .addInterceptor(AuthInterceptor(accessTokenProvider))
            .addInterceptor(loggingInterceptor)
            .connectTimeout(TIMEOUT_SECONDS, TimeUnit.SECONDS)
            .readTimeout(TIMEOUT_SECONDS, TimeUnit.SECONDS)
            .writeTimeout(TIMEOUT_SECONDS, TimeUnit.SECONDS)

        if (authenticator != null) {
            okHttpBuilder.authenticator(authenticator)
        }

        return Retrofit.Builder()
            .baseUrl(baseUrl)
            .client(okHttpBuilder.build())
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    fun createAuthenticatedRetrofit(
        sessionStore: SessionStore,
        onSessionExpired: () -> Unit = {},
        baseUrl: String = BuildConfig.API_BASE_URL
    ): Retrofit {
        val refreshRetrofit by lazy {
            createRetrofit(
                accessTokenProvider = { null },
                authenticator = null,
                baseUrl = baseUrl
            )
        }

        val authenticator = TokenAuthenticator(
            sessionStore = sessionStore,
            refreshApiProvider = { refreshRetrofit.create(AuthApiService::class.java) },
            onSessionExpired = onSessionExpired
        )

        return createRetrofit(
            accessTokenProvider = { sessionStore.getAccessToken() },
            authenticator = authenticator,
            baseUrl = baseUrl
        )
    }
}
