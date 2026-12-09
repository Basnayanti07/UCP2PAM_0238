package com.example.ternakku.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.example.ternakku.repositori.RepositoryAuth
import com.example.ternakku.repositori.pesanDariError

data class UiStateRegister(
    val username: String = "",
    val email: String = "",
    val password: String = "",
    val sedangProses: Boolean = false,
    val pesanError: String? = null
) {
    /** Tombol Daftar aktif hanya kalau semua kolom terisi dan valid. */
    val isValid: Boolean
        get() = username.isNotBlank() && Validasi.usernameError(username) == null &&
                Validasi.emailValid(email) &&
                password.isNotEmpty() && Validasi.passwordError(password) == null
}

class RegisterViewModel(private val repositoryAuth: RepositoryAuth) : ViewModel() {

    var uiState by mutableStateOf(UiStateRegister())
        private set

    fun updateUsername(username: String) {
        uiState = uiState.copy(username = username, pesanError = null)
    }

    fun updateEmail(email: String) {
        uiState = uiState.copy(email = email, pesanError = null)
    }

    fun updatePassword(password: String) {
        uiState = uiState.copy(password = password, pesanError = null)
    }

    /** true = akun berhasil dibuat. */
    suspend fun register(): Boolean {
        if (!uiState.isValid || uiState.sedangProses) return false
        uiState = uiState.copy(sedangProses = true, pesanError = null)
        return try {
            repositoryAuth.register(
                username = uiState.username.trim(),
                email = uiState.email.trim().lowercase(),
                password = uiState.password
            )
            uiState = uiState.copy(sedangProses = false)
            true
        } catch (e: Exception) {
            // Contoh pesan server: "Username sudah digunakan"
            uiState = uiState.copy(sedangProses = false, pesanError = pesanDariError(e))
            false
        }
    }
}