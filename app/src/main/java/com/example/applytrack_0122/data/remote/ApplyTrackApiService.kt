package com.example.applytrack_0122.data.remote

import com.example.applytrack_0122.data.remote.dto.AddSkillRequest
import com.example.applytrack_0122.data.remote.dto.ApplicationDto
import com.example.applytrack_0122.data.remote.dto.ApplicationReviewDto
import com.example.applytrack_0122.data.remote.dto.CompanyDto
import com.example.applytrack_0122.data.remote.dto.CreateApplicationRequest
import com.example.applytrack_0122.data.remote.dto.CreateInterviewRequest
import com.example.applytrack_0122.data.remote.dto.DashboardDto
import com.example.applytrack_0122.data.remote.dto.DataEnvelope
import com.example.applytrack_0122.data.remote.dto.DocumentDto
import com.example.applytrack_0122.data.remote.dto.DocumentMutationResponse
import com.example.applytrack_0122.data.remote.dto.InterviewDto
import com.example.applytrack_0122.data.remote.dto.ApiMessageResponse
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
import okhttp3.MultipartBody
import okhttp3.RequestBody
import okhttp3.ResponseBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Part
import retrofit2.http.Path
import retrofit2.http.Query
import retrofit2.http.Streaming

interface ApplyTrackApiService {

    // Dashboard
    @GET("dashboard")
    suspend fun getDashboard(): Response<DataEnvelope<DashboardDto>>

    // Profile & Company
    @GET("me")
    suspend fun getMyProfile(): Response<DataEnvelope<ProfileDto>>

    @PUT("me")
    suspend fun updateMyProfile(@Body request: UpdateProfileRequest): Response<DataEnvelope<ProfileDto>>

    @GET("companies")
    suspend fun getMyCompany(): Response<DataEnvelope<CompanyDto>>

    @PUT("companies")
    suspend fun updateMyCompany(@Body request: UpdateCompanyRequest): Response<DataEnvelope<CompanyDto>>

    // CRUDS #1: Skills
    @GET("skills")
    suspend fun searchSkills(
        @Query("q") query: String? = null,
        @Query("category") category: String? = null
    ): Response<DataEnvelope<List<SkillDto>>>

    @GET("me/skills")
    suspend fun getMySkills(@Query("q") query: String? = null): Response<DataEnvelope<List<StudentSkillDto>>>

    @POST("me/skills")
    suspend fun addStudentSkill(@Body request: AddSkillRequest): Response<DataEnvelope<StudentSkillDto>>

    @PUT("me/skills/{skillId}")
    suspend fun updateStudentSkill(
        @Path("skillId") skillId: Long,
        @Body request: UpdateSkillRequest
    ): Response<DataEnvelope<StudentSkillDto>>

    @DELETE("me/skills/{skillId}")
    suspend fun deleteStudentSkill(@Path("skillId") skillId: Long): Response<ApiMessageResponse>

    // CRUDS #2: Vacancies
    @GET("vacancies")
    suspend fun getVacancies(
        @Query("q") query: String? = null,
        @Query("work_mode") workMode: String? = null,
        @Query("status") status: String? = null,
        @Query("location") location: String? = null
    ): Response<DataEnvelope<List<VacancyDto>>>

    @GET("vacancies/{id}")
    suspend fun getVacancyDetail(@Path("id") id: Long): Response<DataEnvelope<VacancyDto>>

    @POST("vacancies")
    suspend fun createVacancy(@Body request: VacancyRequest): Response<DataEnvelope<VacancyDto>>

    @PUT("vacancies/{id}")
    suspend fun updateVacancy(
        @Path("id") id: Long,
        @Body request: VacancyRequest
    ): Response<DataEnvelope<VacancyDto>>

    @DELETE("vacancies/{id}")
    suspend fun deleteOrArchiveVacancy(@Path("id") id: Long): Response<ApiMessageResponse>

    // CRUDS #3: PDF Documents
    @GET("documents")
    suspend fun getDocuments(
        @Query("q") query: String? = null,
        @Query("document_type") documentType: String? = null,
        @Query("include_archived") includeArchived: Int = 1
    ): Response<DataEnvelope<List<DocumentDto>>>

    @Multipart
    @POST("documents")
    suspend fun uploadDocument(
        @Part("document_type") documentType: RequestBody,
        @Part("original_file_name") originalFileName: RequestBody?,
        @Part file: MultipartBody.Part
    ): Response<DocumentMutationResponse>

    @Multipart
    @POST("documents/{id}")
    suspend fun updateDocument(
        @Path("id") id: Long,
        @Part("document_type") documentType: RequestBody?,
        @Part("original_file_name") originalFileName: RequestBody?,
        @Part file: MultipartBody.Part?
    ): Response<DocumentMutationResponse>

    @DELETE("documents/{id}")
    suspend fun deleteOrArchiveDocument(@Path("id") id: Long): Response<DocumentMutationResponse>

    @Streaming
    @GET("documents/{id}/download")
    suspend fun downloadDocument(@Path("id") id: Long): Response<ResponseBody>

    // CRUDS #4: Applications, Timeline & Feedback
    @GET("applications")
    suspend fun getApplications(
        @Query("q") query: String? = null,
        @Query("status") status: String? = null,
        @Query("vacancy_id") vacancyId: Long? = null
    ): Response<DataEnvelope<List<ApplicationDto>>>

    @GET("applications/{id}")
    suspend fun getApplicationDetail(@Path("id") id: Long): Response<DataEnvelope<ApplicationDto>>

    @POST("applications")
    suspend fun createApplicationDraft(@Body request: CreateApplicationRequest): Response<DataEnvelope<ApplicationDto>>

    @PUT("applications/{id}")
    suspend fun updateApplicationDraft(
        @Path("id") id: Long,
        @Body request: UpdateApplicationRequest
    ): Response<DataEnvelope<ApplicationDto>>

    @DELETE("applications/{id}")
    suspend fun deleteApplicationDraft(@Path("id") id: Long): Response<ApiMessageResponse>

    @POST("applications/{id}/submit")
    suspend fun submitApplication(
        @Path("id") id: Long,
        @Body request: SubmitApplicationRequest
    ): Response<DataEnvelope<ApplicationDto>>

    @POST("applications/{id}/withdraw")
    suspend fun withdrawApplication(
        @Path("id") id: Long,
        @Body request: WithdrawRequest = WithdrawRequest()
    ): Response<DataEnvelope<ApplicationDto>>

    @POST("applications/{id}/status")
    suspend fun updateApplicationStatus(
        @Path("id") id: Long,
        @Body request: UpdateStatusRequest
    ): Response<DataEnvelope<ApplicationDto>>

    @POST("applications/{id}/review")
    suspend fun upsertApplicationReview(
        @Path("id") id: Long,
        @Body request: UpsertReviewRequest
    ): Response<DataEnvelope<ApplicationReviewDto>>

    // CRUDS #5: Interviews
    @GET("interviews")
    suspend fun getInterviews(
        @Query("q") query: String? = null,
        @Query("status") status: String? = null
    ): Response<DataEnvelope<List<InterviewDto>>>

    @POST("interviews")
    suspend fun createInterview(@Body request: CreateInterviewRequest): Response<DataEnvelope<InterviewDto>>

    @PUT("interviews/{id}")
    suspend fun updateInterview(
        @Path("id") id: Long,
        @Body request: UpdateInterviewRequest
    ): Response<DataEnvelope<InterviewDto>>

    @DELETE("interviews/{id}")
    suspend fun cancelInterview(@Path("id") id: Long): Response<DataEnvelope<InterviewDto>>
}
