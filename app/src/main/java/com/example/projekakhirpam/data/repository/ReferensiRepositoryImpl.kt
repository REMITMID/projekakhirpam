package com.example.projekakhirpam.data.repository

import com.example.projekakhirpam.data.model.MataKuliahDto
import com.example.projekakhirpam.data.model.MataKuliahInsert
import com.example.projekakhirpam.domain.model.MataKuliahCatatan
import com.example.projekakhirpam.domain.model.Referensi
import com.example.projekakhirpam.domain.repository.ReferensiRepository
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.postgrest.query.Order
import io.github.jan.supabase.storage.storage
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
private data class ReferensiInsertDto(
    @SerialName("user_id") val userId: String,
    @SerialName("mata_kuliah_id") val mataKuliahId: String?,
    @SerialName("judul") val judul: String,
    @SerialName("penulis") val penulis: String,
    @SerialName("tahun_terbit") val tahunTerbit: String,
    @SerialName("kategori") val kategori: String,
    @SerialName("url_referensi") val urlReferensi: String,
    @SerialName("file_url") val fileUrl: String? = null,
    @SerialName("catatan") val catatan: String
)

@Serializable
private data class ReferensiInsertDtoWithoutFileUrl(
    @SerialName("user_id") val userId: String,
    @SerialName("mata_kuliah_id") val mataKuliahId: String?,
    @SerialName("judul") val judul: String,
    @SerialName("penulis") val penulis: String,
    @SerialName("tahun_terbit") val tahunTerbit: String,
    @SerialName("kategori") val kategori: String,
    @SerialName("url_referensi") val urlReferensi: String,
    @SerialName("catatan") val catatan: String
)

@Serializable
private data class ReferensiInsertDtoPlain(
    @SerialName("user_id") val userId: String,
    @SerialName("judul") val judul: String,
    @SerialName("penulis") val penulis: String,
    @SerialName("tahun_terbit") val tahunTerbit: String,
    @SerialName("kategori") val kategori: String,
    @SerialName("url_referensi") val urlReferensi: String,
    @SerialName("catatan") val catatan: String
)

class ReferensiRepositoryImpl(private val supabase: SupabaseClient) : ReferensiRepository {

    private val table = supabase.postgrest["koleksi_referensi"]

    private fun getUserId(): String {
        return supabase.auth.currentUserOrNull()?.id
            ?: throw IllegalStateException("Pengguna belum login. Sesi tidak ditemukan.")
    }

    override suspend fun uploadPdfFile(bytes: ByteArray, fileName: String): String {
        val userId = getUserId()
        val sanitizedFileName = fileName.replace(Regex("[^a-zA-Z0-9._-]"), "_")
        val path = "$userId/${System.currentTimeMillis()}_$sanitizedFileName"
        val bucket = supabase.storage["referensi_pdf"]
        bucket.upload(path, bytes) {
            upsert = true
        }
        return bucket.publicUrl(path)
    }

    override suspend fun getSemuaReferensi(): Flow<List<Referensi>> = flow {
        val userId = supabase.auth.currentUserOrNull()?.id
        if (userId.isNullOrEmpty()) {
            emit(emptyList())
            return@flow
        }
        val referensiList = table.select {
            filter { eq("user_id", userId) }
            order("created_at", Order.DESCENDING)
        }.decodeList<Referensi>()
        emit(referensiList)
    }

    override suspend fun getReferensiByMataKuliah(mataKuliahId: String): List<Referensi> {
        val userId = supabase.auth.currentUserOrNull()?.id ?: return emptyList()
        return try {
            table.select {
                filter {
                    eq("user_id", userId)
                    eq("mata_kuliah_id", mataKuliahId)
                }
                order("created_at", Order.DESCENDING)
            }.decodeList<Referensi>()
        } catch (_: Exception) {
            // Fallback jika kolom mata_kuliah_id belum ada di Supabase database
            try {
                table.select {
                    filter { eq("user_id", userId) }
                    order("created_at", Order.DESCENDING)
                }.decodeList<Referensi>()
            } catch (_: Exception) {
                emptyList()
            }
        }
    }

    override suspend fun getReferensiById(id: Int): Referensi? {
        val userId = getUserId()
        return try {
            table.select {
                filter {
                    eq("id", id)
                    eq("user_id", userId)
                }
            }.decodeSingleOrNull<Referensi>()
        } catch (_: Exception) {
            null
        }
    }

    override suspend fun tambahReferensi(referensi: Referensi) {
        val userId = getUserId()
        val mkId = referensi.mataKuliahId?.ifBlank { null }
        try {
            val dto = ReferensiInsertDto(
                userId = userId,
                mataKuliahId = mkId,
                judul = referensi.judul,
                penulis = referensi.penulis,
                tahunTerbit = referensi.tahunTerbit,
                kategori = referensi.kategori,
                urlReferensi = referensi.urlReferensi,
                fileUrl = referensi.fileUrl,
                catatan = referensi.catatan
            )
            table.insert(dto)
        } catch (e: Exception) {
            if (e.message?.contains("mata_kuliah_id") == true || e.message?.contains("file_url") == true) {
                try {
                    val fallbackDto = ReferensiInsertDtoWithoutFileUrl(
                        userId = userId,
                        mataKuliahId = mkId,
                        judul = referensi.judul,
                        penulis = referensi.penulis,
                        tahunTerbit = referensi.tahunTerbit,
                        kategori = referensi.kategori,
                        urlReferensi = referensi.urlReferensi,
                        catatan = referensi.catatan
                    )
                    table.insert(fallbackDto)
                } catch (_: Exception) {
                    val plainDto = ReferensiInsertDtoPlain(
                        userId = userId,
                        judul = referensi.judul,
                        penulis = referensi.penulis,
                        tahunTerbit = referensi.tahunTerbit,
                        kategori = referensi.kategori,
                        urlReferensi = referensi.urlReferensi,
                        catatan = referensi.catatan
                    )
                    table.insert(plainDto)
                }
            } else {
                throw e
            }
        }
    }

    override suspend fun updateReferensi(referensi: Referensi) {
        val userId = getUserId()
        val item = referensi.copy(userId = userId)
        table.update(item) {
            filter {
                eq("id", referensi.id)
                eq("user_id", userId)
            }
        }
    }

    override suspend fun hapusReferensi(id: Int) {
        val userId = getUserId()
        table.delete {
            filter {
                eq("id", id)
                eq("user_id", userId)
            }
        }
    }

    // Mata Kuliah methods
    override suspend fun mataKuliah(semester: Int): List<MataKuliahCatatan> {
        val userId = supabase.auth.currentUserOrNull()?.id ?: return emptyList()
        return try {
            supabase.from("mata_kuliah")
                .select {
                    filter {
                        eq("user_id", userId)
                        eq("semester", semester)
                    }
                    order("nama", Order.ASCENDING)
                }
                .decodeList<MataKuliahDto>()
                .map { it.toDomain() }
        } catch (_: Exception) {
            emptyList()
        }
    }

    override suspend fun tambahMataKuliah(semester: Int, nama: String) {
        val userId = supabase.auth.currentUserOrNull()?.id ?: return
        try {
            supabase.from("mata_kuliah")
                .insert(
                    MataKuliahInsert(
                        userId = userId,
                        semester = semester,
                        nama = nama.trim()
                    )
                )
        } catch (_: Exception) {}
    }

    override suspend fun updateMataKuliah(id: String, nama: String) {
        val userId = supabase.auth.currentUserOrNull()?.id ?: return
        try {
            supabase.from("mata_kuliah")
                .update(
                    mapOf("nama" to nama.trim())
                ) {
                    filter {
                        eq("id", id)
                        eq("user_id", userId)
                    }
                }
        } catch (_: Exception) {}
    }

    override suspend fun hapusMataKuliah(id: String) {
        val userId = supabase.auth.currentUserOrNull()?.id ?: return
        try {
            supabase.from("mata_kuliah")
                .delete {
                    filter {
                        eq("id", id)
                        eq("user_id", userId)
                    }
                }
        } catch (_: Exception) {}
    }
}
