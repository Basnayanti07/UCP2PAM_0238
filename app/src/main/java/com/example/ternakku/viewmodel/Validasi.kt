package com.example.ternakku.viewmodel

import java.text.ParseException
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** Semua aturan validasi input dikumpulkan di sini. */
object Validasi {

    private val polaEmail = Regex("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")
    private val polaTanggal = Regex("^\\d{4}-\\d{2}-\\d{2}$")

    /** Pilihan status sesuai enum di backend. */
    val daftarStatus = listOf("tersedia", "terjual")

    /** Pilihan jenis hewan untuk dropdown. Ubah daftar ini kalau perlu. */
    val daftarJenis = listOf("Sapi", "Kambing", "Domba", "Kerbau", "Kuda", "Ayam", "Bebek")

    // ---------- AKUN ----------

    fun emailValid(email: String): Boolean = polaEmail.matches(email.trim())

    /** Pesan error ditampilkan hanya kalau kolom sudah diisi. */
    fun emailError(email: String): String? =
        if (email.isNotBlank() && !emailValid(email)) "Format email tidak valid" else null

    fun usernameError(username: String): String? = when {
        username.isEmpty() -> null
        username.trim().length < 3 -> "Username minimal 3 karakter"
        username.trim().contains(" ") -> "Username tidak boleh mengandung spasi"
        else -> null
    }

    fun passwordError(password: String): String? =
        if (password.isNotEmpty() && password.length < 8) "Password minimal 8 karakter" else null

    // ---------- HEWAN ----------

    fun hargaError(harga: String): String? {
        if (harga.isEmpty()) return null
        if (!harga.all { it.isDigit() }) return "Harga hanya boleh angka"
        val nilai = harga.toIntOrNull() ?: return "Harga terlalu besar"
        if (nilai <= 0) return "Harga harus lebih dari 0"
        return null
    }

    /** Tanggal lahir boleh kosong. Kalau diisi: format YYYY-MM-DD, tanggal asli, bukan masa depan. */
    fun tanggalError(tanggal: String): String? {
        val t = tanggal.trim()
        if (t.isEmpty()) return null
        if (!polaTanggal.matches(t)) return "Format harus YYYY-MM-DD"
        val format = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply { isLenient = false }
        val hasil = (try { format.parse(t) } catch (e: ParseException) { null })
            ?: return "Tanggal tidak valid"
        if (hasil.after(Date())) return "Tanggal lahir tidak boleh di masa depan"
        return null
    }

    fun hewanValid(detail: DetailHewan): Boolean =
        detail.nama.isNotBlank() &&
                detail.jenis in daftarJenis &&
                detail.harga.isNotBlank() && hargaError(detail.harga) == null &&
                tanggalError(detail.tanggalLahir) == null &&
                detail.status in daftarStatus
}