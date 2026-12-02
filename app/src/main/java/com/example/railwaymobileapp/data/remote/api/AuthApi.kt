package com.example.railwaymobileapp.data.remote.api

import com.example.railwaymobileapp.data.model.auth.LoginRequest
import com.example.railwaymobileapp.data.model.auth.LoginResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST

interface AuthApi {
    @POST("api/auth/login")
    suspend fun login(@Body request: LoginRequest): Response<LoginResponse>
}