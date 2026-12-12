package com.example.projekakhirpam.presentation.catatan

import com.example.projekakhirpam.domain.model.CatatanAkademik
import com.example.projekakhirpam.domain.model.MataKuliahCatatan
import com.example.projekakhirpam.domain.model.PertemuanCatatan

data class CatatanUiState(
    val semester: Int = 1,
    val mataKuliah: List<MataKuliahCatatan> = emptyList(),
    val semesterMataKuliahMap: Map<Int, List<MataKuliahCatatan>> = emptyMap(),
    val pertemuan: List<PertemuanCatatan> = emptyList(),
    val catatan: List<CatatanAkademik> = emptyList(),
    val loading: Boolean = false,
    val error: String? = null
)
