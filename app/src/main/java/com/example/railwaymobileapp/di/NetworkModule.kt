package com.example.railwaymobileapp.di

import com.example.railwaymobileapp.BuildConfig
import com.example.railwaymobileapp.data.remote.AuthInterceptor
import com.example.railwaymobileapp.data.remote.api.AuthApi
import com.example.railwaymobileapp.data.remote.api.LocomotiveApi
import com.example.railwaymobileapp.data.remote.api.MaintenanceApi
import com.example.railwaymobileapp.data.remote.api.WagonApi
import com.example.railwaymobileapp.data.remote.api.UploadApi
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

    @Provides
    @Singleton
    fun provideLoggingInterceptor(): HttpLoggingInterceptor =
        HttpLoggingInterceptor().apply {
            level = if (BuildConfig.DEBUG) HttpLoggingInterceptor.Level.BODY
            else HttpLoggingInterceptor.Level.NONE
        }

    @Provides
    @Singleton
    fun provideOkHttpClient(
        authInterceptor: AuthInterceptor,
        logging: HttpLoggingInterceptor
    ): OkHttpClient =
        OkHttpClient.Builder()
            .addInterceptor(authInterceptor)
            .addInterceptor(logging)
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)   // OCR-запросы могут быть медленными
            .writeTimeout(60, TimeUnit.SECONDS)
            .build()

    @Provides
    @Singleton
    fun provideRetrofit(client: OkHttpClient): Retrofit =
        Retrofit.Builder()
            .baseUrl(BuildConfig.BASE_URL)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()

    @Provides
    @Singleton
    fun provideAuthApi(retrofit: Retrofit): AuthApi =
        retrofit.create(AuthApi::class.java)

    @Provides
    @Singleton
    fun provideWagonApi(retrofit: Retrofit): WagonApi =
        retrofit.create(WagonApi::class.java)

    @Provides
    @Singleton
    fun provideLocomotiveApi(retrofit: Retrofit): LocomotiveApi =
        retrofit.create(LocomotiveApi::class.java)

    @Provides
    @Singleton
    fun provideMaintenanceApi(retrofit: Retrofit): MaintenanceApi =
        retrofit.create(MaintenanceApi::class.java)

    @Provides
    @Singleton
    fun provideUploadApi(retrofit: Retrofit): UploadApi =
        retrofit.create(UploadApi::class.java)
}