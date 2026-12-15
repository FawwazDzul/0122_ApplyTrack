package com.example.applytrack_0122

import com.example.applytrack_0122.core.session.UserRole
import com.example.applytrack_0122.ui.navigation.ApplyTrackRoutes
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ApplyTrackFoundationTest {

    @Test
    fun routeBuilders_formatParameterizedRoutesCorrectly() {
        assertEquals("student/vacancy/42", ApplyTrackRoutes.studentVacancyDetail(42L))
        assertEquals("student/application/15", ApplyTrackRoutes.studentApplicationDetail(15L))
        assertEquals("recruiter/applicant/9", ApplyTrackRoutes.recruiterApplicantDetail(9L))
    }

    @Test
    fun userRoleFromApiValue_parsesValidRolesAndRejectsUnknown() {
        assertEquals(UserRole.STUDENT, UserRole.fromApiValue("STUDENT"))
        assertEquals(UserRole.STUDENT, UserRole.fromApiValue("student"))
        assertEquals(UserRole.RECRUITER, UserRole.fromApiValue("RECRUITER"))
        assertNull(UserRole.fromApiValue("ADMIN"))
        assertNull(UserRole.fromApiValue(null))
    }
}
