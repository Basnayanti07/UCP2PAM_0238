package com.example.ternakku.viewmodel

/** Semua aturan validasi input dikumpulkan di sini. */
object Validasi {

    private val polaEmail = Regex("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")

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
}