package com.example.applytrack_0122.ui.vacancies

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.applytrack_0122.data.remote.dto.DocumentDto
import com.example.applytrack_0122.data.remote.dto.SkillDto
import com.example.applytrack_0122.data.remote.dto.VacancyDto
import com.example.applytrack_0122.data.remote.dto.VacancyRequest
import com.example.applytrack_0122.data.repository.ApplyTrackRepository
import com.example.applytrack_0122.data.repository.RepoResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class VacanciesUiState(
    val isLoading: Boolean = true,
    val isMutating: Boolean = false,
    val vacancies: List<VacancyDto> = emptyList(),
    val selectedVacancy: VacancyDto? = null,
    val catalogSkills: List<SkillDto> = emptyList(),
    val studentDocuments: List<DocumentDto> = emptyList(),
    val searchQuery: String = "",
    val selectedWorkMode: String = "",
    val selectedStatus: String = "",
    val errorMessage: String? = null,
    val infoMessage: String? = null
)

class VacanciesViewModel(
    private val repository: ApplyTrackRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(VacanciesUiState())
    val uiState: StateFlow<VacanciesUiState> = _uiState.asStateFlow()

    fun loadVacancies() {
        viewModelScope.launch {
            val s = _uiState.value
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            when (val res = repository.getVacancies(s.searchQuery, s.selectedWorkMode, s.selectedStatus)) {
                is RepoResult.Success -> _uiState.update {
                    it.copy(isLoading = false, vacancies = res.data)
                }
                is RepoResult.Error -> _uiState.update {
                    it.copy(isLoading = false, errorMessage = res.message)
                }
            }
        }
    }

    fun loadCatalogSkills() {
        viewModelScope.launch {
            when (val res = repository.searchSkills()) {
                is RepoResult.Success -> _uiState.update { it.copy(catalogSkills = res.data) }
                is RepoResult.Error -> Unit
            }
        }
    }

    fun onSearchChanged(query: String) {
        _uiState.update { it.copy(searchQuery = query, infoMessage = null) }
        loadVacancies()
    }

    fun onWorkModeChanged(mode: String) {
        _uiState.update { it.copy(selectedWorkMode = mode, infoMessage = null) }
        loadVacancies()
    }

    fun onStatusChanged(status: String) {
        _uiState.update { it.copy(selectedStatus = status, infoMessage = null) }
        loadVacancies()
    }

    fun loadVacancyDetail(vacancyId: Long, loadStudentDocs: Boolean = true) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null, infoMessage = null) }
            val detailRes = repository.getVacancyDetail(vacancyId)
            val docsRes = if (loadStudentDocs) repository.getDocuments(includeArchived = false) else null
            _uiState.update { state ->
                when (detailRes) {
                    is RepoResult.Success -> state.copy(
                        isLoading = false,
                        selectedVacancy = detailRes.data,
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

    fun saveDraftApplication(
        vacancyId: Long,
        cvDocumentId: Long?,
        portfolioDocumentId: Long?,
        onDone: (Long) -> Unit = {}
    ) {
        viewModelScope.launch {
            _uiState.update { it.copy(isMutating = true, errorMessage = null, infoMessage = null) }
            when (val res = repository.createApplicationDraft(vacancyId, cvDocumentId, portfolioDocumentId)) {
                is RepoResult.Success -> {
                    _uiState.update {
                        it.copy(
                            isMutating = false,
                            infoMessage = res.message ?: "Draft lamaran berhasil disimpan."
                        )
                    }
                    loadVacancyDetail(vacancyId, loadStudentDocs = true)
                    onDone(res.data.id)
                }
                is RepoResult.Error -> _uiState.update {
                    it.copy(isMutating = false, errorMessage = res.message)
                }
            }
        }
    }

    fun createAndSubmitApplication(
        vacancyId: Long,
        cvDocumentId: Long?,
        portfolioDocumentId: Long?,
        onSubmitted: (Long) -> Unit = {}
    ) {
        if (cvDocumentId == null) {
            _uiState.update { it.copy(errorMessage = "Dokumen CV PDF wajib dipilih sebelum mengirim lamaran.") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isMutating = true, errorMessage = null, infoMessage = null) }
            val existing = _uiState.value.selectedVacancy?.existingApplication
            val draftId = if (existing != null && existing.status == "DRAFT") {
                existing.id
            } else {
                when (val created = repository.createApplicationDraft(vacancyId, cvDocumentId, portfolioDocumentId)) {
                    is RepoResult.Success -> created.data.id
                    is RepoResult.Error -> {
                        _uiState.update { it.copy(isMutating = false, errorMessage = created.message) }
                        return@launch
                    }
                }
            }

            when (val submitted = repository.submitApplication(draftId, cvDocumentId, portfolioDocumentId)) {
                is RepoResult.Success -> {
                    _uiState.update {
                        it.copy(
                            isMutating = false,
                            infoMessage = submitted.message ?: "Lamaran berhasil dikirim!"
                        )
                    }
                    loadVacancyDetail(vacancyId, loadStudentDocs = true)
                    onSubmitted(submitted.data.id)
                }
                is RepoResult.Error -> _uiState.update {
                    it.copy(isMutating = false, errorMessage = submitted.message)
                }
            }
        }
    }

    fun createVacancy(request: VacancyRequest, onSuccess: () -> Unit = {}) {
        viewModelScope.launch {
            _uiState.update { it.copy(isMutating = true, errorMessage = null, infoMessage = null) }
            when (val res = repository.createVacancy(request)) {
                is RepoResult.Success -> {
                    _uiState.update {
                        it.copy(isMutating = false, infoMessage = res.message ?: "Lowongan berhasil dibuat.")
                    }
                    loadVacancies()
                    onSuccess()
                }
                is RepoResult.Error -> _uiState.update {
                    it.copy(isMutating = false, errorMessage = res.message)
                }
            }
        }
    }

    fun updateVacancy(id: Long, request: VacancyRequest, onSuccess: () -> Unit = {}) {
        viewModelScope.launch {
            _uiState.update { it.copy(isMutating = true, errorMessage = null, infoMessage = null) }
            when (val res = repository.updateVacancy(id, request)) {
                is RepoResult.Success -> {
                    _uiState.update {
                        it.copy(isMutating = false, infoMessage = res.message ?: "Lowongan berhasil diperbarui.")
                    }
                    loadVacancies()
                    onSuccess()
                }
                is RepoResult.Error -> _uiState.update {
                    it.copy(isMutating = false, errorMessage = res.message)
                }
            }
        }
    }

    fun deleteOrArchiveVacancy(id: Long) {
        viewModelScope.launch {
            _uiState.update { it.copy(isMutating = true, errorMessage = null, infoMessage = null) }
            when (val res = repository.deleteOrArchiveVacancy(id)) {
                is RepoResult.Success -> {
                    _uiState.update { it.copy(isMutating = false, infoMessage = res.data) }
                    loadVacancies()
                }
                is RepoResult.Error -> _uiState.update {
                    it.copy(isMutating = false, errorMessage = res.message)
                }
            }
        }
    }

    companion object {
        fun factory(repository: ApplyTrackRepository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T =
                    VacanciesViewModel(repository) as T
            }
    }
}
