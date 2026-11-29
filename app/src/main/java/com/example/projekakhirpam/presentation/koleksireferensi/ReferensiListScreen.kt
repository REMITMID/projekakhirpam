package com.example.projekakhirpam.presentation.koleksireferensi

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.projekakhirpam.domain.model.Referensi
import com.example.projekakhirpam.presentation.theme.AksaPalette

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReferensiListScreen(
    semester: Int? = null,
    mataKuliah: String? = null,
    viewModel: ReferensiViewModel,
    onNavigateBack: (() -> Unit)? = null,
    onNavigateRoute: (String) -> Unit,
    onNavigateToDetail: (Int) -> Unit,
    onNavigateToAdd: () -> Unit
) {
    val referensiList by viewModel.referensiList.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val error by viewModel.error.collectAsState()

    var searchQuery by remember { mutableStateOf("") }
    var selectedFilter by remember { mutableStateOf("Semua") }

    val filterOptions = listOf("Semua", "Jurnal", "Buku", "Web", "PDF")

    LaunchedEffect(Unit) {
        viewModel.loadReferensi()
    }

    val filteredList = remember(referensiList, searchQuery, selectedFilter, semester, mataKuliah) {
        referensiList.filter { item ->
            val matchesSemester = semester == null || item.semester == null || item.semester == semester
            val matchesMK = mataKuliah.isNullOrBlank() || item.mataKuliah.isNullOrBlank() || item.mataKuliah.equals(mataKuliah, ignoreCase = true)

            val matchesQuery = searchQuery.isBlank() ||
                    item.judul.contains(searchQuery, ignoreCase = true) ||
                    item.penulis.contains(searchQuery, ignoreCase = true)

            val matchesFilter = when (selectedFilter) {
                "Semua" -> true
                "PDF" -> !item.fileUrl.isNullOrBlank()
                else -> item.kategori.equals(selectedFilter, ignoreCase = true)
            }

            matchesSemester && matchesMK && matchesQuery && matchesFilter
        }
    }

    Scaffold(
        containerColor = Color(0xFF121212),
        topBar = {
            if (onNavigateBack != null || !mataKuliah.isNullOrBlank()) {
                TopAppBar(
                    title = {
                        Column {
                            Text(
                                text = mataKuliah ?: "Koleksi Referensi",
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                            if (semester != null) {
                                Text(
                                    text = "Semester $semester",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color(0xFFA0A0A0)
                                )
                            }
                        }
                    },
                    navigationIcon = {
                        if (onNavigateBack != null) {
                            IconButton(onClick = onNavigateBack) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = "Kembali",
                                    tint = Color.White
                                )
                            }
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF121212))
                )
            }
        },
        floatingActionButton = {
            Button(
                onClick = onNavigateToAdd,
                colors = ButtonDefaults.buttonColors(
                    containerColor = AksaPalette.AksaYellow,
                    contentColor = Color.Black
                ),
                shape = CircleShape,
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
                elevation = ButtonDefaults.buttonElevation(defaultElevation = 6.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Tambah Referensi",
                    tint = Color.Black
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Tambah",
                    fontWeight = FontWeight.Bold,
                    color = Color.Black,
                    style = MaterialTheme.typography.titleMedium
                )
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // HEADER TITLE & SUBTITLE (IF NOT IN TOP BAR)
            if (onNavigateBack == null && mataKuliah.isNullOrBlank()) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "Koleksi Referensi",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Text(
                        text = "Simpan link dan PDF dalam satu tempat",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color(0xFFA0A0A0)
                    )
                }
            }

            // SEARCH BAR
            TextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = {
                    Text(
                        text = "Cari judul atau penulis",
                        color = Color(0xFF888888),
                        style = MaterialTheme.typography.bodyMedium
                    )
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = "Cari",
                        tint = Color(0xFF888888)
                    )
                },
                singleLine = true,
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = Color(0xFF202020),
                    unfocusedContainerColor = Color(0xFF202020),
                    disabledContainerColor = Color(0xFF202020),
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent,
                    disabledIndicatorColor = Color.Transparent,
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White
                ),
                shape = CircleShape,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
            )

            // FILTER CHIPS (HORIZONTALLY SCROLLABLE)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                filterOptions.forEach { option ->
                    val isSelected = selectedFilter.equals(option, ignoreCase = true)
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(
                                if (isSelected) AksaPalette.AksaYellow else Color(0xFF262626)
                            )
                            .clickable { selectedFilter = option }
                            .padding(horizontal = 18.dp, vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = option,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            color = if (isSelected) Color.Black else Color.White
                        )
                    }
                }
            }

            // CONTENT / LIST
            Box(modifier = Modifier.weight(1f)) {
                when {
                    isLoading -> CircularProgressIndicator(
                        modifier = Modifier.align(Alignment.Center),
                        color = AksaPalette.AksaYellow
                    )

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
                        Button(
                            onClick = { viewModel.loadReferensi() },
                            colors = ButtonDefaults.buttonColors(containerColor = AksaPalette.AksaYellow, contentColor = Color.Black)
                        ) {
                            Text("Coba Lagi", fontWeight = FontWeight.Bold)
                        }
                    }

                    filteredList.isEmpty() -> Text(
                        text = if (searchQuery.isNotBlank() || selectedFilter != "Semua")
                            "Tidak ada referensi yang sesuai."
                        else "Belum ada referensi. Tekan + Tambah untuk membuat.",
                        color = Color(0xFFA0A0A0),
                        modifier = Modifier.align(Alignment.Center)
                    )

                    else -> LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        contentPadding = PaddingValues(bottom = 80.dp)
                    ) {
                        items(filteredList, key = { it.id }) { referensi ->
                            ReferensiCardItem(
                                referensi = referensi,
                                onClick = { onNavigateToDetail(referensi.id) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ReferensiCardItem(referensi: Referensi, onClick: () -> Unit) {
    val isPdf = !referensi.fileUrl.isNullOrBlank()

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1E1E)),
        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF2A2A2A))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // ICON CONTAINER
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color(0xFF2C2812)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (isPdf) Icons.Default.Description else Icons.Default.Link,
                    contentDescription = if (isPdf) "PDF" else "Link",
                    tint = AksaPalette.AksaYellow,
                    modifier = Modifier.size(24.dp)
                )
            }

            // CONTENT COLUMN
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = referensi.judul,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )

                Text(
                    text = "Penulis ${referensi.penulis}${if (referensi.tahunTerbit.isNotBlank()) " · ${referensi.tahunTerbit}" else ""}",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFFA0A0A0)
                )

                Spacer(modifier = Modifier.height(2.dp))

                // BADGES ROW
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    if (referensi.kategori.isNotBlank()) {
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(Color(0xFF2C2710))
                                .padding(horizontal = 10.dp, vertical = 3.dp)
                        ) {
                            Text(
                                text = referensi.kategori,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = AksaPalette.AksaYellow
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(Color(0xFF2A2A2A))
                            .padding(horizontal = 10.dp, vertical = 3.dp)
                    ) {
                        Text(
                            text = if (isPdf) "PDF" else "Link",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Medium,
                            color = Color(0xFFDDDDDD)
                        )
                    }
                }
            }
        }
    }
}
