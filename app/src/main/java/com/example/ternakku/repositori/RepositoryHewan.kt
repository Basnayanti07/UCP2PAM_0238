package com.example.ternakku.repositori

import com.example.ternakku.apiservice.ServiceApiTernak
import com.example.ternakku.modeldata.DataHewan
import com.example.ternakku.modeldata.HewanRequest

interface RepositoryHewan {
    suspend fun getDaftarHewan(): List<DataHewan>
    suspend fun getHewan(id: Int): DataHewan
    suspend fun tambahHewan(hewan: HewanRequest)
    suspend fun updateHewan(id: Int, hewan: HewanRequest)
    suspend fun hapusHewan(id: Int)
}

class JaringanRepositoryHewan(
    private val serviceApi: ServiceApiTernak
) : RepositoryHewan {

    override suspend fun getDaftarHewan(): List<DataHewan> =
        serviceApi.getDaftarHewan().ambilBody().data

    override suspend fun getHewan(id: Int): DataHewan =
        serviceApi.getHewan(id).ambilBody().data
            ?: throw ApiException(404, "Hewan tidak ditemukan")

    override suspend fun tambahHewan(hewan: HewanRequest) {
        serviceApi.tambahHewan(hewan).ambilBody()
    }

    override suspend fun updateHewan(id: Int, hewan: HewanRequest) {
        serviceApi.updateHewan(id, hewan).ambilBody()
    }

    override suspend fun hapusHewan(id: Int) {
        serviceApi.hapusHewan(id).ambilBody()
    }
}