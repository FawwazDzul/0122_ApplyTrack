package com.example.applytrack_0122.ui.documents

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.applytrack_0122.data.local.PickedPdfFile
import com.example.applytrack_0122.data.remote.dto.DocumentDto
import com.example.applytrack_0122.data.repository.ApplyTrackRepository
import com.example.applytrack_0122.data.repository.RepoResult
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

data class DocumentsUiState(
    val isLoading: Boolean = true,
    val isMutating: Boolean = false,
    val documents: List<DocumentDto> = emptyList(),
    val localCopyIds: Set<Long> = emptySet(),
    val searchQuery: String = "",
    val selectedType: String = "",
    val previewFile: File? = null,
    val previewTitle: String = "",
    val previewSourceNote: String? = null,
    val errorMessage: String? = null,
    val infoMessage: String? = null
)

class DocumentsViewModel(
    private val repository: ApplyTrackRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(DocumentsUiState())
    val uiState: StateFlow<DocumentsUiState> = _uiState.asStateFlow()

    fun loadDocuments() {
        viewModelScope.launch {
            val s = _uiState.value
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            when (val res = repository.getDocuments(s.searchQuery, s.selectedType, includeArchived = true)) {
                is RepoResult.Success -> {
                    val localIds = res.data
                        .filter { repository.localPdfStorage.hasLocalCopy(it.id) }
                        .map { it.id }
                        .toSet()
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            documents = res.data,
                            localCopyIds = localIds
                        )
                    }
                }
                is RepoResult.Error -> _uiState.update {
                    it.copy(isLoading = false, errorMessage = res.message)
                }
            }
        }
    }

    fun onSearchChanged(query: String) {
        _uiState.update { it.copy(searchQuery = query, infoMessage = null) }
        loadDocuments()
    }

    fun onTypeChanged(type: String) {
        _uiState.update { it.copy(selectedType = type, infoMessage = null) }
        loadDocuments()
    }

    suspend fun stagePickedPdf(uri: Uri): Result<PickedPdfFile> = withContext(Dispatchers.IO) {
        repository.localPdfStorage.validateAndStagePickedPdf(uri)
    }

    fun uploadPickedPdf(
        documentType: String,
        displayName: String,
        picked: PickedPdfFile,
        onSuccess: () -> Unit = {}
    ) {
        viewModelScope.launch {
            _uiState.update { it.copy(isMutating = true, errorMessage = null, infoMessage = null) }
            val finalName = displayName.trim().takeIf { it.isNotBlank() } ?: picked.displayName
            when (val res = repository.uploadDocument(documentType, finalName, picked.file)) {
                is RepoResult.Success -> {
                    picked.file.delete()
                    _uiState.update {
                        it.copy(
                            isMutating = false,
                            infoMessage = res.message ?: "PDF berhasil diunggah & disimpan di penyimpanan lokal perangkat."
                        )
                    }
                    loadDocuments()
                    onSuccess()
                }
                is RepoResult.Error -> {
                    picked.file.delete()
                    _uiState.update { it.copy(isMutating = false, errorMessage = res.message) }
                }
            }
        }
    }

    fun updateDocument(
        documentId: Long,
        documentType: String,
        displayName: String,
        replacement: PickedPdfFile?,
        onSuccess: () -> Unit = {}
    ) {
        viewModelScope.launch {
            _uiState.update { it.copy(isMutating = true, errorMessage = null, infoMessage = null) }
            when (val res = repository.updateDocument(documentId, documentType, displayName.trim(), replacement?.file)) {
                is RepoResult.Success -> {
                    replacement?.file?.delete()
                    _uiState.update {
                        it.copy(
                            isMutating = false,
                            infoMessage = res.message ?: "Dokumen PDF berhasil diperbarui."
                        )
                    }
                    loadDocuments()
                    onSuccess()
                }
                is RepoResult.Error -> {
                    replacement?.file?.delete()
                    _uiState.update { it.copy(isMutating = false, errorMessage = res.message) }
                }
            }
        }
    }

    fun deleteOrArchiveDocument(documentId: Long) {
        viewModelScope.launch {
            _uiState.update { it.copy(isMutating = true, errorMessage = null, infoMessage = null) }
            when (val res = repository.deleteOrArchiveDocument(documentId)) {
                is RepoResult.Success -> {
                    _uiState.update {
                        it.copy(
                            isMutating = false,
                            infoMessage = res.message ?: "Dokumen berhasil diproses."
                        )
                    }
                    loadDocuments()
                }
                is RepoResult.Error -> _uiState.update {
                    it.copy(isMutating = false, errorMessage = res.message)
                }
            }
        }
    }

    fun openDocumentPdf(doc: DocumentDto) {
        viewModelScope.launch {
            _uiState.update { it.copy(isMutating = true, errorMessage = null) }
            when (val res = repository.resolvePdfFileForViewing(doc.id, doc.originalFileName, savePermanently = true)) {
                is RepoResult.Success -> {
                    _uiState.update { state ->
                        state.copy(
                            isMutating = false,
                            previewFile = res.data,
                            previewTitle = doc.originalFileName,
                            previewSourceNote = res.message,
                            localCopyIds = state.localCopyIds + doc.id
                        )
                    }
                }
                is RepoResult.Error -> _uiState.update {
                    it.copy(isMutating = false, errorMessage = res.message)
                }
            }
        }
    }

    fun closePreview() {
        _uiState.update { it.copy(previewFile = null, previewTitle = "", previewSourceNote = null) }
    }

    fun reportError(message: String) {
        _uiState.update { it.copy(errorMessage = message) }
    }

    companion object {
        fun factory(repository: ApplyTrackRepository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T =
                    DocumentsViewModel(repository) as T
            }
    }
}
