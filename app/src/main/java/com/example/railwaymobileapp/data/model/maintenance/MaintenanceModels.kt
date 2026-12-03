package com.example.railwaymobileapp.data.model.maintenance

import com.google.gson.annotations.SerializedName

// ---------- Заявки ----------

data class MaintenanceRequestDto(
    @SerializedName("id")              val id: Int,
    @SerializedName("managerId")       val managerId: Int,
    @SerializedName("transportId")     val transportId: String,
    @SerializedName("createdAt")       val createdAt: String,
    @SerializedName("desiredDate")     val desiredDate: String?,
    @SerializedName("status")          val status: String, // "В ожидании" | "Выполнена"
    @SerializedName("description")     val description: String?,
    @SerializedName("completionDate")  val completionDate: String?,
    @SerializedName("transportInfo")   val transportInfo: TransportInfoDto?,
    @SerializedName("Manager")         val manager: EmployeeShortDto?,
    @SerializedName("photoCount")      val photoCount: Int = 0
)

data class TransportInfoDto(
    @SerializedName("id")             val id: String,
    @SerializedName("productionDate") val productionDate: String?,
    @SerializedName("type")           val type: String, // "locomotive" | "wagon"
    @SerializedName("modelName")      val modelName: String?,
    @SerializedName("wagonType")      val wagonType: String?
)

data class EmployeeShortDto(
    @SerializedName("id")        val id: Int,
    @SerializedName("lastName")  val lastName: String,
    @SerializedName("firstName") val firstName: String
)

// ---------- История обслуживания ----------

data class MaintenanceRecordDto(
    @SerializedName("id")            val id: Int,
    @SerializedName("employeeId")    val employeeId: Int,
    @SerializedName("transportId")   val transportId: String,
    @SerializedName("date")          val date: String,
    @SerializedName("description")   val description: String?,
    @SerializedName("requestId")     val requestId: Int?,
    @SerializedName("transportType") val transportType: String?, // "locomotive" | "wagon"
    @SerializedName("Employee")      val employee: EmployeeShortDto?,
    @SerializedName("Transport")     val transport: TransportShortDto?,
    @SerializedName("photoCount")    val photoCount: Int = 0
)

data class TransportShortDto(
    @SerializedName("id")             val id: String,
    @SerializedName("productionDate") val productionDate: String?
)

// ---------- Тело запроса на создание записи ----------

data class CreateMaintenanceRecordRequest(
    @SerializedName("transportId") val transportId: String,
    @SerializedName("date")        val date: String,        // формат YYYY-MM-DD
    @SerializedName("description") val description: String?,
    @SerializedName("requestId")   val requestId: Int?      // null, если запись без заявки
)