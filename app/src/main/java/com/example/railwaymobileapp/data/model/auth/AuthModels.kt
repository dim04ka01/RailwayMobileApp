package com.example.railwaymobileapp.data.model.auth

import com.google.gson.annotations.SerializedName

data class LoginRequest(
    @SerializedName("login") val login: String,
    @SerializedName("password") val password: String
)

data class LoginResponse(
    @SerializedName("token") val token: String,
    @SerializedName("user") val user: UserDto
)

data class UserDto(
    @SerializedName("login") val login: String,
    @SerializedName("role") val role: String, // ← строка, например "Администратор"
    @SerializedName("employee") val employee: EmployeeDto?
)

// Соответствует модели Employee.js[reference:1]
data class EmployeeDto(
    @SerializedName("id") val id: Int,
    @SerializedName("brigadeId") val brigadeId: Int?,
    @SerializedName("positionId") val positionId: Int?,
    @SerializedName("lastName") val lastName: String,
    @SerializedName("firstName") val firstName: String,
    @SerializedName("middleName") val middleName: String?,
    @SerializedName("birthDate") val birthDate: String?, // DATEONLY приходит как "YYYY-MM-DD"
    @SerializedName("phone") val phone: String?,
    @SerializedName("email") val email: String?
)