package com.example.projekakhirpam

import android.net.Uri
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.projekakhirpam.presentation.dosen.DosenDetailScreen
import com.example.projekakhirpam.presentation.dosen.DosenFormScreen
import com.example.projekakhirpam.presentation.dosen.DosenListScreen
import com.example.projekakhirpam.presentation.dosen.DosenViewModel
import com.example.projekakhirpam.domain.repository.AuthRepository
import com.example.projekakhirpam.domain.repository.CatatanRepository
import com.example.projekakhirpam.presentation.aktivitas.*
import com.example.projekakhirpam.presentation.auth.*
import com.example.projekakhirpam.presentation.catatan.CatatanFeatureScreen
import com.example.projekakhirpam.presentation.catatan.RecentCatatanStore
import com.example.projekakhirpam.presentation.home.HomeScreen
import com.example.projekakhirpam.presentation.home.MoreFeaturesScreen
import com.example.projekakhirpam.presentation.koleksireferensi.PdfViewerScreen
import com.example.projekakhirpam.presentation.koleksireferensi.ReferensiDetailScreen
import com.example.projekakhirpam.presentation.koleksireferensi.ReferensiFormScreen
import com.example.projekakhirpam.presentation.koleksireferensi.ReferensiListScreen
import com.example.projekakhirpam.presentation.koleksireferensi.ReferensiMataKuliahScreen
import com.example.projekakhirpam.presentation.koleksireferensi.ReferensiSemesterScreen
import com.example.projekakhirpam.presentation.koleksireferensi.ReferensiViewModel
import com.example.projekakhirpam.presentation.jadwal.JadwalDetailScreen
import com.example.projekakhirpam.presentation.jadwal.JadwalFormScreen
import com.example.projekakhirpam.presentation.jadwal.JadwalListScreen
import com.example.projekakhirpam.presentation.jadwal.JadwalUiState
import com.example.projekakhirpam.presentation.jadwal.JadwalViewModel
import com.example.projekakhirpam.presentation.profile.ProfileScreen
import com.example.projekakhirpam.presentation.components.AksaBottomNavigation
import com.example.projekakhirpam.presentation.tugas.*

@Composable
fun AppNavigation(
    navController: NavHostController,
    authViewModel: AuthViewModel,
    aktivitasViewModel: AktivitasViewModel,
    referensiViewModel: ReferensiViewModel,
    authRepository: AuthRepository,
    catatanRepository: CatatanRepository,
    dosenViewModel: DosenViewModel = viewModel(),
    tugasViewModel: TugasViewModel = viewModel(factory = TugasViewModel.Factory),
    jadwalViewModel: JadwalViewModel = viewModel(factory = JadwalViewModel.Factory)
) {
    var isLoading by remember { mutableStateOf(true) }
    var startDestination by remember { mutableStateOf("welcome") }

    LaunchedEffect(Unit) {
        val currentUser = authRepository.getCurrentUser()
        // Jika sudah login, langsung buka HALAMAN UTAMA (home)
        startDestination = if (currentUser != null) "home" else "welcome"
        isLoading = false
    }

    fun navigateToMain(route: String) {
        navController.navigate(route) {
            // Main tabs open their root destination. In particular, Layanan must
            // show the feature grid instead of restoring its last opened feature.
            popUpTo("home") { inclusive = false }
            launchSingleTop = true
        }
    }

    fun navigateToFeature(route: String) {
        navController.navigate(route) {
            launchSingleTop = true
            restoreState = true
        }
    }

    if (isLoading) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
    } else {
        val backStackEntry by navController.currentBackStackEntryAsState()
        val currentRoute = backStackEntry?.destination?.route.orEmpty()
        val showMainNavigation = currentRoute !in setOf("splash", "welcome", "login", "signup")

        Box(modifier = Modifier.fillMaxSize()) {
        NavHost(
            navController = navController,
            startDestination = startDestination,
            modifier = Modifier.fillMaxSize().padding(bottom = if (showMainNavigation) 122.dp else 0.dp)
        ) {

            // --- AUTH & PROFILE ---
            composable("welcome") {
                WelcomeScreen(
                    onSignIn = {
                        navController.navigate("login") {
                            launchSingleTop = true
                        }
                    },
                    onSignUp = {
                        navController.navigate("signup") {
                            launchSingleTop = true
                        }
                    }
                )
            }
            composable("login") {
                LoginScreen(
                    viewModel = authViewModel,
                    onLoginSuccess = {
                        aktivitasViewModel.loadAktivitas()
                        referensiViewModel.loadReferensi()
                        dosenViewModel.loadDosen()
                        jadwalViewModel.loadJadwalList()
                        navController.navigate("home") {
                            popUpTo("welcome") { inclusive = true }
                        }
                    },
                    onNavigateToSignUp = {
                        navController.navigate("signup") { launchSingleTop = true }
                    },
                    onBack = { navController.popBackStack() }
                )
            }
            composable("signup") {
                SignUpScreen(
                    viewModel = authViewModel,
                    onSignUpSuccess = {
                        aktivitasViewModel.loadAktivitas()
                        referensiViewModel.loadReferensi()
                        jadwalViewModel.loadJadwalList()
                        navController.navigate("home") {
                            popUpTo("welcome") { inclusive = true }
                        }
                    },
                    onNavigateToLogin = {
                        navController.navigate("login") {
                            popUpTo("signup") { inclusive = true }
                            launchSingleTop = true
                        }
                    },
                    onBack = { navController.popBackStack() }
                )
            }
            composable("profile") {
                ProfileScreen(
                    authRepository = authRepository,
                    onLogout = {
                        authViewModel.resetAuthState()
                        navController.navigate("login") {
                            popUpTo(0) { inclusive = true }
                        }
                    },
                    onBackClick = { navController.popBackStack() },
                    onNavigateRoute = { route -> navigateToMain(route) }
                )
            }

            // --- HALAMAN UTAMA (DASHBOARD 6 MENU) ---
            composable("home") {
                HomeScreen(
                    onOpenCatatan = { navigateToFeature("catatan_list") },
                    onOpenRecentNote = {
                        RecentCatatanStore.requestOpenRecent()
                        navigateToFeature("catatan_list")
                    },
                    onProfileClick = { navigateToMain("profile") }
                )
            }
            composable("more") {
                MoreFeaturesScreen(
                    onNavigateRoute = { route -> navigateToFeature(route) },
                    onProfileClick = { navigateToMain("profile") }
                )
            }

            // --- FITUR 5: KOLEKSI REFERENSI (FITURMU) ---
            composable("referensi_list") {
                ReferensiSemesterScreen(
                    viewModel = referensiViewModel,
                    onNavigateToMataKuliah = { semester ->
                        navController.navigate("referensi_matakuliah/$semester")
                    }
                )
            }
            composable("referensi_matakuliah/{semester}") { backStackEntry ->
                val semString = backStackEntry.arguments?.getString("semester")
                val semester = semString?.toIntOrNull() ?: 1

                ReferensiMataKuliahScreen(
                    semester = semester,
                    viewModel = referensiViewModel,
                    onNavigateBack = { navController.popBackStack() },
                    onNavigateToReferensiList = { sem, mk ->
                        val encodedMk = Uri.encode(mk)
                        navController.navigate("referensi_items/$sem/$encodedMk")
                    }
                )
            }
            composable("referensi_items/{semester}/{matakuliah}") { backStackEntry ->
                val semString = backStackEntry.arguments?.getString("semester")
                val semester = semString?.toIntOrNull() ?: 1
                val matakuliah = backStackEntry.arguments?.getString("matakuliah").orEmpty()

                ReferensiListScreen(
                    semester = semester,
                    mataKuliah = matakuliah,
                    viewModel = referensiViewModel,
                    onNavigateBack = { navController.popBackStack() },
                    onNavigateRoute = { route -> navigateToMain(route) },
                    onNavigateToDetail = { referensiId ->
                        navController.navigate("referensi_detail/$referensiId")
                    },
                    onNavigateToAdd = {
                        val encodedMk = Uri.encode(matakuliah)
                        navController.navigate("referensi_form?semester=$semester&matakuliah=$encodedMk")
                    }
                )
            }
            composable("referensi_detail/{id}") { backStackEntry ->
                val idString = backStackEntry.arguments?.getString("id")
                val referensiId = idString?.toIntOrNull() ?: 0

                ReferensiDetailScreen(
                    referensiId = referensiId,
                    viewModel = referensiViewModel,
                    onNavigateBack = { navController.popBackStack() },
                    onNavigateToEdit = { editId ->
                        navController.navigate("referensi_form?id=$editId")
                    },
                    onOpenPdf = { url, title ->
                        val encodedUrl = Uri.encode(url)
                        val encodedTitle = Uri.encode(title)
                        navController.navigate("referensi_pdf_viewer?url=$encodedUrl&title=$encodedTitle")
                    }
                )
            }
            composable("referensi_form?id={id}&semester={semester}&matakuliah={matakuliah}") { backStackEntry ->
                val idString = backStackEntry.arguments?.getString("id")
                val referensiId = idString?.toIntOrNull()
                val semester = backStackEntry.arguments?.getString("semester")?.toIntOrNull()
                val matakuliah = backStackEntry.arguments?.getString("matakuliah")

                ReferensiFormScreen(
                    referensiId = referensiId,
                    presetSemester = semester,
                    presetMataKuliah = matakuliah,
                    viewModel = referensiViewModel,
                    onNavigateBack = { navController.popBackStack() }
                )
            }
            composable("referensi_form") {
                ReferensiFormScreen(
                    referensiId = null,
                    presetSemester = null,
                    presetMataKuliah = null,
                    viewModel = referensiViewModel,
                    onNavigateBack = { navController.popBackStack() }
                )
            }
            composable("referensi_pdf_viewer?url={url}&title={title}") { backStackEntry ->
                val url = backStackEntry.arguments?.getString("url").orEmpty()
                val title = backStackEntry.arguments?.getString("title").orEmpty()
                PdfViewerScreen(
                    pdfUrl = url,
                    title = title,
                    onBackClick = { navController.popBackStack() }
                )
            }
            composable("referensi_form?id={id}") { backStackEntry ->
                val idString = backStackEntry.arguments?.getString("id")
                val referensiId = idString?.toIntOrNull()

                ReferensiFormScreen(
                    referensiId = referensiId,
                    viewModel = referensiViewModel,
                    onNavigateBack = { navController.popBackStack() }
                )
            }

            // --- FITUR CATATAN AKADEMIK ---
            composable("catatan_list") {
                CatatanFeatureScreen(
                    repository = catatanRepository,
                    onNavigateRoute = { route -> navigateToMain(route) }
                )
            }

            // --- FITUR AKTIVITAS KAMPUS ---
            composable("aktivitas_list") {
                val aktivitasState by aktivitasViewModel.uiState.collectAsState()
                AktivitasListScreen(
                    state = aktivitasState,
                    viewModel = aktivitasViewModel,
                    onAddClick = { navController.navigate("aktivitas_form") },
                    onItemClick = { item -> navController.navigate("aktivitas_detail/${item.id}") },
                    onProfileClick = { navigateToMain("profile") },
                    onNavigateRoute = { route -> navigateToMain(route) }
                )
            }
            composable("aktivitas_form") {
                AktivitasFormScreen(
                    onSubmit = { item -> aktivitasViewModel.addAktivitas(item) { navController.popBackStack() } },
                    onBackClick = { navController.popBackStack() }
                )
            }
            composable("aktivitas_detail/{id}") { backStackEntry ->
                val id = backStackEntry.arguments?.getString("id")
                val state by aktivitasViewModel.uiState.collectAsState()
                if (state is AktivitasUiState.Success) {
                    val item = (state as AktivitasUiState.Success).list.find { it.id == id }
                    item?.let {
                        AktivitasDetailScreen(
                            item = it,
                            onEditClick = { navController.navigate("aktivitas_edit/${it.id}") },
                            onDeleteClick = {
                                it.id?.let { itemId ->
                                    aktivitasViewModel.deleteAktivitas(itemId) { navController.popBackStack() }
                                }
                            },
                            onBackClick = { navController.popBackStack() }
                        )
                    }
                }
            }
            composable("aktivitas_edit/{id}") { backStackEntry ->
                val id = backStackEntry.arguments?.getString("id")
                val state by aktivitasViewModel.uiState.collectAsState()
                if (state is AktivitasUiState.Success) {
                    val item = (state as AktivitasUiState.Success).list.find { it.id == id }
                    item?.let {
                        AktivitasFormScreen(
                            initialData = it,
                            onSubmit = { updatedItem ->
                                id?.let { itemId ->
                                    aktivitasViewModel.updateAktivitas(itemId, updatedItem) { navController.popBackStack() }
                                }
                            },
                            onBackClick = { navController.popBackStack() }
                        )
                    }
                }
            }

            // --- PLACEHOLDER FITUR TEMAN KELOMPOK LAIN (FITUR 1-4) ---
            // --- FITUR 1: MANAJEMEN TUGAS KULIAH ---
            composable("tugas_list") {
                TugasListScreen(
                    viewModel = tugasViewModel,
                    onAddClick = { navController.navigate("tugas_form") },
                    onItemClick = { item -> navController.navigate("tugas_detail/${item.id}") },
                    onProfileClick = { navigateToMain("profile") }
                )
            }
            composable("tugas_form") {
                TugasFormScreen(
                    viewModel = tugasViewModel,
                    onSaved = { navController.popBackStack() },
                    onBackClick = { navController.popBackStack() }
                )
            }
            composable("tugas_detail/{id}") { backStackEntry ->
                val id = backStackEntry.arguments?.getString("id")
                val state by tugasViewModel.uiState.collectAsState()
                PesanErrorToast(tugasViewModel)
                val tugas = (state as? TugasUiState.Success)?.list?.find { it.id == id }
                if (tugas != null) {
                    TugasDetailScreen(
                        tugas = tugas,
                        onEditClick = { navController.navigate("tugas_edit/${tugas.id}") },
                        onDeleteClick = {
                            tugas.id?.let { itemId ->
                                tugasViewModel.deleteTugas(itemId) { navController.popBackStack() }
                            }
                        },
                        onStatusChange = { statusBaru -> tugasViewModel.ubahStatus(tugas, statusBaru) },
                        onBackClick = { navController.popBackStack() }
                    )
                } else {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        if (state is TugasUiState.Success) Text("Tugas tidak ditemukan")
                        else CircularProgressIndicator()
                    }
                }
            }
            composable("tugas_edit/{id}") { backStackEntry ->
                val id = backStackEntry.arguments?.getString("id")
                val state by tugasViewModel.uiState.collectAsState()
                val tugas = (state as? TugasUiState.Success)?.list?.find { it.id == id }
                if (tugas != null) {
                    TugasFormScreen(
                        viewModel = tugasViewModel,
                        initialData = tugas,
                        onSaved = { navController.popBackStack() },
                        onBackClick = { navController.popBackStack() }
                    )
                } else {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                }
            }

            composable("jadwal_list") {
                JadwalListScreen(
                    onAddClick = { navController.navigate("jadwal_form") },
                    onItemClick = { item -> navController.navigate("jadwal_detail/${item.id}") },
                    onProfileClick = { navigateToMain("profile") },
                    onNavigateRoute = { route -> navigateToMain(route) },
                    viewModel = jadwalViewModel
                )
            }
            composable("jadwal_form") {
                JadwalFormScreen(
                    onSubmit = { item ->
                        jadwalViewModel.addJadwal(item) { navController.popBackStack() }
                    },
                    onBackClick = { navController.popBackStack() }
                )
            }
            composable("jadwal_detail/{id}") { backStackEntry ->
                val id = backStackEntry.arguments?.getString("id").orEmpty()
                val state by jadwalViewModel.uiState.collectAsState()
                val jadwal = (state as? JadwalUiState.Success)?.list?.find { it.id == id }
                if (jadwal != null) {
                    JadwalDetailScreen(
                        item = jadwal,
                        viewModel = jadwalViewModel,
                        onEditClick = { navController.navigate("jadwal_edit/${jadwal.id}") },
                        onDeleteClick = {
                            jadwalViewModel.deleteJadwal(jadwal.id) { navController.popBackStack() }
                        },
                        onBackClick = { navController.popBackStack() }
                    )
                } else {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        if (state is JadwalUiState.Success) Text("Jadwal tidak ditemukan")
                        else CircularProgressIndicator()
                    }
                }
            }
            composable("jadwal_edit/{id}") { backStackEntry ->
                val id = backStackEntry.arguments?.getString("id").orEmpty()
                val state by jadwalViewModel.uiState.collectAsState()
                val jadwal = (state as? JadwalUiState.Success)?.list?.find { it.id == id }
                if (jadwal != null) {
                    JadwalFormScreen(
                        initialData = jadwal,
                        onSubmit = { updated ->
                            jadwalViewModel.updateJadwal(id, updated) { navController.popBackStack() }
                        },
                        onBackClick = { navController.popBackStack() }
                    )
                } else {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        if (state is JadwalUiState.Success) Text("Jadwal tidak ditemukan")
                        else CircularProgressIndicator()
                    }
                }
            }
            // --- FITUR 4: DIREKTORI DOSEN ---
            composable("dosen_list") {
                DosenListScreen(
                    viewModel = dosenViewModel,
                    onNavigateToDetail = { dosenId ->
                        navController.navigate("dosen_detail/$dosenId")
                    },
                    onNavigateToAdd = {
                        navController.navigate("dosen_form")
                    },
                    onProfileClick = { navigateToMain("profile") },
                    onNavigateRoute = { route -> navigateToMain(route) }
                )
            }
            composable("dosen_detail/{id}") { backStackEntry ->
                val dosenId = backStackEntry.arguments?.getString("id").orEmpty()
                DosenDetailScreen(
                    dosenId = dosenId,
                    viewModel = dosenViewModel,
                    onNavigateBack = { navController.popBackStack() },
                    onNavigateToEdit = { editId ->
                        navController.navigate("dosen_form?id=$editId")
                    }
                )
            }
            composable("dosen_form?id={id}") { backStackEntry ->
                val dosenId = backStackEntry.arguments?.getString("id")
                DosenFormScreen(
                    dosenId = dosenId,
                    viewModel = dosenViewModel,
                    onNavigateBack = { navController.popBackStack() }
                )
            }
            composable("dosen_form") {
                DosenFormScreen(
                    dosenId = null,
                    viewModel = dosenViewModel,
                    onNavigateBack = { navController.popBackStack() }
                )
            }
        }
            if (showMainNavigation) {
                AksaBottomNavigation(
                    selectedRoute = when (currentRoute) {
                        "home" -> "home"
                        "profile" -> "profile"
                        else -> "more"
                    },
                    onNavigate = { route ->
                        when (route) {
                            "home", "profile", "more" -> navigateToMain(route)
                            else -> {
                                navController.navigate(route) {
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                        }
                    }
                )
            }
        }
    }
}

@Composable
fun PlaceholderScreen(title: String) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text("Halaman $title sedang dikembangkan oleh anggota kelompok.")
    }
}
