package com.example.projekakhirpam.presentation.koleksireferensi

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.projekakhirpam.domain.model.Referensi
import com.example.projekakhirpam.presentation.components.aksaOutlinedTextFieldColors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReferensiListScreen(
    viewModel: ReferensiViewModel,
    onNavigateRoute: (String) -> Unit,
    onNavigateToDetail: (Int) -> Unit,
    onNavigateToAdd: () -> Unit
) {
    val referensiList by viewModel.referensiList.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val error by viewModel.error.collectAsState()

    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("Semua") }

    LaunchedEffect(Unit) {
        viewModel.loadReferensi()
    }

    val categories = remember(referensiList) {
        listOf("Semua") + referensiList.map { it.kategori }.filter { it.isNotBlank() }.distinct()
    }

    val filteredList = remember(referensiList, searchQuery, selectedCategory) {
        referensiList.filter { ref ->
            val matchesSearch = searchQuery.isBlank() ||
                ref.judul.contains(searchQuery, ignoreCase = true) ||
                ref.penulis.contains(searchQuery, ignoreCase = true) ||
                ref.kategori.contains(searchQuery, ignoreCase = true)
            val matchesCategory = selectedCategory == "Semua" || ref.kategori.equals(selectedCategory, ignoreCase = true)
            matchesSearch && matchesCategory
        }
    }

    Scaffold(
        topBar = { TopAppBar(title = { Text("Koleksi Referensi", fontWeight = FontWeight.Bold) }) },
        floatingActionButton = {
            FloatingActionButton(onClick = onNavigateToAdd) {
                Icon(Icons.Default.Add, contentDescription = "Tambah Referensi")
            }
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Search Bar
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Cari judul, penulis, atau kategori...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                singleLine = true,
                shape = MaterialTheme.shapes.small,
                colors = aksaOutlinedTextFieldColors(),
                modifier = Modifier.fillMaxWidth()
            )

            // Category Filter Chips
            if (categories.size > 1) {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(categories) { cat ->
                        FilterChip(
                            selected = selectedCategory == cat,
                            onClick = { selectedCategory = cat },
                            label = { Text(cat) }
                        )
                    }
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) {
                when {
                    isLoading -> CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                    error != null -> Column(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = error ?: "Gagal memuat referensi",
                            color = MaterialTheme.colorScheme.error
                        )
                        Button(onClick = { viewModel.loadReferensi() }) {
                            Text("Coba Lagi")
                        }
                    }
                    referensiList.isEmpty() -> Text(
                        text = "Belum ada referensi. Tekan + untuk menambahkan.",
                        modifier = Modifier.align(Alignment.Center)
                    )
                    filteredList.isEmpty() -> Text(
                        text = "Tidak ada referensi yang cocok dengan pencarian.",
                        modifier = Modifier.align(Alignment.Center)
                    )
                    else -> LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        contentPadding = PaddingValues(bottom = 20.dp)
                    ) {
                        items(filteredList, key = { it.id }) { referensi ->
                            ReferensiCard(referensi = referensi, onClick = { onNavigateToDetail(referensi.id) })
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ReferensiCard(referensi: Referensi, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = referensi.judul,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "Penulis: ${referensi.penulis}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (referensi.kategori.isNotBlank()) {
                        Surface(
                            shape = MaterialTheme.shapes.extraSmall,
                            color = MaterialTheme.colorScheme.primaryContainer
                        ) {
                            Text(
                                text = referensi.kategori,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                    if (referensi.tahunTerbit.isNotBlank()) {
                        Text(
                            text = "Tahun: ${referensi.tahunTerbit}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.outline
                        )
                    }
                }
            }

            if (!referensi.fileUrl.isNullOrBlank()) {
                Spacer(modifier = Modifier.width(12.dp))
                Icon(
                    imageVector = Icons.Default.PictureAsPdf,
                    contentDescription = "PDF Terlampir",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(24.dp)
                )
            }
        }
    }
}
