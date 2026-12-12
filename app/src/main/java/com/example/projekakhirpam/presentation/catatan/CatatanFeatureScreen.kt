package com.example.projekakhirpam.presentation.catatan

import android.content.Context
import androidx.activity.compose.BackHandler
import androidx.core.content.edit
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.projekakhirpam.domain.repository.CatatanRepository

@Composable
fun CatatanFeatureScreen(repository: CatatanRepository) {
    val vm: CatatanViewModel = viewModel(factory = remember(repository) {
        object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T = CatatanViewModel(repository) as T
        }
    })
    CatatanRoute(vm)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CatatanRoute(viewModel: CatatanViewModel) {
    val state by viewModel.ui.collectAsState()
    val context = androidx.compose.ui.platform.LocalContext.current
    val prefs = remember(context) { context.getSharedPreferences("catatan_workflow", Context.MODE_PRIVATE) }
    val pageState = rememberSaveable(stateSaver = CatatanPage.Saver) { mutableStateOf<CatatanPage>(CatatanPage.Semester) }
    val page = pageState.value
    var mataKuliahId by rememberSaveable { mutableStateOf("") }
    var mataKuliahNama by rememberSaveable { mutableStateOf("") }
    var pertemuanId by rememberSaveable { mutableStateOf("") }
    var pertemuanNomor by rememberSaveable { mutableIntStateOf(0) }
    var catatanEditId by rememberSaveable { mutableStateOf<String?>(null) }
    var judul by rememberSaveable { mutableStateOf("") }
    var isi by rememberSaveable { mutableStateOf("") }
    var originalJudul by rememberSaveable { mutableStateOf("") }
    var originalIsi by rememberSaveable { mutableStateOf("") }
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var isEditMode by rememberSaveable { mutableStateOf(false) }
    var dialog by remember { mutableStateOf<CatatanDialog?>(null) }
    var inputSemester by remember { mutableStateOf("") }
    var inputSingkatan by remember { mutableStateOf("") }
    var inputNamaMatkul by remember { mutableStateOf("") }
    var inputNomorPertemuan by remember { mutableStateOf("") }
    // SnapshotStateList tidak dapat diserialisasi otomatis oleh rememberSaveable
    // ke Bundle. Daftar semester sudah dipersistenkan ke SharedPreferences,
    // sehingga remember cukup dan mencegah crash saat layar Catatan dibuka.
    val createdSemesters = remember {
        mutableStateListOf<Int>().apply {
            addAll(prefs.getStringSet("created_semesters", emptySet()).orEmpty().mapNotNull(String::toIntOrNull).sorted())
        }
    }
    fun persistSemesters() = prefs.edit { putStringSet("created_semesters", createdSemesters.map(Int::toString).toSet()) }
    fun back() { pageState.value = when (page) {
        CatatanPage.MataKuliah -> CatatanPage.Semester
        CatatanPage.Pertemuan -> CatatanPage.MataKuliah
        CatatanPage.List -> CatatanPage.Pertemuan
        CatatanPage.Form -> CatatanPage.List
        CatatanPage.Semester -> CatatanPage.Semester
    } }

    LaunchedEffect(Unit) { viewModel.loadAllSemestersMataKuliah(8) }
    LaunchedEffect(state.semesterMataKuliahMap) {
        state.semesterMataKuliahMap.keys.filter { it !in createdSemesters }.forEach { createdSemesters.add(it); persistSemesters() }
    }
    LaunchedEffect(Unit) {
        RecentCatatanStore.consumeOpenRequest()?.let { recent ->
            mataKuliahId = recent.mataKuliahId; mataKuliahNama = recent.mataKuliahNama
            pertemuanId = recent.pertemuanId; pertemuanNomor = recent.pertemuanNomor
            catatanEditId = recent.id; judul = recent.judul; isi = recent.isi; originalJudul = recent.judul; originalIsi = recent.isi; pageState.value = CatatanPage.Form
            viewModel.bukaCatatanLangsung(recent.semester, recent.mataKuliahId, recent.pertemuanId)
        }
    }
    BackHandler(page != CatatanPage.Semester) { if (page == CatatanPage.Form && (judul != originalJudul || isi != originalIsi)) dialog = CatatanDialog.KeluarForm else back() }

    Scaffold(topBar = { CatatanTopBar(page, state.semester, mataKuliahNama, isEditMode, { back() }, { isEditMode = !isEditMode }) }) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).imePadding().padding(horizontal = 16.dp, vertical = 8.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            CatatanBreadcrumb(page, state.semester, mataKuliahNama, pertemuanNomor)
            if (state.loading) LinearProgressIndicator(Modifier.fillMaxWidth().height(2.dp))
            state.error?.let { error ->
                Surface(color = MaterialTheme.colorScheme.errorContainer, shape = MaterialTheme.shapes.small, modifier = Modifier.fillMaxWidth()) {
                    Row(Modifier.fillMaxWidth().padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text(error, Modifier.weight(1f), color = MaterialTheme.colorScheme.onErrorContainer)
                        TextButton(onClick = viewModel::bersihkanError) { Text("Tutup") }
                    }
                }
            }
            when (page) {
                CatatanPage.Semester -> CatatanSemesterScreen(createdSemesters.sorted(), state.semesterMataKuliahMap,
                    { inputSemester = ""; dialog = CatatanDialog.TambahSemester },
                    { semester -> viewModel.pilihSemester(semester); pageState.value = CatatanPage.MataKuliah },
                    { semester, item -> mataKuliahId = item.id; mataKuliahNama = item.nama; viewModel.pilihSemester(semester); viewModel.bukaMataKuliah(item.id); pageState.value = CatatanPage.Pertemuan },
                    { dialog = CatatanDialog.HapusSemester(it) })
                CatatanPage.MataKuliah -> CatatanMataKuliahScreen(state.semester, state.mataKuliah, isEditMode,
                    { inputSingkatan = ""; inputNamaMatkul = ""; dialog = CatatanDialog.TambahMataKuliah },
                    { item -> mataKuliahId = item.id; mataKuliahNama = item.nama; viewModel.bukaMataKuliah(item.id); pageState.value = CatatanPage.Pertemuan },
                    { item -> val p = item.nama.split(Regex(" [-:] "), limit = 2); inputSingkatan = if (p.size > 1) p[0].trim() else ""; inputNamaMatkul = if (p.size > 1) p[1].trim() else item.nama; dialog = CatatanDialog.EditMataKuliah(item.id) },
                    { dialog = CatatanDialog.HapusMataKuliah(it.id) })
                CatatanPage.Pertemuan -> CatatanPertemuanScreen(state.pertemuan, isEditMode,
                    { inputNomorPertemuan = ""; dialog = CatatanDialog.TambahPertemuan },
                    { item -> pertemuanId = item.id; pertemuanNomor = item.nomor; viewModel.bukaPertemuan(item.id); pageState.value = CatatanPage.List },
                    { item -> inputNomorPertemuan = item.nomor.toString(); dialog = CatatanDialog.EditPertemuan(item.id) },
                    { dialog = CatatanDialog.HapusPertemuan(it.id) })
                CatatanPage.List -> CatatanListScreen(state.catatan, searchQuery, { searchQuery = it },
                    { catatanEditId = null; judul = ""; isi = ""; originalJudul = ""; originalIsi = ""; pageState.value = CatatanPage.Form },
                    { item -> RecentCatatanStore.markOpened(RecentCatatan(item.id, item.judul, item.isi, mataKuliahId, mataKuliahNama, state.semester, pertemuanId, pertemuanNomor)); catatanEditId = item.id; judul = item.judul; isi = item.isi; originalJudul = item.judul; originalIsi = item.isi; pageState.value = CatatanPage.Form },
                    { dialog = CatatanDialog.HapusCatatan(it.id) })
                CatatanPage.Form -> CatatanFormScreen(mataKuliahNama, pertemuanNomor, judul, isi, catatanEditId != null, state.loading,
                    { judul = it }, { isi = it },
                    { title, body ->
                        viewModel.simpanCatatan(pertemuanId, catatanEditId, title, body) { updated ->
                            val saved = updated.firstOrNull { it.id == catatanEditId } ?: updated.firstOrNull { it.judul == title.trim() && it.isi == body.trim() }
                            saved?.let { RecentCatatanStore.markOpened(RecentCatatan(it.id, it.judul, it.isi, mataKuliahId, mataKuliahNama, state.semester, pertemuanId, pertemuanNomor)) }
                            pageState.value = CatatanPage.List
                        }
                    })
            }
        }
    }
    dialog?.let { activeDialog ->
        CatatanDialogHost(activeDialog, state.loading, inputSemester, inputSingkatan, inputNamaMatkul, inputNomorPertemuan,
            { inputSemester = it }, { inputSingkatan = it }, { inputNamaMatkul = it }, { inputNomorPertemuan = it }, { dialog = null }) {
            when (activeDialog) {
                CatatanDialog.TambahSemester -> {
                    val semester = inputSemester.toIntOrNull()
                    when {
                        semester == null || semester !in 1..8 -> viewModel.tampilkanError("Semester harus berupa angka 1 sampai 8")
                        semester in createdSemesters -> viewModel.tampilkanError("Semester $semester sudah tersedia")
                        else -> { createdSemesters.add(semester); createdSemesters.sort(); persistSemesters(); dialog = null }
                    }
                }
                CatatanDialog.KeluarForm -> { judul = ""; isi = ""; originalJudul = ""; originalIsi = ""; catatanEditId = null; dialog = null; back() }
                CatatanDialog.TambahMataKuliah -> viewModel.tambahMataKuliah(if (inputSingkatan.isNotBlank()) "${inputSingkatan.trim()} - ${inputNamaMatkul.trim()}" else inputNamaMatkul.trim()) { dialog = null }
                is CatatanDialog.EditMataKuliah -> viewModel.updateMataKuliah(activeDialog.id, if (inputSingkatan.isNotBlank()) "${inputSingkatan.trim()} - ${inputNamaMatkul.trim()}" else inputNamaMatkul.trim()) { dialog = null }
                CatatanDialog.TambahPertemuan -> viewModel.tambahPertemuan(mataKuliahId, inputNomorPertemuan.toIntOrNull() ?: 0) { dialog = null }
                is CatatanDialog.EditPertemuan -> viewModel.updatePertemuan(mataKuliahId, activeDialog.id, inputNomorPertemuan.toIntOrNull() ?: 0) { dialog = null }
                is CatatanDialog.HapusSemester -> { createdSemesters.remove(activeDialog.semester); persistSemesters(); dialog = null }
                is CatatanDialog.HapusMataKuliah -> { RecentCatatanStore.recent?.takeIf { it.mataKuliahId == activeDialog.id }?.let { RecentCatatanStore.forget(it.id) }; viewModel.hapusMataKuliah(activeDialog.id) { dialog = null } }
                is CatatanDialog.HapusPertemuan -> { RecentCatatanStore.recent?.takeIf { it.pertemuanId == activeDialog.id }?.let { RecentCatatanStore.forget(it.id) }; viewModel.hapusPertemuan(mataKuliahId, activeDialog.id) { dialog = null } }
                is CatatanDialog.HapusCatatan -> viewModel.hapusCatatan(pertemuanId, activeDialog.id) { RecentCatatanStore.forget(activeDialog.id); dialog = null }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CatatanTopBar(page: CatatanPage, semester: Int, mataKuliahNama: String, isEditMode: Boolean, onBack: () -> Unit, onToggleEditMode: () -> Unit) {
    TopAppBar(title = { Text(when (page) {
        CatatanPage.Semester -> "Catatan Akademik"
        CatatanPage.MataKuliah -> mataKuliahNama.ifBlank { "Semester $semester" }
        CatatanPage.Pertemuan -> mataKuliahNama.ifBlank { "Pertemuan Kuliah" }
        CatatanPage.List -> "Daftar Catatan"
        CatatanPage.Form -> "Catatan"
    }, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold) },
        navigationIcon = { if (page != CatatanPage.Semester) IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali") } },
        actions = { if (page == CatatanPage.MataKuliah || page == CatatanPage.Pertemuan) IconButton(onClick = onToggleEditMode) { Icon(if (isEditMode) Icons.Default.Edit else Icons.Default.MoreVert, contentDescription = "Mode Edit") } })
}
