package com.example.projekakhirpam.presentation.catatan

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.projekakhirpam.domain.model.CatatanAkademik
import com.example.projekakhirpam.presentation.components.aksaOutlinedTextFieldColors

@Composable
fun CatatanListScreen(
    items: List<CatatanAkademik>,
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    onAdd: () -> Unit,
    onItemClick: (CatatanAkademik) -> Unit,
    onDelete: (CatatanAkademik) -> Unit
) {
    val filtered = if (searchQuery.isBlank()) items else items.filter {
        it.judul.contains(searchQuery, ignoreCase = true) || it.isi.contains(searchQuery, ignoreCase = true)
    }
    Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = onSearchQueryChange,
                placeholder = { Text("Cari judul catatan...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, modifier = Modifier.size(18.dp)) },
                singleLine = true,
                colors = aksaOutlinedTextFieldColors(),
                modifier = Modifier.weight(1f)
            )
            Button(onClick = onAdd, contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp)) {
                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(14.dp))
                Text("Baru")
            }
        }
        if (filtered.isEmpty()) EmptyMessage("Catatan Tidak Ditemukan", if (searchQuery.isBlank()) "Belum ada catatan untuk pertemuan ini." else "Tidak ada catatan dengan judul '$searchQuery'.")
        LazyColumn(Modifier.weight(1f), contentPadding = PaddingValues(bottom = 20.dp)) {
            items(filtered, key = { it.id }) { item ->
                CatatanItem(item, { onItemClick(item) }, { onDelete(item) })
            }
        }
    }
}
