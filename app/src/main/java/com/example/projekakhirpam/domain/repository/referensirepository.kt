package com.example.projekakhirpam.domain.repository

import com.example.projekakhirpam.domain.model.MataKuliahCatatan
import com.example.projekakhirpam.domain.model.Referensi
import kotlinx.coroutines.flow.Flow

interface ReferensiRepository {
    suspend fun getSemuaReferensi(): Flow<List<Referensi>>
    suspend fun getReferensiByMataKuliah(mataKuliahId: String): List<Referensi>
    suspend fun getReferensiById(id: Int): Referensi?
    suspend fun tambahReferensi(referensi: Referensi)
    suspend fun updateReferensi(referensi: Referensi)
    suspend fun hapusReferensi(id: Int)
    suspend fun uploadPdfFile(bytes: ByteArray, fileName: String): String

    // Mata Kuliah for Referensi workflow
    suspend fun mataKuliah(semester: Int): List<MataKuliahCatatan>
    suspend fun tambahMataKuliah(semester: Int, nama: String)
    suspend fun updateMataKuliah(id: String, nama: String)
    suspend fun hapusMataKuliah(id: String)
}
