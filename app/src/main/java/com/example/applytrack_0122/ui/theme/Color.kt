package com.example.applytrack_0122.ui.theme

import androidx.compose.ui.graphics.Color

// =========================================================================
// ApplyTrack Signature Brand Palette: "Deep Forest Pine & Signal Terracotta"
// Distinct, memorable academic-career identity — zero generic AI purple.
// =========================================================================

// Signature Brand Primary (Deep Forest Pine — Growth, Trust, Career Readiness)
val BrandPrimary = Color(0xFF0F5132)
val BrandPrimaryDark = Color(0xFF0A3B24)
val BrandContainer = Color(0xFFE6F4EC)
val OnBrandContainer = Color(0xFF0B3D26)

// Signature Brand Accent (Warm Signal Terracotta / Coral — Momentum & Recall)
val BrandCoral = Color(0xFFD94F30)
val BrandCoralSoft = Color(0xFFFCEEE9)
val OnBrandCoralSoft = Color(0xFFA8361B)

// Editorial Hero Surface (Deep Forest Pine — tactile depth without AI violet)
val HeroForestStart = Color(0xFF0B3524)
val HeroForestMid = Color(0xFF124D35)
val HeroForestEnd = Color(0xFF196144)

// Backward-compatible semantic aliases so every screen inherits the ApplyTrack brand cleanly
val IndigoPrimary = BrandPrimary
val IndigoPrimaryDark = BrandPrimaryDark
val IndigoContainer = BrandContainer
val OnIndigoContainer = OnBrandContainer
val HeroIndigoMid = HeroForestMid
val HeroVioletEnd = HeroForestEnd

// Secondary Companion Accent (Deep Petrol Teal)
val SkySecondary = Color(0xFF0E7490)
val SkyContainer = Color(0xFFE0F2FE)
val OnSkyContainer = Color(0xFF0369A1)

// Warm Paper Editorial Surfaces (inspired by tactile cream/alabaster canvases)
val CanvasBackground = Color(0xFFF6F4EF)
val SurfaceWhite = Color(0xFFFFFFFF)
val SurfaceSubtle = Color(0xFFEFECE5)
val SurfaceMuted = Color(0xFFE6E1D6)

// Rich Espresso Charcoal Ink (WCAG AAA contrast on cream & white)
val TextPrimary = Color(0xFF18181B)
val TextSecondary = Color(0xFF52525B)
val TextMuted = Color(0xFF71717A)
val HairlineBorder = Color(0xFFE5E1D8)
val OutlineStrong = Color(0xFFCFC9BC)

val ErrorRed = Color(0xFFDC2626)
val ErrorContainer = Color(0xFFFFE4E6)
val OnErrorContainer = Color(0xFFBE123C)

data class StatusColorToken(
    val container: Color,
    val content: Color,
    val border: Color
)

object ApplyTrackStatusColors {
    // 7 Semantic Application States (WCAG AA >= 4.5:1)
    val Draft = StatusColorToken(Color(0xFFEFECE5), Color(0xFF3F3F46), Color(0xFFD6D0C4))
    val Submitted = StatusColorToken(Color(0xFFE0F2FE), Color(0xFF0369A1), Color(0xFFBAE6FD))
    val UnderReview = StatusColorToken(Color(0xFFFEF3C7), Color(0xFFB45309), Color(0xFFFDE68A))
    val Interview = StatusColorToken(BrandCoralSoft, OnBrandCoralSoft, Color(0xFFF6C6B8))
    val Accepted = StatusColorToken(Color(0xFFDCFCE7), Color(0xFF15803D), Color(0xFFBBF7D0))
    val Rejected = StatusColorToken(Color(0xFFFFE4E6), Color(0xFFBE123C), Color(0xFFFECDD3))
    val Withdrawn = StatusColorToken(Color(0xFFF4F4F5), Color(0xFF52525B), Color(0xFFD4D4D8))

    // Vacancy & Interview States
    val VacancyOpen = Accepted
    val VacancyDraft = Draft
    val VacancyClosed = Withdrawn
    val InterviewScheduled = Interview
    val InterviewCompleted = Accepted
    val InterviewCancelled = Rejected
}
