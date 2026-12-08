package com.example.ternakku.modeldata

import kotlinx.serialization.Serializable

/** Body untuk POST /auth/login */
@Serializable
data class LoginRequest(
    val email: String,
    val password: String
)

/** Body untuk POST /auth/register */
@Serializable
data class RegisterRequest(
    val username: String,
    val email: String,
    val password: String
)

/** Data user yang ikut dikirim saat login berhasil. */
@Serializable
data class UserLogin(
    val id: String = "",
    val username: String = ""
)

/** Respons login: { message, token, user } */
@Serializable
data class LoginResponse(
    val message: String = "",
    val token: String = "",
    val user: UserLogin? = null
)

/** Respons register: { message, data } (kita hanya butuh message) */
@Serializable
data class RegisterResponse(
    val message: String = ""
)