package com.example.ternakku.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.example.ternakku.repositori.RepositoryAuth
import com.example.ternakku.repositori.pesanDariError

data class UiStateLogin(
    val email: String = "",
    val password: String = "",
    val sedangProses: Boolean = false,
    val pesanError: String? = null
) {
    /** Tombol Masuk aktif hanya kalau email valid dan password terisi. */
    val isValid: Boolean
        get() = Validasi.emailValid(email) && password.isNotBlank()
}

class LoginViewModel(private val repositoryAuth: RepositoryAuth) : ViewModel() {

    // Kalau sebelumnya sesi habis, pesan "Sesi berakhir..." langsung tampil di sini
    var uiState by mutableStateOf(UiStateLogin(pesanError = repositoryAuth.ambilPesanSesi()))
        private set

    fun updateEmail(email: String) {
        uiState = uiState.copy(email = email, pesanError = null)
    }

    fun updatePassword(password: String) {
        uiState = uiState.copy(password = password, pesanError = null)
    }

    /** true = login berhasil (token sudah tersimpan). */
    suspend fun login(): Boolean {
        if (!uiState.isValid || uiState.sedangProses) return false
        uiState = uiState.copy(sedangProses = true, pesanError = null)
        return try {
            repositoryAuth.login(uiState.email.trim().lowercase(), uiState.password)
            uiState = uiState.copy(sedangProses = false)
            true
        } catch (e: Exception) {
            uiState = uiState.copy(sedangProses = false, pesanError = pesanDariError(e))
            false
        }
    }
}