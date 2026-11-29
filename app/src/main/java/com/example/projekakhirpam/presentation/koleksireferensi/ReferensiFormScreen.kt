package com.example.projekakhirpam.presentation.koleksireferensi

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AttachFile
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.projekakhirpam.domain.model.Referensi
import com.example.projekakhirpam.presentation.components.aksaOutlinedTextFieldColors
import com.example.projekakhirpam.presentation.theme.AksaPalette

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReferensiFormScreen(
    referensiId: Int? = null,
    presetSemester: Int? = null,
    presetMataKuliah: String? = null,
    viewModel: ReferensiViewModel,
    onNavigateBack: () -> Unit
) {
    val context = LocalContext.current
    val isEditMode = referensiId != null && referensiId != 0

    var selectedTab by remember { mutableStateOf("Link") } // "Link" or "PDF"

    var judul by remember { mutableStateOf("") }
    var penulis by remember { mutableStateOf("") }
    var tahunTerbit by remember { mutableStateOf("2025") }
    var kategori by remember { mutableStateOf("Jurnal") }
    var urlReferensi by remember { mutableStateOf("") }
    var existingFileUrl by remember { mutableStateOf<String?>(null) }
    var catatan by remember { mutableStateOf("") }

    var selectedPdfUri by remember { mutableStateOf<Uri?>(null) }
    var selectedPdfFileName by remember { mutableStateOf<String?>(null) }

    var isSaving by remember { mutableStateOf(false) }
    var savingStatusText by remember { mutableStateOf("") }
    var validationError by remember { mutableStateOf<String?>(null) }

    val kategoriOptions = listOf("Jurnal", "Buku", "Web")

    val pdfPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            selectedPdfUri = uri
            selectedPdfFileName = getFileNameFromUri(context, uri) ?: "referensi.pdf"
            validationError = null
            selectedTab = "PDF"
        }
    }

    LaunchedEffect(referensiId) {
        if (referensiId != null && referensiId != 0) {
            viewModel.getReferensiById(referensiId) { item ->
                if (item != null) {
                    judul = item.judul
                    penulis = item.penulis
                    tahunTerbit = item.tahunTerbit.ifBlank { "2025" }
                    kategori = item.kategori.ifBlank { "Jurnal" }
                    urlReferensi = item.urlReferensi
                    existingFileUrl = item.fileUrl
                    catatan = item.catatan
                    if (!item.fileUrl.isNullOrBlank()) {
                        selectedTab = "PDF"
                    }
                }
            }
        }
    }

    Scaffold(
        containerColor = Color(0xFF121212),
        topBar = {
            TopAppBar(
                title = { Text(if (isEditMode) "Edit Referensi" else "Tambah Referensi", fontWeight = FontWeight.Bold, color = Color.White) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF121212))
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            if (validationError != null) {
                Text(
                    text = validationError ?: "",
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            // TOP TAB SELECTOR (LINK | PDF)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(CircleShape)
                    .background(Color(0xFF1E1E1E))
                    .padding(4.dp)
            ) {
                Row(modifier = Modifier.fillMaxWidth()) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(CircleShape)
                            .background(if (selectedTab == "Link") AksaPalette.AksaYellow else Color.Transparent)
                            .clickable { selectedTab = "Link" }
                            .padding(vertical = 12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Link",
                            fontWeight = FontWeight.Bold,
                            color = if (selectedTab == "Link") Color.Black else Color.White
                        )
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(CircleShape)
                            .background(if (selectedTab == "PDF") AksaPalette.AksaYellow else Color.Transparent)
                            .clickable { selectedTab = "PDF" }
                            .padding(vertical = 12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "PDF",
                            fontWeight = FontWeight.Bold,
                            color = if (selectedTab == "PDF") Color.Black else Color.White
                        )
                    }
                }
            }

            // JUDUL FIELD
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "Judul",
                    style = MaterialTheme.typography.labelLarge,
                    color = Color(0xFFA0A0A0)
                )
                OutlinedTextField(
                    value = judul,
                    onValueChange = {
                        judul = it
                        validationError = null
                    },
                    placeholder = { Text("Judul referensi", color = Color(0xFF666666)) },
                    colors = aksaOutlinedTextFieldColors(),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
            }

            // PENULIS & TAHUN ROW
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Column(
                    modifier = Modifier.weight(0.65f),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "Penulis",
                        style = MaterialTheme.typography.labelLarge,
                        color = Color(0xFFA0A0A0)
                    )
                    OutlinedTextField(
                        value = penulis,
                        onValueChange = {
                            penulis = it
                            validationError = null
                        },
                        placeholder = { Text("Nama penulis", color = Color(0xFF666666)) },
                        colors = aksaOutlinedTextFieldColors(),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                }

                Column(
                    modifier = Modifier.weight(0.35f),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "Tahun",
                        style = MaterialTheme.typography.labelLarge,
                        color = Color(0xFFA0A0A0)
                    )
                    OutlinedTextField(
                        value = tahunTerbit,
                        onValueChange = { tahunTerbit = it },
                        placeholder = { Text("2025", color = Color(0xFF666666)) },
                        colors = aksaOutlinedTextFieldColors(),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                }
            }

            // KATEGORI CHIPS
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Kategori",
                    style = MaterialTheme.typography.labelLarge,
                    color = Color(0xFFA0A0A0)
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    kategoriOptions.forEach { option ->
                        val isSelected = kategori.equals(option, ignoreCase = true)
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(if (isSelected) AksaPalette.AksaYellow else Color(0xFF262626))
                                .clickable { kategori = option }
                                .padding(horizontal = 18.dp, vertical = 8.dp),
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
            }

            // URL REFERENSI (WHEN LINK TAB SELECTED)
            if (selectedTab == "Link") {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "URL Referensi",
                        style = MaterialTheme.typography.labelLarge,
                        color = Color(0xFFA0A0A0)
                    )
                    OutlinedTextField(
                        value = urlReferensi,
                        onValueChange = { urlReferensi = it },
                        placeholder = { Text("https://", color = Color(0xFF666666)) },
                        colors = aksaOutlinedTextFieldColors(),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                }
            } else {
                // FILE PDF UPLOAD CARD (WHEN PDF TAB SELECTED)
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "File PDF Referensi",
                        style = MaterialTheme.typography.labelLarge,
                        color = Color(0xFFA0A0A0)
                    )

                    if (selectedPdfUri != null || !existingFileUrl.isNullOrBlank()) {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = Color(0xFF2C2812))
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.PictureAsPdf,
                                        contentDescription = "File PDF",
                                        tint = AksaPalette.AksaYellow
                                    )
                                    Text(
                                        text = selectedPdfFileName ?: existingFileUrl?.substringAfterLast("/") ?: "File PDF Terlampir",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = Color.White,
                                        fontWeight = FontWeight.Medium
                                    )
                                }
                                IconButton(onClick = {
                                    selectedPdfUri = null
                                    selectedPdfFileName = null
                                    existingFileUrl = null
                                }) {
                                    Icon(Icons.Default.Close, contentDescription = "Hapus File", tint = Color.White)
                                }
                            }
                        }
                    } else {
                        OutlinedButton(
                            onClick = { pdfPickerLauncher.launch("*/*") },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = AksaPalette.AksaYellow)
                        ) {
                            Icon(Icons.Default.AttachFile, contentDescription = null, tint = AksaPalette.AksaYellow)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Pilih File PDF dari Perangkat", color = Color.White)
                        }
                    }
                }
            }

            // CATATAN FIELD
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "Catatan",
                    style = MaterialTheme.typography.labelLarge,
                    color = Color(0xFFA0A0A0)
                )
                OutlinedTextField(
                    value = catatan,
                    onValueChange = { catatan = it },
                    placeholder = { Text("Tulis catatan singkat", color = Color(0xFF666666)) },
                    colors = aksaOutlinedTextFieldColors(),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 3,
                    maxLines = 5
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // BOTTOM SAVE BUTTON
            Button(
                onClick = {
                    if (judul.isBlank()) {
                        validationError = "Judul referensi tidak boleh kosong"
                        return@Button
                    }
                    if (penulis.isBlank()) {
                        validationError = "Nama penulis tidak boleh kosong"
                        return@Button
                    }

                    isSaving = true
                    savingStatusText = "Menyimpan data & memproses PDF..."

                    val item = Referensi(
                        id = referensiId ?: 0,
                        semester = presetSemester,
                        mataKuliah = presetMataKuliah,
                        judul = judul.trim(),
                        penulis = penulis.trim(),
                        tahunTerbit = tahunTerbit.trim(),
                        kategori = kategori.trim(),
                        urlReferensi = urlReferensi.trim(),
                        fileUrl = existingFileUrl,
                        catatan = catatan.trim()
                    )

                    viewModel.simpanReferensiDenganPdf(
                        context = context,
                        referensi = item,
                        pdfUri = selectedPdfUri,
                        pdfFileName = selectedPdfFileName,
                        onSaved = {
                            isSaving = false
                            onNavigateBack()
                        },
                        onError = { errorMsg ->
                            isSaving = false
                            validationError = errorMsg
                        }
                    )
                },
                enabled = !isSaving,
                shape = CircleShape,
                colors = ButtonDefaults.buttonColors(
                    containerColor = AksaPalette.AksaYellow,
                    contentColor = Color.Black
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
            ) {
                if (isSaving) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            color = Color.Black
                        )
                        Text(
                            text = savingStatusText.ifBlank { "Menyimpan..." },
                            color = Color.Black,
                            fontWeight = FontWeight.Bold
                        )
                    }
                } else {
                    Text(
                        text = if (isEditMode) "Simpan Perubahan" else "Simpan Referensi",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color.Black
                    )
                }
            }
        }
    }
}

private fun getFileNameFromUri(context: Context, uri: Uri): String? {
    var name: String? = null
    if (uri.scheme == "content") {
        context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
            if (cursor.moveToFirst()) {
                val index = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                if (index != -1) name = cursor.getString(index)
            }
        }
    }
    return name ?: uri.lastPathSegment
}
