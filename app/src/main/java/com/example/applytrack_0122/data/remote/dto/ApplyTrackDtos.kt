package com.example.applytrack_0122.data.remote.dto

import com.google.gson.annotations.SerializedName

data class DataEnvelope<T>(
    val data: T,
    val message: String? = null,
    val action: String? = null
)

data class ApiMessageResponse(
    val message: String? = null,
    val action: String? = null
)

// --- Profile & Company ---

data class ProfileDto(
    val id: Long,
    val name: String,
    val email: String,
    val role: String,
    val phone: String? = null,
    val bio: String? = null,
    val company: CompanyDto? = null
)

data class UpdateProfileRequest(
    val name: String,
    val phone: String?,
    val bio: String?
)

data class CompanyDto(
    val id: Long,
    @SerializedName("recruiter_id") val recruiterId: Long? = null,
    val name: String,
    val industry: String = "",
    val description: String = "",
    val address: String = "",
    val website: String? = null,
    @SerializedName("is_active") val isActive: Boolean = true
)

data class UpdateCompanyRequest(
    val name: String,
    val industry: String,
    val description: String,
    val address: String,
    val website: String?
)

// --- CRUDS #1: Skills ---

data class SkillDto(
    val id: Long,
    val name: String,
    val category: String
)

data class StudentSkillDto(
    val id: Long,
    val name: String,
    val category: String,
    @SerializedName("proficiency_level") val proficiencyLevel: String
)

data class AddSkillRequest(
    @SerializedName("skill_id") val skillId: Long,
    @SerializedName("proficiency_level") val proficiencyLevel: String
)

data class UpdateSkillRequest(
    @SerializedName("proficiency_level") val proficiencyLevel: String
)

// --- CRUDS #2: Vacancies & Non-AI Skill Matching ---

data class SkillMatchingDto(
    @SerializedName("is_calculable") val isCalculable: Boolean,
    @SerializedName("match_percentage") val matchPercentage: Int? = null,
    @SerializedName("matched_count") val matchedCount: Int = 0,
    @SerializedName("required_count") val requiredCount: Int = 0,
    @SerializedName("matched_skills") val matchedSkills: List<SkillDto> = emptyList(),
    @SerializedName("missing_skills") val missingSkills: List<SkillDto> = emptyList(),
    val note: String? = null
)

data class ExistingApplicationSummaryDto(
    val id: Long,
    val status: String
)

data class VacancyDto(
    val id: Long,
    @SerializedName("company_id") val companyId: Long,
    val title: String,
    val description: String,
    val requirements: String,
    val location: String,
    @SerializedName("work_mode") val workMode: String,
    val deadline: String? = null,
    val status: String,
    @SerializedName("is_accepting_applications") val isAcceptingApplications: Boolean = false,
    val company: CompanyDto? = null,
    @SerializedName("required_skills") val requiredSkills: List<SkillDto> = emptyList(),
    @SerializedName("skill_matching") val skillMatching: SkillMatchingDto? = null,
    @SerializedName("existing_application") val existingApplication: ExistingApplicationSummaryDto? = null,
    @SerializedName("submitted_applications_count") val submittedApplicationsCount: Int = 0
)

data class VacancyRequest(
    val title: String,
    val description: String,
    val requirements: String,
    val location: String,
    @SerializedName("work_mode") val workMode: String,
    val deadline: String,
    val status: String,
    @SerializedName("skill_ids") val skillIds: List<Long>
)

// --- CRUDS #3: PDF Documents ---

data class DocumentDto(
    val id: Long,
    @SerializedName("user_id") val userId: Long? = null,
    @SerializedName("document_type") val documentType: String,
    @SerializedName("original_file_name") val originalFileName: String,
    @SerializedName("mime_type") val mimeType: String = "application/pdf",
    @SerializedName("size_bytes") val sizeBytes: Long = 0,
    @SerializedName("is_archived") val isArchived: Boolean = false,
    @SerializedName("is_snapshot_locked") val isSnapshotLocked: Boolean = false,
    @SerializedName("download_url") val downloadUrl: String? = null,
    @SerializedName("created_at") val createdAt: String? = null
)

data class DocumentMutationResponse(
    val action: String? = null,
    val message: String? = null,
    val data: DocumentDto? = null,
    @SerializedName("archived_document_id") val archivedDocumentId: Long? = null
)

// --- CRUDS #4: Applications, Timeline & Feedback ---

data class ApplicationStudentDto(
    val id: Long,
    val name: String,
    val email: String,
    val phone: String? = null,
    val bio: String? = null,
    val skills: List<StudentSkillDto> = emptyList()
)

data class ApplicationVacancyDto(
    val id: Long,
    val title: String,
    val location: String,
    @SerializedName("work_mode") val workMode: String,
    val deadline: String? = null,
    val status: String,
    val company: CompanyDto? = null
)

data class ApplicationDocSummaryDto(
    val id: Long,
    @SerializedName("document_type") val documentType: String,
    @SerializedName("original_file_name") val originalFileName: String,
    @SerializedName("size_bytes") val sizeBytes: Long = 0,
    @SerializedName("is_archived") val isArchived: Boolean = false,
    @SerializedName("download_url") val downloadUrl: String? = null
)

data class ApplicationReviewDto(
    val id: Long,
    @SerializedName("application_id") val applicationId: Long,
    @SerializedName("recruiter_id") val recruiterId: Long,
    @SerializedName("recruiter_name") val recruiterName: String? = null,
    @SerializedName("cv_rating") val cvRating: Int,
    @SerializedName("skill_rating") val skillRating: Int,
    @SerializedName("portfolio_rating") val portfolioRating: Int? = null,
    val comment: String,
    @SerializedName("reviewed_at") val reviewedAt: String? = null
)

data class ApplicationInterviewDto(
    val id: Long,
    @SerializedName("application_id") val applicationId: Long,
    @SerializedName("interview_at") val interviewAt: String? = null,
    @SerializedName("location_or_link") val locationOrLink: String,
    val notes: String? = null,
    val status: String
)

data class ApplicationStatusHistoryDto(
    val id: Long,
    @SerializedName("from_status") val fromStatus: String? = null,
    @SerializedName("to_status") val toStatus: String,
    @SerializedName("changed_by") val changedBy: Long? = null,
    @SerializedName("actor_name") val actorName: String? = null,
    @SerializedName("actor_role") val actorRole: String? = null,
    val note: String? = null,
    @SerializedName("changed_at") val changedAt: String? = null
)

data class ApplicationDto(
    val id: Long,
    @SerializedName("student_id") val studentId: Long,
    @SerializedName("vacancy_id") val vacancyId: Long,
    @SerializedName("cv_document_id") val cvDocumentId: Long? = null,
    @SerializedName("portfolio_document_id") val portfolioDocumentId: Long? = null,
    val status: String,
    @SerializedName("is_terminal") val isTerminal: Boolean = false,
    @SerializedName("can_withdraw") val canWithdraw: Boolean = false,
    @SerializedName("allowed_next_statuses") val allowedNextStatuses: List<String> = emptyList(),
    @SerializedName("submitted_at") val submittedAt: String? = null,
    @SerializedName("created_at") val createdAt: String? = null,
    @SerializedName("updated_at") val updatedAt: String? = null,
    val student: ApplicationStudentDto? = null,
    val vacancy: ApplicationVacancyDto? = null,
    @SerializedName("skill_matching") val skillMatching: SkillMatchingDto? = null,
    @SerializedName("cv_document") val cvDocument: ApplicationDocSummaryDto? = null,
    @SerializedName("portfolio_document") val portfolioDocument: ApplicationDocSummaryDto? = null,
    val review: ApplicationReviewDto? = null,
    val interview: ApplicationInterviewDto? = null,
    @SerializedName("status_histories") val statusHistories: List<ApplicationStatusHistoryDto> = emptyList()
)

data class CreateApplicationRequest(
    @SerializedName("vacancy_id") val vacancyId: Long,
    @SerializedName("cv_document_id") val cvDocumentId: Long?,
    @SerializedName("portfolio_document_id") val portfolioDocumentId: Long?
)

data class UpdateApplicationRequest(
    @SerializedName("cv_document_id") val cvDocumentId: Long?,
    @SerializedName("portfolio_document_id") val portfolioDocumentId: Long?
)

data class SubmitApplicationRequest(
    @SerializedName("cv_document_id") val cvDocumentId: Long?,
    @SerializedName("portfolio_document_id") val portfolioDocumentId: Long?
)

data class WithdrawRequest(
    val note: String? = null
)

data class UpdateStatusRequest(
    val status: String,
    val note: String? = null
)

data class UpsertReviewRequest(
    @SerializedName("cv_rating") val cvRating: Int,
    @SerializedName("skill_rating") val skillRating: Int,
    @SerializedName("portfolio_rating") val portfolioRating: Int?,
    val comment: String
)

// --- CRUDS #5: Interviews ---

data class InterviewDto(
    val id: Long,
    @SerializedName("application_id") val applicationId: Long,
    @SerializedName("interview_at") val interviewAt: String? = null,
    @SerializedName("location_or_link") val locationOrLink: String,
    val notes: String? = null,
    val status: String,
    @SerializedName("application_status") val applicationStatus: String? = null,
    @SerializedName("student_name") val studentName: String? = null,
    @SerializedName("student_email") val studentEmail: String? = null,
    @SerializedName("vacancy_id") val vacancyId: Long? = null,
    @SerializedName("vacancy_title") val vacancyTitle: String? = null,
    @SerializedName("company_name") val companyName: String? = null
)

data class CreateInterviewRequest(
    @SerializedName("application_id") val applicationId: Long,
    @SerializedName("interview_at") val interviewAt: String,
    @SerializedName("location_or_link") val locationOrLink: String,
    val notes: String?
)

data class UpdateInterviewRequest(
    @SerializedName("interview_at") val interviewAt: String,
    @SerializedName("location_or_link") val locationOrLink: String,
    val notes: String?,
    val status: String
)

// --- Dashboard ---

data class DashboardSummaryDto(
    @SerializedName("total_applications") val totalApplications: Int = 0,
    @SerializedName("active_applications") val activeApplications: Int = 0,
    @SerializedName("draft_count") val draftCount: Int = 0,
    @SerializedName("submitted_count") val submittedCount: Int = 0,
    @SerializedName("under_review_count") val underReviewCount: Int = 0,
    @SerializedName("interview_count") val interviewCount: Int = 0,
    @SerializedName("accepted_count") val acceptedCount: Int = 0,
    @SerializedName("rejected_count") val rejectedCount: Int = 0,
    @SerializedName("withdrawn_count") val withdrawnCount: Int = 0,
    @SerializedName("skills_count") val skillsCount: Int = 0,
    @SerializedName("documents_count") val documentsCount: Int = 0,
    @SerializedName("open_vacancies_count") val openVacanciesCount: Int = 0,
    @SerializedName("total_vacancies_count") val totalVacanciesCount: Int = 0,
    @SerializedName("total_applicants") val totalApplicants: Int = 0,
    @SerializedName("needs_review_count") val needsReviewCount: Int = 0,
    @SerializedName("interview_stage_count") val interviewStageCount: Int = 0,
    @SerializedName("scheduled_interviews_count") val scheduledInterviewsCount: Int = 0
)

data class DashboardNearestInterviewDto(
    val id: Long,
    @SerializedName("application_id") val applicationId: Long,
    @SerializedName("student_name") val studentName: String? = null,
    @SerializedName("vacancy_title") val vacancyTitle: String? = null,
    @SerializedName("company_name") val companyName: String? = null,
    @SerializedName("interview_at") val interviewAt: String? = null,
    @SerializedName("location_or_link") val locationOrLink: String,
    val notes: String? = null,
    val status: String
)

data class DashboardHistoryItemDto(
    val id: Long,
    @SerializedName("application_id") val applicationId: Long,
    @SerializedName("vacancy_title") val vacancyTitle: String? = null,
    @SerializedName("company_name") val companyName: String? = null,
    @SerializedName("from_status") val fromStatus: String? = null,
    @SerializedName("to_status") val toStatus: String,
    val note: String? = null,
    @SerializedName("changed_at") val changedAt: String? = null
)

data class DashboardRecentApplicantDto(
    val id: Long,
    @SerializedName("student_name") val studentName: String? = null,
    @SerializedName("vacancy_title") val vacancyTitle: String? = null,
    val status: String,
    @SerializedName("submitted_at") val submittedAt: String? = null,
    @SerializedName("updated_at") val updatedAt: String? = null
)

data class DashboardDto(
    val role: String,
    val company: CompanyDto? = null,
    val summary: DashboardSummaryDto = DashboardSummaryDto(),
    @SerializedName("nearest_interview") val nearestInterview: DashboardNearestInterviewDto? = null,
    @SerializedName("recent_histories") val recentHistories: List<DashboardHistoryItemDto> = emptyList(),
    @SerializedName("recent_applicants") val recentApplicants: List<DashboardRecentApplicantDto> = emptyList()
)
