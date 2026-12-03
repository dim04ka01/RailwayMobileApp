package com.example.railwaymobileapp.data.repository

import com.example.railwaymobileapp.data.model.transport.LocomotiveDto
import com.example.railwaymobileapp.data.remote.ApiResult
import com.example.railwaymobileapp.data.remote.api.LocomotiveApi
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class LocomotiveRepository @Inject constructor(
    private val locomotiveApi: LocomotiveApi
) {
    suspend fun getLocomotives(): ApiResult<List<LocomotiveDto>> {
        return try {
            val response = locomotiveApi.getLocomotives()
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

    suspend fun getLocomotiveById(id: String): ApiResult<LocomotiveDto> {
        return try {
            val response = locomotiveApi.getLocomotive(id)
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