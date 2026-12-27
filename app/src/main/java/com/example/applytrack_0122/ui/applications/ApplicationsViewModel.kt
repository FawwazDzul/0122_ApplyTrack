package com.example.applytrack_0122.ui.applications

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.applytrack_0122.data.remote.dto.ApplicationDocSummaryDto
import com.example.applytrack_0122.data.remote.dto.ApplicationDto
import com.example.applytrack_0122.data.remote.dto.DocumentDto
import com.example.applytrack_0122.data.repository.ApplyTrackRepository
import com.example.applytrack_0122.data.repository.RepoResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.File

data class ApplicationsUiState(
    val isLoading: Boolean = true,
    val isMutating: Boolean = false,
    val applications: List<ApplicationDto> = emptyList(),
    val selectedApplication: ApplicationDto? = null,
    val studentDocuments: List<DocumentDto> = emptyList(),
    val searchQuery: String = "",
    val selectedStatus: String = "",
    val previewFile: File? = null,
    val previewTitle: String = "",
    val previewSourceNote: String? = null,
    val errorMessage: String? = null,
    val infoMessage: String? = null
)

class ApplicationsViewModel(
    private val repository: ApplyTrackRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ApplicationsUiState())
    val uiState: StateFlow<ApplicationsUiState> = _uiState.asStateFlow()

    fun loadApplications() {
        viewModelScope.launch {
            val s = _uiState.value
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            when (val res = repository.getApplications(s.searchQuery, s.selectedStatus)) {
                is RepoResult.Success -> _uiState.update {
                    it.copy(isLoading = false, applications = res.data)
                }
                is RepoResult.Error -> _uiState.update {
                    it.copy(isLoading = false, errorMessage = res.message)
                }
            }
        }
    }

    fun onSearchChanged(query: String) {
        _uiState.update { it.copy(searchQuery = query, infoMessage = null) }
        loadApplications()
    }

    fun onStatusChanged(status: String) {
        _uiState.update { it.copy(selectedStatus = status, infoMessage = null) }
        loadApplications()
    }

    fun loadApplicationDetail(applicationId: Long, loadStudentDocs: Boolean = false) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val detailRes = repository.getApplicationDetail(applicationId)
            val docsRes = if (loadStudentDocs) repository.getDocuments(includeArchived = false) else null
            _uiState.update { state ->
                when (detailRes) {
                    is RepoResult.Success -> state.copy(
                        isLoading = false,
                        selectedApplication = detailRes.data,
                        studentDocuments = (docsRes as? RepoResult.Success)?.data ?: state.studentDocuments
                    )
                    is RepoResult.Error -> state.copy(
                        isLoading = false,
                        errorMessage = detailRes.message
                    )
                }
            }
        }
    }

    fun updateDraft(applicationId: Long, cvDocId: Long?, portfolioDocId: Long?, onDone: () -> Unit = {}) {
        viewModelScope.launch {
            _uiState.update { it.copy(isMutating = true, errorMessage = null, infoMessage = null) }
            when (val res = repository.updateApplicationDraft(applicationId, cvDocId, portfolioDocId)) {
                is RepoResult.Success -> {
                    _uiState.update {
                        it.copy(
                            isMutating = false,
                            selectedApplication = res.data,
                            infoMessage = res.message ?: "Draft lamaran berhasil diperbarui."
                        )
                    }
                    loadApplications()
                    onDone()
                }
                is RepoResult.Error -> _uiState.update {
                    it.copy(isMutating = false, errorMessage = res.message)
                }
            }
        }
    }

    fun submitDraft(applicationId: Long, cvDocId: Long?, portfolioDocId: Long?) {
        viewModelScope.launch {
            _uiState.update { it.copy(isMutating = true, errorMessage = null, infoMessage = null) }
            when (val res = repository.submitApplication(applicationId, cvDocId, portfolioDocId)) {
                is RepoResult.Success -> {
                    _uiState.update {
                        it.copy(
                            isMutating = false,
                            selectedApplication = res.data,
                            infoMessage = res.message ?: "Lamaran berhasil dikirim."
                        )
                    }
                    loadApplications()
                }
                is RepoResult.Error -> _uiState.update {
                    it.copy(isMutating = false, errorMessage = res.message)
                }
            }
        }
    }

    fun deleteDraft(applicationId: Long, onDeleted: () -> Unit = {}) {
        viewModelScope.launch {
            _uiState.update { it.copy(isMutating = true, errorMessage = null, infoMessage = null) }
            when (val res = repository.deleteApplicationDraft(applicationId)) {
                is RepoResult.Success -> {
                    _uiState.update {
                        it.copy(isMutating = false, infoMessage = res.data)
                    }
                    loadApplications()
                    onDeleted()
                }
                is RepoResult.Error -> _uiState.update {
                    it.copy(isMutating = false, errorMessage = res.message)
                }
            }
        }
    }

    fun withdrawApplication(applicationId: Long, note: String? = null) {
        viewModelScope.launch {
            _uiState.update { it.copy(isMutating = true, errorMessage = null, infoMessage = null) }
            when (val res = repository.withdrawApplication(applicationId, note)) {
                is RepoResult.Success -> {
                    _uiState.update {
                        it.copy(
                            isMutating = false,
                            selectedApplication = res.data,
                            infoMessage = res.message ?: "Lamaran berhasil ditarik (WITHDRAWN)."
                        )
                    }
                    loadApplications()
                }
                is RepoResult.Error -> _uiState.update {
                    it.copy(isMutating = false, errorMessage = res.message)
                }
            }
        }
    }

    fun updateStatus(applicationId: Long, status: String, note: String?) {
        viewModelScope.launch {
            _uiState.update { it.copy(isMutating = true, errorMessage = null, infoMessage = null) }
            when (val res = repository.updateApplicationStatus(applicationId, status, note)) {
                is RepoResult.Success -> {
                    _uiState.update {
                        it.copy(
                            isMutating = false,
                            selectedApplication = res.data,
                            infoMessage = res.message ?: "Status lamaran berhasil diperbarui."
                        )
                    }
                    loadApplications()
                }
                is RepoResult.Error -> _uiState.update {
                    it.copy(isMutating = false, errorMessage = res.message)
                }
            }
        }
    }

    fun upsertReview(
        applicationId: Long,
        cvRating: Int,
        skillRating: Int,
        portfolioRating: Int?,
        comment: String
    ) {
        val trimmed = comment.trim()
        if (trimmed.length < 20 || trimmed.length > 1000) {
            _uiState.update {
                it.copy(errorMessage = "Komentar feedback wajib antara 20 hingga 1000 karakter (saat ini ${trimmed.length}).")
            }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isMutating = true, errorMessage = null, infoMessage = null) }
            when (val res = repository.upsertApplicationReview(applicationId, cvRating, skillRating, portfolioRating, trimmed)) {
                is RepoResult.Success -> {
                    _uiState.update {
                        it.copy(isMutating = false, infoMessage = res.message ?: "Feedback berhasil disimpan.")
                    }
                    loadApplicationDetail(applicationId, loadStudentDocs = false)
                }
                is RepoResult.Error -> _uiState.update {
                    it.copy(isMutating = false, errorMessage = res.message)
                }
            }
        }
    }

    fun openAttachedPdf(doc: ApplicationDocSummaryDto, isStudentViewer: Boolean) {
        viewModelScope.launch {
            _uiState.update { it.copy(isMutating = true, errorMessage = null) }
            when (
                val res = repository.resolvePdfFileForViewing(
                    documentId = doc.id,
                    displayName = doc.originalFileName,
                    savePermanently = isStudentViewer
                )
            ) {
                is RepoResult.Success -> _uiState.update {
                    it.copy(
                        isMutating = false,
                        previewFile = res.data,
                        previewTitle = doc.originalFileName,
                        previewSourceNote = res.message
                    )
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

    companion object {
        fun factory(repository: ApplyTrackRepository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T =
                    ApplicationsViewModel(repository) as T
            }
    }
}
