package com.example.ternakku.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ternakku.repositori.RepositoryHewan
import com.example.ternakku.repositori.pesanDariError
import com.example.ternakku.repositori.sesiHabis
import com.example.ternakku.uicontroller.route.DestinasiEdit
import kotlinx.coroutines.launch

class EditViewModel(
    savedStateHandle: SavedStateHandle,
    private val repositoryHewan: RepositoryHewan
) : ViewModel() {

    /** id hewan diambil dari route "edit_hewan/{idHewan}". */
    private val idHewan: Int = checkNotNull(savedStateHandle[DestinasiEdit.itemIdArg])

    var uiStateHewan by mutableStateOf(UIStateHewan())
        private set

    var sedangMemuat by mutableStateOf(true)
        private set

    /** Pesan kalau data lama gagal dimuat. */
    var gagalMemuat by mutableStateOf<String?>(null)
        private set

    var sedangProses by mutableStateOf(false)
        private set

    /** Pesan kalau simpan perubahan gagal. */
    var pesanError by mutableStateOf<String?>(null)
        private set

    var sesiHabis by mutableStateOf(false)
        private set

    init {
        muatHewan()
    }

    /** Ambil data lama dari server lalu isi ke form. */
    fun muatHewan() {
        viewModelScope.launch {
            sedangMemuat = true
            gagalMemuat = null
            try {
                val detail = repositoryHewan.getHewan(idHewan).toDetailHewan()
                uiStateHewan = UIStateHewan(
                    detailHewan = detail,
                    isEntryValid = Validasi.hewanValid(detail)
                )
            } catch (e: Exception) {
                if (e.sesiHabis()) sesiHabis = true else gagalMemuat = pesanDariError(e)
            } finally {
                sedangMemuat = false
            }
        }
    }

    fun updateUiState(detailHewan: DetailHewan) {
        uiStateHewan = UIStateHewan(
            detailHewan = detailHewan,
            isEntryValid = Validasi.hewanValid(detailHewan)
        )
        pesanError = null
    }

    /** true = perubahan berhasil disimpan di server. */
    suspend fun updateHewan(): Boolean {
        if (!uiStateHewan.isEntryValid || sedangProses) return false
        sedangProses = true
        pesanError = null
        return try {
            repositoryHewan.updateHewan(idHewan, uiStateHewan.detailHewan.toHewanRequest())
            true
        } catch (e: Exception) {
            if (e.sesiHabis()) sesiHabis = true else pesanError = pesanDariError(e)
            false
        } finally {
            sedangProses = false
        }
    }
}