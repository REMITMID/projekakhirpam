package com.example.projekakhirpam.presentation.koleksireferensi

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.projekakhirpam.domain.model.MataKuliahCatatan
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

data class ReferensiUiState(
    val semester: Int = 1,
    val mataKuliah: List<MataKuliahCatatan> = emptyList(),
    val semesterMataKuliahMap: Map<Int, List<MataKuliahCatatan>> = emptyMap(),
    val referensiList: List<Referensi> = emptyList(),
    val loading: Boolean = false,
    val error: String? = null
)

class ReferensiViewModel(private val repository: ReferensiRepository) : ViewModel() {

    private val _ui = MutableStateFlow(ReferensiUiState())
    val ui: StateFlow<ReferensiUiState> = _ui.asStateFlow()

    private val _referensiList = MutableStateFlow<List<Referensi>>(emptyList())
    val referensiList: StateFlow<List<Referensi>> = _referensiList.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    init {
        loadReferensi()
    }

    private fun task(action: suspend () -> Unit) =
        viewModelScope.launch {
            _ui.value = _ui.value.copy(loading = true, error = null)
            _isLoading.value = true
            _error.value = null

            try {
                action()
            } catch (e: Exception) {
                val msg = e.message ?: "Terjadi kesalahan"
                _ui.value = _ui.value.copy(error = msg)
                _error.value = msg
            } finally {
                _ui.value = _ui.value.copy(loading = false)
                _isLoading.value = false
            }
        }

    fun loadReferensi() = task {
        val list = repository.getSemuaReferensi().first()
        _referensiList.value = list
        _ui.value = _ui.value.copy(referensiList = list)
    }

    fun pilihSemester(semester: Int) = task {
        _ui.value = _ui.value.copy(
            semester = semester,
            mataKuliah = emptyList()
        )

        val mkList = repository.mataKuliah(semester)
        val currentMap = _ui.value.semesterMataKuliahMap.toMutableMap()
        currentMap[semester] = mkList

        _ui.value = _ui.value.copy(
            mataKuliah = mkList,
            semesterMataKuliahMap = currentMap
        )
    }

    fun loadAllSemestersMataKuliah(maxSem: Int) = task {
        val map = mutableMapOf<Int, List<MataKuliahCatatan>>()
        for (sem in 1..maxSem) {
            map[sem] = repository.mataKuliah(sem)
        }
        _ui.value = _ui.value.copy(semesterMataKuliahMap = map)
    }

    fun tambahMataKuliah(nama: String, selesai: () -> Unit) = task {
        require(nama.isNotBlank()) { "Nama mata kuliah wajib diisi" }
        repository.tambahMataKuliah(_ui.value.semester, nama)

        val mkList = repository.mataKuliah(_ui.value.semester)
        val currentMap = _ui.value.semesterMataKuliahMap.toMutableMap()
        currentMap[_ui.value.semester] = mkList

        _ui.value = _ui.value.copy(
            mataKuliah = mkList,
            semesterMataKuliahMap = currentMap
        )
        selesai()
    }

    fun updateMataKuliah(id: String, nama: String, selesai: () -> Unit) = task {
        require(nama.isNotBlank()) { "Nama mata kuliah tidak boleh kosong" }
        repository.updateMataKuliah(id, nama)

        val mkList = repository.mataKuliah(_ui.value.semester)
        val currentMap = _ui.value.semesterMataKuliahMap.toMutableMap()
        currentMap[_ui.value.semester] = mkList

        _ui.value = _ui.value.copy(
            mataKuliah = mkList,
            semesterMataKuliahMap = currentMap
        )
        selesai()
    }

    fun hapusMataKuliah(id: String, selesai: () -> Unit) = task {
        repository.hapusMataKuliah(id)

        val mkList = repository.mataKuliah(_ui.value.semester)
        val currentMap = _ui.value.semesterMataKuliahMap.toMutableMap()
        currentMap[_ui.value.semester] = mkList

        _ui.value = _ui.value.copy(
            mataKuliah = mkList,
            semesterMataKuliahMap = currentMap
        )
        selesai()
    }

    fun bukaMataKuliah(mataKuliahId: String) = task {
        val list = repository.getReferensiByMataKuliah(mataKuliahId)
        _referensiList.value = list
        _ui.value = _ui.value.copy(referensiList = list)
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
                _ui.value = _ui.value.copy(loading = false)
            }
        }
    }

    fun hapusReferensi(id: Int, onDeleted: () -> Unit = {}) {
        viewModelScope.launch {
            try {
                repository.hapusReferensi(id)
                loadReferensi()
                withContext(Dispatchers.Main) { onDeleted() }
            } catch (e: Exception) {
                _error.value = e.message ?: "Gagal menghapus referensi"
            }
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

    fun bersihkanError() {
        _ui.value = _ui.value.copy(error = null)
        _error.value = null
    }

    fun tampilkanError(message: String) {
        _ui.value = _ui.value.copy(error = message)
        _error.value = message
    }
}
