package com.example.applytrack_0122.ui.vacancies

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.WorkOutline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import com.example.applytrack_0122.data.remote.dto.VacancyDto
import com.example.applytrack_0122.data.remote.dto.VacancyRequest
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
import com.example.applytrack_0122.ui.components.formatIsoDate
import com.example.applytrack_0122.ui.components.vacancyStatusToken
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
fun RecruiterVacanciesScreen(
    viewModel: VacanciesViewModel,
    modifier: Modifier = Modifier
) {
    val state by viewModel.uiState.collectAsState()
    var showFormModal by remember { mutableStateOf(false) }
    var editingVacancy by remember { mutableStateOf<VacancyDto?>(null) }
    var vacancyToDelete by remember { mutableStateOf<VacancyDto?>(null) }

    // Form state
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var requirements by remember { mutableStateOf("") }
    var location by remember { mutableStateOf("Yogyakarta") }
    var workMode by remember { mutableStateOf("HYBRID") }
    var deadline by remember { mutableStateOf("2027-02-28") }
    var status by remember { mutableStateOf("OPEN") }
    var selectedSkillIds by remember { mutableStateOf<Set<Long>>(emptySet()) }
    var formError by remember { mutableStateOf<String?>(null) }

    fun openCreateForm() {
        editingVacancy = null
        title = ""
        description = ""
        requirements = ""
        location = "Yogyakarta"
        workMode = "HYBRID"
        deadline = "2027-02-28"
        status = "OPEN"
        selectedSkillIds = emptySet()
        formError = null
        showFormModal = true
    }

    fun openEditForm(v: VacancyDto) {
        editingVacancy = v
        title = v.title
        description = v.description
        requirements = v.requirements
        location = v.location
        workMode = v.workMode
        deadline = formatIsoDate(v.deadline).takeIf { it != "-" } ?: "2027-02-28"
        status = v.status
        selectedSkillIds = v.requiredSkills.map { it.id }.toSet()
        formError = null
        showFormModal = true
    }

    LaunchedEffect(Unit) {
        viewModel.loadVacancies()
        viewModel.loadCatalogSkills()
    }

    val statusFilters = listOf(
        "" to "Semua",
        "OPEN" to "OPEN",
        "DRAFT" to "DRAFT",
        "CLOSED" to "CLOSED"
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
                        text = "Kelola Lowongan",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = TextPrimary
                    )
                    Text(
                        text = "CRUDS #2 · Lowongan perusahaan & syarat skill",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }
                Button(
                    onClick = ::openCreateForm,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = IndigoPrimary)
                ) {
                    Icon(Icons.Outlined.Add, contentDescription = null, modifier = Modifier.size(16.dp), tint = Color.White)
                    Spacer(modifier = Modifier.size(4.dp))
                    Text("Buat", color = Color.White, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                }
            }

            SoftSearchBar(
                value = state.searchQuery,
                onValueChange = viewModel::onSearchChanged,
                placeholder = "Cari judul lowongan atau lokasi…"
            )

            SoftFilterChipRow(
                options = statusFilters,
                selectedKey = state.selectedStatus,
                onSelected = viewModel::onStatusChanged
            )

            if (state.errorMessage != null) {
                SoftErrorBlock(message = state.errorMessage.orEmpty(), onRetry = viewModel::loadVacancies)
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
                SoftLoadingBlock(message = "Memuat daftar lowongan perusahaan…")
            } else if (state.vacancies.isEmpty()) {
                SoftEmptyBlock(
                    title = "Belum ada lowongan",
                    subtitle = "Publikasikan posisi magang baru agar Student dapat melamar.",
                    icon = Icons.Outlined.WorkOutline,
                    actionLabel = "+ Buat Lowongan Pertama",
                    onAction = ::openCreateForm
                )
            } else {
                state.vacancies.forEach { v ->
                    val token = vacancyStatusToken(v.status)
                    SoftCard(modifier = Modifier.fillMaxWidth()) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.Top
                            ) {
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text(v.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = TextPrimary)
                                    Text("${v.location} · ${v.workMode} · Tutup ${formatIsoDate(v.deadline)}", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                                }
                                SoftStatusPill(v.status, token.container, token.content, token.border)
                            }
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                SoftStatusPill(
                                    text = "${v.submittedApplicationsCount} Pelamar",
                                    containerColor = IndigoContainer,
                                    contentColor = OnIndigoContainer
                                )
                                if (v.requiredSkills.isEmpty()) {
                                    SoftStatusPill("Tanpa syarat skill", ApplyTrackStatusColors.Draft.container, ApplyTrackStatusColors.Draft.content)
                                } else {
                                    v.requiredSkills.take(4).forEach { s ->
                                        SoftStatusPill(s.name, ApplyTrackStatusColors.Draft.container, ApplyTrackStatusColors.Draft.content)
                                    }
                                }
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.End
                            ) {
                                IconButton(onClick = { openEditForm(v) }) {
                                    Icon(Icons.Outlined.Edit, contentDescription = "Ubah", tint = IndigoPrimary)
                                }
                                IconButton(onClick = { vacancyToDelete = v }) {
                                    Icon(Icons.Outlined.DeleteOutline, contentDescription = "Hapus / Arsipkan", tint = ErrorRed)
                                }
                            }
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
        }

        // Modal Buat / Ubah Lowongan
        SoftModalOverlay(
            visible = showFormModal,
            title = if (editingVacancy == null) "Buat Lowongan Magang Baru" else "Ubah Lowongan Magang",
            subtitle = "Lengkapi detail posisi & pilih syarat skill katalog (opsional)",
            onDismiss = { showFormModal = false }
        ) {
            if (formError != null) {
                SoftErrorBlock(message = formError.orEmpty())
            }
            SoftFormField(label = "Judul Posisi", value = title, onValueChange = { title = it }, placeholder = "Android Developer Intern")
            SoftMultilineField(label = "Deskripsi Pekerjaan", value = description, onValueChange = { description = it }, placeholder = "Tanggung jawab magang…", minLines = 2)
            SoftMultilineField(label = "Kualifikasi", value = requirements, onValueChange = { requirements = it }, placeholder = "Mahasiswa aktif TI/SI…", minLines = 2)
            SoftFormField(label = "Lokasi", value = location, onValueChange = { location = it }, placeholder = "Yogyakarta / Remote")
            SoftFormField(label = "Deadline (YYYY-MM-DD)", value = deadline, onValueChange = { deadline = it }, placeholder = "2027-02-28")

            Text("Mode Kerja", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold, color = TextPrimary)
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("ONSITE", "HYBRID", "REMOTE").forEach { m ->
                    val chosen = workMode == m
                    Surface(
                        onClick = { workMode = m },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(10.dp),
                        color = if (chosen) IndigoPrimary else SurfaceWhite,
                        border = BorderStroke(1.dp, if (chosen) IndigoPrimary else HairlineBorder)
                    ) {
                        Box(modifier = Modifier.padding(vertical = 8.dp), contentAlignment = Alignment.Center) {
                            Text(m, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = if (chosen) Color.White else TextSecondary)
                        }
                    }
                }
            }

            Text("Status Lowongan", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold, color = TextPrimary)
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("DRAFT", "OPEN", "CLOSED").forEach { st ->
                    val chosen = status == st
                    Surface(
                        onClick = { status = st },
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

            Text("Syarat Skill Katalog (Opsional)", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold, color = TextPrimary)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                state.catalogSkills.forEach { skill ->
                    val selected = skill.id in selectedSkillIds
                    Surface(
                        onClick = {
                            selectedSkillIds = if (selected) selectedSkillIds - skill.id else selectedSkillIds + skill.id
                        },
                        shape = RoundedCornerShape(50),
                        color = if (selected) IndigoPrimary else SurfaceWhite,
                        border = BorderStroke(1.dp, if (selected) IndigoPrimary else HairlineBorder)
                    ) {
                        Text(
                            text = skill.name,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = if (selected) Color.White else TextSecondary,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }
            }

            SoftPrimaryButton(
                text = if (editingVacancy == null) "Simpan Lowongan" else "Perbarui Lowongan",
                loadingText = "Menyimpan…",
                isLoading = state.isMutating,
                onClick = {
                    if (title.isBlank() || description.isBlank() || requirements.isBlank() || location.isBlank() || deadline.isBlank()) {
                        formError = "Seluruh field utama lowongan wajib diisi."
                        return@SoftPrimaryButton
                    }
                    val req = VacancyRequest(
                        title = title.trim(),
                        description = description.trim(),
                        requirements = requirements.trim(),
                        location = location.trim(),
                        workMode = workMode,
                        deadline = deadline.trim(),
                        status = status,
                        skillIds = selectedSkillIds.toList()
                    )
                    val target = editingVacancy
                    if (target == null) {
                        viewModel.createVacancy(req) { showFormModal = false }
                    } else {
                        viewModel.updateVacancy(target.id, req) { showFormModal = false }
                    }
                }
            )
        }

        // Konfirmasi Hapus / Arsip Lowongan (BR-15)
        SoftConfirmDialog(
            visible = vacancyToDelete != null,
            title = "Hapus / Tutup Lowongan?",
            message = "Jika \"${vacancyToDelete?.title.orEmpty()}\" sudah memiliki histori lamaran, sistem akan mengarsipkannya menjadi CLOSED agar histori tetap aman (BR-15).",
            confirmText = "Lanjutkan",
            cancelText = "Batal",
            isDestructive = true,
            onConfirm = {
                vacancyToDelete?.let { viewModel.deleteOrArchiveVacancy(it.id) }
                vacancyToDelete = null
            },
            onDismiss = { vacancyToDelete = null }
        )
    }
}
