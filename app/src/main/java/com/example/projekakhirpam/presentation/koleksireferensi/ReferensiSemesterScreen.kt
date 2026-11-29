package com.example.projekakhirpam.presentation.koleksireferensi

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForwardIos
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.School
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.projekakhirpam.presentation.components.aksaOutlinedTextFieldColors
import com.example.projekakhirpam.presentation.theme.AksaPalette

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReferensiSemesterScreen(
    viewModel: ReferensiViewModel,
    onNavigateToMataKuliah: (Int) -> Unit
) {
    val semesterList by viewModel.semesterList.collectAsState()
    val mataKuliahList by viewModel.mataKuliahList.collectAsState()
    val referensiList by viewModel.referensiList.collectAsState()

    var showAddDialog by remember { mutableStateOf(false) }
    var inputSemesterNum by remember { mutableStateOf("") }
    var dialogError by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        viewModel.loadReferensi()
    }

    Scaffold(
        containerColor = Color(0xFF121212),
        floatingActionButton = {
            Button(
                onClick = {
                    val nextSemester = (semesterList.maxOrNull() ?: 0) + 1
                    inputSemesterNum = nextSemester.toString()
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
                    contentDescription = "Tambah Semester",
                    tint = Color.Black
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Tambah Semester",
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
            // HEADER TITLE
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "Koleksi Referensi",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Text(
                    text = "Pilih semester untuk melihat daftar mata kuliah",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color(0xFFA0A0A0)
                )
            }

            // SEMESTER LIST CARDS
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(bottom = 80.dp)
            ) {
                items(semesterList) { sem ->
                    val mkCount = mataKuliahList.count { it.semester == sem }
                    val refCount = referensiList.count { it.semester == sem }

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onNavigateToMataKuliah(sem) },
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
                                        imageVector = Icons.Default.School,
                                        contentDescription = "Semester $sem",
                                        tint = AksaPalette.AksaYellow,
                                        modifier = Modifier.size(24.dp)
                                    )
                                }

                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text(
                                        text = "Semester $sem",
                                        style = MaterialTheme.typography.titleLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                    Text(
                                        text = "$mkCount Mata Kuliah · $refCount Referensi",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Color(0xFFA0A0A0)
                                    )
                                }
                            }

                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowForwardIos,
                                contentDescription = "Buka Semester $sem",
                                tint = Color(0xFF888888),
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }
        }
    }

    // DIALOG TAMBAH SEMESTER
    if (showAddDialog) {
        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            containerColor = Color(0xFF1E1E1E),
            title = {
                Text("Tambah Semester", color = Color.White, fontWeight = FontWeight.Bold)
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (dialogError != null) {
                        Text(dialogError ?: "", color = MaterialTheme.colorScheme.error)
                    }
                    OutlinedTextField(
                        value = inputSemesterNum,
                        onValueChange = {
                            inputSemesterNum = it
                            dialogError = null
                        },
                        label = { Text("Nomor Semester (mis. 9)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        colors = aksaOutlinedTextFieldColors(),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val num = inputSemesterNum.toIntOrNull()
                        if (num != null && num > 0) {
                            viewModel.tambahSemester(num)
                            showAddDialog = false
                            onNavigateToMataKuliah(num)
                        } else {
                            dialogError = "Masukkan nomor semester yang valid (angka > 0)"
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
