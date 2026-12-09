package com.example.ternakku.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ternakku.modeldata.DataHewan
import com.example.ternakku.repositori.RepositoryHewan
import com.example.ternakku.repositori.pesanDariError
import com.example.ternakku.repositori.sesiHabis
import com.example.ternakku.uicontroller.route.DestinasiDetail
import kotlinx.coroutines.launch

sealed interface StatusUiDetail {
    data class Success(val hewan: DataHewan) : StatusUiDetail
    data class Error(val pesan: String) : StatusUiDetail
    object Loading : StatusUiDetail
}

class DetailViewModel(
    savedStateHandle: SavedStateHandle,
    private val repositoryHewan: RepositoryHewan
) : ViewModel() {

    /** id hewan diambil dari route "detail_hewan/{idHewan}" (seperti di praktikum). */
    private val idHewan: Int = checkNotNull(savedStateHandle[DestinasiDetail.itemIdArg])

    var statusUi: StatusUiDetail by mutableStateOf(StatusUiDetail.Loading)
        private set

    var sesiHabis by mutableStateOf(false)
        private set

    var sedangMenghapus by mutableStateOf(false)
        private set

    /** Pesan kalau hapus gagal (misal server mati). */
    var pesanHapus by mutableStateOf<String?>(null)
        private set

    fun loadHewan() {
        viewModelScope.launch {
            statusUi = StatusUiDetail.Loading
            statusUi = try {
                StatusUiDetail.Success(repositoryHewan.getHewan(idHewan))
            } catch (e: Exception) {
                if (e.sesiHabis()) sesiHabis = true
                StatusUiDetail.Error(pesanDariError(e))
            }
        }
    }

    /** true = data berhasil dihapus di server. */
    suspend fun hapusHewan(): Boolean {
        if (sedangMenghapus) return false
        sedangMenghapus = true
        pesanHapus = null
        return try {
            repositoryHewan.hapusHewan(idHewan)
            true
        } catch (e: Exception) {
            if (e.sesiHabis()) sesiHabis = true else pesanHapus = pesanDariError(e)
            false
        } finally {
            sedangMenghapus = false
        }
    }
}