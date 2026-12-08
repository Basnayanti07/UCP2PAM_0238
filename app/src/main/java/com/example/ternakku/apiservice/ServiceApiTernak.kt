package com.example.ternakku.apiservice

import com.example.ternakku.modeldata.HewanRequest
import com.example.ternakku.modeldata.LoginRequest
import com.example.ternakku.modeldata.LoginResponse
import com.example.ternakku.modeldata.RegisterRequest
import com.example.ternakku.modeldata.RegisterResponse
import com.example.ternakku.modeldata.ResponseDaftarHewan
import com.example.ternakku.modeldata.ResponseHewan
import com.example.ternakku.modeldata.ResponsePesan
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

/**
 * Daftar endpoint backend ternak-be.
 * Base URL (http://10.0.2.2:3000/api/v1/) diatur nanti di ContainerApp.
 *
 * Semua fungsi mengembalikan Response<T> supaya kita bisa membaca
 * kode status (401, 403, 400, dst.) dan pesan error dari server.
 */
interface ServiceApiTernak {

    // ---------- AUTH (tanpa token) ----------

    @POST("auth/register")
    suspend fun register(@Body body: RegisterRequest): Response<RegisterResponse>

    @POST("auth/login")
    suspend fun login(@Body body: LoginRequest): Response<LoginResponse>

    // ---------- HEWAN (wajib token, ditambahkan otomatis oleh Interceptor) ----------

    @GET("hewan")
    suspend fun getDaftarHewan(): Response<ResponseDaftarHewan>

    @GET("hewan/{id}")
    suspend fun getHewan(@Path("id") id: Int): Response<ResponseHewan>

    @POST("hewan")
    suspend fun tambahHewan(@Body body: HewanRequest): Response<ResponseHewan>

    @PUT("hewan/{id}")
    suspend fun updateHewan(
        @Path("id") id: Int,
        @Body body: HewanRequest
    ): Response<ResponseHewan>

    @DELETE("hewan/{id}")
    suspend fun hapusHewan(@Path("id") id: Int): Response<ResponsePesan>
}