package com.example.projekakhirpam.presentation.catatan

sealed interface CatatanDialog {
    data object TambahSemester : CatatanDialog
    data object TambahMataKuliah : CatatanDialog
    data class EditMataKuliah(val id: String) : CatatanDialog
    data object TambahPertemuan : CatatanDialog
    data class EditPertemuan(val id: String) : CatatanDialog
    data class HapusSemester(val semester: Int) : CatatanDialog
    data class HapusMataKuliah(val id: String) : CatatanDialog
    data class HapusPertemuan(val id: String) : CatatanDialog
    data class HapusCatatan(val id: String) : CatatanDialog
    data object KeluarForm : CatatanDialog
}
