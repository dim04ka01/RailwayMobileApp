package com.example.railwaymobileapp.data.repository

import com.example.railwaymobileapp.data.model.maintenance.*
import com.example.railwaymobileapp.data.remote.ApiResult
import com.example.railwaymobileapp.data.remote.api.MaintenanceApi
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MaintenanceRepository @Inject constructor(
    private val api: MaintenanceApi
) {
    suspend fun getRequests(): ApiResult<List<MaintenanceRequestDto>> = safeCall {
        api.getMaintenanceRequests()
    }

    suspend fun getRequest(id: Int): ApiResult<MaintenanceRequestDto> = safeCall {
        api.getMaintenanceRequest(id)
    }

    suspend fun getActiveRequestsForTransport(transportId: String): ApiResult<List<MaintenanceRequestDto>> = safeCall {
        api.getActiveRequestsForTransport(transportId)
    }

    suspend fun getRecords(): ApiResult<List<MaintenanceRecordDto>> = safeCall {
        api.getMaintenanceRecords()
    }

    suspend fun createRecord(body: CreateMaintenanceRecordRequest): ApiResult<MaintenanceRecordDto> = safeCall {
        api.createMaintenanceRecord(body)
    }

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