package com.example.railwayapp.data.remote.api

import com.example.railwayapp.data.model.auth.LoginRequest
import com.example.railwayapp.data.model.auth.LoginResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST

interface AuthApi {
    @POST("api/auth/login")
    suspend fun login(@Body request: LoginRequest): Response<LoginResponse>
}