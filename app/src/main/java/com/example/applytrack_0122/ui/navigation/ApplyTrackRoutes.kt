package com.example.applytrack_0122.ui.navigation

object ApplyTrackRoutes {
    // Shared Authentication
    const val AUTH_LOGIN = "auth/login"
    const val AUTH_REGISTER = "auth/register"

    // Student Flow
    const val STUDENT_DASHBOARD = "student/dashboard"
    const val STUDENT_VACANCIES = "student/vacancies"
    const val STUDENT_VACANCY_DETAIL = "student/vacancy/{id}"
    const val STUDENT_DOCUMENTS = "student/documents"
    const val STUDENT_APPLICATIONS = "student/applications"
    const val STUDENT_APPLICATION_DETAIL = "student/application/{id}"
    const val STUDENT_PROFILE = "student/profile"

    // Recruiter Flow
    const val RECRUITER_DASHBOARD = "recruiter/dashboard"
    const val RECRUITER_COMPANY = "recruiter/company"
    const val RECRUITER_VACANCIES = "recruiter/vacancies"
    const val RECRUITER_APPLICANTS = "recruiter/applicants"
    const val RECRUITER_APPLICANT_DETAIL = "recruiter/applicant/{id}"
    const val RECRUITER_INTERVIEWS = "recruiter/interviews"

    fun studentVacancyDetail(id: Long): String = "student/vacancy/$id"
    fun studentApplicationDetail(id: Long): String = "student/application/$id"
    fun recruiterApplicantDetail(id: Long): String = "recruiter/applicant/$id"
}
