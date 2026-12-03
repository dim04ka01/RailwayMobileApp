package com.example.railwaymobileapp.data.repository

import com.example.railwaymobileapp.data.model.transport.WagonDto
import com.example.railwaymobileapp.data.remote.ApiResult
import com.example.railwaymobileapp.data.remote.api.WagonApi
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class WagonRepository @Inject constructor(
    private val wagonApi: WagonApi
) {
    suspend fun getWagons(): ApiResult<List<WagonDto>> {
        return try {
            val response = wagonApi.getWagons()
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

    suspend fun getWagonById(id: String): ApiResult<WagonDto> {
        return try {
            val response = wagonApi.getWagon(id)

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