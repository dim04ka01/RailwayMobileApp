package com.example.railwaymobileapp.data.remote.api

import com.example.railwaymobileapp.data.model.transport.WagonDto
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Path

interface WagonApi {
    @GET("api/wagons")
    suspend fun getWagons(): Response<List<WagonDto>>

    @GET("api/wagons/{id}")
    suspend fun getWagon(@Path("id") id: String): Response<WagonDto>
}