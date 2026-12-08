package com.example.ternakku.modeldata

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/** Satu data hewan seperti yang dikirim backend (GET /hewan). */
@Serializable
data class DataHewan(
    val id: Int,
    val nama: String,
    val jenis: String,
    @SerialName("tanggal_lahir") val tanggalLahir: String? = null,
    val harga: Int,
    val status: String = "tersedia"
)

/** Body yang dikirim saat tambah (POST) dan edit (PUT) hewan. */
@Serializable
data class HewanRequest(
    val nama: String,
    val jenis: String,
    @SerialName("tanggal_lahir") val tanggalLahir: String?,
    val harga: Int,
    val status: String
)

/** Respons daftar hewan: { success, message, data: [...] } */
@Serializable
data class ResponseDaftarHewan(
    val success: Boolean = false,
    val message: String = "",
    val data: List<DataHewan> = emptyList()
)

/** Respons satu hewan: { success, message, data: {...} } */
@Serializable
data class ResponseHewan(
    val success: Boolean = false,
    val message: String = "",
    val data: DataHewan? = null
)

/** Respons yang hanya berisi pesan, misalnya setelah hapus. */
@Serializable
data class ResponsePesan(
    val success: Boolean = false,
    val message: String = ""
)