package com.example.railwaymobileapp.data.model.transport

import com.google.gson.annotations.SerializedName

// ---------- Вагоны ----------
data class WagonDto(
    @SerializedName("id") val id: String, // ← STRING(20), а не Int![reference:6]
    @SerializedName("wagonTypeId") val wagonTypeId: Int,
    @SerializedName("modelId") val modelId: Int,
    @SerializedName("productionDate") val productionDate: String?, // DATEONLY
    @SerializedName("WagonType") val wagonType: WagonTypeDto?,
    @SerializedName("WagonModel") val wagonModel: WagonModelDto?
)

data class WagonTypeDto(
    @SerializedName("id") val id: Int,
    @SerializedName("name") val name: String
)

data class WagonModelDto(
    @SerializedName("id") val id: Int,
    @SerializedName("name") val name: String,
    @SerializedName("tareWeight") val tareWeight: String?, // "Масса_тары"[reference:7]
    @SerializedName("designSpeed") val designSpeed: String?, // "Конструкционная_скорость"[reference:8]
    @SerializedName("seatingCapacity") val seatingCapacity: Int? // "Количество_мест"[reference:9]
)

// ---------- Локомотивы ----------
// Структура аналогична вагонам: id — STRING, связанный объект — LocomotiveModel
data class LocomotiveDto(
    @SerializedName("id") val id: String, // STRING(20)[reference:10]
    @SerializedName("modelId") val modelId: Int,
    @SerializedName("productionDate") val productionDate: String?,
    @SerializedName("LocomotiveModel") val locomotiveModel: LocomotiveModelDto?
)

data class LocomotiveModelDto(
    @SerializedName("id") val id: Int,
    @SerializedName("name") val name: String,
    @SerializedName("tractionForce") val tractionForce: String?, // "Сила_тяги"[reference:11]
    @SerializedName("speed") val speed: String?, // "Скорость"[reference:12]
    @SerializedName("couplingWeight") val couplingWeight: String?, // "Сцепной_вес"[reference:13]
    @SerializedName("serviceWeight") val serviceWeight: String? // "Служебный_вес"[reference:14]
)