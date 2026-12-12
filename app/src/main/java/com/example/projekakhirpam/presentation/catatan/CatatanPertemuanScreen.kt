package com.example.projekakhirpam.presentation.catatan

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.projekakhirpam.domain.model.PertemuanCatatan

@Composable
fun CatatanPertemuanScreen(
    items: List<PertemuanCatatan>,
    isEditMode: Boolean,
    onAdd: () -> Unit,
    onItemClick: (PertemuanCatatan) -> Unit,
    onEdit: (PertemuanCatatan) -> Unit,
    onDelete: (PertemuanCatatan) -> Unit
) {
    Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text("Daftar Pertemuan", style = MaterialTheme.typography.labelLarge)
            TextButton(onClick = onAdd, modifier = Modifier.height(34.dp)) {
                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(14.dp))
                Text("Pertemuan", style = MaterialTheme.typography.labelSmall)
            }
        }
        if (items.isEmpty()) EmptyMessage("Belum Ada Pertemuan", "Tambahkan nomor pertemuan pertama.")
        LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp), contentPadding = PaddingValues(bottom = 20.dp)) {
            items(items, key = { it.id }) { item ->
                MeetingRow(
                    title = "Pertemuan ke-${item.nomor}",
                    subtitle = "Catatan materi sesi",
                    showEditControls = isEditMode,
                    onClick = { onItemClick(item) },
                    onEdit = { onEdit(item) },
                    onDelete = { onDelete(item) }
                )
            }
        }
    }
}
