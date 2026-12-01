package com.example.projekakhirpam.presentation.koleksireferensi

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForwardIos
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.projekakhirpam.presentation.components.aksaOutlinedTextFieldColors
import com.example.projekakhirpam.presentation.theme.AksaPalette

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReferensiMataKuliahScreen(
    semester: Int,
    viewModel: ReferensiViewModel,
    onNavigateBack: () -> Unit,
    onNavigateToReferensiList: (semester: Int, matakuliah: String) -> Unit
) {
    val mataKuliahList by viewModel.mataKuliahList.collectAsState()
    val referensiList by viewModel.referensiList.collectAsState()

    var showAddDialog by remember { mutableStateOf(false) }
    var inputNamaMK by remember { mutableStateOf("") }
    var dialogError by remember { mutableStateOf<String?>(null) }

    val currentMataKuliah = remember(mataKuliahList, semester) {
        mataKuliahList.filter { it.semester == semester }
    }

    Scaffold(
        containerColor = Color(0xFF121212),
        topBar = {
            TopAppBar(
                title = { Text("Semester $semester", fontWeight = FontWeight.Bold, color = Color.White) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Kembali",
                            tint = Color.White
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF121212))
            )
        },
        floatingActionButton = {
            Button(
                onClick = {
                    inputNamaMK = ""
                    dialogError = null
                    showAddDialog = true
                },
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
                    contentDescription = "Tambah Mata Kuliah",
                    tint = Color.Black
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Tambah Mata Kuliah",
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
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "Daftar Mata Kuliah",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Text(
                    text = "Pilih mata kuliah untuk melihat dan menambah referensi",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color(0xFFA0A0A0)
                )
            }

            if (currentMataKuliah.isEmpty()) {
                Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                    Text(
                        text = "Belum ada mata kuliah di Semester $semester.\nTekan + Tambah Mata Kuliah untuk membuat.",
                        color = Color(0xFFA0A0A0),
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(bottom = 80.dp)
                ) {
                    items(currentMataKuliah) { mk ->
                        val refCount = referensiList.count {
                            it.semester == semester && it.mataKuliah.equals(mk.nama, ignoreCase = true)
                        }

                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onNavigateToReferensiList(semester, mk.nama) },
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1E1E)),
                            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF2A2A2A))
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(18.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(48.dp)
                                            .clip(RoundedCornerShape(14.dp))
                                            .background(Color(0xFF2C2812)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.MenuBook,
                                            contentDescription = mk.nama,
                                            tint = AksaPalette.AksaYellow,
                                            modifier = Modifier.size(24.dp)
                                        )
                                    }

                                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Text(
                                            text = mk.nama,
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = Color.White
                                        )
                                        Text(
                                            text = "Semester $semester · $refCount Referensi",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = Color(0xFFA0A0A0)
                                        )
                                    }
                                }

                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowForwardIos,
                                    contentDescription = "Buka ${mk.nama}",
                                    tint = Color(0xFF888888),
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // DIALOG TAMBAH MATA KULIAH
    if (showAddDialog) {
        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            containerColor = Color(0xFF1E1E1E),
            title = {
                Text("Tambah Mata Kuliah", color = Color.White, fontWeight = FontWeight.Bold)
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (dialogError != null) {
                        Text(dialogError ?: "", color = MaterialTheme.colorScheme.error)
                    }
                    OutlinedTextField(
                        value = inputNamaMK,
                        onValueChange = {
                            inputNamaMK = it
                            dialogError = null
                        },
                        label = { Text("Nama Mata Kuliah") },
                        placeholder = { Text("mis. Pemrograman Mobile") },
                        colors = aksaOutlinedTextFieldColors(),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (inputNamaMK.isNotBlank()) {
                            viewModel.tambahMataKuliah(semester, inputNamaMK)
                            showAddDialog = false
                            onNavigateToReferensiList(semester, inputNamaMK.trim())
                        } else {
                            dialogError = "Nama mata kuliah tidak boleh kosong"
                        }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AksaPalette.AksaYellow,
                        contentColor = Color.Black
                    )
                ) {
                    Text("Tambah", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) {
                    Text("Batal", color = Color.White)
                }
            }
        )
    }
}
