package com.example.applytrack_0122.ui.vacancies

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Apartment
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.LocationOn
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.applytrack_0122.ui.components.SoftCard
import com.example.applytrack_0122.ui.components.SoftConfirmDialog
import com.example.applytrack_0122.ui.components.SoftErrorBlock
import com.example.applytrack_0122.ui.components.SoftInfoBanner
import com.example.applytrack_0122.ui.components.SoftLoadingBlock
import com.example.applytrack_0122.ui.components.SoftModalOverlay
import com.example.applytrack_0122.ui.components.SoftPrimaryButton
import com.example.applytrack_0122.ui.components.SoftStatusPill
import com.example.applytrack_0122.ui.components.SoftTopBackBar
import com.example.applytrack_0122.ui.components.applicationStatusLabel
import com.example.applytrack_0122.ui.components.applicationStatusToken
import com.example.applytrack_0122.ui.components.formatBytes
import com.example.applytrack_0122.ui.components.formatIsoDate
import com.example.applytrack_0122.ui.theme.ApplyTrackSpacing
import com.example.applytrack_0122.ui.theme.ApplyTrackStatusColors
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
fun StudentVacancyDetailScreen(
    vacancyId: Long,
    viewModel: VacanciesViewModel,
    onBack: () -> Unit,
    onOpenApplicationDetail: (Long) -> Unit
) {
    val state by viewModel.uiState.collectAsState()
    var showApplyModal by remember { mutableStateOf(false) }
    var showSubmitConfirm by remember { mutableStateOf(false) }
    var selectedCvId by remember { mutableStateOf<Long?>(null) }
    var selectedPortfolioId by remember { mutableStateOf<Long?>(null) }

    LaunchedEffect(vacancyId) {
        viewModel.loadVacancyDetail(vacancyId, loadStudentDocs = true)
    }

    val vacancy = state.selectedVacancy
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
                title = "Detail Lowongan",
                subtitle = vacancy?.company?.name,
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
                    onRetry = { viewModel.loadVacancyDetail(vacancyId, loadStudentDocs = true) }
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

            if (state.isLoading || vacancy == null) {
                SoftLoadingBlock(message = "Memuat detail lowongan & hasil skill matching…")
            } else {
                // Header Lowongan & Perusahaan
                SoftCard(modifier = Modifier.fillMaxWidth()) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            SoftStatusPill(
                                text = vacancy.workMode,
                                containerColor = IndigoContainer,
                                contentColor = OnIndigoContainer
                            )
                            SoftStatusPill(
                                text = vacancy.status,
                                containerColor = ApplyTrackStatusColors.Accepted.container,
                                contentColor = ApplyTrackStatusColors.Accepted.content
                            )
                        }
                        Text(
                            text = vacancy.title,
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = TextPrimary
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Outlined.Apartment, contentDescription = null, tint = IndigoPrimary, modifier = Modifier.size(16.dp))
                            Text(
                                text = "${vacancy.company?.name.orEmpty()} · ${vacancy.company?.industry.orEmpty()}",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = TextPrimary
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Outlined.LocationOn, contentDescription = null, tint = TextMuted, modifier = Modifier.size(15.dp))
                                Text(vacancy.location, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Outlined.CalendarToday, contentDescription = null, tint = TextMuted, modifier = Modifier.size(15.dp))
                                Text("Deadline: ${formatIsoDate(vacancy.deadline)}", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                            }
                        }
                    }
                }

                // Non-AI Skill Matching Card (FR-MATCH-01..04)
                val matching = vacancy.skillMatching
                if (matching != null) {
                    SoftCard(
                        modifier = Modifier.fillMaxWidth(),
                        borderColor = IndigoPrimary.copy(alpha = 0.24f)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = "Kecocokan Skill (Berbasis Katalog)",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = TextPrimary
                                    )
                                    Text(
                                        text = "Pencocokan deterministik skill_id tanpa AI",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = TextMuted
                                    )
                                }
                                if (matching.isCalculable && matching.matchPercentage != null) {
                                    SoftStatusPill(
                                        text = "${matching.matchPercentage}%",
                                        containerColor = IndigoContainer,
                                        contentColor = OnIndigoContainer
                                    )
                                }
                            }

                            if (!matching.isCalculable) {
                                // FR-MATCH-03 explicit fallback (NO 0% or 100%)
                                SoftInfoBanner(
                                    text = matching.note ?: "Kecocokan belum dapat dihitung karena lowongan ini belum menetapkan syarat skill.",
                                    icon = Icons.Outlined.Info
                                )
                            } else {
                                Text(
                                    text = "Cocok ${matching.matchedCount} dari ${matching.requiredCount} skill persyaratan:",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary
                                )
                                if (matching.matchedSkills.isNotEmpty()) {
                                    Text("Skill Terpenuhi", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold, color = ApplyTrackStatusColors.Accepted.content)
                                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                        matching.matchedSkills.forEach { s ->
                                            SoftStatusPill(
                                                text = "✓ ${s.name}",
                                                containerColor = ApplyTrackStatusColors.Accepted.container,
                                                contentColor = ApplyTrackStatusColors.Accepted.content,
                                                borderColor = ApplyTrackStatusColors.Accepted.border
                                            )
                                        }
                                    }
                                }
                                if (matching.missingSkills.isNotEmpty()) {
                                    Text("Skill Belum Terpenuhi", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold, color = TextSecondary)
                                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                        matching.missingSkills.forEach { s ->
                                            SoftStatusPill(
                                                text = s.name,
                                                containerColor = ApplyTrackStatusColors.Draft.container,
                                                contentColor = ApplyTrackStatusColors.Draft.content,
                                                borderColor = ApplyTrackStatusColors.Draft.border
                                            )
                                        }
                                    }
                                }
                            }

                            Text(
                                text = "Catatan (FR-MATCH-04): Persentase kecocokan bersifat informatif, bukan prediksi kelulusan, dan tidak memblokir hak melamar.",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextMuted
                            )
                        }
                    }
                }

                // Deskripsi & Kualifikasi
                SoftCard(modifier = Modifier.fillMaxWidth()) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Deskripsi Posisi", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = TextPrimary)
                        Text(vacancy.description, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                        Text("Kualifikasi", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = TextPrimary)
                        Text(vacancy.requirements, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                        if (!vacancy.company?.description.isNullOrBlank()) {
                            Text("Tentang ${vacancy.company?.name.orEmpty()}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = TextPrimary)
                            Text(vacancy.company?.description.orEmpty(), style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                        }
                    }
                }

                // CTA Lamar / Lihat Lamaran
                val existing = vacancy.existingApplication
                if (existing != null) {
                    val token = applicationStatusToken(existing.status)
                    SoftCard(modifier = Modifier.fillMaxWidth(), borderColor = token.border) {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Status Lamaranmu", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = TextPrimary)
                                SoftStatusPill(
                                    text = applicationStatusLabel(existing.status),
                                    containerColor = token.container,
                                    contentColor = token.content,
                                    borderColor = token.border
                                )
                            }
                            SoftPrimaryButton(
                                text = if (existing.status == "DRAFT") "Buka / Lanjutkan Draft Lamaran" else "Lihat Detail & Timeline Lamaran",
                                loadingText = "Membuka…",
                                isLoading = false,
                                onClick = { onOpenApplicationDetail(existing.id) }
                            )
                        }
                    }
                } else {
                    SoftPrimaryButton(
                        text = if (vacancy.isAcceptingApplications) "Buat Draft / Lamar Sekarang" else "Lowongan Tidak Menerima Lamaran",
                        loadingText = "Memproses…",
                        isLoading = state.isMutating,
                        enabled = vacancy.isAcceptingApplications,
                        onClick = {
                            selectedCvId = cvDocs.firstOrNull()?.id
                            selectedPortfolioId = null
                            showApplyModal = true
                        }
                    )
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            }
        }

        // Modal Pilih CV PDF (wajib saat Submit) & Portofolio (opsional) — UC-S07
        SoftModalOverlay(
            visible = showApplyModal && vacancy != null,
            title = "Pengajuan Lamaran Magang",
            subtitle = vacancy?.title,
            onDismiss = { showApplyModal = false }
        ) {
            Text(
                text = "Pilih CV PDF (Wajib saat Kirim)",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )
            if (cvDocs.isEmpty()) {
                SoftInfoBanner(
                    text = "Belum ada dokumen CV PDF aktif. Unggah CV di tab Dokumen terlebih dahulu, atau simpan sebagai Draft sementara.",
                    icon = Icons.Outlined.Description
                )
            } else {
                cvDocs.forEach { doc ->
                    val chosen = selectedCvId == doc.id
                    Surface(
                        onClick = { selectedCvId = doc.id },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        color = if (chosen) IndigoContainer else SurfaceWhite,
                        border = BorderStroke(1.dp, if (chosen) IndigoPrimary else HairlineBorder)
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(doc.originalFileName, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold, color = TextPrimary)
                                Text("CV · ${formatBytes(doc.sizeBytes)}", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                            }
                            if (chosen) {
                                SoftStatusPill("Dipilih", IndigoPrimary, Color.White)
                            }
                        }
                    }
                }
            }

            Text(
                text = "Pilih Portofolio PDF (Opsional)",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )
            Surface(
                onClick = { selectedPortfolioId = null },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                color = if (selectedPortfolioId == null) IndigoContainer else SurfaceWhite,
                border = BorderStroke(1.dp, if (selectedPortfolioId == null) IndigoPrimary else HairlineBorder)
            ) {
                Text(
                    text = "Tanpa Portofolio",
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.SemiBold,
                    color = if (selectedPortfolioId == null) OnIndigoContainer else TextSecondary,
                    modifier = Modifier.padding(12.dp)
                )
            }
            portfolioDocs.forEach { doc ->
                val chosen = selectedPortfolioId == doc.id
                Surface(
                    onClick = { selectedPortfolioId = doc.id },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    color = if (chosen) IndigoContainer else SurfaceWhite,
                    border = BorderStroke(1.dp, if (chosen) IndigoPrimary else HairlineBorder)
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(doc.originalFileName, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold, color = TextPrimary)
                            Text("PORTFOLIO · ${formatBytes(doc.sizeBytes)}", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                        }
                        if (chosen) {
                            SoftStatusPill("Dipilih", IndigoPrimary, Color.White)
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = {
                        showApplyModal = false
                        vacancy?.let { v ->
                            viewModel.saveDraftApplication(v.id, selectedCvId, selectedPortfolioId)
                        }
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, IndigoPrimary)
                ) {
                    Text("Simpan Draft", color = IndigoPrimary, fontWeight = FontWeight.SemiBold)
                }
                Button(
                    onClick = { showSubmitConfirm = true },
                    enabled = selectedCvId != null,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = IndigoPrimary)
                ) {
                    Text("Kirim Lamaran", color = Color.White, fontWeight = FontWeight.Bold)
                }
            }
        }

        // Konfirmasi Kirim Lamaran (NFR-SAFE-03)
        SoftConfirmDialog(
            visible = showSubmitConfirm && vacancy != null,
            title = "Kirim Lamaran Sekarang?",
            message = "Setelah dikirim ke ${vacancy?.company?.name.orEmpty()}, referensi CV dan Portofolio PDF akan dikunci sebagai snapshot historis.",
            confirmText = "Ya, Kirim",
            cancelText = "Batal",
            isDestructive = false,
            onConfirm = {
                showSubmitConfirm = false
                showApplyModal = false
                vacancy?.let { v ->
                    viewModel.createAndSubmitApplication(
                        vacancyId = v.id,
                        cvDocumentId = selectedCvId,
                        portfolioDocumentId = selectedPortfolioId,
                        onSubmitted = { appId -> onOpenApplicationDetail(appId) }
                    )
                }
            },
            onDismiss = { showSubmitConfirm = false }
        )
    }
}
