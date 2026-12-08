package com.example.ternakku.repositori

/**
 * Menyimpan token JWT dan username selama aplikasi berjalan (di memori).
 * Saat aplikasi ditutup, token hilang dan pengguna perlu login lagi.
 */
class SesiPengguna {

    @Volatile
    var token: String? = null
        private set

    var username: String = ""
        private set

    private var pesanUntukLogin: String? = null

    fun simpan(token: String, username: String) {
        this.token = token
        this.username = username
        pesanUntukLogin = null
    }

    fun hapus() {
        token = null
        username = ""
    }

    /** Dipanggil Interceptor saat server membalas 401/403 (token habis/tidak valid). */
    fun tandaiKedaluwarsa() {
        hapus()
        pesanUntukLogin = "Sesi berakhir, silakan login kembali"
    }

    /** Mengambil pesan untuk halaman Login sekali saja, lalu dikosongkan. */
    fun ambilPesan(): String? {
        val pesan = pesanUntukLogin
        pesanUntukLogin = null
        return pesan
    }
}