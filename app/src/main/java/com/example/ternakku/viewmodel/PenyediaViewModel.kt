package com.example.ternakku.viewmodel

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.ternakku.repositori.AplikasiTernak

object PenyediaViewModel {
    val Factory = viewModelFactory {
        initializer { LoginViewModel(aplikasiTernak().container.repositoryAuth) }
        initializer { RegisterViewModel(aplikasiTernak().container.repositoryAuth) }
        initializer {
            HomeViewModel(
                aplikasiTernak().container.repositoryHewan,
                aplikasiTernak().container.repositoryAuth
            )
        }
        initializer { EntryViewModel(aplikasiTernak().container.repositoryHewan) }
        initializer {
            DetailViewModel(
                createSavedStateHandle(),
                aplikasiTernak().container.repositoryHewan
            )
        }
        initializer {
            EditViewModel(
                createSavedStateHandle(),
                aplikasiTernak().container.repositoryHewan
            )
        }
    }
}

/** Mengambil objek AplikasiTernak untuk mengakses container repository. */
fun CreationExtras.aplikasiTernak(): AplikasiTernak =
    (this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as AplikasiTernak)