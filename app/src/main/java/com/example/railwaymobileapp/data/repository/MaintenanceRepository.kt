package com.example.railwaymobileapp.data.repository

import com.example.railwaymobileapp.data.model.maintenance.*
import com.example.railwaymobileapp.data.remote.ApiResult
import com.example.railwaymobileapp.data.remote.api.MaintenanceApi
import com.example.railwaymobileapp.data.remote.api.UploadApi
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MaintenanceRepository @Inject constructor(
    private val api: MaintenanceApi,
    private val uploadApi: UploadApi
) {
    // ---------- Заявки ----------

    suspend fun getRequests(): ApiResult<List<MaintenanceRequestDto>> = safeCall {
        api.getMaintenanceRequests()
    }

    suspend fun getRequest(id: Int): ApiResult<MaintenanceRequestDto> = safeCall {
        api.getMaintenanceRequest(id)
    }

    suspend fun getActiveRequestsForTransport(transportId: String): ApiResult<List<MaintenanceRequestDto>> = safeCall {
        api.getActiveRequestsForTransport(transportId)
    }

    // ---------- История обслуживания ----------

    suspend fun getRecords(): ApiResult<List<MaintenanceRecordDto>> = safeCall {
        api.getMaintenanceRecords()
    }

    suspend fun createRecord(body: CreateMaintenanceRecordRequest): ApiResult<MaintenanceRecordDto> = safeCall {
        api.createMaintenanceRecord(body)
    }

    // ---------- Вложения ----------

    suspend fun getRequestAttachments(requestId: Int): ApiResult<List<AttachmentDto>> = safeCall {
        uploadApi.getAttachments("MaintenanceRequest", requestId)
    }

    suspend fun getRecordAttachments(recordId: Int): ApiResult<List<AttachmentDto>> = safeCall {
        uploadApi.getAttachments("MaintenanceRecord", recordId)
    }

    // ---------- Общая обёртка ----------

    private suspend fun <T> safeCall(block: suspend () -> retrofit2.Response<T>): ApiResult<T> {
        return try {
            val response = block()
            if (response.isSuccessful && response.body() != null) {
                ApiResult.Success(response.body()!!)
            } else {
                ApiResult.Error("Ошибка сервера: ${response.code()}")
            }
        } catch (e: UnknownHostException) {
            ApiResult.Error("Сервер недоступен. Проверьте подключение.")
        } catch (e: SocketTimeoutException) {
            ApiResult.Error("Превышено время ожидания сервера.")
        } catch (e: Exception) {
            ApiResult.Error(e.message ?: "Неизвестная ошибка")
        }
    }
}