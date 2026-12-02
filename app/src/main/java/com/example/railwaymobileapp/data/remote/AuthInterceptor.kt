package com.example.railwaymobileapp.data.remote

import com.example.railwaymobileapp.data.local.TokenStorage
import kotlinx.coroutines.runBlocking
import okhttp3.Interceptor
import okhttp3.Response
import javax.inject.Inject

class AuthInterceptor @Inject constructor(
    private val tokenStorage: TokenStorage
) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        // OkHttp выполняет запросы в фоновом потоке — runBlocking здесь безопасен
        val token = runBlocking { tokenStorage.getToken() }

        val original = chain.request()
        // Не подставляем токен на /api/auth/login и /api/auth/register
        val path = original.url.encodedPath
        val needsAuth = !path.startsWith("/api/auth/")

        val request = if (!token.isNullOrEmpty() && needsAuth) {
            original.newBuilder()
                .header("Authorization", "Bearer $token")
                .build()
        } else original

        return chain.proceed(request)
    }
}