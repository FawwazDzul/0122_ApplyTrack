package com.example.applytrack_0122.ui.applications

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Apartment
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.FolderCopy
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.applytrack_0122.data.remote.dto.ApplicationDto
import com.example.applytrack_0122.ui.components.SoftCard
import com.example.applytrack_0122.ui.components.SoftConfirmDialog
import com.example.applytrack_0122.ui.components.SoftEmptyBlock
import com.example.applytrack_0122.ui.components.SoftErrorBlock
import com.example.applytrack_0122.ui.components.SoftFilterChipRow
import com.example.applytrack_0122.ui.components.SoftInfoBanner
import com.example.applytrack_0122.ui.components.SoftLoadingBlock
import com.example.applytrack_0122.ui.components.SoftSearchBar
import com.example.applytrack_0122.ui.components.SoftStatusPill
import com.example.applytrack_0122.ui.components.applicationStatusLabel
import com.example.applytrack_0122.ui.components.applicationStatusToken
import com.example.applytrack_0122.ui.components.formatIsoDateTime
import com.example.applytrack_0122.ui.theme.ApplyTrackSpacing
import com.example.applytrack_0122.ui.theme.ApplyTrackStatusColors
import com.example.applytrack_0122.ui.theme.ErrorRed
import com.example.applytrack_0122.ui.theme.IndigoPrimary
import com.example.applytrack_0122.ui.theme.TextMuted
import com.example.applytrack_0122.ui.theme.TextPrimary
import com.example.applytrack_0122.ui.theme.TextSecondary

@Composable
fun StudentApplicationsScreen(
    viewModel: ApplicationsViewModel,
    onOpenApplicationDetail: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val state by viewModel.uiState.collectAsState()
    var draftToDelete by remember { mutableStateOf<ApplicationDto?>(null) }

    LaunchedEffect(Unit) {
        viewModel.loadApplications()
    }

    val statusFilters = listOf(
        "" to "Semua",
        "DRAFT" to "Draft",
        "SUBMITTED" to "Terkirim",
        "UNDER_REVIEW" to "Ditinjau",
        "INTERVIEW" to "Wawancara",
        "ACCEPTED" to "Diterima",
        "REJECTED" to "Ditolak",
        "WITHDRAWN" to "Ditarik"
    )

    Box(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = ApplyTrackSpacing.ScreenHorizontal, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = "Daftar Lamaran Saya",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.ExtraBold,
                    color = TextPrimary
                )
                Text(
                    text = "CRUDS #4 · Pantau 7 status, timeline, feedback & jadwal",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
            }

            SoftSearchBar(
                value = state.searchQuery,
                onValueChange = viewModel::onSearchChanged,
                placeholder = "Cari judul lowongan atau nama perusahaan…"
            )

            SoftFilterChipRow(
                options = statusFilters,
                selectedKey = state.selectedStatus,
                onSelected = viewModel::onStatusChanged
            )

            if (state.errorMessage != null) {
                SoftErrorBlock(message = state.errorMessage.orEmpty(), onRetry = viewModel::loadApplications)
            }
            if (state.infoMessage != null) {
                SoftInfoBanner(
                    text = state.infoMessage.orEmpty(),
                    icon = Icons.Outlined.CheckCircle,
                    containerColor = ApplyTrackStatusColors.Accepted.container,
                    contentColor = ApplyTrackStatusColors.Accepted.content,
                    borderColor = ApplyTrackStatusColors.Accepted.border
                )
            }

            if (state.isLoading) {
                SoftLoadingBlock(message = "Memuat daftar lamaranmu…")
            } else if (state.applications.isEmpty()) {
                SoftEmptyBlock(
                    title = "Belum ada lamaran",
                    subtitle = "Jelajahi tab Lowongan untuk membuat draft atau mengajukan lamaran magang.",
                    icon = Icons.Outlined.FolderCopy
                )
            } else {
                state.applications.forEach { app ->
                    val token = applicationStatusToken(app.status)
                    SoftCard(
                        modifier = Modifier.fillMaxWidth(),
                        onClick = { onOpenApplicationDetail(app.id) }
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.Top
                            ) {
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                    Text(
                                        text = app.vacancy?.title ?: "Lowongan #${app.vacancyId}",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = TextPrimary
                                    )
                                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Outlined.Apartment, contentDescription = null, tint = TextMuted, modifier = Modifier.size(14.dp))
                                        Text(
                                            text = app.vacancy?.company?.name ?: "-",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = TextSecondary
                                        )
                                    }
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
                                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                                    if (app.review != null) {
                                        Row(horizontalArrangement = Arrangement.spacedBy(3.dp), verticalAlignment = Alignment.CenterVertically) {
                                            Icon(Icons.Outlined.StarOutline, contentDescription = null, tint = IndigoPrimary, modifier = Modifier.size(15.dp))
                                            Text("Ada Feedback", style = MaterialTheme.typography.labelSmall, color = IndigoPrimary, fontWeight = FontWeight.SemiBold)
                                        }
                                    }
                                    if (app.interview != null) {
                                        Row(horizontalArrangement = Arrangement.spacedBy(3.dp), verticalAlignment = Alignment.CenterVertically) {
                                            Icon(Icons.Outlined.CalendarMonth, contentDescription = null, tint = ApplyTrackStatusColors.Interview.content, modifier = Modifier.size(15.dp))
                                            Text("Wawancara: ${app.interview.status}", style = MaterialTheme.typography.labelSmall, color = ApplyTrackStatusColors.Interview.content, fontWeight = FontWeight.SemiBold)
                                        }
                                    }
                                    if (app.review == null && app.interview == null) {
                                        Text(
                                            text = if (app.status == "DRAFT") "Ketuk untuk ubah atau kirim draft" else "Dikirim: ${formatIsoDateTime(app.submittedAt)}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = TextMuted
                                        )
                                    }
                                }
                                if (app.status == "DRAFT") {
                                    IconButton(onClick = { draftToDelete = app }) {
                                        Icon(Icons.Outlined.DeleteOutline, contentDescription = "Hapus draft", tint = ErrorRed, modifier = Modifier.size(20.dp))
                                    }
                                }
                            }
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
        }

        SoftConfirmDialog(
            visible = draftToDelete != null,
            title = "Hapus Draft Lamaran?",
            message = "Draft untuk \"${draftToDelete?.vacancy?.title.orEmpty()}\" akan dihapus secara permanen.",
            confirmText = "Hapus Draft",
            cancelText = "Batal",
            isDestructive = true,
            onConfirm = {
                draftToDelete?.let { viewModel.deleteDraft(it.id) }
                draftToDelete = null
            },
            onDismiss = { draftToDelete = null }
        )
    }
}
