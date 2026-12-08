package com.example.ternakku.repositori

import android.app.Application
import com.example.ternakku.apiservice.ServiceApiTernak
import com.jakewharton.retrofit2.converter.kotlinx.serialization.asConverterFactory
import okhttp3.Interceptor
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit

interface ContainerApp {
    val repositoryAuth: RepositoryAuth
    val repositoryHewan: RepositoryHewan
}

class DefaultContainerApp : ContainerApp {

    // 10.0.2.2 = alamat laptop dilihat dari emulator
    private val baseUrl = "http://10.0.2.2:3000/api/v1/"

    private val sesiPengguna = SesiPengguna()

    /**
     * Interceptor: menempelkan "Authorization: Bearer <token>" ke setiap request.
     * Kalau server membalas 401/403, sesi ditandai kedaluwarsa.
     */
    private val interceptorToken = Interceptor { chain ->
        val token = sesiPengguna.token
        val request = if (token != null) {
            chain.request().newBuilder()
                .addHeader("Authorization", "Bearer $token")
                .build()
        } else {
            chain.request()
        }
        val response = chain.proceed(request)
        if (token != null && (response.code == 401 || response.code == 403)) {
            sesiPengguna.tandaiKedaluwarsa()
        }
        response
    }

    /** Menampilkan request/response di Logcat (token disamarkan). */
    private val logging = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BODY
        redactHeader("Authorization")
    }

    private val klien = OkHttpClient.Builder()
        .addInterceptor(interceptorToken)
        .addInterceptor(logging)
        .build()

    private val retrofit: Retrofit = Retrofit.Builder()
        .baseUrl(baseUrl)
        .addConverterFactory(jsonTernak.asConverterFactory("application/json".toMediaType()))
        .client(klien)
        .build()

    private val retrofitService: ServiceApiTernak by lazy {
        retrofit.create(ServiceApiTernak::class.java)
    }

    override val repositoryAuth: RepositoryAuth by lazy {
        JaringanRepositoryAuth(retrofitService, sesiPengguna)
    }

    override val repositoryHewan: RepositoryHewan by lazy {
        JaringanRepositoryHewan(retrofitService)
    }
}

/** Class Application: dibuat sekali saat aplikasi dibuka, menyimpan container. */
class AplikasiTernak : Application() {
    lateinit var container: ContainerApp

    override fun onCreate() {
        super.onCreate()
        container = DefaultContainerApp()
    }
}