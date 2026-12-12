package com.example.projekakhirpam.presentation.catatan

import androidx.compose.runtime.saveable.Saver

sealed interface CatatanPage {
    data object Semester : CatatanPage
    data object MataKuliah : CatatanPage
    data object Pertemuan : CatatanPage
    data object List : CatatanPage
    data object Form : CatatanPage

    companion object {
        val Saver: Saver<CatatanPage, String> = Saver(
            save = { page -> page.toRoute() },
            restore = { route -> fromRoute(route) }
        )

        private fun CatatanPage.toRoute() = when (this) {
            Semester -> "semester"
            MataKuliah -> "matkul"
            Pertemuan -> "pertemuan"
            List -> "catatan"
            Form -> "form"
        }

        private fun fromRoute(route: String) = when (route) {
            "matkul" -> MataKuliah
            "pertemuan" -> Pertemuan
            "catatan" -> List
            "form" -> Form
            else -> Semester
        }
    }
}
