package com.example.railwaymobileapp.data.remote.api

import com.example.railwaymobileapp.data.model.transport.LocomotiveDto
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Path

interface LocomotiveApi {
    @GET("api/locomotives")
    suspend fun getLocomotives(): Response<List<LocomotiveDto>>

    @GET("api/locomotives/{id}")
    suspend fun getLocomotive(@Path("id") id: String): Response<LocomotiveDto>
}