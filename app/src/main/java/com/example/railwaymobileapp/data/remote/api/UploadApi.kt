package com.example.railwaymobileapp.data.remote.api

import com.example.railwaymobileapp.data.model.maintenance.AttachmentDto
import com.example.railwaymobileapp.data.model.maintenance.UploadedAttachmentDto
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.Part
import retrofit2.http.Path

interface UploadApi {

    // 1. Распознавание номера по фото (OCR)
    @Multipart
    @POST("api/uploads/detect-number")
    suspend fun uploadImage(
        @Part image: MultipartBody.Part
    ): Response<UploadResponse>

    // 2. Загрузка вложения для заявки или записи обслуживания
    @Multipart
    @POST("api/uploads")
    suspend fun uploadAttachment(
        @Part file: MultipartBody.Part,
        @Part("entityType") entityType: RequestBody,
        @Part("entityId") entityId: RequestBody
    ): Response<UploadedAttachmentDto>

    // 3. Получение списка вложений по сущности
    @GET("api/uploads/{entityType}/{entityId}")
    suspend fun getAttachments(
        @Path("entityType") entityType: String,
        @Path("entityId") entityId: Int
    ): Response<List<AttachmentDto>>
}

// Класс ответа для OCR (если у вас он лежит в другом месте,
// то импорт для него тоже нужно добавить)
data class UploadResponse(
    val number: String?
)