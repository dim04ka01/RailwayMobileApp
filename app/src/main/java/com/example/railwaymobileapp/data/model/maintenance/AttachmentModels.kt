package com.example.railwaymobileapp.data.model.maintenance

import com.example.railwaymobileapp.BuildConfig
import com.google.gson.annotations.SerializedName

/** Ответ POST /api/uploads — минимальный набор полей, который возвращает бэкенд. */
data class UploadedAttachmentDto(
    @SerializedName("id")           val id: Int,
    @SerializedName("fileName")     val fileName: String?,
    @SerializedName("originalName") val originalName: String?,
    @SerializedName("filePath")     val filePath: String?
)

/**
 * Локальное состояние одного выбранного фото до отправки записи.
 * Загрузка на сервер происходит в submit() после создания записи,
 * когда уже известен entityId, поэтому здесь достаточно только Uri.
 */
data class AttachedPhoto(
    val localUri: android.net.Uri
)

/** Вложение, полученное с сервера через GET /api/uploads/{entityType}/{entityId}. */
data class AttachmentDto(
    @SerializedName("id")           val id: Int,
    @SerializedName("fileName")     val fileName: String? = null,
    @SerializedName("originalName") val originalName: String? = null,
    @SerializedName("filePath")     val filePath: String
) {
    /** Полный URL для Coil: BuildConfig.BASE_URL + относительный путь бэкенда. */
    val fullUrl: String
        get() = BuildConfig.BASE_URL.trimEnd('/') + filePath
}