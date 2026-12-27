package com.example.applytrack_0122.ui.applications

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.applytrack_0122.ui.components.SoftAvatarBadge
import com.example.applytrack_0122.ui.components.SoftCard
import com.example.applytrack_0122.ui.components.SoftEmptyBlock
import com.example.applytrack_0122.ui.components.SoftErrorBlock
import com.example.applytrack_0122.ui.components.SoftFilterChipRow
import com.example.applytrack_0122.ui.components.SoftLoadingBlock
import com.example.applytrack_0122.ui.components.SoftSearchBar
import com.example.applytrack_0122.ui.components.SoftStatusPill
import com.example.applytrack_0122.ui.components.applicationStatusLabel
import com.example.applytrack_0122.ui.components.applicationStatusToken
import com.example.applytrack_0122.ui.components.extractInitials
import com.example.applytrack_0122.ui.theme.ApplyTrackSpacing
import com.example.applytrack_0122.ui.theme.ApplyTrackStatusColors
import com.example.applytrack_0122.ui.theme.IndigoContainer
import com.example.applytrack_0122.ui.theme.OnIndigoContainer
import com.example.applytrack_0122.ui.theme.TextMuted
import com.example.applytrack_0122.ui.theme.TextPrimary
import com.example.applytrack_0122.ui.theme.TextSecondary

@Composable
fun RecruiterApplicantsScreen(
    viewModel: ApplicationsViewModel,
    onOpenApplicantDetail: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val state by viewModel.uiState.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.loadApplications()
    }

    // Recruiter tidak pernah melihat status DRAFT (FR-APP-05)
    val statusFilters = listOf(
        "" to "Semua",
        "SUBMITTED" to "Terkirim",
        "UNDER_REVIEW" to "Ditinjau",
        "INTERVIEW" to "Wawancara",
        "ACCEPTED" to "Diterima",
        "REJECTED" to "Ditolak",
        "WITHDRAWN" to "Ditarik"
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = ApplyTrackSpacing.ScreenHorizontal, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = "Daftar Pelamar Masuk",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.ExtraBold,
                color = TextPrimary
            )
            Text(
                text = "Tinjau CV PDF, perbarui status seleksi & beri feedback",
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary
            )
        }

        SoftSearchBar(
            value = state.searchQuery,
            onValueChange = viewModel::onSearchChanged,
            placeholder = "Cari nama pelamar atau posisi lowongan…"
        )

        SoftFilterChipRow(
            options = statusFilters,
            selectedKey = state.selectedStatus,
            onSelected = viewModel::onStatusChanged
        )

        if (state.errorMessage != null) {
            SoftErrorBlock(message = state.errorMessage.orEmpty(), onRetry = viewModel::loadApplications)
        }

        if (state.isLoading) {
            SoftLoadingBlock(message = "Memuat daftar pelamar perusahaan…")
        } else if (state.applications.isEmpty()) {
            SoftEmptyBlock(
                title = "Belum ada pelamar masuk",
                subtitle = "Lamaran berstatus DRAFT milik Student disembunyikan otomatis sampai resmi dikirim.",
                icon = Icons.Outlined.Groups
            )
        } else {
            state.applications.forEach { app ->
                val token = applicationStatusToken(app.status)
                val studentName = app.student?.name ?: "Student #${app.studentId}"
                SoftCard(
                    modifier = Modifier.fillMaxWidth(),
                    onClick = { onOpenApplicantDetail(app.id) }
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            SoftAvatarBadge(initials = extractInitials(studentName, "ST"), size = 42.dp)
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(studentName, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = TextPrimary)
                                Text(app.vacancy?.title.orEmpty(), style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                            }
                            SoftStatusPill(
                                text = applicationStatusLabel(app.status),
                                containerColor = token.container,
                                contentColor = token.content,
                                borderColor = token.border
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            val m = app.skillMatching
                            if (m != null && m.isCalculable && m.matchPercentage != null) {
                                SoftStatusPill("Skill Match: ${m.matchPercentage}%", IndigoContainer, OnIndigoContainer)
                            } else {
                                Text("Tanpa syarat skill", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                            }
                            if (app.review != null) {
                                SoftStatusPill("Sudah Diberi Feedback", ApplyTrackStatusColors.Accepted.container, ApplyTrackStatusColors.Accepted.content)
                            } else {
                                Text("Ketuk untuk tinjau →", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                            }
                        }
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
    }
}
