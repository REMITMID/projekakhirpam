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
import com.example.projekakhirpam.domain.model.MataKuliahCatatan

@Composable
fun CatatanMataKuliahScreen(
    semester: Int,
    items: List<MataKuliahCatatan>,
    isEditMode: Boolean,
    onAdd: () -> Unit,
    onItemClick: (MataKuliahCatatan) -> Unit,
    onEdit: (MataKuliahCatatan) -> Unit,
    onDelete: (MataKuliahCatatan) -> Unit
) {
    Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text("Mata Kuliah Semester $semester", style = MaterialTheme.typography.labelLarge)
            Button(onClick = onAdd, modifier = Modifier.height(34.dp), contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)) {
                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(14.dp))
                Text("Tambah", style = MaterialTheme.typography.labelSmall)
            }
        }
        if (items.isEmpty()) EmptyMessage("Belum Ada Mata Kuliah", "Tambahkan mata kuliah untuk semester $semester.")
        LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(10.dp), contentPadding = PaddingValues(bottom = 20.dp)) {
            items(items, key = { it.id }) { item ->
                SubjectCard(item, isEditMode, { onItemClick(item) }, { onEdit(item) }, { onDelete(item) })
            }
        }
    }
}
