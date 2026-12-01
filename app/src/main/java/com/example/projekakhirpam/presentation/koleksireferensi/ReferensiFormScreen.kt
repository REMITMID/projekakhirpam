package com.example.projekakhirpam.presentation.koleksireferensi

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.projekakhirpam.domain.model.Referensi
import com.example.projekakhirpam.presentation.components.aksaOutlinedTextFieldColors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReferensiFormScreen(
    referensiId: Int? = null,
    mataKuliahId: String? = null,
    viewModel: ReferensiViewModel,
    onNavigateBack: () -> Unit
) {
    val context = LocalContext.current
    val isEditMode = referensiId != null && referensiId != 0

    var judul by remember { mutableStateOf("") }
    var penulis by remember { mutableStateOf("") }
    var tahunTerbit by remember { mutableStateOf("") }
    var kategori by remember { mutableStateOf("") }
    var urlReferensi by remember { mutableStateOf("") }
    var existingFileUrl by remember { mutableStateOf<String?>(null) }
    var catatan by remember { mutableStateOf("") }
    var fetchedMkId by remember { mutableStateOf("") }

    var selectedPdfUri by remember { mutableStateOf<Uri?>(null) }
    var selectedPdfFileName by remember { mutableStateOf<String?>(null) }

    var isSaving by remember { mutableStateOf(false) }
    var savingStatusText by remember { mutableStateOf("") }
    var validationError by remember { mutableStateOf<String?>(null) }

    val pdfPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            selectedPdfUri = uri
            selectedPdfFileName = getFileNameFromUri(context, uri) ?: "referensi.pdf"
            validationError = null
        }
    }

    LaunchedEffect(referensiId) {
        if (referensiId != null && referensiId != 0) {
            viewModel.getReferensiById(referensiId) { item ->
                if (item != null) {
                    judul = item.judul
                    penulis = item.penulis
                    tahunTerbit = item.tahunTerbit
                    kategori = item.kategori
                    urlReferensi = item.urlReferensi
                    existingFileUrl = item.fileUrl
                    catatan = item.catatan
                    fetchedMkId = item.mataKuliahId
                }
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (isEditMode) "Edit Referensi" else "Tambah Referensi", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (validationError != null) {
                Text(
                    text = validationError ?: "",
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            OutlinedTextField(
                value = judul,
                onValueChange = {
                    judul = it
                    validationError = null
                },
                label = { Text("Judul Referensi *") },
                colors = aksaOutlinedTextFieldColors(),
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            OutlinedTextField(
                value = penulis,
                onValueChange = {
                    penulis = it
                    validationError = null
                },
                label = { Text("Penulis *") },
                colors = aksaOutlinedTextFieldColors(),
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            OutlinedTextField(
                value = tahunTerbit,
                onValueChange = { tahunTerbit = it },
                label = { Text("Tahun Terbit (mis. 2024)") },
                colors = aksaOutlinedTextFieldColors(),
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            OutlinedTextField(
                value = kategori,
                onValueChange = { kategori = it },
                label = { Text("Kategori (Jurnal / Buku / Website)") },
                colors = aksaOutlinedTextFieldColors(),
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            OutlinedTextField(
                value = urlReferensi,
                onValueChange = { urlReferensi = it },
                label = { Text("URL / Link Referensi") },
                colors = aksaOutlinedTextFieldColors(),
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            // UNGGAH FILE PDF
            Text("File PDF Referensi", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)

            if (selectedPdfUri != null || !existingFileUrl.isNullOrBlank()) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Default.PictureAsPdf,
                                contentDescription = "File PDF",
                                tint = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            Text(
                                text = selectedPdfFileName ?: existingFileUrl?.substringAfterLast("/") ?: "File PDF Terlampir",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                fontWeight = FontWeight.Medium
                            )
                        }
                        IconButton(onClick = {
                            selectedPdfUri = null
                            selectedPdfFileName = null
                            existingFileUrl = null
                        }) {
                            Icon(Icons.Default.Close, contentDescription = "Hapus File")
                        }
                    }
                }
            } else {
                OutlinedButton(
                    onClick = { pdfPickerLauncher.launch("*/*") },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.AttachFile, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Unggah File PDF dari Perangkat")
                }
            }

            OutlinedTextField(
                value = catatan,
                onValueChange = { catatan = it },
                label = { Text("Catatan Tambahan") },
                colors = aksaOutlinedTextFieldColors(),
                modifier = Modifier.fillMaxWidth(),
                minLines = 3,
                maxLines = 5
            )

            Spacer(modifier = Modifier.height(12.dp))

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

                    val targetMkId = if (isEditMode) fetchedMkId else (mataKuliahId ?: "")

                    val item = Referensi(
                        id = referensiId ?: 0,
                        mataKuliahId = targetMkId,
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
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
            ) {
                if (isSaving) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                        Text(savingStatusText.ifBlank { "Menyimpan..." })
                    }
                } else {
                    Text(if (isEditMode) "Simpan Perubahan" else "Tambah Referensi")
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
