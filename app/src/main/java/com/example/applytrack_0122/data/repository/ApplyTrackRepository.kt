package com.example.applytrack_0122.data.repository

import com.example.applytrack_0122.core.network.ApiErrorParser
import com.example.applytrack_0122.data.local.LocalPdfStorage
import com.example.applytrack_0122.data.remote.ApplyTrackApiService
import com.example.applytrack_0122.data.remote.dto.AddSkillRequest
import com.example.applytrack_0122.data.remote.dto.ApplicationDto
import com.example.applytrack_0122.data.remote.dto.ApplicationReviewDto
import com.example.applytrack_0122.data.remote.dto.CompanyDto
import com.example.applytrack_0122.data.remote.dto.CreateApplicationRequest
import com.example.applytrack_0122.data.remote.dto.CreateInterviewRequest
import com.example.applytrack_0122.data.remote.dto.DashboardDto
import com.example.applytrack_0122.data.remote.dto.DocumentDto
import com.example.applytrack_0122.data.remote.dto.DocumentMutationResponse
import com.example.applytrack_0122.data.remote.dto.InterviewDto
import com.example.applytrack_0122.data.remote.dto.ProfileDto
import com.example.applytrack_0122.data.remote.dto.SkillDto
import com.example.applytrack_0122.data.remote.dto.StudentSkillDto
import com.example.applytrack_0122.data.remote.dto.SubmitApplicationRequest
import com.example.applytrack_0122.data.remote.dto.UpdateApplicationRequest
import com.example.applytrack_0122.data.remote.dto.UpdateCompanyRequest
import com.example.applytrack_0122.data.remote.dto.UpdateInterviewRequest
import com.example.applytrack_0122.data.remote.dto.UpdateProfileRequest
import com.example.applytrack_0122.data.remote.dto.UpdateSkillRequest
import com.example.applytrack_0122.data.remote.dto.UpdateStatusRequest
import com.example.applytrack_0122.data.remote.dto.UpsertReviewRequest
import com.example.applytrack_0122.data.remote.dto.VacancyDto
import com.example.applytrack_0122.data.remote.dto.VacancyRequest
import com.example.applytrack_0122.data.remote.dto.WithdrawRequest
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import retrofit2.Response
import java.io.File
import java.io.IOException

sealed interface RepoResult<out T> {
    data class Success<T>(val data: T, val message: String? = null) : RepoResult<T>
    data class Error(val message: String, val code: Int? = null) : RepoResult<Nothing>
}

class ApplyTrackRepository(
    private val api: ApplyTrackApiService,
    val localPdfStorage: LocalPdfStorage
) {

    // --- Dashboard ---
    suspend fun getDashboard(): RepoResult<DashboardDto> = safeEnvelopeCall { api.getDashboard() }

    // --- Profile & Company ---
    suspend fun getMyProfile(): RepoResult<ProfileDto> = safeEnvelopeCall { api.getMyProfile() }

    suspend fun updateMyProfile(name: String, phone: String?, bio: String?): RepoResult<ProfileDto> =
        safeEnvelopeCall {
            api.updateMyProfile(
                UpdateProfileRequest(
                    name = name.trim(),
                    phone = phone?.trim()?.takeIf { it.isNotBlank() },
                    bio = bio?.trim()?.takeIf { it.isNotBlank() }
                )
            )
        }

    suspend fun getMyCompany(): RepoResult<CompanyDto> = safeEnvelopeCall { api.getMyCompany() }

    suspend fun updateMyCompany(request: UpdateCompanyRequest): RepoResult<CompanyDto> =
        safeEnvelopeCall { api.updateMyCompany(request) }

    // --- CRUDS #1: Skills ---
    suspend fun searchSkills(query: String? = null): RepoResult<List<SkillDto>> =
        safeEnvelopeCall { api.searchSkills(query?.trim()?.takeIf { it.isNotBlank() }) }

    suspend fun getMySkills(query: String? = null): RepoResult<List<StudentSkillDto>> =
        safeEnvelopeCall { api.getMySkills(query?.trim()?.takeIf { it.isNotBlank() }) }

    suspend fun addStudentSkill(skillId: Long, proficiencyLevel: String): RepoResult<StudentSkillDto> =
        safeEnvelopeCall { api.addStudentSkill(AddSkillRequest(skillId, proficiencyLevel)) }

    suspend fun updateStudentSkill(skillId: Long, proficiencyLevel: String): RepoResult<StudentSkillDto> =
        safeEnvelopeCall { api.updateStudentSkill(skillId, UpdateSkillRequest(proficiencyLevel)) }

    suspend fun deleteStudentSkill(skillId: Long): RepoResult<String> =
        safeMessageCall { api.deleteStudentSkill(skillId) }

    // --- CRUDS #2: Vacancies ---
    suspend fun getVacancies(
        query: String? = null,
        workMode: String? = null,
        status: String? = null
    ): RepoResult<List<VacancyDto>> = safeEnvelopeCall {
        api.getVacancies(
            query = query?.trim()?.takeIf { it.isNotBlank() },
            workMode = workMode?.takeIf { it.isNotBlank() },
            status = status?.takeIf { it.isNotBlank() }
        )
    }

    suspend fun getVacancyDetail(id: Long): RepoResult<VacancyDto> =
        safeEnvelopeCall { api.getVacancyDetail(id) }

    suspend fun createVacancy(request: VacancyRequest): RepoResult<VacancyDto> =
        safeEnvelopeCall { api.createVacancy(request) }

    suspend fun updateVacancy(id: Long, request: VacancyRequest): RepoResult<VacancyDto> =
        safeEnvelopeCall { api.updateVacancy(id, request) }

    suspend fun deleteOrArchiveVacancy(id: Long): RepoResult<String> =
        safeMessageCall { api.deleteOrArchiveVacancy(id) }

    // --- CRUDS #3: PDF Documents ---
    suspend fun getDocuments(
        query: String? = null,
        documentType: String? = null,
        includeArchived: Boolean = true
    ): RepoResult<List<DocumentDto>> = safeEnvelopeCall {
        api.getDocuments(
            query = query?.trim()?.takeIf { it.isNotBlank() },
            documentType = documentType?.takeIf { it.isNotBlank() },
            includeArchived = if (includeArchived) 1 else 0
        )
    }

    suspend fun uploadDocument(
        documentType: String,
        displayName: String,
        stagedFile: File
    ): RepoResult<DocumentDto> = withContext(Dispatchers.IO) {
        try {
            val typePart = documentType.toRequestBody("text/plain".toMediaType())
            val namePart = displayName.toRequestBody("text/plain".toMediaType())
            val fileBody = stagedFile.asRequestBody("application/pdf".toMediaType())
            val filePart = MultipartBody.Part.createFormData("file", displayName, fileBody)

            val response = api.uploadDocument(typePart, namePart, filePart)
            val body = response.body()
            if (response.isSuccessful && body?.data != null) {
                localPdfStorage.persistForDocument(body.data.id, stagedFile, body.data.originalFileName)
                RepoResult.Success(body.data, body.message)
            } else {
                RepoResult.Error(ApiErrorParser.extractMessage(response), response.code())
            }
        } catch (_: IOException) {
            RepoResult.Error("Gagal terhubung ke server saat mengunggah PDF.")
        } catch (e: Exception) {
            RepoResult.Error(e.message ?: "Terjadi kesalahan saat mengunggah PDF.")
        }
    }

    suspend fun updateDocument(
        documentId: Long,
        documentType: String?,
        displayName: String?,
        replacementFile: File?
    ): RepoResult<DocumentMutationResponse> = withContext(Dispatchers.IO) {
        try {
            val typePart = documentType?.toRequestBody("text/plain".toMediaType())
            val namePart = displayName?.toRequestBody("text/plain".toMediaType())
            val filePart = replacementFile?.let { file ->
                val name = displayName ?: file.name
                MultipartBody.Part.createFormData("file", name, file.asRequestBody("application/pdf".toMediaType()))
            }

            val response = api.updateDocument(documentId, typePart, namePart, filePart)
            val body = response.body()
            if (response.isSuccessful && body != null) {
                val resultingDoc = body.data
                if (resultingDoc != null && replacementFile != null) {
                    localPdfStorage.persistForDocument(resultingDoc.id, replacementFile, resultingDoc.originalFileName)
                }
                RepoResult.Success(body, body.message)
            } else {
                RepoResult.Error(ApiErrorParser.extractMessage(response), response.code())
            }
        } catch (_: IOException) {
            RepoResult.Error("Gagal terhubung ke server saat memperbarui dokumen.")
        } catch (e: Exception) {
            RepoResult.Error(e.message ?: "Terjadi kesalahan saat memperbarui dokumen.")
        }
    }

    suspend fun deleteOrArchiveDocument(documentId: Long): RepoResult<DocumentMutationResponse> =
        withContext(Dispatchers.IO) {
            try {
                val response = api.deleteOrArchiveDocument(documentId)
                val body = response.body()
                if (response.isSuccessful && body != null) {
                    if (body.action == "deleted") {
                        localPdfStorage.removeLocalCopy(documentId)
                    }
                    RepoResult.Success(body, body.message)
                } else {
                    RepoResult.Error(ApiErrorParser.extractMessage(response), response.code())
                }
            } catch (_: IOException) {
                RepoResult.Error("Gagal terhubung ke server saat menghapus dokumen.")
            } catch (e: Exception) {
                RepoResult.Error(e.message ?: "Terjadi kesalahan saat menghapus dokumen.")
            }
        }

    /**
     * Ambil file PDF untuk dibuka: prioritaskan salinan internal lokal (FR-DOC-02),
     * jika belum ada di perangkat unduh dari private endpoint terotorisasi (FR-DOC-05).
     */
    suspend fun resolvePdfFileForViewing(
        documentId: Long,
        displayName: String,
        savePermanently: Boolean
    ): RepoResult<File> = withContext(Dispatchers.IO) {
        if (savePermanently) {
            localPdfStorage.getLocalFile(documentId)?.let { existing ->
                return@withContext RepoResult.Success(existing, "Dibuka dari penyimpanan lokal perangkat.")
            }
        }
        try {
            val response = api.downloadDocument(documentId)
            val body = response.body()
            if (response.isSuccessful && body != null) {
                val file = localPdfStorage.persistStreamForDocument(
                    documentId = documentId,
                    input = body.byteStream(),
                    displayName = displayName,
                    permanent = savePermanently
                )
                RepoResult.Success(file, "Berhasil mengunduh dokumen PDF privat.")
            } else {
                RepoResult.Error(ApiErrorParser.extractMessage(response), response.code())
            }
        } catch (_: IOException) {
            RepoResult.Error("Gagal mengunduh berkas PDF dari server.")
        } catch (e: Exception) {
            RepoResult.Error(e.message ?: "Tidak dapat membuka berkas PDF.")
        }
    }

    // --- CRUDS #4: Applications, Timeline & Feedback ---
    suspend fun getApplications(
        query: String? = null,
        status: String? = null,
        vacancyId: Long? = null
    ): RepoResult<List<ApplicationDto>> = safeEnvelopeCall {
        api.getApplications(
            query = query?.trim()?.takeIf { it.isNotBlank() },
            status = status?.takeIf { it.isNotBlank() },
            vacancyId = vacancyId
        )
    }

    suspend fun getApplicationDetail(id: Long): RepoResult<ApplicationDto> =
        safeEnvelopeCall { api.getApplicationDetail(id) }

    suspend fun createApplicationDraft(
        vacancyId: Long,
        cvDocumentId: Long?,
        portfolioDocumentId: Long?
    ): RepoResult<ApplicationDto> = safeEnvelopeCall {
        api.createApplicationDraft(CreateApplicationRequest(vacancyId, cvDocumentId, portfolioDocumentId))
    }

    suspend fun updateApplicationDraft(
        applicationId: Long,
        cvDocumentId: Long?,
        portfolioDocumentId: Long?
    ): RepoResult<ApplicationDto> = safeEnvelopeCall {
        api.updateApplicationDraft(applicationId, UpdateApplicationRequest(cvDocumentId, portfolioDocumentId))
    }

    suspend fun deleteApplicationDraft(applicationId: Long): RepoResult<String> =
        safeMessageCall { api.deleteApplicationDraft(applicationId) }

    suspend fun submitApplication(
        applicationId: Long,
        cvDocumentId: Long?,
        portfolioDocumentId: Long?
    ): RepoResult<ApplicationDto> = safeEnvelopeCall {
        api.submitApplication(applicationId, SubmitApplicationRequest(cvDocumentId, portfolioDocumentId))
    }

    suspend fun withdrawApplication(applicationId: Long, note: String? = null): RepoResult<ApplicationDto> =
        safeEnvelopeCall { api.withdrawApplication(applicationId, WithdrawRequest(note)) }

    suspend fun updateApplicationStatus(
        applicationId: Long,
        status: String,
        note: String?
    ): RepoResult<ApplicationDto> = safeEnvelopeCall {
        api.updateApplicationStatus(applicationId, UpdateStatusRequest(status, note?.trim()?.takeIf { it.isNotBlank() }))
    }

    suspend fun upsertApplicationReview(
        applicationId: Long,
        cvRating: Int,
        skillRating: Int,
        portfolioRating: Int?,
        comment: String
    ): RepoResult<ApplicationReviewDto> = safeEnvelopeCall {
        api.upsertApplicationReview(
            applicationId,
            UpsertReviewRequest(cvRating, skillRating, portfolioRating, comment.trim())
        )
    }

    // --- CRUDS #5: Interviews ---
    suspend fun getInterviews(
        query: String? = null,
        status: String? = null
    ): RepoResult<List<InterviewDto>> = safeEnvelopeCall {
        api.getInterviews(
            query = query?.trim()?.takeIf { it.isNotBlank() },
            status = status?.takeIf { it.isNotBlank() }
        )
    }

    suspend fun createInterview(request: CreateInterviewRequest): RepoResult<InterviewDto> =
        safeEnvelopeCall { api.createInterview(request) }

    suspend fun updateInterview(id: Long, request: UpdateInterviewRequest): RepoResult<InterviewDto> =
        safeEnvelopeCall { api.updateInterview(id, request) }

    suspend fun cancelInterview(id: Long): RepoResult<InterviewDto> =
        safeEnvelopeCall { api.cancelInterview(id) }

    // --- Helpers ---
    private suspend fun <T> safeEnvelopeCall(
        call: suspend () -> Response<com.example.applytrack_0122.data.remote.dto.DataEnvelope<T>>
    ): RepoResult<T> = withContext(Dispatchers.IO) {
        try {
            val response = call()
            val body = response.body()
            if (response.isSuccessful && body != null) {
                RepoResult.Success(body.data, body.message)
            } else {
                RepoResult.Error(ApiErrorParser.extractMessage(response), response.code())
            }
        } catch (_: IOException) {
            RepoResult.Error("Gagal terhubung ke server. Pastikan Laravel API berjalan (npm start).")
        } catch (e: Exception) {
            RepoResult.Error(e.message ?: "Terjadi kesalahan tidak terduga.")
        }
    }

    private suspend fun safeMessageCall(
        call: suspend () -> Response<com.example.applytrack_0122.data.remote.dto.ApiMessageResponse>
    ): RepoResult<String> = withContext(Dispatchers.IO) {
        try {
            val response = call()
            val body = response.body()
            if (response.isSuccessful) {
                RepoResult.Success(body?.message ?: "Operasi berhasil.", body?.message)
            } else {
                RepoResult.Error(ApiErrorParser.extractMessage(response), response.code())
            }
        } catch (_: IOException) {
            RepoResult.Error("Gagal terhubung ke server. Pastikan Laravel API berjalan (npm start).")
        } catch (e: Exception) {
            RepoResult.Error(e.message ?: "Terjadi kesalahan tidak terduga.")
        }
    }
}
