package com.example.projekakhirpam.presentation.koleksireferensi

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.projekakhirpam.domain.model.MataKuliahReferensi
import com.example.projekakhirpam.domain.model.Referensi
import com.example.projekakhirpam.domain.repository.ReferensiRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

class ReferensiViewModel(private val repository: ReferensiRepository) : ViewModel() {

    private val _referensiList = MutableStateFlow<List<Referensi>>(emptyList())
    val referensiList: StateFlow<List<Referensi>> = _referensiList.asStateFlow()

    private val _semesterList = MutableStateFlow<List<Int>>(listOf(1, 2, 3, 4, 5, 6, 7, 8))
    val semesterList: StateFlow<List<Int>> = _semesterList.asStateFlow()

    private val _mataKuliahList = MutableStateFlow<List<MataKuliahReferensi>>(
        listOf(
            MataKuliahReferensi("1", 1, "Pemrograman Mobile"),
            MataKuliahReferensi("2", 1, "Basis Data"),
            MataKuliahReferensi("3", 2, "Interaksi Manusia & Komputer"),
            MataKuliahReferensi("4", 2, "Algoritma & Struktur Data"),
            MataKuliahReferensi("5", 3, "Pemrograman Web")
        )
    )
    val mataKuliahList: StateFlow<List<MataKuliahReferensi>> = _mataKuliahList.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    init {
        loadReferensi()
    }

    fun loadReferensi() {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            try {
                _referensiList.value = repository.getSemuaReferensi().first()
            } catch (e: Exception) {
                _error.value = e.message ?: "Gagal memuat data referensi"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun tambahSemester(semesterNum: Int) {
        if (semesterNum > 0 && !_semesterList.value.contains(semesterNum)) {
            _semesterList.value = (_semesterList.value + semesterNum).sorted()
        }
    }

    fun tambahMataKuliah(semesterNum: Int, namaMataKuliah: String) {
        if (namaMataKuliah.isNotBlank()) {
            val newItem = MataKuliahReferensi(
                id = System.currentTimeMillis().toString(),
                semester = semesterNum,
                nama = namaMataKuliah.trim()
            )
            _mataKuliahList.value = _mataKuliahList.value + newItem
        }
    }

    fun uploadPdfFile(bytes: ByteArray, fileName: String, onUploaded: (String?) -> Unit) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            try {
                val url = repository.uploadPdfFile(bytes, fileName)
                onUploaded(url)
            } catch (e: Exception) {
                _error.value = "Gagal mengunggah file PDF: ${e.message}"
                onUploaded(null)
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun simpanReferensiDenganPdf(
        context: Context,
        referensi: Referensi,
        pdfUri: Uri?,
        pdfFileName: String?,
        onSaved: () -> Unit,
        onError: (String) -> Unit
    ) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            try {
                var finalFileUrl: String? = referensi.fileUrl

                if (pdfUri != null) {
                    val fileName = pdfFileName ?: "referensi_${System.currentTimeMillis()}.pdf"

                    val bytes = withContext(Dispatchers.IO) {
                        try {
                            context.contentResolver.openInputStream(pdfUri)?.use { it.readBytes() }
                        } catch (_: Exception) {
                            null
                        }
                    }

                    if (bytes != null && bytes.isNotEmpty()) {
                        val uploadedUrl = try {
                            repository.uploadPdfFile(bytes, fileName)
                        } catch (_: Exception) {
                            null
                        }

                        finalFileUrl = uploadedUrl ?: withContext(Dispatchers.IO) {
                            try {
                                val pdfDir = File(context.filesDir, "referensi_pdfs").apply { mkdirs() }
                                val localFile = File(pdfDir, "${System.currentTimeMillis()}_$fileName")
                                localFile.outputStream().use { output ->
                                    output.write(bytes)
                                }
                                Uri.fromFile(localFile).toString()
                            } catch (_: Exception) {
                                null
                            }
                        }
                    }
                }

                val itemToSave = referensi.copy(fileUrl = finalFileUrl)
                if (itemToSave.id == 0) {
                    repository.tambahReferensi(itemToSave)
                } else {
                    repository.updateReferensi(itemToSave)
                }

                loadReferensi()
                withContext(Dispatchers.Main) {
                    onSaved()
                }
            } catch (e: Throwable) {
                val errorMsg = e.message ?: "Gagal menyimpan referensi"
                _error.value = errorMsg
                withContext(Dispatchers.Main) {
                    onError(errorMsg)
                }
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun hapusReferensi(id: Int) {
        viewModelScope.launch {
            repository.hapusReferensi(id)
            loadReferensi()
        }
    }

    fun getReferensiById(id: Int, onLoaded: (Referensi?) -> Unit) {
        viewModelScope.launch {
            onLoaded(repository.getReferensiById(id))
        }
    }

    fun simpanReferensi(referensi: Referensi, onSaved: () -> Unit) {
        viewModelScope.launch {
            if (referensi.id == 0) repository.tambahReferensi(referensi)
            else repository.updateReferensi(referensi)
            loadReferensi()
            onSaved()
        }
    }
}
