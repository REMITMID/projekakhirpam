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
import androidx.compose.material.icons.filled.AttachFile
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FormatBold
import androidx.compose.material.icons.filled.FormatItalic
import androidx.compose.material.icons.filled.FormatUnderlined
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Title
import androidx.compose.material.icons.filled.Today
import androidx.compose.material3.*
import com.example.projekakhirpam.presentation.components.aksaOutlinedTextFieldColors

import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable

import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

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
    val context = LocalContext.current
    val semesterPreferences = remember(context) {
        context.getSharedPreferences("catatan_workflow", android.content.Context.MODE_PRIVATE)
    }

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

    // Input fields untuk dialog tambah/edit
    var inputSingkatan by remember { mutableStateOf("") }
    var inputNamaMatkul by remember { mutableStateOf("") }
    var inputNomorPertemuan by remember { mutableStateOf("") }
    var inputSemester by remember { mutableStateOf("") }

    var hapusId by remember { mutableStateOf("") }
    var editId by remember { mutableStateOf("") }
    var semesterHapus by rememberSaveable { mutableIntStateOf(0) }
    val createdSemesters = rememberSaveable {
        mutableStateListOf<Int>().apply {
            addAll(
                semesterPreferences.getStringSet("created_semesters", emptySet())
                    .orEmpty()
                    .mapNotNull { it.toIntOrNull() }
                    .sorted()
            )
        }
    }

    fun persistSemesters() {
        semesterPreferences.edit()
            .putStringSet("created_semesters", createdSemesters.map(Int::toString).toSet())
            .apply()
    }

    // Pencarian catatan
    var searchQuery by rememberSaveable { mutableStateOf("") }

    // Toggle Mode Edit untuk memunculkan tombol hapus & edit pada card matkul & pertemuan
    var isEditMode by rememberSaveable { mutableStateOf(false) }

    // Reset isEditMode otomatis saat berpindah halaman (page berubah)
    LaunchedEffect(page) {
        isEditMode = false
        searchQuery = ""
    }

    LaunchedEffect(Unit) {
        vm.loadAllSemestersMataKuliah(8)
    }

    LaunchedEffect(state.semesterMataKuliahMap) {
        state.semesterMataKuliahMap.keys
            .filter { it !in createdSemesters }
            .sorted()
            .forEach {
                createdSemesters.add(it)
                persistSemesters()
            }
    }

    // Memuat mata kuliah semester awal atau catatan dari shortcut
    LaunchedEffect(Unit) {
        val recentNote = RecentCatatanStore.consumeOpenRequest()
        if (recentNote != null) {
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
        if (page == "form" && (judul.isNotBlank() || isi.isNotBlank())) {
            dialog = "keluar_form"
        } else {
            kembali()
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        when (page) {
                            "semester" -> "Catatan Akademik"
                            "matkul" -> mataKuliahNama.ifBlank { "Semester ${state.semester}" }
                            "pertemuan" -> mataKuliahNama.ifBlank { "Pertemuan Kuliah" }
                            "catatan" -> "Daftar Catatan"
                            else -> if (catatanEditId == null) "Halaman Baru" else "Edit Catatan"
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
                    if (page == "matkul" || page == "pertemuan") {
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

            // Compact breadcrumb pill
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
                    Text("Catatan", style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp), color = MaterialTheme.colorScheme.onSurfaceVariant)
                    if (page != "semester") {
                        Text("/", style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp), color = MaterialTheme.colorScheme.outline)
                        Text("Sem ${state.semester}", style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp), color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    if (page == "pertemuan" || page == "catatan" || page == "form") {
                        Text("/", style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp), color = MaterialTheme.colorScheme.outline)
                        Text(mataKuliahNama, style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp), color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                    if (page == "catatan" || page == "form") {
                        Text("/", style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp), color = MaterialTheme.colorScheme.outline)
                        Text("P.$pertemuanNomor", style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp), color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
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
                        TextButton(onClick = { vm.bersihkanError() }) {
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
                                onClick = {
                                    inputSemester = ""
                                    dialog = "tambah_semester"
                                },
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                modifier = Modifier.height(30.dp)
                            ) {
                                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(14.dp))
                                Spacer(Modifier.width(2.dp))
                                Text("Tambah Semester", style = MaterialTheme.typography.labelSmall)
                            }
                        }

                        if (createdSemesters.isEmpty()) {
                            EmptyMessage(
                                title = "Belum Ada Semester",
                                subtitle = "Tambahkan semester pertama untuk mulai membuat catatan."
                            )
                        }

                        LazyColumn(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            contentPadding = PaddingValues(bottom = 20.dp)
                        ) {
                            items(createdSemesters.sorted(), key = { it }) { semester ->
                                val subjects = state.semesterMataKuliahMap[semester] ?: emptyList()

                                ModernSemesterSwipeCard(
                                    semester = semester,
                                    subjects = subjects,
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

                        LazyColumn(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            contentPadding = PaddingValues(bottom = 20.dp)
                        ) {
                            items(
                                state.mataKuliah,
                                key = { it.id }
                            ) { mk ->
                                val parts = mk.nama.split(Regex(" [-:] "), limit = 2)
                                val singkatan = if (parts.size > 1) parts[0].trim() else mk.nama.take(3).uppercase()
                                val namaLengkap = if (parts.size > 1) parts[1].trim() else mk.nama

                                ModernSubjectCard(
                                    singkatan = singkatan,
                                    namaLengkap = namaLengkap,
                                    subtitle = "Kelola pertemuan & catatan",
                                    showEditControls = isEditMode,
                                    onClick = {
                                        mataKuliahId = mk.id
                                        mataKuliahNama = mk.nama
                                        vm.bukaMataKuliah(mk.id)
                                        page = "pertemuan"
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
                // HALAMAN PERTEMUAN
                // =========================
                "pertemuan" -> {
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
                                "Daftar Pertemuan" + if (isEditMode) " (Mode Edit)" else "",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = if (isEditMode) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            TextButton(
                                onClick = {
                                    inputNomorPertemuan = ""
                                    editId = ""
                                    dialog = "tambah_pertemuan"
                                },
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                                modifier = Modifier.height(30.dp)
                            ) {
                                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(14.dp))
                                Spacer(Modifier.width(2.dp))
                                Text("Pertemuan", style = MaterialTheme.typography.labelSmall)
                            }
                        }

                        if (state.pertemuan.isEmpty()) {
                            EmptyMessage(
                                title = "Belum Ada Pertemuan",
                                subtitle = "Tambahkan nomor pertemuan pertama."
                            )
                        }

                        LazyColumn(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            contentPadding = PaddingValues(bottom = 20.dp)
                        ) {
                            items(
                                state.pertemuan,
                                key = { it.id }
                            ) { pertemuan ->
                                NotionRowItem(
                                    title = "Pertemuan ke-${pertemuan.nomor}",
                                    subtitle = "Catatan materi sesi",
                                    icon = Icons.Default.Today,
                                    showEditControls = isEditMode,
                                    onClick = {
                                        pertemuanId = pertemuan.id
                                        pertemuanNomor = pertemuan.nomor
                                        vm.bukaPertemuan(pertemuan.id)
                                        page = "catatan"
                                    },
                                    onEdit = {
                                        editId = pertemuan.id
                                        inputNomorPertemuan = pertemuan.nomor.toString()
                                        dialog = "edit_pertemuan"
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
                // DAFTAR CATATAN (Search bar diperbaiki tanpa fixed height agar teks tidak terpotong)
                // =========================
                "catatan" -> {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedTextField(
                                value = searchQuery,
                                onValueChange = { searchQuery = it },
                                placeholder = { Text("Cari judul catatan...", style = MaterialTheme.typography.bodySmall) },
                                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, modifier = Modifier.size(18.dp)) },
                                singleLine = true,
                                shape = MaterialTheme.shapes.small,
                                textStyle = MaterialTheme.typography.bodyMedium,
                                colors = aksaOutlinedTextFieldColors(),
                                modifier = Modifier.weight(1f)
                            )

                            Button(
                                onClick = {
                                    catatanEditId = null
                                    judul = ""
                                    isi = ""
                                    page = "form"
                                },
                                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                                shape = MaterialTheme.shapes.small
                            ) {
                                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(14.dp))
                                Spacer(Modifier.width(2.dp))
                                Text("Baru", style = MaterialTheme.typography.labelMedium)
                            }
                        }

                        val filteredCatatan = if (searchQuery.isBlank()) {
                            state.catatan
                        } else {
                            state.catatan.filter {
                                it.judul.contains(searchQuery, ignoreCase = true) ||
                                    it.isi.contains(searchQuery, ignoreCase = true)
                            }
                        }

                        if (filteredCatatan.isEmpty()) {
                            EmptyMessage(
                                title = "Catatan Tidak Ditemukan",
                                subtitle = if (searchQuery.isBlank()) "Belum ada catatan untuk pertemuan ini." else "Tidak ada catatan dengan judul '$searchQuery'."
                            )
                        }

                        LazyColumn(
                            modifier = Modifier.weight(1f),
                            contentPadding = PaddingValues(bottom = 20.dp)
                        ) {
                            items(
                                filteredCatatan,
                                key = { it.id }
                            ) { catatan ->
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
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
                                        }
                                        .padding(vertical = 12.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Text("📝", style = MaterialTheme.typography.bodyLarge)
                                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                            Text(
                                                catatan.judul,
                                                style = MaterialTheme.typography.titleSmall,
                                                fontWeight = FontWeight.SemiBold,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                catatan.isi,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                        IconButton(
                                            onClick = {
                                                hapusId = catatan.id
                                                dialog = "hapus_catatan"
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
                                    Spacer(Modifier.height(8.dp))
                                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f), thickness = 0.5.dp)
                                }
                            }
                        }
                    }
                }

                // =========================
                // FORM / EDITOR CATATAN
                // =========================
                "form" -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .weight(1f),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = MaterialTheme.shapes.extraSmall,
                                color = MaterialTheme.colorScheme.primaryContainer
                            ) {
                                Text(
                                    mataKuliahNama.ifBlank { "Kuliah" },
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                    fontWeight = FontWeight.Medium
                                )
                            }
                            Text(
                                "Pertemuan $pertemuanNomor",
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        OutlinedTextField(
                            value = judul,
                            onValueChange = { judul = it },
                            placeholder = { Text("Judul Catatan...", style = MaterialTheme.typography.titleMedium.copy(color = MaterialTheme.colorScheme.outline)) },
                            singleLine = true,
                            textStyle = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = Color.Transparent,
                                unfocusedBorderColor = Color.Transparent,
                                disabledBorderColor = Color.Transparent,
                                errorBorderColor = Color.Transparent,
                                focusedContainerColor = Color.Transparent,
                                unfocusedContainerColor = Color.Transparent
                            ),
                            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                        )

                        OutlinedTextField(
                            value = isi,
                            onValueChange = { isi = it },
                            placeholder = { Text("Mulai menulis catatan di sini...", style = MaterialTheme.typography.bodyMedium.copy(color = MaterialTheme.colorScheme.outline)) },
                            textStyle = MaterialTheme.typography.bodyMedium,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = Color.Transparent,
                                unfocusedBorderColor = Color.Transparent,
                                disabledBorderColor = Color.Transparent,
                                errorBorderColor = Color.Transparent,
                                focusedContainerColor = Color.Transparent,
                                unfocusedContainerColor = Color.Transparent
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f)
                        )

                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = MaterialTheme.shapes.small,
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 10.dp, vertical = 6.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = if (catatanEditId == null) "Catatan baru" else "Perubahan belum disimpan",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )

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
                                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 4.dp),
                                    shape = MaterialTheme.shapes.small,
                                    modifier = Modifier.height(34.dp)
                                ) {
                                    Text(if (catatanEditId == null) "Simpan" else "Perbarui", style = MaterialTheme.typography.labelSmall)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // =========================
    // DIALOG KONFIRMASI (Tambah, Edit, Hapus)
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
                        "tambah_semester" -> "Tambah Semester"
                        "keluar_form" -> "Buang perubahan?"
                        "tambah_matkul" -> "Tambah Mata Kuliah"
                        "edit_matkul" -> "Edit Mata Kuliah"
                        "tambah_pertemuan" -> "Tambah Pertemuan"
                        "edit_pertemuan" -> "Edit Nomor Pertemuan"
                        "hapus_semester" -> "Hapus Semester $semesterHapus"
                        else -> "Konfirmasi Hapus"
                    },
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                if (kind == "tambah_semester") {
                    OutlinedTextField(
                        value = inputSemester,
                        onValueChange = { inputSemester = it.filter(Char::isDigit).take(1) },
                        label = { Text("Nomor Semester") },
                        placeholder = { Text("1 sampai 8") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        colors = aksaOutlinedTextFieldColors(),
                        shape = MaterialTheme.shapes.medium,
                        modifier = Modifier.fillMaxWidth()
                    )
                } else if (kind == "keluar_form") {
                    Text(
                        "Tulisan yang belum disimpan akan hilang. Anda yakin ingin keluar?",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else if (isTambah || isEdit) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        if (kind == "tambah_matkul" || kind == "edit_matkul") {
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
                        } else {
                            OutlinedTextField(
                                value = inputNomorPertemuan,
                                onValueChange = { inputNomorPertemuan = it },
                                label = { Text("Nomor Pertemuan (angka)") },
                                singleLine = true,
                                colors = aksaOutlinedTextFieldColors(),
                                shape = MaterialTheme.shapes.medium,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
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
                            "tambah_semester" -> {
                                val semester = inputSemester.toIntOrNull()
                                when {
                                    semester == null || semester !in 1..8 ->
                                        vm.tampilkanError("Semester harus berupa angka 1 sampai 8")
                                    semester in createdSemesters ->
                                        vm.tampilkanError("Semester $semester sudah tersedia")
                                    else -> {
                                        createdSemesters.add(semester)
                                        createdSemesters.sort()
                                        persistSemesters()
                                        dialog = ""
                                    }
                                }
                            }
                            "keluar_form" -> {
                                judul = ""
                                isi = ""
                                catatanEditId = null
                                dialog = ""
                                kembali()
                            }
                            "tambah_matkul" -> {
                                val combinedName = if (inputSingkatan.isNotBlank()) "${inputSingkatan.trim()} - ${inputNamaMatkul.trim()}" else inputNamaMatkul.trim()
                                vm.tambahMataKuliah(combinedName) { dialog = "" }
                            }
                            "edit_matkul" -> {
                                val combinedName = if (inputSingkatan.isNotBlank()) "${inputSingkatan.trim()} - ${inputNamaMatkul.trim()}" else inputNamaMatkul.trim()
                                vm.updateMataKuliah(editId, combinedName) { dialog = "" }
                            }
                            "tambah_pertemuan" -> {
                                vm.tambahPertemuan(
                                    mataKuliahId,
                                    inputNomorPertemuan.toIntOrNull() ?: 0
                                ) { dialog = "" }
                            }
                            "edit_pertemuan" -> {
                                vm.updatePertemuan(
                                    mataKuliahId,
                                    editId,
                                    inputNomorPertemuan.toIntOrNull() ?: 0
                                ) { dialog = "" }
                            }
                            "hapus_semester" -> {
                                createdSemesters.remove(semesterHapus)
                                persistSemesters()
                                dialog = ""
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
                    colors = if (isTambah || isEdit)
                        ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        )
                    else
                        ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.error,
                            contentColor = MaterialTheme.colorScheme.onError
                        )
                ) {
                    Text(
                        when {
                            kind == "keluar_form" -> "Buang"
                            isTambah || isEdit -> "Simpan"
                            else -> "Hapus"
                        },
                        color = if (isTambah || isEdit) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onError,
                        fontWeight = FontWeight.Bold
                    )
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
// KOMPONEN MODERN SEMESTER SWIPE-TO-DELETE CARD
// =========================
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ModernSemesterSwipeCard(
    semester: Int,
    subjects: List<MataKuliahCatatan>,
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
                    Text("Hapus", color = MaterialTheme.colorScheme.onError, fontWeight = FontWeight.Bold)
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Hapus Semester",
                        tint = MaterialTheme.colorScheme.onError,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.large,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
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
                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.12f))
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        "Semester $semester",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        "${subjects.size} Matkul",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Box(
                    modifier = Modifier
                        .width(1.dp)
                        .height(90.dp)
                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.35f))
                )

                Column(
                    modifier = Modifier
                        .weight(0.62f)
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f))
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (subjects.isEmpty()) {
                        Text(
                            "Belum ada mata kuliah",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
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
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                Icon(
                                    imageVector = Icons.Default.ChevronRight,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                        if (subjects.size > 3) {
                            Text(
                                "+ ${subjects.size - 3} lainnya...",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.clickable(onClick = onSemesterClick).padding(top = 2.dp)
                            )
                        }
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
    singkatan: String,
    namaLengkap: String,
    subtitle: String,
    showEditControls: Boolean,
    onClick: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Surface(
                shape = MaterialTheme.shapes.medium,
                color = MaterialTheme.colorScheme.primaryContainer
            ) {
                Text(
                    text = singkatan,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Text(
                    namaLengkap,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                if (showEditControls) {
                    IconButton(
                        onClick = onEdit,
                        modifier = Modifier.size(32.dp),
                        colors = IconButtonDefaults.iconButtonColors(contentColor = MaterialTheme.colorScheme.primary)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Edit,
                            contentDescription = "Edit",
                            modifier = Modifier.size(16.dp)
                        )
                    }

                    IconButton(
                        onClick = onDelete,
                        modifier = Modifier.size(32.dp),
                        colors = IconButtonDefaults.iconButtonColors(contentColor = MaterialTheme.colorScheme.error)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = "Hapus",
                            modifier = Modifier.size(16.dp)
                        )
                    }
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
    showEditControls: Boolean,
    onClick: () -> Unit,
    onEdit: () -> Unit,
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

            if (showEditControls) {
                IconButton(
                    onClick = onEdit,
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = "Edit",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(16.dp)
                    )
                }

                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Hapus",
                        tint = MaterialTheme.colorScheme.error,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}
