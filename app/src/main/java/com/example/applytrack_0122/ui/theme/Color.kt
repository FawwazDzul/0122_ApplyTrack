package com.example.applytrack_0122.ui.theme

import androidx.compose.ui.graphics.Color

// Core Brand & Surface Palette (Modern Minimalism + Soft UI + Bento Grid)
val IndigoPrimary = Color(0xFF4F46E5)
val IndigoPrimaryDark = Color(0xFF4338CA)
val IndigoContainer = Color(0xFFEEF2FF)
val OnIndigoContainer = Color(0xFF3730A3)

val HeroIndigoMid = Color(0xFF6366F1)
val HeroVioletEnd = Color(0xFF7C3AED)

val SkySecondary = Color(0xFF0284C7)
val SkyContainer = Color(0xFFE0F2FE)
val OnSkyContainer = Color(0xFF0369A1)

val CanvasBackground = Color(0xFFF6F8FB)
val SurfaceWhite = Color(0xFFFFFFFF)
val SurfaceSubtle = Color(0xFFF1F5F9)
val SurfaceMuted = Color(0xFFE8EEF5)

val TextPrimary = Color(0xFF0F172A)
val TextSecondary = Color(0xFF475569)
val TextMuted = Color(0xFF64748B)
val HairlineBorder = Color(0xFFE2E8F0)
val OutlineStrong = Color(0xFFCBD5E1)

val ErrorRed = Color(0xFFDC2626)
val ErrorContainer = Color(0xFFFFE4E6)
val OnErrorContainer = Color(0xFFBE123C)

data class StatusColorToken(
    val container: Color,
    val content: Color,
    val border: Color
)

object ApplyTrackStatusColors {
    // 7 Semantic Application States
    val Draft = StatusColorToken(Color(0xFFF1F5F9), Color(0xFF334155), Color(0xFFCBD5E1))
    val Submitted = StatusColorToken(Color(0xFFE0F2FE), Color(0xFF0369A1), Color(0xFFBAE6FD))
    val UnderReview = StatusColorToken(Color(0xFFFEF3C7), Color(0xFFB45309), Color(0xFFFDE68A))
    val Interview = StatusColorToken(Color(0xFFEDE9FE), Color(0xFF5B21B6), Color(0xFFDDD6FE))
    val Accepted = StatusColorToken(Color(0xFFDCFCE7), Color(0xFF15803D), Color(0xFFBBF7D0))
    val Rejected = StatusColorToken(Color(0xFFFFE4E6), Color(0xFFBE123C), Color(0xFFFECDD3))
    val Withdrawn = StatusColorToken(Color(0xFFF3F4F6), Color(0xFF4B5563), Color(0xFFD1D5DB))

    // Vacancy & Interview States
    val VacancyOpen = Accepted
    val VacancyDraft = Draft
    val VacancyClosed = Withdrawn
    val InterviewScheduled = Interview
    val InterviewCompleted = Accepted
    val InterviewCancelled = Rejected
}
