package com.example.projekakhirpam.presentation.catatan

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.projekakhirpam.presentation.components.aksaOutlinedTextFieldColors

@Composable
fun CatatanDialogHost(
    dialog: CatatanDialog,
    loading: Boolean,
    inputSemester: String,
    inputSingkatan: String,
    inputNamaMatkul: String,
    inputNomorPertemuan: String,
    onSemesterChange: (String) -> Unit,
    onSingkatanChange: (String) -> Unit,
    onNamaMatkulChange: (String) -> Unit,
    onNomorPertemuanChange: (String) -> Unit,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    val isTambah = dialog is CatatanDialog.TambahSemester || dialog is CatatanDialog.TambahMataKuliah || dialog is CatatanDialog.TambahPertemuan
    val isEdit = dialog is CatatanDialog.EditMataKuliah || dialog is CatatanDialog.EditPertemuan

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                when (dialog) {
                    CatatanDialog.TambahSemester -> "Tambah Semester"
                    CatatanDialog.KeluarForm -> "Buang perubahan?"
                    CatatanDialog.TambahMataKuliah -> "Tambah Mata Kuliah"
                    is CatatanDialog.EditMataKuliah -> "Edit Mata Kuliah"
                    CatatanDialog.TambahPertemuan -> "Tambah Pertemuan"
                    is CatatanDialog.EditPertemuan -> "Edit Nomor Pertemuan"
                    is CatatanDialog.HapusSemester -> "Hapus Semester ${dialog.semester}"
                    else -> "Konfirmasi Hapus"
                },
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            when {
                dialog is CatatanDialog.TambahSemester -> OutlinedTextField(
                    value = inputSemester,
                    onValueChange = { onSemesterChange(it.filter(Char::isDigit).take(1)) },
                    label = { Text("Nomor Semester") },
                    placeholder = { Text("1 sampai 8") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    colors = aksaOutlinedTextFieldColors(),
                    modifier = Modifier.fillMaxWidth()
                )
                dialog is CatatanDialog.KeluarForm -> Text("Tulisan yang belum disimpan akan hilang. Anda yakin ingin keluar?")
                isTambah || isEdit -> Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    if (dialog is CatatanDialog.TambahMataKuliah || dialog is CatatanDialog.EditMataKuliah) {
                        OutlinedTextField(value = inputSingkatan, onValueChange = onSingkatanChange, label = { Text("Singkatan (misal: PBO)") }, singleLine = true, colors = aksaOutlinedTextFieldColors(), modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(value = inputNamaMatkul, onValueChange = onNamaMatkulChange, label = { Text("Nama Lengkap Mata Kuliah") }, singleLine = true, colors = aksaOutlinedTextFieldColors(), modifier = Modifier.fillMaxWidth())
                    } else {
                        OutlinedTextField(value = inputNomorPertemuan, onValueChange = onNomorPertemuanChange, label = { Text("Nomor Pertemuan (angka)") }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), colors = aksaOutlinedTextFieldColors(), modifier = Modifier.fillMaxWidth())
                    }
                }
                dialog is CatatanDialog.HapusSemester -> Text("Apakah Anda yakin ingin menghapus Semester ${dialog.semester} dari daftar?")
                else -> Text("Item ini akan dihapus permanen. Aksi ini tidak dapat dibatalkan.")
            }
        },
        confirmButton = {
            Button(
                enabled = !loading,
                onClick = onConfirm,
                colors = if (isTambah || isEdit) ButtonDefaults.buttonColors() else ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
            ) { Text(if (dialog is CatatanDialog.KeluarForm) "Buang" else if (isTambah || isEdit) "Simpan" else "Hapus") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Batal") } }
    )
}
