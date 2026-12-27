package com.example.applytrack_0122.ui.interviews

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.applytrack_0122.data.remote.dto.ApplicationDto
import com.example.applytrack_0122.data.remote.dto.CreateInterviewRequest
import com.example.applytrack_0122.data.remote.dto.InterviewDto
import com.example.applytrack_0122.data.remote.dto.UpdateInterviewRequest
import com.example.applytrack_0122.data.repository.ApplyTrackRepository
import com.example.applytrack_0122.data.repository.RepoResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class InterviewsUiState(
    val isLoading: Boolean = true,
    val isMutating: Boolean = false,
    val interviews: List<InterviewDto> = emptyList(),
    val eligibleApplications: List<ApplicationDto> = emptyList(),
    val searchQuery: String = "",
    val selectedStatus: String = "",
    val errorMessage: String? = null,
    val infoMessage: String? = null
)

class InterviewsViewModel(
    private val repository: ApplyTrackRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(InterviewsUiState())
    val uiState: StateFlow<InterviewsUiState> = _uiState.asStateFlow()

    fun loadAll() {
        viewModelScope.launch {
            val s = _uiState.value
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val ivRes = repository.getInterviews(s.searchQuery, s.selectedStatus)
            val appsRes = repository.getApplications()

            val eligible = (appsRes as? RepoResult.Success)?.data
                ?.filter { !it.isTerminal && it.status != "DRAFT" && it.interview == null }
                .orEmpty()

            when (ivRes) {
                is RepoResult.Success -> _uiState.update {
                    it.copy(
                        isLoading = false,
                        interviews = ivRes.data,
                        eligibleApplications = eligible
                    )
                }
                is RepoResult.Error -> _uiState.update {
                    it.copy(isLoading = false, errorMessage = ivRes.message)
                }
            }
        }
    }

    fun onSearchChanged(query: String) {
        _uiState.update { it.copy(searchQuery = query, infoMessage = null) }
        loadAll()
    }

    fun onStatusChanged(status: String) {
        _uiState.update { it.copy(selectedStatus = status, infoMessage = null) }
        loadAll()
    }

    fun createInterview(
        applicationId: Long,
        interviewAt: String,
        locationOrLink: String,
        notes: String?,
        onSuccess: () -> Unit = {}
    ) {
        viewModelScope.launch {
            _uiState.update { it.copy(isMutating = true, errorMessage = null, infoMessage = null) }
            val req = CreateInterviewRequest(
                applicationId = applicationId,
                interviewAt = interviewAt.trim(),
                locationOrLink = locationOrLink.trim(),
                notes = notes?.trim()?.takeIf { it.isNotBlank() }
            )
            when (val res = repository.createInterview(req)) {
                is RepoResult.Success -> {
                    _uiState.update {
                        it.copy(isMutating = false, infoMessage = res.message ?: "Jadwal wawancara berhasil dibuat.")
                    }
                    loadAll()
                    onSuccess()
                }
                is RepoResult.Error -> _uiState.update {
                    it.copy(isMutating = false, errorMessage = res.message)
                }
            }
        }
    }

    fun updateInterview(
        interviewId: Long,
        interviewAt: String,
        locationOrLink: String,
        notes: String?,
        status: String,
        onSuccess: () -> Unit = {}
    ) {
        viewModelScope.launch {
            _uiState.update { it.copy(isMutating = true, errorMessage = null, infoMessage = null) }
            val req = UpdateInterviewRequest(
                interviewAt = interviewAt.trim(),
                locationOrLink = locationOrLink.trim(),
                notes = notes?.trim()?.takeIf { it.isNotBlank() },
                status = status
            )
            when (val res = repository.updateInterview(interviewId, req)) {
                is RepoResult.Success -> {
                    _uiState.update {
                        it.copy(isMutating = false, infoMessage = res.message ?: "Jadwal wawancara berhasil diperbarui.")
                    }
                    loadAll()
                    onSuccess()
                }
                is RepoResult.Error -> _uiState.update {
                    it.copy(isMutating = false, errorMessage = res.message)
                }
            }
        }
    }

    fun cancelInterview(interviewId: Long) {
        viewModelScope.launch {
            _uiState.update { it.copy(isMutating = true, errorMessage = null, infoMessage = null) }
            when (val res = repository.cancelInterview(interviewId)) {
                is RepoResult.Success -> {
                    _uiState.update {
                        it.copy(
                            isMutating = false,
                            infoMessage = res.message ?: "Jadwal wawancara dibatalkan (CANCELLED)."
                        )
                    }
                    loadAll()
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
                    InterviewsViewModel(repository) as T
            }
    }
}
