package com.example.applytrack_0122.ui.interviews

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Cancel
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Link
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.applytrack_0122.data.remote.dto.InterviewDto
import com.example.applytrack_0122.ui.components.SoftCard
import com.example.applytrack_0122.ui.components.SoftConfirmDialog
import com.example.applytrack_0122.ui.components.SoftEmptyBlock
import com.example.applytrack_0122.ui.components.SoftErrorBlock
import com.example.applytrack_0122.ui.components.SoftFilterChipRow
import com.example.applytrack_0122.ui.components.SoftFormField
import com.example.applytrack_0122.ui.components.SoftInfoBanner
import com.example.applytrack_0122.ui.components.SoftLoadingBlock
import com.example.applytrack_0122.ui.components.SoftModalOverlay
import com.example.applytrack_0122.ui.components.SoftMultilineField
import com.example.applytrack_0122.ui.components.SoftPrimaryButton
import com.example.applytrack_0122.ui.components.SoftSearchBar
import com.example.applytrack_0122.ui.components.SoftStatusPill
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
fun RecruiterInterviewsScreen(
    viewModel: InterviewsViewModel,
    onOpenApplicantDetail: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val state by viewModel.uiState.collectAsState()
    var showFormModal by remember { mutableStateOf(false) }
    var editingInterview by remember { mutableStateOf<InterviewDto?>(null) }
    var interviewToCancel by remember { mutableStateOf<InterviewDto?>(null) }

    var selectedAppId by remember { mutableStateOf<Long?>(null) }
    var interviewAtInput by remember { mutableStateOf("2027-01-15 10:00") }
    var locationOrLinkInput by remember { mutableStateOf("https://meet.google.com/applytrack-session") }
    var notesInput by remember { mutableStateOf("") }
    var statusInput by remember { mutableStateOf("SCHEDULED") }
    var formError by remember { mutableStateOf<String?>(null) }

    fun openCreateModal() {
        editingInterview = null
        selectedAppId = state.eligibleApplications.firstOrNull()?.id
        interviewAtInput = "2027-01-15 10:00"
        locationOrLinkInput = "https://meet.google.com/applytrack-session"
        notesInput = ""
        statusInput = "SCHEDULED"
        formError = null
        showFormModal = true
    }

    fun openEditModal(iv: InterviewDto) {
        editingInterview = iv
        selectedAppId = iv.applicationId
        interviewAtInput = formatIsoDateTime(iv.interviewAt)
        locationOrLinkInput = iv.locationOrLink
        notesInput = iv.notes.orEmpty()
        statusInput = iv.status
        formError = null
        showFormModal = true
    }

    LaunchedEffect(Unit) {
        viewModel.loadAll()
    }

    val statusFilters = listOf(
        "" to "Semua",
        "SCHEDULED" to "Terjadwal",
        "COMPLETED" to "Selesai",
        "CANCELLED" to "Dibatalkan"
    )

    Box(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = ApplyTrackSpacing.ScreenHorizontal, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Jadwal Wawancara",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = TextPrimary
                    )
                    Text(
                        text = "CRUDS #5 · Maks. 1 jadwal per lamaran (cancel = CANCELLED)",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }
                Button(
                    onClick = ::openCreateModal,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = IndigoPrimary)
                ) {
                    Icon(Icons.Outlined.Add, contentDescription = null, modifier = Modifier.size(16.dp), tint = Color.White)
                    Spacer(modifier = Modifier.size(4.dp))
                    Text("Jadwal", color = Color.White, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                }
            }

            SoftSearchBar(
                value = state.searchQuery,
                onValueChange = viewModel::onSearchChanged,
                placeholder = "Cari nama pelamar, posisi, atau lokasi/link…"
            )

            SoftFilterChipRow(
                options = statusFilters,
                selectedKey = state.selectedStatus,
                onSelected = viewModel::onStatusChanged
            )

            if (state.errorMessage != null) {
                SoftErrorBlock(message = state.errorMessage.orEmpty(), onRetry = viewModel::loadAll)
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
                SoftLoadingBlock(message = "Memuat agenda wawancara perusahaan…")
            } else if (state.interviews.isEmpty()) {
                SoftEmptyBlock(
                    title = "Belum ada jadwal wawancara",
                    subtitle = "Buat jadwal wawancara untuk pelamar aktif pada lowongan perusahaanmu.",
                    icon = Icons.Outlined.CalendarMonth,
                    actionLabel = "+ Buat Jadwal Wawancara",
                    onAction = ::openCreateModal
                )
            } else {
                state.interviews.forEach { iv ->
                    val token = interviewStatusToken(iv.status)
                    SoftCard(
                        modifier = Modifier.fillMaxWidth(),
                        borderColor = token.border,
                        onClick = { onOpenApplicantDetail(iv.applicationId) }
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.Top
                            ) {
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(iv.studentName ?: "Pelamar", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = TextPrimary)
                                    Text(iv.vacancyTitle.orEmpty(), style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                                }
                                SoftStatusPill(iv.status, token.container, token.content, token.border)
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Outlined.Schedule, contentDescription = null, tint = IndigoPrimary, modifier = Modifier.size(15.dp))
                                Text(formatIsoDateTime(iv.interviewAt), style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold, color = TextPrimary)
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Outlined.Link, contentDescription = null, tint = TextMuted, modifier = Modifier.size(15.dp))
                                Text(iv.locationOrLink, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                            }
                            if (!iv.notes.isNullOrBlank()) {
                                Text("Catatan: ${iv.notes}", style = MaterialTheme.typography.bodySmall, color = TextMuted)
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                if (iv.status == "SCHEDULED") {
                                    OutlinedButton(
                                        onClick = {
                                            viewModel.updateInterview(
                                                interviewId = iv.id,
                                                interviewAt = formatIsoDateTime(iv.interviewAt),
                                                locationOrLink = iv.locationOrLink,
                                                notes = iv.notes,
                                                status = "COMPLETED"
                                            )
                                        },
                                        shape = RoundedCornerShape(10.dp),
                                        border = BorderStroke(1.dp, ApplyTrackStatusColors.Accepted.content)
                                    ) {
                                        Text("Tandai Selesai", color = ApplyTrackStatusColors.Accepted.content, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                                    }
                                } else {
                                    Spacer(modifier = Modifier.size(1.dp))
                                }
                                Row {
                                    IconButton(onClick = { openEditModal(iv) }) {
                                        Icon(Icons.Outlined.Edit, contentDescription = "Ubah jadwal", tint = IndigoPrimary)
                                    }
                                    if (iv.status != "CANCELLED") {
                                        IconButton(onClick = { interviewToCancel = iv }) {
                                            Icon(Icons.Outlined.Cancel, contentDescription = "Batalkan jadwal", tint = ErrorRed)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
        }

        // Modal Buat / Ubah Jadwal Wawancara
        SoftModalOverlay(
            visible = showFormModal,
            title = if (editingInterview == null) "Jadwalkan Wawancara Baru" else "Ubah Jadwal Wawancara",
            subtitle = "Maksimal 1 jadwal wawancara per lamaran (BR-17)",
            onDismiss = { showFormModal = false }
        ) {
            if (formError != null) {
                SoftErrorBlock(message = formError.orEmpty())
            }
            if (editingInterview == null) {
                Text("Pilih Pelamar Aktif (Belum Punya Jadwal)", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold, color = TextPrimary)
                if (state.eligibleApplications.isEmpty()) {
                    SoftInfoBanner(
                        text = "Tidak ada pelamar aktif yang belum dijadwalkan wawancara. Pelamar DRAFT atau berstatus terminal tidak dapat dijadwalkan."
                    )
                } else {
                    state.eligibleApplications.forEach { app ->
                        val chosen = selectedAppId == app.id
                        Surface(
                            onClick = { selectedAppId = app.id },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            color = if (chosen) IndigoContainer else SurfaceWhite,
                            border = BorderStroke(1.dp, if (chosen) IndigoPrimary else HairlineBorder)
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(app.student?.name.orEmpty(), style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold, color = if (chosen) OnIndigoContainer else TextPrimary)
                                Text("${app.vacancy?.title.orEmpty()} · ${app.status}", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                            }
                        }
                    }
                }
            } else {
                Text("Status Jadwal", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold, color = TextPrimary)
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("SCHEDULED", "COMPLETED", "CANCELLED").forEach { st ->
                        val chosen = statusInput == st
                        Surface(
                            onClick = { statusInput = st },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(10.dp),
                            color = if (chosen) IndigoPrimary else SurfaceWhite,
                            border = BorderStroke(1.dp, if (chosen) IndigoPrimary else HairlineBorder)
                        ) {
                            Box(modifier = Modifier.padding(vertical = 8.dp), contentAlignment = Alignment.Center) {
                                Text(st, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = if (chosen) Color.White else TextSecondary)
                            }
                        }
                    }
                }
            }

            SoftFormField(
                label = "Tanggal & Waktu (YYYY-MM-DD HH:mm)",
                value = interviewAtInput,
                onValueChange = { interviewAtInput = it },
                placeholder = "2027-01-15 10:00"
            )
            SoftFormField(
                label = "Lokasi Fisik atau Tautan Meeting",
                value = locationOrLinkInput,
                onValueChange = { locationOrLinkInput = it },
                placeholder = "https://meet.google.com/..."
            )
            SoftMultilineField(
                label = "Catatan Wawancara (Opsional)",
                value = notesInput,
                onValueChange = { notesInput = it },
                placeholder = "Instruksi atau materi persiapan…",
                minLines = 2
            )

            SoftPrimaryButton(
                text = if (editingInterview == null) "Simpan Jadwal Wawancara" else "Perbarui Jadwal",
                loadingText = "Menyimpan…",
                isLoading = state.isMutating,
                enabled = editingInterview != null || selectedAppId != null,
                onClick = {
                    if (interviewAtInput.isBlank() || locationOrLinkInput.isBlank()) {
                        formError = "Tanggal/waktu dan lokasi/tautan wawancara wajib diisi."
                        return@SoftPrimaryButton
                    }
                    val target = editingInterview
                    if (target == null) {
                        val appId = selectedAppId ?: return@SoftPrimaryButton
                        viewModel.createInterview(appId, interviewAtInput, locationOrLinkInput, notesInput) {
                            showFormModal = false
                        }
                    } else {
                        viewModel.updateInterview(target.id, interviewAtInput, locationOrLinkInput, notesInput, statusInput) {
                            showFormModal = false
                        }
                    }
                }
            )
        }

        // Konfirmasi Batalkan Jadwal (status -> CANCELLED, jaga histori — BR-17)
        SoftConfirmDialog(
            visible = interviewToCancel != null,
            title = "Batalkan Jadwal Wawancara?",
            message = "Jadwal wawancara ${interviewToCancel?.studentName.orEmpty()} akan diubah statusnya menjadi CANCELLED agar riwayat tetap tersimpan (BR-17).",
            confirmText = "Ya, Batalkan",
            cancelText = "Kembali",
            isDestructive = true,
            onConfirm = {
                interviewToCancel?.let { viewModel.cancelInterview(it.id) }
                interviewToCancel = null
            },
            onDismiss = { interviewToCancel = null }
        )
    }
}
