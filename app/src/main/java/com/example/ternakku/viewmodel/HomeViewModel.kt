package com.example.ternakku.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ternakku.modeldata.DataHewan
import com.example.ternakku.repositori.RepositoryAuth
import com.example.ternakku.repositori.RepositoryHewan
import com.example.ternakku.repositori.pesanDariError
import com.example.ternakku.repositori.sesiHabis
import kotlinx.coroutines.launch

/** Tiga keadaan halaman Home (seperti StatusUiSiswa di praktikum). */
sealed interface StatusUiHewan {
    data class Success(val hewan: List<DataHewan>) : StatusUiHewan
    data class Error(val pesan: String) : StatusUiHewan
    object Loading : StatusUiHewan
}

class HomeViewModel(
    private val repositoryHewan: RepositoryHewan,
    private val repositoryAuth: RepositoryAuth
) : ViewModel() {

    var statusUi: StatusUiHewan by mutableStateOf(StatusUiHewan.Loading)
        private set

    /** Teks yang diketik di kolom pencarian. */
    var kataKunci by mutableStateOf("")
        private set

    /** true kalau token habis -> halaman akan pindah ke Login. */
    var sesiHabis by mutableStateOf(false)
        private set

    /** Nama pengguna yang sedang login, untuk sapaan "Halo, ...". */
    val username: String
        get() = repositoryAuth.username

    fun loadHewan() {
        viewModelScope.launch {
            statusUi = StatusUiHewan.Loading
            statusUi = try {
                StatusUiHewan.Success(repositoryHewan.getDaftarHewan())
            } catch (e: Exception) {
                if (e.sesiHabis()) sesiHabis = true
                StatusUiHewan.Error(pesanDariError(e))
            }
        }
    }

    fun updateKataKunci(kata: String) {
        kataKunci = kata
    }

    /** Saring daftar berdasarkan nama ATAU jenis (huruf besar/kecil tidak berpengaruh). */
    fun saring(daftar: List<DataHewan>): List<DataHewan> {
        val kata = kataKunci.trim()
        if (kata.isEmpty()) return daftar
        return daftar.filter {
            it.nama.contains(kata, ignoreCase = true) ||
                    it.jenis.contains(kata, ignoreCase = true)
        }
    }

    /** Hapus token dari sesi. */
    fun logout() {
        repositoryAuth.logout()
    }
}