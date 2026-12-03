package com.example.railwaymobileapp.data.remote.api

import okhttp3.MultipartBody
import retrofit2.Response
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.Part

data class UploadResponse(
    val number: String? = null // ← именно "number", как в ответе бэкенда
)

interface UploadApi {
    @Multipart
    @POST("api/uploads/detect-number") // ← правильный путь
    suspend fun uploadImage(
        @Part image: MultipartBody.Part
    ): Response<UploadResponse>
}