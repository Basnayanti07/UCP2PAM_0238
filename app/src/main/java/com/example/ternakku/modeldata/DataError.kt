package com.example.ternakku.modeldata

import kotlinx.serialization.Serializable

/** Satu pesan error validasi dari express-validator: { msg } */
@Serializable
data class ErrorValidasi(
    val msg: String = ""
)

/**
 * Bentuk respons saat gagal. Backend kadang mengirim { message },
 * kadang { success:false, errors:[{msg}] }, jadi keduanya disiapkan.
 */
@Serializable
data class ResponseError(
    val message: String? = null,
    val errors: List<ErrorValidasi> = emptyList()
)