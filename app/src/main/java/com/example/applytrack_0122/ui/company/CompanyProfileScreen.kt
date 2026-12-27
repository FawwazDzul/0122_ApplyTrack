package com.example.applytrack_0122.ui.company

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.outlined.Apartment
import androidx.compose.material.icons.outlined.BusinessCenter
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.applytrack_0122.ui.components.SoftCard
import com.example.applytrack_0122.ui.components.SoftErrorBlock
import com.example.applytrack_0122.ui.components.SoftFormField
import com.example.applytrack_0122.ui.components.SoftInfoBanner
import com.example.applytrack_0122.ui.components.SoftLoadingBlock
import com.example.applytrack_0122.ui.components.SoftMultilineField
import com.example.applytrack_0122.ui.components.SoftPrimaryButton
import com.example.applytrack_0122.ui.components.SoftStatusPill
import com.example.applytrack_0122.ui.theme.ApplyTrackSpacing
import com.example.applytrack_0122.ui.theme.ApplyTrackStatusColors
import com.example.applytrack_0122.ui.theme.ErrorRed
import com.example.applytrack_0122.ui.theme.IndigoContainer
import com.example.applytrack_0122.ui.theme.OnIndigoContainer
import com.example.applytrack_0122.ui.theme.TextPrimary
import com.example.applytrack_0122.ui.theme.TextSecondary

@Composable
fun CompanyProfileScreen(
    viewModel: CompanyProfileViewModel,
    onRequestLogout: () -> Unit,
    modifier: Modifier = Modifier
) {
    val state by viewModel.uiState.collectAsState()

    Column(
        modifier = modifier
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
                    text = "Profil Perusahaan",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.ExtraBold,
                    color = TextPrimary
                )
                Text(
                    text = "Lihat & ubah 1 perusahaan hasil provisioning (BR-01)",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
            }
            OutlinedButton(
                onClick = onRequestLogout,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, ErrorRed.copy(alpha = 0.45f))
            ) {
                Icon(Icons.AutoMirrored.Outlined.Logout, contentDescription = null, tint = ErrorRed, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.size(6.dp))
                Text("Keluar", color = ErrorRed, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
            }
        }

        SoftInfoBanner(
            text = "Satu akun Recruiter mengelola tepat satu perusahaan aktif. Perubahan data perusahaan langsung tercermin pada seluruh lowongan.",
            icon = Icons.Outlined.Info
        )

        if (state.errorMessage != null) {
            SoftErrorBlock(message = state.errorMessage.orEmpty(), onRetry = viewModel::loadCompany)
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
            SoftLoadingBlock(message = "Memuat profil perusahaan…")
        } else {
            SoftCard(modifier = Modifier.fillMaxWidth()) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        SoftStatusPill(
                            text = "1 RECRUITER = 1 COMPANY",
                            containerColor = IndigoContainer,
                            contentColor = OnIndigoContainer
                        )
                        SoftStatusPill(
                            text = if (state.company?.isActive == true) "AKTIF" else "NONAKTIF",
                            containerColor = ApplyTrackStatusColors.Accepted.container,
                            contentColor = ApplyTrackStatusColors.Accepted.content
                        )
                    }

                    SoftFormField(
                        label = "Nama Perusahaan",
                        value = state.nameInput,
                        onValueChange = viewModel::onNameChanged,
                        placeholder = "PT Nusantara Digital Karya",
                        leadingIcon = Icons.Outlined.Apartment
                    )
                    SoftFormField(
                        label = "Bidang Industri",
                        value = state.industryInput,
                        onValueChange = viewModel::onIndustryChanged,
                        placeholder = "Teknologi & Software",
                        leadingIcon = Icons.Outlined.BusinessCenter
                    )
                    SoftMultilineField(
                        label = "Deskripsi Perusahaan",
                        value = state.descriptionInput,
                        onValueChange = viewModel::onDescriptionChanged,
                        placeholder = "Profil singkat perusahaan…",
                        minLines = 3
                    )
                    SoftFormField(
                        label = "Alamat Kantor",
                        value = state.addressInput,
                        onValueChange = viewModel::onAddressChanged,
                        placeholder = "Jl. Kaliurang KM 7, Sleman",
                        leadingIcon = Icons.Outlined.LocationOn
                    )
                    SoftFormField(
                        label = "Website Resmi (Opsional)",
                        value = state.websiteInput,
                        onValueChange = viewModel::onWebsiteChanged,
                        placeholder = "https://perusahaan.example.id",
                        leadingIcon = Icons.Outlined.Language
                    )
                    SoftPrimaryButton(
                        text = "Simpan Profil Perusahaan",
                        loadingText = "Menyimpan…",
                        isLoading = state.isSaving,
                        onClick = viewModel::saveCompany
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
    }
}
