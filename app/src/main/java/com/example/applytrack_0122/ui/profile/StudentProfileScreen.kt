package com.example.applytrack_0122.ui.profile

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
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Phone
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import com.example.applytrack_0122.data.remote.dto.SkillDto
import com.example.applytrack_0122.data.remote.dto.StudentSkillDto
import com.example.applytrack_0122.ui.components.SoftAvatarBadge
import com.example.applytrack_0122.ui.components.SoftCard
import com.example.applytrack_0122.ui.components.SoftConfirmDialog
import com.example.applytrack_0122.ui.components.SoftEmptyBlock
import com.example.applytrack_0122.ui.components.SoftErrorBlock
import com.example.applytrack_0122.ui.components.SoftFormField
import com.example.applytrack_0122.ui.components.SoftInfoBanner
import com.example.applytrack_0122.ui.components.SoftLoadingBlock
import com.example.applytrack_0122.ui.components.SoftModalOverlay
import com.example.applytrack_0122.ui.components.SoftMultilineField
import com.example.applytrack_0122.ui.components.SoftPrimaryButton
import com.example.applytrack_0122.ui.components.SoftSearchBar
import com.example.applytrack_0122.ui.components.SoftStatusPill
import com.example.applytrack_0122.ui.components.extractInitials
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

private val SKILL_LEVELS = listOf("BEGINNER", "INTERMEDIATE", "ADVANCED")

@Composable
fun StudentProfileScreen(
    viewModel: StudentProfileViewModel,
    onRequestLogout: () -> Unit,
    modifier: Modifier = Modifier
) {
    val state by viewModel.uiState.collectAsState()
    var showAddSkillModal by remember { mutableStateOf(false) }
    var selectedCatalogSkill by remember { mutableStateOf<SkillDto?>(null) }
    var selectedLevel by remember { mutableStateOf("INTERMEDIATE") }
    var editingSkill by remember { mutableStateOf<StudentSkillDto?>(null) }
    var skillToDelete by remember { mutableStateOf<StudentSkillDto?>(null) }

    Box(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = ApplyTrackSpacing.ScreenHorizontal, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = "Profil & Skill Saya",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = TextPrimary
                    )
                    Text(
                        text = "Kelola biodata dan katalog skill (CRUDS #1)",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }
                OutlinedButton(
                    onClick = onRequestLogout,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, ErrorRed.copy(alpha = 0.45f))
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Outlined.Logout,
                        contentDescription = null,
                        tint = ErrorRed,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.size(6.dp))
                    Text("Keluar", color = ErrorRed, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                }
            }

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
                SoftLoadingBlock(message = "Memuat profil & daftar skill…")
            } else {
                // Biodata Card (UC-S02)
                SoftCard(modifier = Modifier.fillMaxWidth()) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            SoftAvatarBadge(initials = extractInitials(state.nameInput, "ST"))
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = state.profile?.email.orEmpty(),
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = TextPrimary
                                )
                                SoftStatusPill(
                                    text = "STUDENT",
                                    containerColor = IndigoContainer,
                                    contentColor = OnIndigoContainer
                                )
                            }
                        }

                        SoftFormField(
                            label = "Nama Lengkap",
                            value = state.nameInput,
                            onValueChange = viewModel::onNameChanged,
                            placeholder = "Nama mahasiswa",
                            leadingIcon = Icons.Outlined.Person
                        )
                        SoftFormField(
                            label = "Nomor Telepon",
                            value = state.phoneInput,
                            onValueChange = viewModel::onPhoneChanged,
                            placeholder = "0812xxxxxxxx",
                            leadingIcon = Icons.Outlined.Phone
                        )
                        SoftMultilineField(
                            label = "Bio & Minat Magang",
                            value = state.bioInput,
                            onValueChange = viewModel::onBioChanged,
                            placeholder = "Ceritakan fokus studi dan minat magangmu…",
                            minLines = 2,
                            maxLines = 4
                        )
                        SoftPrimaryButton(
                            text = "Simpan Perubahan Profil",
                            loadingText = "Menyimpan…",
                            isLoading = state.isSavingProfile,
                            onClick = viewModel::saveProfile
                        )
                    }
                }

                // CRUDS #1: Student Skills Section (UC-S03)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Keterampilan Saya (${state.mySkills.size})",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                        Text(
                            text = "Dipakai untuk pencocokan skill non-AI",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                    Button(
                        onClick = {
                            selectedCatalogSkill = null
                            selectedLevel = "INTERMEDIATE"
                            showAddSkillModal = true
                        },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = IndigoPrimary)
                    ) {
                        Icon(Icons.Outlined.Add, contentDescription = null, modifier = Modifier.size(16.dp), tint = Color.White)
                        Spacer(modifier = Modifier.size(4.dp))
                        Text("Tambah", color = Color.White, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                    }
                }

                SoftSearchBar(
                    value = state.mySkillSearch,
                    onValueChange = viewModel::onMySkillSearchChanged,
                    placeholder = "Cari skill milikmu (mis. Kotlin, Mobile)…"
                )

                if (state.mySkills.isEmpty()) {
                    SoftEmptyBlock(
                        title = "Belum ada skill terdaftar",
                        subtitle = "Tambahkan skill dari katalog baku agar kecocokan lowongan bisa dihitung.",
                        icon = Icons.Outlined.AutoAwesome,
                        actionLabel = "+ Tambah Skill Katalog",
                        onAction = { showAddSkillModal = true }
                    )
                } else {
                    state.mySkills.forEach { skill ->
                        SoftCard(
                            modifier = Modifier.fillMaxWidth(),
                            cornerRadius = 16.dp,
                            contentPadding = 14.dp
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = skill.name,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = TextPrimary
                                    )
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        SoftStatusPill(
                                            text = skill.category,
                                            containerColor = ApplyTrackStatusColors.Draft.container,
                                            contentColor = ApplyTrackStatusColors.Draft.content
                                        )
                                        SoftStatusPill(
                                            text = skill.proficiencyLevel,
                                            containerColor = IndigoContainer,
                                            contentColor = OnIndigoContainer
                                        )
                                    }
                                }
                                Row {
                                    IconButton(
                                        onClick = {
                                            editingSkill = skill
                                            selectedLevel = skill.proficiencyLevel
                                        }
                                    ) {
                                        Icon(Icons.Outlined.Edit, contentDescription = "Ubah level", tint = IndigoPrimary, modifier = Modifier.size(20.dp))
                                    }
                                    IconButton(onClick = { skillToDelete = skill }) {
                                        Icon(Icons.Outlined.DeleteOutline, contentDescription = "Hapus skill", tint = ErrorRed, modifier = Modifier.size(20.dp))
                                    }
                                }
                            }
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
        }

        // Modal Tambah Skill dari Katalog (Create + Search Katalog)
        SoftModalOverlay(
            visible = showAddSkillModal,
            title = "Tambah Skill dari Katalog",
            subtitle = "Pilih keterampilan baku dan tingkat penguasaanmu",
            onDismiss = { showAddSkillModal = false }
        ) {
            SoftSearchBar(
                value = state.catalogSearch,
                onValueChange = viewModel::onCatalogSearchChanged,
                placeholder = "Cari katalog skill (Kotlin, Laravel, Figma…)"
            )
            val ownedIds = state.mySkills.map { it.id }.toSet()
            val available = state.catalogSkills.filter { it.id !in ownedIds }

            if (available.isEmpty()) {
                Text(
                    text = "Tidak ada skill katalog baru yang cocok dengan pencarian.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextMuted
                )
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    available.take(12).forEach { item ->
                        val isSelected = selectedCatalogSkill?.id == item.id
                        Surface(
                            onClick = { selectedCatalogSkill = item },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            color = if (isSelected) IndigoContainer else SurfaceWhite,
                            border = BorderStroke(1.dp, if (isSelected) IndigoPrimary else HairlineBorder)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = item.name,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    color = if (isSelected) OnIndigoContainer else TextPrimary
                                )
                                Text(
                                    text = item.category,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextMuted
                                )
                            }
                        }
                    }
                }
            }

            Text(
                text = "Tingkat Penguasaan (Proficiency Level)",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
                color = TextPrimary
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SKILL_LEVELS.forEach { lvl ->
                    val chosen = selectedLevel == lvl
                    Surface(
                        onClick = { selectedLevel = lvl },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        color = if (chosen) IndigoPrimary else SurfaceWhite,
                        border = BorderStroke(1.dp, if (chosen) IndigoPrimary else HairlineBorder)
                    ) {
                        Box(
                            modifier = Modifier.padding(vertical = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = lvl.lowercase().replaceFirstChar { it.uppercase() },
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = if (chosen) Color.White else TextSecondary
                            )
                        }
                    }
                }
            }

            SoftPrimaryButton(
                text = "Tambahkan Skill",
                loadingText = "Menambahkan…",
                isLoading = state.isMutatingSkill,
                enabled = selectedCatalogSkill != null,
                onClick = {
                    selectedCatalogSkill?.let { chosen ->
                        viewModel.addSkill(chosen.id, selectedLevel)
                        showAddSkillModal = false
                    }
                }
            )
        }

        // Modal Ubah Level Skill (Update)
        SoftModalOverlay(
            visible = editingSkill != null,
            title = "Ubah Tingkat Penguasaan",
            subtitle = editingSkill?.name,
            onDismiss = { editingSkill = null }
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SKILL_LEVELS.forEach { lvl ->
                    val chosen = selectedLevel == lvl
                    Surface(
                        onClick = { selectedLevel = lvl },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        color = if (chosen) IndigoPrimary else SurfaceWhite,
                        border = BorderStroke(1.dp, if (chosen) IndigoPrimary else HairlineBorder)
                    ) {
                        Box(
                            modifier = Modifier.padding(vertical = 12.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = lvl.lowercase().replaceFirstChar { it.uppercase() },
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = if (chosen) Color.White else TextSecondary
                            )
                        }
                    }
                }
            }
            SoftPrimaryButton(
                text = "Simpan Level",
                loadingText = "Menyimpan…",
                isLoading = state.isMutatingSkill,
                onClick = {
                    editingSkill?.let { skill ->
                        viewModel.updateSkillLevel(skill.id, selectedLevel)
                        editingSkill = null
                    }
                }
            )
        }

        // Konfirmasi Hapus Skill (Delete)
        SoftConfirmDialog(
            visible = skillToDelete != null,
            title = "Hapus Skill?",
            message = "Hapus \"${skillToDelete?.name.orEmpty()}\" dari profil skill milikmu? Katalog master tidak akan berubah.",
            confirmText = "Hapus",
            cancelText = "Batal",
            isDestructive = true,
            onConfirm = {
                skillToDelete?.let { viewModel.deleteSkill(it.id) }
                skillToDelete = null
            },
            onDismiss = { skillToDelete = null }
        )
    }
}
