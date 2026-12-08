package com.example.ternakku.repositori

import com.example.ternakku.apiservice.ServiceApiTernak
import com.example.ternakku.modeldata.LoginRequest
import com.example.ternakku.modeldata.RegisterRequest

interface RepositoryAuth {
    val username: String
    suspend fun login(email: String, password: String)
    suspend fun register(username: String, email: String, password: String): String
    fun logout()
    fun ambilPesanSesi(): String?
}

class JaringanRepositoryAuth(
    private val serviceApi: ServiceApiTernak,
    private val sesi: SesiPengguna
) : RepositoryAuth {

    override val username: String
        get() = sesi.username

    override suspend fun login(email: String, password: String) {
        val hasil = serviceApi.login(LoginRequest(email, password)).ambilBody()
        if (hasil.token.isBlank()) {
            throw ApiException(500, "Token tidak diterima dari server")
        }
        sesi.simpan(hasil.token, hasil.user?.username.orEmpty())
    }

    override suspend fun register(username: String, email: String, password: String): String =
        serviceApi.register(RegisterRequest(username, email, password)).ambilBody().message

    override fun logout() = sesi.hapus()

    override fun ambilPesanSesi(): String? = sesi.ambilPesan()
}