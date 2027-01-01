package com.example.applytrack_0122.ui.applications

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.PictureAsPdf
import androidx.compose.material.icons.outlined.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import com.example.applytrack_0122.ui.components.SoftMultilineField
import com.example.applytrack_0122.ui.components.SoftPdfViewerModal
import com.example.applytrack_0122.ui.components.SoftPrimaryButton
import com.example.applytrack_0122.ui.components.SoftStatusPill
import com.example.applytrack_0122.ui.components.SoftTopBackBar
import com.example.applytrack_0122.ui.components.applicationStatusLabel
import com.example.applytrack_0122.ui.components.applicationStatusToken
import com.example.applytrack_0122.ui.components.formatIsoDateTime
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

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun RecruiterApplicantDetailScreen(
    applicationId: Long,
    viewModel: ApplicationsViewModel,
    onBack: () -> Unit
) {
    val state by viewModel.uiState.collectAsState()

    // Status update state
    var selectedNextStatus by remember { mutableStateOf<String?>(null) }
    var statusNote by remember { mutableStateOf("") }
    var pendingTerminalStatus by remember { mutableStateOf<String?>(null) }

    // Feedback form state (FR-REV-01..03)
    var cvRating by remember { mutableIntStateOf(4) }
    var skillRating by remember { mutableIntStateOf(4) }
    var portfolioNotRated by remember { mutableStateOf(false) }
    var portfolioRating by remember { mutableIntStateOf(4) }
    var commentInput by remember { mutableStateOf("") }

    LaunchedEffect(applicationId) {
        viewModel.loadApplicationDetail(applicationId, loadStudentDocs = false)
    }

    val app = state.selectedApplication
    LaunchedEffect(app?.id, app?.status, app?.review?.id) {
        if (app != null) {
            selectedNextStatus = app.allowedNextStatuses.firstOrNull()
            app.review?.let { rev ->
                cvRating = rev.cvRating
                skillRating = rev.skillRating
                if (rev.portfolioRating == null) {
                    portfolioNotRated = true
                } else {
                    portfolioNotRated = false
                    portfolioRating = rev.portfolioRating
                }
                commentInput = rev.comment
            }
        }
    }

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
                title = "Tinjau Pelamar",
                subtitle = app?.vacancy?.title,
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
                    onRetry = { viewModel.loadApplicationDetail(applicationId, loadStudentDocs = false) }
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
                SoftLoadingBlock(message = "Memuat berkas pelamar & riwayat seleksi…")
            } else {
                val token = applicationStatusToken(app.status)
                // Profil Pelamar + Skill Matching
                SoftCard(modifier = Modifier.fillMaxWidth()) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(app.student?.name.orEmpty(), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold, color = TextPrimary)
                                Text(app.student?.email.orEmpty(), style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                            }
                            SoftStatusPill(applicationStatusLabel(app.status), token.container, token.content, token.border)
                        }
                        if (!app.student?.phone.isNullOrBlank()) {
                            Text("Telepon: ${app.student?.phone}", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                        }
                        if (!app.student?.bio.isNullOrBlank()) {
                            Text(app.student?.bio.orEmpty(), style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                        }
                        app.skillMatching?.let { m ->
                            if (m.isCalculable && m.matchPercentage != null) {
                                SoftStatusPill(
                                    text = "Kecocokan Skill: ${m.matchPercentage}% (${m.matchedCount}/${m.requiredCount})",
                                    containerColor = IndigoContainer,
                                    contentColor = OnIndigoContainer
                                )
                            }
                        }
                        if (!app.student?.skills.isNullOrEmpty()) {
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                app.student!!.skills.forEach { s ->
                                    SoftStatusPill("${s.name} · ${s.proficiencyLevel}", ApplyTrackStatusColors.Draft.container, ApplyTrackStatusColors.Draft.content)
                                }
                            }
                        }
                    }
                }

                // Private PDF Document Access (FR-APP-05, AT-07)
                SoftCard(modifier = Modifier.fillMaxWidth()) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Dokumen PDF Pelamar (Private Storage)", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = TextPrimary)
                        app.cvDocument?.let { cv ->
                            OutlinedButton(
                                onClick = { viewModel.openAttachedPdf(cv, isStudentViewer = false) },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, IndigoPrimary)
                            ) {
                                Icon(Icons.Outlined.PictureAsPdf, contentDescription = null, tint = ErrorRed, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.size(8.dp))
                                Text("Buka CV: ${cv.originalFileName}", color = IndigoPrimary, fontWeight = FontWeight.SemiBold)
                            }
                        }
                        app.portfolioDocument?.let { port ->
                            OutlinedButton(
                                onClick = { viewModel.openAttachedPdf(port, isStudentViewer = false) },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, IndigoPrimary)
                            ) {
                                Icon(Icons.Outlined.PictureAsPdf, contentDescription = null, tint = IndigoPrimary, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.size(8.dp))
                                Text("Buka Portofolio: ${port.originalFileName}", color = IndigoPrimary, fontWeight = FontWeight.SemiBold)
                            }
                        } ?: Text("Pelamar tidak melampirkan Portofolio PDF.", style = MaterialTheme.typography.bodySmall, color = TextMuted)
                    }
                }

                // State Machine Status Update Panel (FR-STAT-01..02)
                SoftCard(modifier = Modifier.fillMaxWidth()) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Perbarui Status Seleksi", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = TextPrimary)
                        if (app.isTerminal || app.allowedNextStatuses.isEmpty()) {
                            SoftInfoBanner(
                                text = "Lamaran berada pada status akhir (${applicationStatusLabel(app.status)}) sehingga tidak dapat ditransisikan lagi (FR-STAT-02)."
                            )
                        } else {
                            Text("Pilih Transisi Sah Berikutnya:", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                app.allowedNextStatuses.forEach { next ->
                                    val chosen = selectedNextStatus == next
                                    Surface(
                                        onClick = { selectedNextStatus = next },
                                        shape = RoundedCornerShape(12.dp),
                                        color = if (chosen) IndigoPrimary else SurfaceWhite,
                                        border = BorderStroke(1.dp, if (chosen) IndigoPrimary else HairlineBorder)
                                    ) {
                                        Text(
                                            text = applicationStatusLabel(next),
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = if (chosen) Color.White else TextSecondary,
                                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp)
                                        )
                                    }
                                }
                            }
                            SoftMultilineField(
                                label = "Catatan Perubahan Status (Opsional)",
                                value = statusNote,
                                onValueChange = { statusNote = it },
                                placeholder = "Mis. Lolos seleksi berkas, lanjut wawancara teknis…",
                                minLines = 2
                            )
                            SoftPrimaryButton(
                                text = "Simpan Perubahan Status",
                                loadingText = "Memperbarui…",
                                isLoading = state.isMutating,
                                enabled = selectedNextStatus != null,
                                onClick = {
                                    val target = selectedNextStatus ?: return@SoftPrimaryButton
                                    if (target == "ACCEPTED" || target == "REJECTED") {
                                        pendingTerminalStatus = target
                                    } else {
                                        viewModel.updateStatus(app.id, target, statusNote)
                                        statusNote = ""
                                    }
                                }
                            )
                        }
                    }
                }

                // Structured Feedback Form (FR-REV-01..03, BR-13, BR-16)
                if (app.status != "WITHDRAWN") {
                    SoftCard(modifier = Modifier.fillMaxWidth()) {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text(
                                text = if (app.review == null) "Beri Feedback Terstruktur" else "Perbarui Feedback Pelamar",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary
                            )
                            StarRatingPicker("Kualitas CV (1–5)", cvRating) { cvRating = it }
                            StarRatingPicker("Kesesuaian Skill (1–5)", skillRating) { skillRating = it }

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Checkbox(checked = portfolioNotRated, onCheckedChange = { portfolioNotRated = it })
                                Text("Portofolio: Tidak Dinilai (NULL)", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                            }
                            if (!portfolioNotRated) {
                                StarRatingPicker("Relevansi Portofolio (1–5)", portfolioRating) { portfolioRating = it }
                            }

                            SoftMultilineField(
                                label = "Komentar Evaluasi Wajib (20–1000 karakter)",
                                value = commentInput,
                                onValueChange = { commentInput = it },
                                placeholder = "Tuliskan penilaian objektif yang membangun untuk mahasiswa…",
                                minLines = 3,
                                helperText = "${commentInput.trim().length} / 1000 karakter (minimal 20 karakter)"
                            )
                            Button(
                                onClick = {
                                    viewModel.upsertReview(
                                        applicationId = app.id,
                                        cvRating = cvRating,
                                        skillRating = skillRating,
                                        portfolioRating = if (portfolioNotRated) null else portfolioRating,
                                        comment = commentInput
                                    )
                                },
                                enabled = !state.isMutating,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp),
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = IndigoPrimary)
                            ) {
                                Text(
                                    text = if (app.review == null) "Simpan Feedback" else "Perbarui Feedback",
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }

                // Append-Only Timeline History
                SoftCard(modifier = Modifier.fillMaxWidth()) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Riwayat Status (Append-Only)", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = TextPrimary)
                        app.statusHistories.forEach { h ->
                            val hToken = applicationStatusToken(h.toStatus)
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.Top) {
                                Box(
                                    modifier = Modifier
                                        .padding(top = 5.dp)
                                        .size(10.dp)
                                        .clip(CircleShape)
                                        .background(hToken.content)
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("${applicationStatusLabel(h.toStatus)} · ${formatIsoDateTime(h.changedAt)}", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = TextPrimary)
                                    if (!h.note.isNullOrBlank()) {
                                        Text(h.note, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                                    }
                                }
                            }
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            }
        }

        // Konfirmasi Keputusan Akhir ACCEPTED / REJECTED (NFR-SAFE-03)
        SoftConfirmDialog(
            visible = pendingTerminalStatus != null && app != null,
            title = "Konfirmasi Keputusan Akhir",
            message = "Ubah status lamaran ${app?.student?.name.orEmpty()} menjadi ${pendingTerminalStatus.orEmpty()}? Keputusan akhir tidak dapat diubah kembali (FR-STAT-02).",
            confirmText = "Ya, Tetapkan",
            cancelText = "Batal",
            isDestructive = pendingTerminalStatus == "REJECTED",
            onConfirm = {
                val target = pendingTerminalStatus
                pendingTerminalStatus = null
                if (target != null && app != null) {
                    viewModel.updateStatus(app.id, target, statusNote)
                    statusNote = ""
                }
            },
            onDismiss = { pendingTerminalStatus = null }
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
private fun StarRatingPicker(
    label: String,
    value: Int,
    onChange: (Int) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text("$label: $value/5", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold, color = TextPrimary)
        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            (1..5).forEach { star ->
                IconButton(onClick = { onChange(star) }, modifier = Modifier.size(36.dp)) {
                    Icon(
                        imageVector = Icons.Outlined.Star,
                        contentDescription = "Bintang $star",
                        tint = if (star <= value) Color(0xFFF59E0B) else HairlineBorder,
                        modifier = Modifier.size(26.dp)
                    )
                }
            }
        }
    }
}
