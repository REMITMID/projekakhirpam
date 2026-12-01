package com.example.projekakhirpam.presentation.koleksireferensi

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Today
import androidx.compose.material3.*
import com.example.projekakhirpam.presentation.components.aksaOutlinedTextFieldColors

import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable

import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

import com.example.projekakhirpam.domain.model.MataKuliahCatatan
import com.example.projekakhirpam.domain.model.Referensi

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReferensiFeatureScreen(
    viewModel: ReferensiViewModel,
    onNavigateRoute: (String) -> Unit,
    onNavigateToDetail: (Int) -> Unit,
    onNavigateToAdd: (String) -> Unit
) {
    val state by viewModel.ui.collectAsState()

    var page by rememberSaveable { mutableStateOf("semester") }
    var mataKuliahId by rememberSaveable { mutableStateOf("") }
    var mataKuliahNama by rememberSaveable { mutableStateOf("") }
    var dialog by remember { mutableStateOf("") }

    var inputSingkatan by remember { mutableStateOf("") }
    var inputNamaMatkul by remember { mutableStateOf("") }

    var hapusId by remember { mutableStateOf("") }
    var editId by remember { mutableStateOf("") }
    var semesterHapus by rememberSaveable { mutableIntStateOf(0) }

    var searchQuery by rememberSaveable { mutableStateOf("") }
    var isEditMode by rememberSaveable { mutableStateOf(false) }

    var maxSemester by rememberSaveable { mutableIntStateOf(8) }

    LaunchedEffect(maxSemester) {
        viewModel.loadAllSemestersMataKuliah(maxSemester)
    }

    LaunchedEffect(Unit) {
        viewModel.pilihSemester(1)
        viewModel.loadReferensi()
    }

    fun kembali() {
        page = when (page) {
            "matkul" -> "semester"
            "referensi" -> "matkul"
            else -> "semester"
        }
    }

    BackHandler(page != "semester") {
        kembali()
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        when (page) {
                            "semester" -> "Koleksi Referensi"
                            "matkul" -> mataKuliahNama.ifBlank { "Semester ${state.semester}" }
                            else -> mataKuliahNama.ifBlank { "Daftar Referensi" }
                        },
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    if (page != "semester") {
                        IconButton(onClick = { kembali() }) {
                            Icon(
                                Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Kembali",
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                },
                actions = {
                    if (page == "matkul") {
                        IconButton(onClick = { isEditMode = !isEditMode }) {
                            Icon(
                                imageVector = if (isEditMode) Icons.Default.Edit else Icons.Default.MoreVert,
                                contentDescription = "Mode Edit",
                                modifier = Modifier.size(20.dp),
                                tint = if (isEditMode) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        }
    ) { padding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .imePadding()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Breadcrumb
            Surface(
                shape = MaterialTheme.shapes.extraSmall,
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Referensi", style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp), color = MaterialTheme.colorScheme.onSurfaceVariant)
                    if (page != "semester") {
                        Text("/", style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp), color = MaterialTheme.colorScheme.outline)
                        Text("Sem ${state.semester}", style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp), color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    if (page == "referensi") {
                        Text("/", style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp), color = MaterialTheme.colorScheme.outline)
                        Text(mataKuliahNama, style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp), color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
            }

            if (state.loading) {
                LinearProgressIndicator(
                    modifier = Modifier.fillMaxWidth().height(2.dp).padding(bottom = 2.dp)
                )
            }

            state.error?.let { error ->
                Surface(
                    shape = MaterialTheme.shapes.small,
                    color = MaterialTheme.colorScheme.errorContainer,
                    modifier = Modifier.fillMaxWidth().padding(bottom = 4.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = error,
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.weight(1f)
                        )
                        TextButton(onClick = { viewModel.bersihkanError() }) {
                            Text("Tutup", color = MaterialTheme.colorScheme.onErrorContainer, style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
            }

            when (page) {
                // =========================
                // HALAMAN SEMESTER
                // =========================
                "semester" -> {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                "Pilih Semester",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            TextButton(
                                onClick = { maxSemester += 1 },
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                modifier = Modifier.height(30.dp)
                            ) {
                                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(14.dp))
                                Spacer(Modifier.width(2.dp))
                                Text("Tambah Semester", style = MaterialTheme.typography.labelSmall)
                            }
                        }

                        val semesterCardColors = listOf(
                            Color(0xFFE27D60),
                            Color(0xFF85BC63),
                            Color(0xFFE8A87C),
                            Color(0xFF41B3A3),
                            Color(0xFFC38D9E),
                            Color(0xFF4A89DC)
                        )

                        LazyColumn(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            contentPadding = PaddingValues(bottom = 20.dp)
                        ) {
                            items((1..maxSemester).toList(), key = { it }) { semester ->
                                val cardColor = semesterCardColors[(semester - 1) % semesterCardColors.size]
                                val subjects = state.semesterMataKuliahMap[semester] ?: emptyList()

                                ModernSemesterCardForRef(
                                    semester = semester,
                                    subjects = subjects,
                                    cardColor = cardColor,
                                    onSemesterClick = {
                                        viewModel.pilihSemester(semester)
                                        page = "matkul"
                                    },
                                    onSubjectClick = { sub ->
                                        mataKuliahId = sub.id
                                        mataKuliahNama = sub.nama
                                        viewModel.pilihSemester(semester)
                                        viewModel.bukaMataKuliah(sub.id)
                                        page = "referensi"
                                    },
                                    onDeleteSemester = {
                                        semesterHapus = semester
                                        dialog = "hapus_semester"
                                    }
                                )
                            }
                        }
                    }
                }

                // =========================
                // HALAMAN MATA KULIAH
                // =========================
                "matkul" -> {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                "Mata Kuliah Semester ${state.semester}" + if (isEditMode) " (Mode Edit)" else "",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = if (isEditMode) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Button(
                                onClick = {
                                    inputSingkatan = ""
                                    inputNamaMatkul = ""
                                    editId = ""
                                    dialog = "tambah_matkul"
                                },
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                                shape = MaterialTheme.shapes.small,
                                modifier = Modifier.height(30.dp)
                            ) {
                                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(14.dp))
                                Spacer(Modifier.width(2.dp))
                                Text("Tambah", style = MaterialTheme.typography.labelSmall)
                            }
                        }

                        if (state.mataKuliah.isEmpty()) {
                            EmptyMessage(
                                title = "Belum Ada Mata Kuliah",
                                subtitle = "Tambahkan mata kuliah untuk semester ${state.semester}."
                            )
                        }

                        val modernCardColors = listOf(
                            Color(0xFF6366F1),
                            Color(0xFFF97316),
                            Color(0xFF10B981),
                            Color(0xFF3B82F6),
                            Color(0xFF8B5CF6),
                            Color(0xFFEC4899)
                        )

                        LazyColumn(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            contentPadding = PaddingValues(bottom = 20.dp)
                        ) {
                            items(state.mataKuliah, key = { it.id }) { mk ->
                                val cardColor = modernCardColors[Math.abs(mk.nama.hashCode()) % modernCardColors.size]
                                val parts = mk.nama.split(Regex(" [-:] "), limit = 2)
                                val singkatan = if (parts.size > 1) parts[0].trim() else mk.nama.take(3).uppercase()
                                val namaLengkap = if (parts.size > 1) parts[1].trim() else mk.nama

                                ModernSubjectCardForRef(
                                    singkatan = singkatan,
                                    namaLengkap = namaLengkap,
                                    subtitle = "Kelola referensi materi",
                                    cardColor = cardColor,
                                    showEditControls = isEditMode,
                                    onClick = {
                                        mataKuliahId = mk.id
                                        mataKuliahNama = mk.nama
                                        viewModel.bukaMataKuliah(mk.id)
                                        page = "referensi"
                                    },
                                    onEdit = {
                                        editId = mk.id
                                        inputSingkatan = singkatan
                                        inputNamaMatkul = namaLengkap
                                        dialog = "edit_matkul"
                                    },
                                    onDelete = {
                                        hapusId = mk.id
                                        dialog = "hapus_matkul"
                                    }
                                )
                            }
                        }
                    }
                }

                // =========================
                // HALAMAN REFERENSI
                // =========================
                "referensi" -> {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedTextField(
                                value = searchQuery,
                                onValueChange = { searchQuery = it },
                                placeholder = { Text("Cari judul referensi...", style = MaterialTheme.typography.bodySmall) },
                                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, modifier = Modifier.size(18.dp)) },
                                singleLine = true,
                                shape = MaterialTheme.shapes.small,
                                textStyle = MaterialTheme.typography.bodyMedium,
                                colors = aksaOutlinedTextFieldColors(),
                                modifier = Modifier.weight(1f)
                            )
                            Spacer(Modifier.width(8.dp))
                            Button(
                                onClick = { onNavigateToAdd(mataKuliahId) },
                                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                                shape = MaterialTheme.shapes.small
                            ) {
                                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(14.dp))
                                Spacer(Modifier.width(2.dp))
                                Text("Baru", style = MaterialTheme.typography.labelMedium)
                            }
                        }

                        val filteredList = if (searchQuery.isBlank()) {
                            state.referensiList
                        } else {
                            state.referensiList.filter { it.judul.contains(searchQuery, ignoreCase = true) }
                        }

                        if (filteredList.isEmpty()) {
                            EmptyMessage(
                                title = "Referensi Tidak Ditemukan",
                                subtitle = if (searchQuery.isBlank()) "Belum ada referensi untuk mata kuliah ini." else "Tidak ada referensi dengan judul '$searchQuery'."
                            )
                        }

                        LazyColumn(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            contentPadding = PaddingValues(bottom = 20.dp)
                        ) {
                            items(filteredList, key = { it.id }) { referensi ->
                                Card(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { onNavigateToDetail(referensi.id) },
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

                                        IconButton(
                                            onClick = {
                                                hapusId = referensi.id.toString()
                                                dialog = "hapus_referensi"
                                            },
                                            modifier = Modifier.size(28.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Delete,
                                                contentDescription = "Hapus",
                                                tint = MaterialTheme.colorScheme.outline,
                                                modifier = Modifier.size(14.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // =========================
    // DIALOG KONFIRMASI
    // =========================
    if (dialog.isNotEmpty()) {
        val kind = dialog
        val isTambah = kind.startsWith("tambah")
        val isEdit = kind.startsWith("edit")
        val isHapusSemester = kind == "hapus_semester"

        AlertDialog(
            onDismissRequest = { dialog = "" },
            shape = MaterialTheme.shapes.large,
            title = {
                Text(
                    when (kind) {
                        "tambah_matkul" -> "Tambah Mata Kuliah"
                        "edit_matkul" -> "Edit Mata Kuliah"
                        "hapus_semester" -> "Hapus Semester $semesterHapus"
                        "hapus_matkul" -> "Hapus Mata Kuliah"
                        "hapus_referensi" -> "Hapus Referensi"
                        else -> "Konfirmasi"
                    },
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                if (isTambah || isEdit) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedTextField(
                            value = inputSingkatan,
                            onValueChange = { inputSingkatan = it },
                            label = { Text("Singkatan (misal: PBO)") },
                            singleLine = true,
                            colors = aksaOutlinedTextFieldColors(),
                            shape = MaterialTheme.shapes.medium,
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = inputNamaMatkul,
                            onValueChange = { inputNamaMatkul = it },
                            label = { Text("Nama Lengkap Mata Kuliah") },
                            singleLine = true,
                            colors = aksaOutlinedTextFieldColors(),
                            shape = MaterialTheme.shapes.medium,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                } else if (isHapusSemester) {
                    Text(
                        "Apakah Anda yakin ingin menghapus Semester $semesterHapus dari daftar?",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    Text(
                        "Item ini akan dihapus permanen. Aksi ini tidak dapat dibatalkan.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            },
            confirmButton = {
                Button(
                    enabled = !state.loading,
                    onClick = {
                        when (kind) {
                            "tambah_matkul" -> {
                                val combinedName = if (inputSingkatan.isNotBlank()) "${inputSingkatan.trim()} - ${inputNamaMatkul.trim()}" else inputNamaMatkul.trim()
                                viewModel.tambahMataKuliah(combinedName) { dialog = "" }
                            }
                            "edit_matkul" -> {
                                val combinedName = if (inputSingkatan.isNotBlank()) "${inputSingkatan.trim()} - ${inputNamaMatkul.trim()}" else inputNamaMatkul.trim()
                                viewModel.updateMataKuliah(editId, combinedName) { dialog = "" }
                            }
                            "hapus_semester" -> {
                                if (maxSemester > 1) {
                                    maxSemester -= 1
                                }
                                dialog = ""
                            }
                            "hapus_matkul" -> {
                                viewModel.hapusMataKuliah(hapusId) { dialog = "" }
                            }
                            "hapus_referensi" -> {
                                hapusId.toIntOrNull()?.let { refId ->
                                    viewModel.hapusReferensi(refId) {
                                        viewModel.bukaMataKuliah(mataKuliahId)
                                        dialog = ""
                                    }
                                } ?: run {
                                    dialog = ""
                                }
                            }
                        }
                    },
                    shape = MaterialTheme.shapes.small,
                    colors = if (isTambah || isEdit)
                        ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary, contentColor = Color.White)
                    else
                        ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error, contentColor = Color.White)
                ) {
                    Text(if (isTambah || isEdit) "Simpan" else "Hapus", color = Color.White, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { dialog = "" }) {
                    Text("Batal")
                }
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ModernSemesterCardForRef(
    semester: Int,
    subjects: List<MataKuliahCatatan>,
    cardColor: Color,
    onSemesterClick: () -> Unit,
    onSubjectClick: (MataKuliahCatatan) -> Unit,
    onDeleteSemester: () -> Unit
) {
    val dismissState = rememberSwipeToDismissBoxState(
        confirmValueChange = { dismissValue ->
            if (dismissValue == SwipeToDismissBoxValue.EndToStart) {
                onDeleteSemester()
                false
            } else {
                false
            }
        }
    )

    SwipeToDismissBox(
        state = dismissState,
        enableDismissFromStartToEnd = false,
        backgroundContent = {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.error, shape = MaterialTheme.shapes.large)
                    .padding(horizontal = 24.dp),
                contentAlignment = Alignment.CenterEnd
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Hapus", color = Color.White, fontWeight = FontWeight.Bold)
                    Icon(Icons.Default.Delete, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
                }
            }
        }
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.large,
            colors = CardDefaults.cardColors(containerColor = cardColor),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier
                        .weight(0.38f)
                        .clickable(onClick = onSemesterClick)
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        "Semester $semester",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Text(
                        "${subjects.size} Matkul",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.85f)
                    )
                }

                Box(
                    modifier = Modifier
                        .width(1.dp)
                        .height(90.dp)
                        .background(Color.White.copy(alpha = 0.3f))
                )

                Column(
                    modifier = Modifier
                        .weight(0.62f)
                        .background(Color.Black.copy(alpha = 0.12f))
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (subjects.isEmpty()) {
                        Text(
                            "Belum ada mata kuliah",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.7f),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable(onClick = onSemesterClick)
                                .padding(vertical = 8.dp)
                        )
                    } else {
                        subjects.take(3).forEach { sub ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onSubjectClick(sub) }
                                    .padding(vertical = 4.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    sub.nama,
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Color.White,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                Icon(
                                    imageVector = Icons.Default.ChevronRight,
                                    contentDescription = null,
                                    tint = Color.White.copy(alpha = 0.8f),
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ModernSubjectCardForRef(
    singkatan: String,
    namaLengkap: String,
    subtitle: String,
    cardColor: Color,
    showEditControls: Boolean,
    onClick: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = cardColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier.weight(1f),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = MaterialTheme.shapes.small,
                    color = Color.White.copy(alpha = 0.2f),
                    modifier = Modifier.size(44.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(singkatan, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold, color = Color.White)
                    }
                }
                Column(verticalArrangement = Arrangement.spacedBy(2.dp), modifier = Modifier.weight(1f)) {
                    Text(namaLengkap, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = Color.White, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(subtitle, style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = 0.8f), maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }

            if (showEditControls) {
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    IconButton(onClick = onEdit, modifier = Modifier.size(32.dp)) {
                        Icon(Icons.Default.Edit, contentDescription = "Edit", tint = Color.White, modifier = Modifier.size(16.dp))
                    }
                    IconButton(onClick = onDelete, modifier = Modifier.size(32.dp)) {
                        Icon(Icons.Default.Delete, contentDescription = "Hapus", tint = Color.White, modifier = Modifier.size(16.dp))
                    }
                }
            } else {
                Icon(Icons.Default.ChevronRight, contentDescription = null, tint = Color.White.copy(alpha = 0.8f), modifier = Modifier.size(20.dp))
            }
        }
    }
}

@Composable
private fun EmptyMessage(title: String, subtitle: String) {
    Surface(
        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.outline, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
        }
    }
}
