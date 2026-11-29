package com.example.projekakhirpam.presentation.catatan

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Notes
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Today
import androidx.compose.material3.*
import com.example.projekakhirpam.presentation.components.aksaOutlinedTextFieldColors

import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable

import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel

import com.example.projekakhirpam.domain.model.MataKuliahCatatan
import com.example.projekakhirpam.domain.repository.CatatanRepository

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CatatanFeatureScreen(
    repository: CatatanRepository,
    onNavigateRoute: (String) -> Unit
) {

    // Inisialisasi ViewModel
    val vm: CatatanViewModel = viewModel(
        factory = remember(repository) {
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return CatatanViewModel(repository) as T
                }
            }
        }
    )

    val state by vm.ui.collectAsState()

    // State navigasi lokal fitur
    var page by rememberSaveable { mutableStateOf("semester") }
    var mataKuliahId by rememberSaveable { mutableStateOf("") }
    var mataKuliahNama by rememberSaveable { mutableStateOf("") }
    var pertemuanId by rememberSaveable { mutableStateOf("") }
    var pertemuanNomor by rememberSaveable { mutableIntStateOf(0) }
    var catatanEditId by rememberSaveable { mutableStateOf<String?>(null) }
    var judul by rememberSaveable { mutableStateOf("") }
    var isi by rememberSaveable { mutableStateOf("") }
    var dialog by remember { mutableStateOf("") }
    var input by remember { mutableStateOf("") }
    var hapusId by remember { mutableStateOf("") }

    // Semester count template (default 8, bisa ditambah dinamis)
    var maxSemester by rememberSaveable { mutableIntStateOf(8) }

    // Muat mata kuliah untuk semua semester pada awal atau saat maxSemester bertambah
    LaunchedEffect(maxSemester) {
        vm.loadAllSemestersMataKuliah(maxSemester)
    }

    // Memuat mata kuliah semester awal atau catatan dari shortcut
    LaunchedEffect(Unit) {
        val recentNote = RecentCatatanStore.consumeOpenRequest()
        if (recentNote == null) {
            vm.pilihSemester(1)
        } else {
            mataKuliahId = recentNote.mataKuliahId
            mataKuliahNama = recentNote.mataKuliahNama
            pertemuanId = recentNote.pertemuanId
            pertemuanNomor = recentNote.pertemuanNomor
            catatanEditId = recentNote.id
            judul = recentNote.judul
            isi = recentNote.isi
            page = "form"
            vm.bukaCatatanLangsung(
                semester = recentNote.semester,
                mataKuliahId = recentNote.mataKuliahId,
                pertemuanId = recentNote.pertemuanId
            )
        }
    }

    // Navigasi kembali
    fun kembali() {
        page = when (page) {
            "matkul" -> "semester"
            "pertemuan" -> "matkul"
            "catatan" -> "pertemuan"
            "form" -> "catatan"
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
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                "Catatan",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            if (page != "semester") {
                                Text("/", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.outline)
                                Text(
                                    "Semester ${state.semester}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            if (page == "pertemuan" || page == "catatan" || page == "form") {
                                Text("/", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.outline)
                                Text(
                                    mataKuliahNama,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            if (page == "catatan" || page == "form") {
                                Text("/", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.outline)
                                Text(
                                    "P.$pertemuanNomor",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                        Text(
                            when (page) {
                                "semester" -> "Buku Catatan Akademik"
                                "matkul" -> mataKuliahNama.ifBlank { "Mata Kuliah Semester ${state.semester}" }
                                "pertemuan" -> "Pertemuan Kuliah"
                                "catatan" -> "Daftar Catatan & Materi"
                                else -> if (catatanEditId == null) "Halaman Baru" else "Edit Catatan"
                            },
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                },
                navigationIcon = {
                    if (page != "semester") {
                        IconButton(onClick = { kembali() }) {
                            Icon(
                                Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Kembali"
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
                .padding(horizontal = 20.dp, vertical = 8.dp)
        ) {

            if (state.loading) {
                LinearProgressIndicator(
                    modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)
                )
            }

            state.error?.let { error ->
                Surface(
                    shape = MaterialTheme.shapes.small,
                    color = MaterialTheme.colorScheme.errorContainer,
                    modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)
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
                        TextButton(onClick = { vm.bersihkanError() }) {
                            Text("Tutup", color = MaterialTheme.colorScheme.onErrorContainer, style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
            }

            when (page) {

                // =========================
                // HALAMAN SEMESTER (Split Card Style ala Gambar Referensi)
                // =========================
                "semester" -> {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                "Pilih Semester & Daftar Matkul",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            TextButton(
                                onClick = { maxSemester += 1 },
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp)
                            ) {
                                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Tambah Semester", style = MaterialTheme.typography.labelMedium)
                            }
                        }

                        val semesterCardColors = listOf(
                            Color(0xFFE27D60), // Terracotta / Coral Orange
                            Color(0xFF85BC63), // Olive / Sage Green
                            Color(0xFFE8A87C), // Warm Sand / Peach
                            Color(0xFF41B3A3), // Teal / Green Blue
                            Color(0xFFC38D9E), // Dusty Rose / Pink
                            Color(0xFF4A89DC)  // Soft Blue
                        )

                        LazyColumn(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(14.dp),
                            contentPadding = PaddingValues(bottom = 24.dp)
                        ) {
                            items((1..maxSemester).toList()) { semester ->
                                val cardColor = semesterCardColors[(semester - 1) % semesterCardColors.size]
                                val subjects = state.semesterMataKuliahMap[semester] ?: emptyList()

                                ModernSemesterSplitCard(
                                    semester = semester,
                                    subjects = subjects,
                                    cardColor = cardColor,
                                    onSemesterClick = {
                                        vm.pilihSemester(semester)
                                        page = "matkul"
                                    },
                                    onSubjectClick = { sub ->
                                        mataKuliahId = sub.id
                                        mataKuliahNama = sub.nama
                                        vm.pilihSemester(semester)
                                        vm.bukaMataKuliah(sub.id)
                                        page = "pertemuan"
                                    }
                                )
                            }
                        }
                    }
                }

                // =========================
                // HALAMAN MATA KULIAH (Modern Colorful Card Style)
                // =========================
                "matkul" -> {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                "Mata Kuliah Semester ${state.semester}",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Button(
                                onClick = {
                                    input = ""
                                    dialog = "tambah_matkul"
                                },
                                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                                shape = MaterialTheme.shapes.small,
                                modifier = Modifier.height(34.dp)
                            ) {
                                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(14.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Tambah", style = MaterialTheme.typography.labelMedium)
                            }
                        }

                        if (state.mataKuliah.isEmpty()) {
                            EmptyMessage(
                                title = "Belum Ada Mata Kuliah",
                                subtitle = "Tambahkan mata kuliah untuk semester ${state.semester} untuk mulai mencatat."
                            )
                        }

                        val modernCardColors = listOf(
                            Color(0xFF6366F1), // Indigo
                            Color(0xFFF97316), // Orange / Coral
                            Color(0xFF10B981), // Emerald Green
                            Color(0xFF3B82F6), // Vibrant Blue
                            Color(0xFF8B5CF6), // Purple
                            Color(0xFFEC4899)  // Pink
                        )

                        LazyColumn(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            contentPadding = PaddingValues(bottom = 24.dp)
                        ) {
                            items(
                                state.mataKuliah,
                                key = { it.id }
                            ) { mk ->
                                val cardColor = modernCardColors[Math.abs(mk.nama.hashCode()) % modernCardColors.size]
                                ModernSubjectCard(
                                    title = mk.nama,
                                    subtitle = "Kelola pertemuan & catatan kuliah",
                                    cardColor = cardColor,
                                    onClick = {
                                        mataKuliahId = mk.id
                                        mataKuliahNama = mk.nama
                                        vm.bukaMataKuliah(mk.id)
                                        page = "pertemuan"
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
                // HALAMAN PERTEMUAN
                // =========================
                "pertemuan" -> {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                "Daftar Pertemuan",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            TextButton(
                                onClick = {
                                    input = ""
                                    dialog = "tambah_pertemuan"
                                },
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)
                            ) {
                                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Pertemuan", style = MaterialTheme.typography.labelMedium)
                            }
                        }

                        if (state.pertemuan.isEmpty()) {
                            EmptyMessage(
                                title = "Belum Ada Pertemuan",
                                subtitle = "Tambahkan nomor pertemuan pertama (misal: 1, 2, 3)."
                            )
                        }

                        LazyColumn(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            contentPadding = PaddingValues(bottom = 24.dp)
                        ) {
                            items(
                                state.pertemuan,
                                key = { it.id }
                            ) { pertemuan ->
                                NotionRowItem(
                                    title = "Pertemuan ke-${pertemuan.nomor}",
                                    subtitle = "Catatan materi sesi ke-${pertemuan.nomor}",
                                    icon = Icons.Default.Today,
                                    onClick = {
                                        pertemuanId = pertemuan.id
                                        pertemuanNomor = pertemuan.nomor
                                        vm.bukaPertemuan(pertemuan.id)
                                        page = "catatan"
                                    },
                                    onDelete = {
                                        hapusId = pertemuan.id
                                        dialog = "hapus_pertemuan"
                                    }
                                )
                            }
                        }
                    }
                }

                // =========================
                // DAFTAR CATATAN
                // =========================
                "catatan" -> {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                "Halaman Catatan",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Button(
                                onClick = {
                                    catatanEditId = null
                                    judul = ""
                                    isi = ""
                                    page = "form"
                                },
                                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                                shape = MaterialTheme.shapes.small,
                                modifier = Modifier.height(34.dp)
                            ) {
                                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(14.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Buat Catatan", style = MaterialTheme.typography.labelMedium)
                            }
                        }

                        if (state.catatan.isEmpty()) {
                            EmptyMessage(
                                title = "Belum Ada Catatan",
                                subtitle = "Buat catatan pertama Anda untuk pertemuan ini ala halaman Notion."
                            )
                        }

                        LazyColumn(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            contentPadding = PaddingValues(bottom = 24.dp)
                        ) {
                            items(
                                state.catatan,
                                key = { it.id }
                            ) { catatan ->
                                NotionPageCard(
                                    title = catatan.judul,
                                    preview = catatan.isi,
                                    onClick = {
                                        RecentCatatanStore.markOpened(
                                            RecentCatatan(
                                                id = catatan.id,
                                                judul = catatan.judul,
                                                isi = catatan.isi,
                                                mataKuliahId = mataKuliahId,
                                                mataKuliahNama = mataKuliahNama,
                                                semester = state.semester,
                                                pertemuanId = pertemuanId,
                                                pertemuanNomor = pertemuanNomor
                                            )
                                        )
                                        catatanEditId = catatan.id
                                        judul = catatan.judul
                                        isi = catatan.isi
                                        page = "form"
                                    },
                                    onDelete = {
                                        hapusId = catatan.id
                                        dialog = "hapus_catatan"
                                    }
                                )
                            }
                        }
                    }
                }

                // =========================
                // FORM TAMBAH / EDIT
                // =========================
                "form" -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .weight(1f),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        OutlinedTextField(
                            value = judul,
                            onValueChange = { judul = it },
                            placeholder = { Text("Judul Catatan...") },
                            singleLine = true,
                            textStyle = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            shape = MaterialTheme.shapes.medium,
                            colors = aksaOutlinedTextFieldColors(),
                            modifier = Modifier.fillMaxWidth()
                        )

                        OutlinedTextField(
                            value = isi,
                            onValueChange = { isi = it },
                            placeholder = { Text("Tulis atau ketik rangkuman materi kuliah di sini...") },
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f),
                            minLines = 10,
                            shape = MaterialTheme.shapes.medium,
                            colors = aksaOutlinedTextFieldColors()
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            OutlinedButton(
                                onClick = { page = "catatan" },
                                modifier = Modifier.weight(1f),
                                shape = MaterialTheme.shapes.medium
                            ) {
                                Text("Batal")
                            }

                            Button(
                                enabled = !state.loading && judul.isNotBlank() && isi.isNotBlank(),
                                onClick = {
                                    vm.simpanCatatan(
                                        pertemuanId = pertemuanId,
                                        id = catatanEditId,
                                        judul = judul,
                                        isi = isi
                                    ) { updatedCatatan ->
                                        val savedNote = updatedCatatan.firstOrNull { it.id == catatanEditId }
                                            ?: updatedCatatan.firstOrNull {
                                                it.judul == judul.trim() && it.isi == isi.trim()
                                            }
                                        savedNote?.let { note ->
                                            RecentCatatanStore.markOpened(
                                                RecentCatatan(
                                                    id = note.id,
                                                    judul = note.judul,
                                                    isi = note.isi,
                                                    mataKuliahId = mataKuliahId,
                                                    mataKuliahNama = mataKuliahNama,
                                                    semester = state.semester,
                                                    pertemuanId = pertemuanId,
                                                    pertemuanNomor = pertemuanNomor
                                                )
                                            )
                                        }
                                        page = "catatan"
                                    }
                                },
                                modifier = Modifier.weight(1f),
                                shape = MaterialTheme.shapes.medium
                            ) {
                                Text(if (catatanEditId == null) "Simpan Halaman" else "Perbarui")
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

        AlertDialog(
            onDismissRequest = { dialog = "" },
            shape = MaterialTheme.shapes.large,
            title = {
                Text(
                    when (kind) {
                        "tambah_matkul" -> "Tambah Mata Kuliah"
                        "tambah_pertemuan" -> "Tambah Pertemuan"
                        else -> "Konfirmasi Hapus"
                    },
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                if (isTambah) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = if (kind == "tambah_matkul")
                                "Masukkan nama mata kuliah baru:"
                            else
                                "Masukkan nomor pertemuan (angka):",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        OutlinedTextField(
                            value = input,
                            onValueChange = { input = it },
                            label = {
                                Text(
                                    if (kind == "tambah_matkul") "Nama Mata Kuliah" else "Nomor Pertemuan"
                                )
                            },
                            colors = aksaOutlinedTextFieldColors(),
                            shape = MaterialTheme.shapes.medium,
                            keyboardOptions = KeyboardOptions(
                                keyboardType = if (kind == "tambah_pertemuan") KeyboardType.Number else KeyboardType.Text
                            ),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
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
                                vm.tambahMataKuliah(input) { dialog = "" }
                            }
                            "tambah_pertemuan" -> {
                                vm.tambahPertemuan(
                                    mataKuliahId,
                                    input.toIntOrNull() ?: 0
                                ) { dialog = "" }
                            }
                            "hapus_matkul" -> {
                                RecentCatatanStore.recent
                                    ?.takeIf { it.mataKuliahId == hapusId }
                                    ?.let { RecentCatatanStore.forget(it.id) }
                                vm.hapusMataKuliah(hapusId) { dialog = "" }
                            }
                            "hapus_pertemuan" -> {
                                RecentCatatanStore.recent
                                    ?.takeIf { it.pertemuanId == hapusId }
                                    ?.let { RecentCatatanStore.forget(it.id) }
                                vm.hapusPertemuan(
                                    mataKuliahId,
                                    hapusId
                                ) { dialog = "" }
                            }
                            "hapus_catatan" -> {
                                vm.hapusCatatan(
                                    pertemuanId,
                                    hapusId
                                ) {
                                    RecentCatatanStore.forget(hapusId)
                                    dialog = ""
                                }
                            }
                        }
                    },
                    shape = MaterialTheme.shapes.small,
                    colors = if (!isTambah)
                        ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                    else
                        ButtonDefaults.buttonColors()
                ) {
                    Text(if (isTambah) "Tambah" else "Hapus")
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

// =========================
// KOMPONEN MODERN SEMESTER SPLIT CARD (Inspirasi dari Gambar Referensi)
// =========================
@Composable
private fun ModernSemesterSplitCard(
    semester: Int,
    subjects: List<MataKuliahCatatan>,
    cardColor: Color,
    onSemesterClick: () -> Unit,
    onSubjectClick: (MataKuliahCatatan) -> Unit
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
            // Left Side: Semester Title & Info (Clickable to open full semester subjects list)
            Column(
                modifier = Modifier
                    .width(135.dp)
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

            // Divider line
            Box(
                modifier = Modifier
                    .width(1.dp)
                    .height(100.dp)
                    .background(Color.White.copy(alpha = 0.3f))
            )

            // Right Side: Vertical List of Registered Subjects
            Column(
                modifier = Modifier
                    .weight(1f)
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
                    if (subjects.size > 3) {
                        Text(
                            "+ ${subjects.size - 3} lainnya...",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.85f),
                            modifier = Modifier.clickable(onClick = onSemesterClick).padding(top = 2.dp)
                        )
                    }
                }
            }
        }
    }
}

// =========================
// KOMPONEN PESAN KOSONG
// =========================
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
            Text(
                title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.outline,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )
        }
    }
}

// =========================
// KOMPONEN MODERN MATA KULIAH CARD
// =========================
@Composable
private fun ModernSubjectCard(
    title: String,
    subtitle: String,
    cardColor: Color,
    onClick: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = cardColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.85f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    shape = MaterialTheme.shapes.small,
                    color = Color.White.copy(alpha = 0.2f)
                ) {
                    Icon(
                        imageVector = Icons.Default.School,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.padding(10.dp).size(22.dp)
                    )
                }

                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.size(36.dp),
                    colors = IconButtonDefaults.iconButtonColors(contentColor = Color.White.copy(alpha = 0.9f))
                ) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Hapus",
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

// =========================
// KOMPONEN NOTION-STYLE ROW ITEM
// =========================
@Composable
private fun NotionRowItem(
    title: String,
    subtitle: String? = null,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit,
    onDelete: () -> Unit
) {
    OutlinedCard(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
        colors = CardDefaults.outlinedCardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(
                shape = MaterialTheme.shapes.small,
                color = MaterialTheme.colorScheme.surfaceVariant
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(8.dp).size(18.dp)
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                subtitle?.let {
                    Text(
                        text = it,
                        maxLines = 1,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            IconButton(
                onClick = onDelete,
                modifier = Modifier.size(32.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = "Hapus",
                    tint = MaterialTheme.colorScheme.outline,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}

// =========================
// KOMPONEN NOTION PAGE CARD (UNTUK CATATAN)
// =========================
@Composable
private fun NotionPageCard(
    title: String,
    preview: String,
    onClick: () -> Unit,
    onDelete: () -> Unit
) {
    OutlinedCard(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
        colors = CardDefaults.outlinedCardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(
                shape = MaterialTheme.shapes.small,
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.Notes,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(8.dp).size(18.dp)
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = preview,
                    maxLines = 2,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    overflow = TextOverflow.Ellipsis
                )
            }

            IconButton(
                onClick = onDelete,
                modifier = Modifier.size(32.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = "Hapus",
                    tint = MaterialTheme.colorScheme.outline,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}
