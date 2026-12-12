package com.example.projekakhirpam.presentation.catatan

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@Composable
fun CatatanFormScreen(
    mataKuliahNama: String,
    pertemuanNomor: Int,
    judul: String,
    isi: String,
    isEdit: Boolean,
    loading: Boolean,
    onJudulChange: (String) -> Unit,
    onIsiChange: (String) -> Unit,
    onSave: (String, String) -> Unit
) {
    Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Surface(shape = MaterialTheme.shapes.extraSmall, color = MaterialTheme.colorScheme.primaryContainer) {
                Text(mataKuliahNama.ifBlank { "Kuliah" }, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onPrimaryContainer, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
            }
            Text("Pertemuan $pertemuanNomor", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        OutlinedTextField(
            value = judul,
            onValueChange = onJudulChange,
            placeholder = { Text("Judul Catatan...") },
            singleLine = true,
            textStyle = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Color.Transparent, unfocusedBorderColor = Color.Transparent),
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = isi,
            onValueChange = onIsiChange,
            placeholder = { Text("Mulai menulis catatan di sini...") },
            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Color.Transparent, unfocusedBorderColor = Color.Transparent),
            modifier = Modifier.fillMaxWidth().weight(1f)
        )
        Surface(Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.small, color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f), border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))) {
            Row(Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 6.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(if (isEdit) "Perubahan belum disimpan" else "Catatan baru", style = MaterialTheme.typography.bodySmall)
                Button(enabled = !loading && judul.isNotBlank() && isi.isNotBlank(), onClick = { onSave(judul, isi) }, contentPadding = PaddingValues(horizontal = 14.dp, vertical = 4.dp), modifier = Modifier.height(34.dp)) {
                    Text(if (isEdit) "Perbarui" else "Simpan")
                }
            }
        }
    }
}
