package com.example.applytrack_0122.ui.applications

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.PictureAsPdf
import androidx.compose.material.icons.outlined.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.applytrack_0122.ui.components.SoftCard
import com.example.applytrack_0122.ui.components.SoftConfirmDialog
import com.example.applytrack_0122.ui.components.SoftErrorBlock
import com.example.applytrack_0122.ui.components.SoftInfoBanner
import com.example.applytrack_0122.ui.components.SoftLoadingBlock
import com.example.applytrack_0122.ui.components.SoftPdfViewerModal
import com.example.applytrack_0122.ui.components.SoftPrimaryButton
import com.example.applytrack_0122.ui.components.SoftStatusPill
import com.example.applytrack_0122.ui.components.SoftTopBackBar
import com.example.applytrack_0122.ui.components.applicationStatusLabel
import com.example.applytrack_0122.ui.components.applicationStatusToken
import com.example.applytrack_0122.ui.components.formatBytes
import com.example.applytrack_0122.ui.components.formatIsoDateTime
import com.example.applytrack_0122.ui.components.interviewStatusToken
import com.example.applytrack_0122.ui.theme.ApplyTrackSpacing
import com.example.applytrack_0122.ui.theme.ApplyTrackStatusColors
import com.example.applytrack_0122.ui.theme.ErrorRed
import com.example.applytrack_0122.ui.theme.HairlineBorder
import com.example.applytrack_0122.ui.theme.IndigoContainer
import com.example.applytrack_0122.ui.theme.IndigoPrimary
import com.example.applytrack_0122.ui.theme.OnIndigoContainer
import com.example.applytrack_0122.ui.theme.SurfaceWhite
import com.example.applytrack_0122.ui.theme.TextMuted
import com.example.applytrack_0122.ui.theme.TextPrimary
import com.example.applytrack_0122.ui.theme.TextSecondary

@Composable
fun StudentApplicationDetailScreen(
    applicationId: Long,
    viewModel: ApplicationsViewModel,
    onBack: () -> Unit
) {
    val state by viewModel.uiState.collectAsState()
    var showWithdrawConfirm by remember { mutableStateOf(false) }
    var showSubmitConfirm by remember { mutableStateOf(false) }
    var showDeleteConfirm by remember { mutableStateOf(false) }
    var draftCvId by remember { mutableStateOf<Long?>(null) }
    var draftPortfolioId by remember { mutableStateOf<Long?>(null) }

    LaunchedEffect(applicationId) {
        viewModel.loadApplicationDetail(applicationId, loadStudentDocs = true)
    }

    val app = state.selectedApplication
    LaunchedEffect(app?.id, app?.cvDocumentId, app?.portfolioDocumentId) {
        if (app != null) {
            draftCvId = app.cvDocumentId
            draftPortfolioId = app.portfolioDocumentId
        }
    }

    val cvDocs = state.studentDocuments.filter { it.documentType == "CV" && !it.isArchived }
    val portfolioDocs = state.studentDocuments.filter { it.documentType == "PORTFOLIO" && !it.isArchived }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = ApplyTrackSpacing.ScreenHorizontal, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            SoftTopBackBar(
                title = "Detail Lamaran",
                subtitle = app?.vacancy?.company?.name,
                onBack = onBack
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {

            if (state.errorMessage != null) {
                SoftErrorBlock(
                    message = state.errorMessage.orEmpty(),
                    onRetry = { viewModel.loadApplicationDetail(applicationId, loadStudentDocs = true) }
                )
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

            if (state.isLoading || app == null) {
                SoftLoadingBlock(message = "Memuat detail lamaran, timeline & feedback…")
            } else {
                val statusToken = applicationStatusToken(app.status)
                // Summary Card
                SoftCard(modifier = Modifier.fillMaxWidth(), borderColor = statusToken.border) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            SoftStatusPill(
                                text = applicationStatusLabel(app.status),
                                containerColor = statusToken.container,
                                contentColor = statusToken.content,
                                borderColor = statusToken.border
                            )
                            Text(
                                text = if (app.isTerminal) "Status Final" else "Proses Aktif",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextMuted
                            )
                        }
                        Text(
                            text = app.vacancy?.title ?: "Lowongan #${app.vacancyId}",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = TextPrimary
                        )
                        Text(
                            text = "${app.vacancy?.company?.name.orEmpty()} · ${app.vacancy?.location.orEmpty()} (${app.vacancy?.workMode.orEmpty()})",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                }

                // DRAFT Editor & Submit Actions
                if (app.status == "DRAFT") {
                    SoftCard(modifier = Modifier.fillMaxWidth()) {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text("Kelola Draft Lamaran", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = TextPrimary)
                            Text("Pilih CV PDF (Wajib sebelum Kirim)", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold, color = TextSecondary)
                            cvDocs.forEach { doc ->
                                val chosen = draftCvId == doc.id
                                Surface(
                                    onClick = { draftCvId = doc.id },
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (chosen) IndigoContainer else SurfaceWhite,
                                    border = BorderStroke(1.dp, if (chosen) IndigoPrimary else HairlineBorder)
                                ) {
                                    Text(
                                        text = "${doc.originalFileName} (${formatBytes(doc.sizeBytes)})",
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = if (chosen) FontWeight.Bold else FontWeight.Medium,
                                        color = if (chosen) OnIndigoContainer else TextPrimary,
                                        modifier = Modifier.padding(12.dp)
                                    )
                                }
                            }
                            Text("Pilih Portofolio PDF (Opsional)", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold, color = TextSecondary)
                            Surface(
                                onClick = { draftPortfolioId = null },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp),
                                color = if (draftPortfolioId == null) IndigoContainer else SurfaceWhite,
                                border = BorderStroke(1.dp, if (draftPortfolioId == null) IndigoPrimary else HairlineBorder)
                            ) {
                                Text("Tanpa Portofolio", style = MaterialTheme.typography.bodySmall, color = TextSecondary, modifier = Modifier.padding(10.dp))
                            }
                            portfolioDocs.forEach { doc ->
                                val chosen = draftPortfolioId == doc.id
                                Surface(
                                    onClick = { draftPortfolioId = doc.id },
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (chosen) IndigoContainer else SurfaceWhite,
                                    border = BorderStroke(1.dp, if (chosen) IndigoPrimary else HairlineBorder)
                                ) {
                                    Text(
                                        text = "${doc.originalFileName} (${formatBytes(doc.sizeBytes)})",
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = if (chosen) FontWeight.Bold else FontWeight.Medium,
                                        color = if (chosen) OnIndigoContainer else TextPrimary,
                                        modifier = Modifier.padding(12.dp)
                                    )
                                }
                            }
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedButton(
                                    onClick = { viewModel.updateDraft(app.id, draftCvId, draftPortfolioId) },
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Text("Simpan Draft")
                                }
                                OutlinedButton(
                                    onClick = { showDeleteConfirm = true },
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(1.dp, ErrorRed)
                                ) {
                                    Text("Hapus Draft", color = ErrorRed)
                                }
                            }
                            SoftPrimaryButton(
                                text = "Kirim Lamaran (Submit)",
                                loadingText = "Mengirim…",
                                isLoading = state.isMutating,
                                enabled = draftCvId != null,
                                onClick = { showSubmitConfirm = true }
                            )
                        }
                    }
                } else {
                    // Locked Snapshot Documents Card
                    SoftCard(modifier = Modifier.fillMaxWidth()) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("Dokumen Terkirim (Snapshot Terkunci)", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = TextPrimary)
                            app.cvDocument?.let { cv ->
                                OutlinedButton(
                                    onClick = { viewModel.openAttachedPdf(cv, isStudentViewer = true) },
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Icon(Icons.Outlined.PictureAsPdf, contentDescription = null, tint = ErrorRed, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.size(8.dp))
                                    Text("CV: ${cv.originalFileName}", color = TextPrimary)
                                }
                            }
                            app.portfolioDocument?.let { port ->
                                OutlinedButton(
                                    onClick = { viewModel.openAttachedPdf(port, isStudentViewer = true) },
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Icon(Icons.Outlined.PictureAsPdf, contentDescription = null, tint = IndigoPrimary, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.size(8.dp))
                                    Text("Portofolio: ${port.originalFileName}", color = TextPrimary)
                                }
                            }
                        }
                    }
                }

                // Interview Card (if scheduled/cancelled/completed)
                app.interview?.let { iv ->
                    val ivToken = interviewStatusToken(iv.status)
                    SoftCard(modifier = Modifier.fillMaxWidth(), borderColor = ivToken.border) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Outlined.CalendarMonth, contentDescription = null, tint = IndigoPrimary, modifier = Modifier.size(18.dp))
                                    Text("Jadwal Wawancara", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = TextPrimary)
                                }
                                SoftStatusPill(iv.status, ivToken.container, ivToken.content, ivToken.border)
                            }
                            Text("Waktu: ${formatIsoDateTime(iv.interviewAt)}", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold, color = TextPrimary)
                            Text("Lokasi / Tautan: ${iv.locationOrLink}", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                            if (!iv.notes.isNullOrBlank()) {
                                Text("Catatan: ${iv.notes}", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                            }
                        }
                    }
                }

                // Read-Only Recruiter Feedback Card (FR-REV-04)
                SoftCard(modifier = Modifier.fillMaxWidth()) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Feedback Recruiter (Read-Only)", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = TextPrimary)
                        val rev = app.review
                        if (rev == null) {
                            Text("Belum ada penilaian atau feedback tertulis dari Recruiter.", style = MaterialTheme.typography.bodySmall, color = TextMuted)
                        } else {
                            RatingRowDisplay("Kualitas CV", rev.cvRating)
                            RatingRowDisplay("Kesesuaian Skill", rev.skillRating)
                            RatingRowDisplay("Relevansi Portofolio", rev.portfolioRating)
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp),
                                color = IndigoContainer.copy(alpha = 0.45f)
                            ) {
                                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text("Komentar Evaluasi", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = OnIndigoContainer)
                                    Text(rev.comment, style = MaterialTheme.typography.bodySmall, color = TextPrimary)
                                    Text("Ditinjau: ${formatIsoDateTime(rev.reviewedAt)}", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                                }
                            }
                        }
                    }
                }

                // Vertical Chronological Status Timeline (AT-10, FR-STAT-03)
                SoftCard(modifier = Modifier.fillMaxWidth()) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text("Timeline Riwayat Status", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = TextPrimary)
                        if (app.statusHistories.isEmpty()) {
                            Text("Timeline akan tercatat otomatis saat lamaran resmi dikirim (SUBMITTED).", style = MaterialTheme.typography.bodySmall, color = TextMuted)
                        } else {
                            app.statusHistories.forEach { item ->
                                val itemToken = applicationStatusToken(item.toStatus)
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    verticalAlignment = Alignment.Top
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .padding(top = 5.dp)
                                            .size(10.dp)
                                            .clip(CircleShape)
                                            .background(itemToken.content)
                                    )
                                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = applicationStatusLabel(item.toStatus),
                                                style = MaterialTheme.typography.labelLarge,
                                                fontWeight = FontWeight.Bold,
                                                color = TextPrimary
                                            )
                                            Text(
                                                text = formatIsoDateTime(item.changedAt),
                                                style = MaterialTheme.typography.labelSmall,
                                                color = TextMuted
                                            )
                                        }
                                        if (!item.note.isNullOrBlank()) {
                                            Text(item.note, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                                        }
                                        if (!item.actorName.isNullOrBlank()) {
                                            Text("Oleh: ${item.actorName} (${item.actorRole.orEmpty()})", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Withdraw Button (hanya aktif sebelum status terminal — FR-APP-04)
                if (app.canWithdraw) {
                    Button(
                        onClick = { showWithdrawConfirm = true },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = ErrorRed)
                    ) {
                        Text("Tarik Lamaran (Withdraw)", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            }
        }

        SoftConfirmDialog(
            visible = showWithdrawConfirm && app != null,
            title = "Tarik Lamaran Ini?",
            message = "Status lamaran akan berubah menjadi WITHDRAWN (status akhir) dan tidak dapat dibatalkan.",
            confirmText = "Ya, Tarik",
            cancelText = "Batal",
            isDestructive = true,
            onConfirm = {
                showWithdrawConfirm = false
                app?.let { viewModel.withdrawApplication(it.id) }
            },
            onDismiss = { showWithdrawConfirm = false }
        )

        SoftConfirmDialog(
            visible = showSubmitConfirm && app != null,
            title = "Kirim Draft Lamaran?",
            message = "Dokumen CV & Portofolio terpilih akan dikunci sebagai snapshot dan lamaran dikirim ke perusahaan.",
            confirmText = "Kirim Sekarang",
            cancelText = "Batal",
            isDestructive = false,
            onConfirm = {
                showSubmitConfirm = false
                app?.let { viewModel.submitDraft(it.id, draftCvId, draftPortfolioId) }
            },
            onDismiss = { showSubmitConfirm = false }
        )

        SoftConfirmDialog(
            visible = showDeleteConfirm && app != null,
            title = "Hapus Draft Lamaran?",
            message = "Draft lamaran ini akan dihapus secara permanen.",
            confirmText = "Hapus",
            cancelText = "Batal",
            isDestructive = true,
            onConfirm = {
                showDeleteConfirm = false
                app?.let { viewModel.deleteDraft(it.id, onDeleted = onBack) }
            },
            onDismiss = { showDeleteConfirm = false }
        )

        SoftPdfViewerModal(
            file = state.previewFile,
            title = state.previewTitle,
            sourceBadge = state.previewSourceNote,
            onDismiss = viewModel::closePreview
        )
    }
}

@Composable
private fun RatingRowDisplay(label: String, rating: Int?) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
        if (rating == null) {
            SoftStatusPill("Tidak Dinilai", ApplyTrackStatusColors.Draft.container, ApplyTrackStatusColors.Draft.content)
        } else {
            Row(horizontalArrangement = Arrangement.spacedBy(2.dp), verticalAlignment = Alignment.CenterVertically) {
                repeat(5) { idx ->
                    Icon(
                        imageVector = Icons.Outlined.Star,
                        contentDescription = null,
                        tint = if (idx < rating) Color(0xFFF59E0B) else HairlineBorder,
                        modifier = Modifier.size(16.dp)
                    )
                }
                Spacer(modifier = Modifier.size(4.dp))
                Text("$rating/5", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = TextPrimary)
            }
        }
    }
}
