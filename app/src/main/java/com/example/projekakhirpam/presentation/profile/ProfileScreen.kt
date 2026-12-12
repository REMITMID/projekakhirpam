package com.example.projekakhirpam.presentation.profile

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.ImageDecoder
import android.net.Uri
import android.content.Context
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Brightness6
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Wc
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.projekakhirpam.domain.model.User
import com.example.projekakhirpam.domain.repository.AuthRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeout
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.net.URL

private const val PAGE_MENU = "menu"
private const val PAGE_PROFILE = "profile"
private const val MAX_PROFILE_IMAGE_SIZE = 1600

private data class PreparedProfileImage(
    val bitmap: Bitmap,
    val bytes: ByteArray
)

private fun prepareProfileImage(context: Context, uri: Uri): PreparedProfileImage {
    val resolver = context.contentResolver
    val decoded = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
        runCatching {
            val source = ImageDecoder.createSource(resolver, uri)
            ImageDecoder.decodeBitmap(source) { decoder, info, _ ->
                val scale = minOf(
                    1f,
                    MAX_PROFILE_IMAGE_SIZE.toFloat() / info.size.width,
                    MAX_PROFILE_IMAGE_SIZE.toFloat() / info.size.height
                )
                decoder.setTargetSize(
                    (info.size.width * scale).toInt().coerceAtLeast(1),
                    (info.size.height * scale).toInt().coerceAtLeast(1)
                )
                decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
            }
        }.getOrElse { decodeWithBitmapFactory(resolver, uri) }
    } else {
        decodeWithBitmapFactory(resolver, uri)
    }
    val scale = minOf(
        1f,
        MAX_PROFILE_IMAGE_SIZE.toFloat() / decoded.width,
        MAX_PROFILE_IMAGE_SIZE.toFloat() / decoded.height
    )
    val bitmap = if (scale < 1f) {
        Bitmap.createScaledBitmap(
            decoded,
            (decoded.width * scale).toInt().coerceAtLeast(1),
            (decoded.height * scale).toInt().coerceAtLeast(1),
            true
        )
    } else {
        decoded
    }

    val output = ByteArrayOutputStream()
    check(bitmap.compress(Bitmap.CompressFormat.JPEG, 82, output)) {
        "Gambar tidak dapat diproses"
    }
    return PreparedProfileImage(bitmap, output.toByteArray())
}

private fun decodeWithBitmapFactory(
    resolver: android.content.ContentResolver,
    uri: Uri
): Bitmap {
    val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
        ?: error("Gambar tidak dapat dibaca")
    if (bounds.outWidth <= 0 || bounds.outHeight <= 0) {
        error("Format gambar tidak didukung oleh perangkat")
    }

    var sampleSize = 1
    while (bounds.outWidth / sampleSize > MAX_PROFILE_IMAGE_SIZE * 2 ||
        bounds.outHeight / sampleSize > MAX_PROFILE_IMAGE_SIZE * 2
    ) {
        sampleSize *= 2
    }
    val options = BitmapFactory.Options().apply { inSampleSize = sampleSize }
    return resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, options) }
        ?: error("Gambar tidak dapat dibaca")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    authRepository: AuthRepository,
    onLogout: () -> Unit,
    onBackClick: () -> Unit,
    onNavigateRoute: (String) -> Unit,
    onOpenAppearance: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var page by rememberSaveable { mutableStateOf(PAGE_MENU) }
    var user by remember { mutableStateOf<User?>(null) }
    var profileImageUrl by remember { mutableStateOf<String?>(null) }
    var profileBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var isUploading by remember { mutableStateOf(false) }
    var uploadError by remember { mutableStateOf<String?>(null) }
    var showAbout by remember { mutableStateOf(false) }
    var showLogoutConfirmation by remember { mutableStateOf(false) }

    var fullName by rememberSaveable { mutableStateOf("") }
    var dateOfBirth by rememberSaveable { mutableStateOf("") }
    var gender by rememberSaveable { mutableStateOf("") }
    var mobileNumber by rememberSaveable { mutableStateOf("") }

    val prefs = remember(context) { context.getSharedPreferences("profile", 0) }

    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri == null) return@rememberLauncherForActivityResult
        scope.launch {
            isUploading = true
            uploadError = null
            runCatching {
                val prepared = withContext(Dispatchers.IO) {
                    prepareProfileImage(context, uri)
                }
                // Tampilkan pratinjau lokal terlebih dahulu agar pengguna tidak menunggu jaringan.
                profileBitmap = prepared.bitmap
                val url = withTimeout(45_000L) {
                    authRepository.uploadProfileImage(prepared.bytes, "jpg").getOrThrow()
                }
                profileImageUrl = url
                user?.id?.let { id -> prefs.edit().putString("avatar_$id", url).apply() }
            }.onFailure { uploadError = it.message ?: "Gagal mengunggah foto profil" }
            isUploading = false
        }
    }

    LaunchedEffect(Unit) {
        user = authRepository.getCurrentUser()
    }

    LaunchedEffect(user?.id) {
        val userId = user?.id ?: return@LaunchedEffect
        profileImageUrl = prefs.getString("avatar_$userId", null)
        fullName = prefs.getString("name_$userId", "") ?: ""
        dateOfBirth = prefs.getString("birth_$userId", "") ?: ""
        gender = prefs.getString("gender_$userId", "") ?: ""
        mobileNumber = prefs.getString("phone_$userId", "") ?: ""
        profileImageUrl?.let { url ->
            profileBitmap = withContext(Dispatchers.IO) {
                runCatching { URL(url).openStream().use { BitmapFactory.decodeStream(it) } }.getOrNull()
            }
        }
    }

    if (page == PAGE_PROFILE) {
        ProfileForm(
            user = user,
            profileBitmap = profileBitmap,
            isUploading = isUploading,
            uploadError = uploadError,
            fullName = fullName,
            dateOfBirth = dateOfBirth,
            gender = gender,
            mobileNumber = mobileNumber,
            onBack = { page = PAGE_MENU },
        onPickImage = { imagePickerLauncher.launch(arrayOf("image/*")) },
            onFullNameChange = { fullName = it },
            onDateOfBirthChange = { dateOfBirth = it },
            onGenderChange = { gender = it },
            onMobileNumberChange = { mobileNumber = it },
            onSave = {
                user?.id?.let { id ->
                    prefs.edit()
                        .putString("name_$id", fullName.trim())
                        .putString("birth_$id", dateOfBirth.trim())
                        .putString("gender_$id", gender)
                        .putString("phone_$id", mobileNumber.trim())
                        .apply()
                }
                page = PAGE_MENU
            }
        )
    } else {
        ProfileMenu(
            user = user,
            displayName = fullName,
            profileBitmap = profileBitmap,
            profileImageUrl = profileImageUrl,
            onBack = onBackClick,
            onOpenProfile = { page = PAGE_PROFILE },
            onOpenAppearance = onOpenAppearance,
            onShowAbout = { showAbout = true },
            onLogout = { showLogoutConfirmation = true }
        )
    }

    if (showAbout) {
        AlertDialog(
            onDismissRequest = { showAbout = false },
            confirmButton = { TextButton(onClick = { showAbout = false }) { Text("Tutup") } },
            icon = { Icon(Icons.Default.Info, contentDescription = null) },
            title = { Text("Tentang AKSA") },
            text = {
                Text("AKSA (Asisten Kuliah Mahasiswa) membantu mengelola tugas, jadwal, catatan, dosen, referensi, dan aktivitas kampus dalam satu aplikasi.")
            }
        )
    }

    if (showLogoutConfirmation) {
        AlertDialog(
            onDismissRequest = { showLogoutConfirmation = false },
            confirmButton = {
                TextButton(onClick = {
                    showLogoutConfirmation = false
                    scope.launch {
                        authRepository.logout()
                        onLogout()
                    }
                }) { Text("Keluar", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = { TextButton(onClick = { showLogoutConfirmation = false }) { Text("Batal") } },
            title = { Text("Keluar dari akun?") },
            text = { Text("Anda perlu login kembali untuk mengakses data AKSA.") }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ProfileMenu(
    user: User?,
    displayName: String,
    profileBitmap: Bitmap?,
    profileImageUrl: String?,
    onBack: () -> Unit,
    onOpenProfile: () -> Unit,
    onOpenAppearance: () -> Unit,
    onShowAbout: () -> Unit,
    onLogout: () -> Unit
) {
    val name = displayName.trim().ifBlank {
        user?.email?.substringBefore("@")?.takeIf { it.isNotBlank() } ?: "Pengguna"
    }
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text("Profil", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding).padding(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.extraLarge,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.28f)),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    ProfileAvatar(profileBitmap, 64.dp)
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text(
                            user?.email ?: "Memuat...",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1
                        )
                        Text(
                            if (profileImageUrl != null) "Profil aktif" else "Lengkapi profil Anda",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }

            Text("Akun", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.extraLarge,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    ProfileMenuItem(Icons.Default.Person, "Profil Saya", "Kelola informasi profil", onOpenProfile)
                    ProfileMenuItem(Icons.Default.Brightness6, "Mode Tampilan", "Terang, gelap, atau sesuai sistem", onOpenAppearance)
                    ProfileMenuItem(Icons.Default.Info, "Tentang Aplikasi", "Informasi mengenai aplikasi AKSA", onShowAbout)
                }
            }

            Spacer(Modifier.weight(1f))
            OutlinedButton(
                onClick = onLogout,
                modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp),
                shape = MaterialTheme.shapes.small,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.error),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error)
            ) {
                Icon(Icons.Default.Logout, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("Keluar", fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ProfileMenuItem(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    ListItem(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        leadingContent = { Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary) },
        headlineContent = { Text(title, fontWeight = FontWeight.SemiBold) },
        supportingContent = { Text(subtitle, style = MaterialTheme.typography.bodySmall) },
        colors = ListItemDefaults.colors(containerColor = MaterialTheme.colorScheme.surface)
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ProfileForm(
    user: User?,
    profileBitmap: Bitmap?,
    isUploading: Boolean,
    uploadError: String?,
    fullName: String,
    dateOfBirth: String,
    gender: String,
    mobileNumber: String,
    onBack: () -> Unit,
    onPickImage: () -> Unit,
    onFullNameChange: (String) -> Unit,
    onDateOfBirthChange: (String) -> Unit,
    onGenderChange: (String) -> Unit,
    onMobileNumberChange: (String) -> Unit,
    onSave: () -> Unit
) {
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text("Profil Saya", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali")
                    }
                }
            )
        },
        bottomBar = {
            Surface(shadowElevation = 8.dp, color = MaterialTheme.colorScheme.background) {
                Button(
                    onClick = onSave,
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 12.dp).height(52.dp),
                    shape = MaterialTheme.shapes.small
                ) {
                    Icon(Icons.Default.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Simpan Perubahan", fontWeight = FontWeight.SemiBold)
                }
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                Box(contentAlignment = Alignment.BottomEnd) {
                    ProfileAvatar(profileBitmap, 112.dp)
                    SmallFloatingActionButton(
                        onClick = onPickImage,
                        modifier = Modifier.size(38.dp),
                        containerColor = MaterialTheme.colorScheme.primary
                    ) {
                        Icon(Icons.Default.CameraAlt, contentDescription = "Ubah foto profil", modifier = Modifier.size(19.dp))
                    }
                }
            }
            Text(
                if (isUploading) "Mengunggah foto profil..." else "Ketuk ikon kamera untuk mengubah foto",
                modifier = Modifier.fillMaxWidth(),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )
            uploadError?.let { Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) }

            ProfileSectionTitle("Data Dasar")
            OutlinedTextField(
                value = fullName,
                onValueChange = onFullNameChange,
                label = { Text("Nama lengkap") },
                leadingIcon = { Icon(Icons.Default.Person, contentDescription = null) },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
            OutlinedTextField(
                value = dateOfBirth,
                onValueChange = onDateOfBirthChange,
                label = { Text("Tanggal lahir") },
                placeholder = { Text("Contoh: 7 Juli 2002") },
                leadingIcon = { Icon(Icons.Default.CalendarToday, contentDescription = null) },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
            Text("Jenis kelamin", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                FilterChip(selected = gender == "Laki-laki", onClick = { onGenderChange("Laki-laki") }, label = { Text("Laki-laki") }, leadingIcon = { Icon(Icons.Default.Wc, contentDescription = null, modifier = Modifier.size(18.dp)) })
                FilterChip(selected = gender == "Perempuan", onClick = { onGenderChange("Perempuan") }, label = { Text("Perempuan") }, leadingIcon = { Icon(Icons.Default.Wc, contentDescription = null, modifier = Modifier.size(18.dp)) })
            }

            ProfileSectionTitle("Data Kontak")
            OutlinedTextField(
                value = mobileNumber,
                onValueChange = onMobileNumberChange,
                label = { Text("Nomor telepon") },
                leadingIcon = { Icon(Icons.Default.Phone, contentDescription = null) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
            OutlinedTextField(
                value = user?.email ?: "Memuat...",
                onValueChange = {},
                readOnly = true,
                label = { Text("Email") },
                leadingIcon = { Icon(Icons.Default.Email, contentDescription = null) },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
            Spacer(Modifier.height(12.dp))
        }
    }
}

@Composable
private fun ProfileAvatar(bitmap: Bitmap?, size: androidx.compose.ui.unit.Dp) {
    Surface(
        shape = CircleShape,
        color = MaterialTheme.colorScheme.surface,
        modifier = Modifier.border(4.dp, MaterialTheme.colorScheme.surface, CircleShape)
    ) {
        if (bitmap != null) {
            Image(
                bitmap = bitmap.asImageBitmap(),
                contentDescription = "Foto profil pengguna",
                contentScale = ContentScale.Crop,
                modifier = Modifier.size(size)
            )
        } else {
            Icon(
                Icons.Default.Person,
                contentDescription = "Avatar pengguna",
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(size / 4).size(size / 2)
            )
        }
    }
}

@Composable
private fun ProfileSectionTitle(title: String) {
    Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 6.dp))
}
