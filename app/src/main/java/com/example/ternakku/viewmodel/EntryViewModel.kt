package com.example.ternakku.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.example.ternakku.modeldata.DataHewan
import com.example.ternakku.modeldata.HewanRequest
import com.example.ternakku.repositori.RepositoryHewan
import com.example.ternakku.repositori.pesanDariError
import com.example.ternakku.repositori.sesiHabis

/** Isi form hewan. Semua String supaya mudah dipakai di TextField (seperti DetailSiswa). */
data class DetailHewan(
    val id: Int = 0,
    val nama: String = "",
    val jenis: String = "",
    val tanggalLahir: String = "",
    val harga: String = "",
    val status: String = "tersedia"
)

data class UIStateHewan(
    val detailHewan: DetailHewan = DetailHewan(),
    val isEntryValid: Boolean = false
)

/** Form -> body request ke server. Tanggal kosong dikirim sebagai null. */
fun DetailHewan.toHewanRequest(): HewanRequest = HewanRequest(
    nama = nama.trim(),
    jenis = jenis.trim(),
    tanggalLahir = tanggalLahir.trim().ifBlank { null },
    harga = harga.toIntOrNull() ?: 0,
    status = status
)

/** Data dari server -> isi form (dipakai di halaman Edit). */
fun DataHewan.toDetailHewan(): DetailHewan = DetailHewan(
    id = id,
    nama = nama,
    // "kambing" dari data lama dicocokkan ke "Kambing" di daftar
    jenis = Validasi.daftarJenis.firstOrNull { it.equals(jenis, ignoreCase = true) } ?: jenis,
    tanggalLahir = tanggalLahir?.take(10).orEmpty(),
    harga = harga.toString(),
    status = status
)

class EntryViewModel(private val repositoryHewan: RepositoryHewan) : ViewModel() {

    var uiStateHewan by mutableStateOf(UIStateHewan())
        private set

    var sedangProses by mutableStateOf(false)
        private set

    var pesanError by mutableStateOf<String?>(null)
        private set

    /** true kalau token habis -> halaman akan pindah ke Login. */
    var sesiHabis by mutableStateOf(false)
        private set

    fun updateUiState(detailHewan: DetailHewan) {
        uiStateHewan = UIStateHewan(
            detailHewan = detailHewan,
            isEntryValid = Validasi.hewanValid(detailHewan)
        )
        pesanError = null
    }

    /** true = data berhasil disimpan ke server. */
    suspend fun simpanHewan(): Boolean {
        if (!uiStateHewan.isEntryValid || sedangProses) return false
        sedangProses = true
        pesanError = null
        return try {
            repositoryHewan.tambahHewan(uiStateHewan.detailHewan.toHewanRequest())
            true
        } catch (e: Exception) {
            if (e.sesiHabis()) sesiHabis = true else pesanError = pesanDariError(e)
            false
        } finally {
            sedangProses = false
        }
    }
}