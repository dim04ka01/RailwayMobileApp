package com.example.railwaymobileapp.data.remote.api

import com.example.railwaymobileapp.data.model.maintenance.*
import retrofit2.Response
import retrofit2.http.*

interface MaintenanceApi {

    // ---------- Заявки ----------
    @GET("api/maintenance-requests")
    suspend fun getMaintenanceRequests(): Response<List<MaintenanceRequestDto>>

    @GET("api/maintenance-requests/{id}")
    suspend fun getMaintenanceRequest(@Path("id") id: Int): Response<MaintenanceRequestDto>

    /** Активные заявки («В ожидании») для конкретного ТС — нужно для формы создания записи. */
    @GET("api/maintenance-requests/for-transport/{transportId}")
    suspend fun getActiveRequestsForTransport(
        @Path("transportId") transportId: String
    ): Response<List<MaintenanceRequestDto>>

    // ---------- История обслуживания ----------
    @GET("api/maintenance")
    suspend fun getMaintenanceRecords(): Response<List<MaintenanceRecordDto>>

    @GET("api/maintenance/{id}")
    suspend fun getMaintenanceRecord(@Path("id") id: Int): Response<MaintenanceRecordDto>

    @POST("api/maintenance")
    suspend fun createMaintenanceRecord(
        @Body body: CreateMaintenanceRecordRequest
    ): Response<MaintenanceRecordDto>
}