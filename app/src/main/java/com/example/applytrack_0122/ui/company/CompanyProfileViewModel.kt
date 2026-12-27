package com.example.applytrack_0122.ui.company

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.applytrack_0122.data.remote.dto.CompanyDto
import com.example.applytrack_0122.data.remote.dto.UpdateCompanyRequest
import com.example.applytrack_0122.data.repository.ApplyTrackRepository
import com.example.applytrack_0122.data.repository.RepoResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class CompanyProfileUiState(
    val isLoading: Boolean = true,
    val isSaving: Boolean = false,
    val company: CompanyDto? = null,
    val nameInput: String = "",
    val industryInput: String = "",
    val descriptionInput: String = "",
    val addressInput: String = "",
    val websiteInput: String = "",
    val errorMessage: String? = null,
    val infoMessage: String? = null
)

class CompanyProfileViewModel(
    private val repository: ApplyTrackRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(CompanyProfileUiState())
    val uiState: StateFlow<CompanyProfileUiState> = _uiState.asStateFlow()

    init {
        loadCompany()
    }

    fun loadCompany() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            when (val res = repository.getMyCompany()) {
                is RepoResult.Success -> _uiState.update {
                    it.copy(
                        isLoading = false,
                        company = res.data,
                        nameInput = res.data.name,
                        industryInput = res.data.industry,
                        descriptionInput = res.data.description,
                        addressInput = res.data.address,
                        websiteInput = res.data.website.orEmpty()
                    )
                }
                is RepoResult.Error -> _uiState.update {
                    it.copy(isLoading = false, errorMessage = res.message)
                }
            }
        }
    }

    fun onNameChanged(v: String) = _uiState.update { it.copy(nameInput = v, infoMessage = null, errorMessage = null) }
    fun onIndustryChanged(v: String) = _uiState.update { it.copy(industryInput = v, infoMessage = null, errorMessage = null) }
    fun onDescriptionChanged(v: String) = _uiState.update { it.copy(descriptionInput = v, infoMessage = null, errorMessage = null) }
    fun onAddressChanged(v: String) = _uiState.update { it.copy(addressInput = v, infoMessage = null, errorMessage = null) }
    fun onWebsiteChanged(v: String) = _uiState.update { it.copy(websiteInput = v, infoMessage = null, errorMessage = null) }

    fun saveCompany() {
        val s = _uiState.value
        if (s.nameInput.isBlank() || s.industryInput.isBlank() || s.descriptionInput.isBlank() || s.addressInput.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Nama, industri, deskripsi, dan alamat perusahaan wajib diisi.") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true, errorMessage = null, infoMessage = null) }
            val req = UpdateCompanyRequest(
                name = s.nameInput.trim(),
                industry = s.industryInput.trim(),
                description = s.descriptionInput.trim(),
                address = s.addressInput.trim(),
                website = s.websiteInput.trim().takeIf { it.isNotBlank() }
            )
            when (val res = repository.updateMyCompany(req)) {
                is RepoResult.Success -> _uiState.update {
                    it.copy(
                        isSaving = false,
                        company = res.data,
                        infoMessage = res.message ?: "Profil perusahaan berhasil diperbarui."
                    )
                }
                is RepoResult.Error -> _uiState.update {
                    it.copy(isSaving = false, errorMessage = res.message)
                }
            }
        }
    }

    companion object {
        fun factory(repository: ApplyTrackRepository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T =
                    CompanyProfileViewModel(repository) as T
            }
    }
}
