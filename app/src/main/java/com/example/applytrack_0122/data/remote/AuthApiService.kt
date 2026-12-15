package com.example.applytrack_0122.data.remote

import com.example.applytrack_0122.data.remote.dto.AuthTokenResponse
import com.example.applytrack_0122.data.remote.dto.LoginRequest
import com.example.applytrack_0122.data.remote.dto.LogoutRequest
import com.example.applytrack_0122.data.remote.dto.MessageResponse
import com.example.applytrack_0122.data.remote.dto.RefreshRequest
import com.example.applytrack_0122.data.remote.dto.RegisterRequest
import com.example.applytrack_0122.data.remote.dto.RegisterResponse
import retrofit2.Call
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST

interface AuthApiService {

    @POST("register")
    suspend fun register(@Body request: RegisterRequest): Response<RegisterResponse>

    @POST("login")
    suspend fun login(@Body request: LoginRequest): Response<AuthTokenResponse>

    @POST("refresh")
    fun refreshSync(@Body request: RefreshRequest): Call<AuthTokenResponse>

    @POST("logout")
    suspend fun logout(@Body request: LogoutRequest): Response<MessageResponse>
}
