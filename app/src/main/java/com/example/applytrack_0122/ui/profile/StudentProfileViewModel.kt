package com.example.applytrack_0122.ui.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.applytrack_0122.data.remote.dto.ProfileDto
import com.example.applytrack_0122.data.remote.dto.SkillDto
import com.example.applytrack_0122.data.remote.dto.StudentSkillDto
import com.example.applytrack_0122.data.repository.ApplyTrackRepository
import com.example.applytrack_0122.data.repository.RepoResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class StudentProfileUiState(
    val isLoading: Boolean = true,
    val isSavingProfile: Boolean = false,
    val isMutatingSkill: Boolean = false,
    val profile: ProfileDto? = null,
    val nameInput: String = "",
    val phoneInput: String = "",
    val bioInput: String = "",
    val mySkills: List<StudentSkillDto> = emptyList(),
    val catalogSkills: List<SkillDto> = emptyList(),
    val mySkillSearch: String = "",
    val catalogSearch: String = "",
    val errorMessage: String? = null,
    val infoMessage: String? = null
)

class StudentProfileViewModel(
    private val repository: ApplyTrackRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(StudentProfileUiState())
    val uiState: StateFlow<StudentProfileUiState> = _uiState.asStateFlow()

    init {
        loadAll()
    }

    fun loadAll() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val profileRes = repository.getMyProfile()
            val mySkillsRes = repository.getMySkills(_uiState.value.mySkillSearch)
            val catalogRes = repository.searchSkills(_uiState.value.catalogSearch)

            val err = listOf(profileRes, mySkillsRes, catalogRes)
                .filterIsInstance<RepoResult.Error>()
                .firstOrNull()?.message

            _uiState.update { state ->
                val p = (profileRes as? RepoResult.Success)?.data ?: state.profile
                state.copy(
                    isLoading = false,
                    profile = p,
                    nameInput = p?.name ?: state.nameInput,
                    phoneInput = p?.phone.orEmpty(),
                    bioInput = p?.bio.orEmpty(),
                    mySkills = (mySkillsRes as? RepoResult.Success)?.data ?: state.mySkills,
                    catalogSkills = (catalogRes as? RepoResult.Success)?.data ?: state.catalogSkills,
                    errorMessage = err
                )
            }
        }
    }

    fun onNameChanged(value: String) = _uiState.update { it.copy(nameInput = value, infoMessage = null, errorMessage = null) }
    fun onPhoneChanged(value: String) = _uiState.update { it.copy(phoneInput = value, infoMessage = null, errorMessage = null) }
    fun onBioChanged(value: String) = _uiState.update { it.copy(bioInput = value, infoMessage = null, errorMessage = null) }

    fun onMySkillSearchChanged(query: String) {
        _uiState.update { it.copy(mySkillSearch = query) }
        viewModelScope.launch {
            when (val res = repository.getMySkills(query)) {
                is RepoResult.Success -> _uiState.update { it.copy(mySkills = res.data, errorMessage = null) }
                is RepoResult.Error -> _uiState.update { it.copy(errorMessage = res.message) }
            }
        }
    }

    fun onCatalogSearchChanged(query: String) {
        _uiState.update { it.copy(catalogSearch = query) }
        viewModelScope.launch {
            when (val res = repository.searchSkills(query)) {
                is RepoResult.Success -> _uiState.update { it.copy(catalogSkills = res.data, errorMessage = null) }
                is RepoResult.Error -> _uiState.update { it.copy(errorMessage = res.message) }
            }
        }
    }

    fun saveProfile() {
        val state = _uiState.value
        if (state.nameInput.trim().length < 2) {
            _uiState.update { it.copy(errorMessage = "Nama lengkap minimal 2 karakter.") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isSavingProfile = true, errorMessage = null, infoMessage = null) }
            when (val res = repository.updateMyProfile(state.nameInput, state.phoneInput, state.bioInput)) {
                is RepoResult.Success -> _uiState.update {
                    it.copy(
                        isSavingProfile = false,
                        profile = res.data,
                        nameInput = res.data.name,
                        phoneInput = res.data.phone.orEmpty(),
                        bioInput = res.data.bio.orEmpty(),
                        infoMessage = res.message ?: "Profil pribadi berhasil diperbarui."
                    )
                }
                is RepoResult.Error -> _uiState.update {
                    it.copy(isSavingProfile = false, errorMessage = res.message)
                }
            }
        }
    }

    fun addSkill(skillId: Long, level: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isMutatingSkill = true, errorMessage = null, infoMessage = null) }
            when (val res = repository.addStudentSkill(skillId, level)) {
                is RepoResult.Success -> {
                    refreshSkills(res.message ?: "Skill berhasil ditambahkan.")
                }
                is RepoResult.Error -> _uiState.update {
                    it.copy(isMutatingSkill = false, errorMessage = res.message)
                }
            }
        }
    }

    fun updateSkillLevel(skillId: Long, level: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isMutatingSkill = true, errorMessage = null, infoMessage = null) }
            when (val res = repository.updateStudentSkill(skillId, level)) {
                is RepoResult.Success -> {
                    refreshSkills(res.message ?: "Tingkat penguasaan skill diperbarui.")
                }
                is RepoResult.Error -> _uiState.update {
                    it.copy(isMutatingSkill = false, errorMessage = res.message)
                }
            }
        }
    }

    fun deleteSkill(skillId: Long) {
        viewModelScope.launch {
            _uiState.update { it.copy(isMutatingSkill = true, errorMessage = null, infoMessage = null) }
            when (val res = repository.deleteStudentSkill(skillId)) {
                is RepoResult.Success -> {
                    refreshSkills(res.data)
                }
                is RepoResult.Error -> _uiState.update {
                    it.copy(isMutatingSkill = false, errorMessage = res.message)
                }
            }
        }
    }

    private suspend fun refreshSkills(message: String) {
        val res = repository.getMySkills(_uiState.value.mySkillSearch)
        _uiState.update {
            it.copy(
                isMutatingSkill = false,
                mySkills = (res as? RepoResult.Success)?.data ?: it.mySkills,
                infoMessage = message
            )
        }
    }

    companion object {
        fun factory(repository: ApplyTrackRepository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T =
                    StudentProfileViewModel(repository) as T
            }
    }
}
