package com.example.ternakku.repositori

import com.example.ternakku.modeldata.ResponseError
import kotlinx.serialization.json.Json
import retrofit2.Response
import java.io.IOException

/** Error dari server, membawa kode status HTTP (400, 401, 403, 404, ...). */
class ApiException(val kode: Int, pesan: String) : Exception(pesan)

/** Pengaturan JSON: abaikan field yang tidak kita pakai (createdAt, updatedAt, dll.). */
internal val jsonTernak = Json {
    ignoreUnknownKeys = true
    isLenient = true
    coerceInputValues = true
}

/** Ambil isi respons kalau sukses; kalau gagal, lempar ApiException berisi pesan server. */
internal fun <T> Response<T>.ambilBody(): T {
    val isi = body()
    if (isSuccessful && isi != null) return isi
    throw ApiException(code(), bacaPesanError(this))
}

private fun bacaPesanError(response: Response<*>): String {
    val cadangan = "Terjadi kesalahan di server (${response.code()})"
    val teks = response.errorBody()?.string() ?: return cadangan
    return try {
        val error = jsonTernak.decodeFromString(ResponseError.serializer(), teks)
        error.errors.firstOrNull()?.msg?.takeIf { it.isNotBlank() }
            ?: error.message?.takeIf { it.isNotBlank() }
            ?: cadangan
    } catch (e: Exception) {
        cadangan
    }
}

/** Ubah exception apa pun menjadi kalimat untuk ditampilkan di layar. */
fun pesanDariError(e: Throwable): String = when (e) {
    is ApiException -> e.message ?: "Terjadi kesalahan"
    is IOException -> "Tidak dapat terhubung ke server. Pastikan backend sudah berjalan."
    else -> "Terjadi kesalahan: ${e.message}"
}

/** true kalau error-nya karena token habis/tidak valid. */
fun Throwable.sesiHabis(): Boolean =
    this is ApiException && (kode == 401 || kode == 403)