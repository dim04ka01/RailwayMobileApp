package com.example.railwaymobileapp.data.repository

import com.example.railwaymobileapp.data.local.TokenStorage
import com.example.railwaymobileapp.data.model.auth.LoginRequest
import com.example.railwaymobileapp.data.model.auth.UserDto
import com.example.railwaymobileapp.data.remote.ApiResult
import com.example.railwaymobileapp.data.remote.api.AuthApi
import kotlinx.coroutines.flow.Flow
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AuthRepository @Inject constructor(
    private val authApi: AuthApi,
    private val tokenStorage: TokenStorage
) {
    val roleFlow: Flow<String?> = tokenStorage.roleFlow

    suspend fun isLoggedIn(): Boolean = !tokenStorage.getToken().isNullOrEmpty()

    suspend fun login(login: String, password: String): ApiResult<UserDto> {
        return try {
            val response = authApi.login(LoginRequest(login.trim(), password))
            val body = response.body()

            if (response.isSuccessful && body != null) {
                tokenStorage.saveSession(
                    token = body.token,
                    role = body.user.role,
                    login = body.user.login
                )
                ApiResult.Success(body.user)
            } else {
                val message = when (response.code()) {
                    401, 400 -> "Неверный логин или пароль"
                    else -> "Ошибка сервера (${response.code()})"
                }
                ApiResult.Error(message, response.code())
            }
        } catch (e: UnknownHostException) {
            ApiResult.Error("Сервер недоступен. Проверьте подключение.")
        } catch (e: SocketTimeoutException) {
            ApiResult.Error("Превышено время ожидания сервера")
        } catch (e: Exception) {
            ApiResult.Error(e.message ?: "Неизвестная ошибка")
        }
    }

    suspend fun logout() = tokenStorage.clear()
}