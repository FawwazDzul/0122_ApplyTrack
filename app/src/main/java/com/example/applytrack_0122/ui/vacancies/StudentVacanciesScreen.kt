package com.example.applytrack_0122.ui.vacancies

import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Apartment
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.WorkOutline
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.applytrack_0122.data.remote.dto.VacancyDto
import com.example.applytrack_0122.ui.components.SoftCard
import com.example.applytrack_0122.ui.components.SoftEmptyBlock
import com.example.applytrack_0122.ui.components.SoftErrorBlock
import com.example.applytrack_0122.ui.components.SoftFilterChipRow
import com.example.applytrack_0122.ui.components.SoftLoadingBlock
import com.example.applytrack_0122.ui.components.SoftSearchBar
import com.example.applytrack_0122.ui.components.SoftStatusPill
import com.example.applytrack_0122.ui.components.applicationStatusLabel
import com.example.applytrack_0122.ui.components.applicationStatusToken
import com.example.applytrack_0122.ui.components.formatIsoDate
import com.example.applytrack_0122.ui.theme.ApplyTrackSpacing
import com.example.applytrack_0122.ui.theme.ApplyTrackStatusColors
import com.example.applytrack_0122.ui.theme.IndigoContainer
import com.example.applytrack_0122.ui.theme.OnIndigoContainer
import com.example.applytrack_0122.ui.theme.TextMuted
import com.example.applytrack_0122.ui.theme.TextPrimary
import com.example.applytrack_0122.ui.theme.TextSecondary

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun StudentVacanciesScreen(
    viewModel: VacanciesViewModel,
    onOpenVacancyDetail: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val state by viewModel.uiState.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.loadVacancies()
    }

    val workModeFilters = listOf(
        "" to "Semua",
        "REMOTE" to "Remote",
        "HYBRID" to "Hybrid",
        "ONSITE" to "Onsite"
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
                text = "Jelajahi Lowongan Magang",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.ExtraBold,
                color = TextPrimary
            )
            Text(
                text = "Lowongan OPEN aktif lengkap dengan kecocokan skill non-AI",
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary
            )
        }

        SoftSearchBar(
            value = state.searchQuery,
            onValueChange = viewModel::onSearchChanged,
            placeholder = "Cari posisi, perusahaan, atau lokasi…"
        )

        SoftFilterChipRow(
            options = workModeFilters,
            selectedKey = state.selectedWorkMode,
            onSelected = viewModel::onWorkModeChanged
        )

        if (state.errorMessage != null) {
            SoftErrorBlock(message = state.errorMessage.orEmpty(), onRetry = viewModel::loadVacancies)
        }

        if (state.isLoading) {
            SoftLoadingBlock(message = "Memuat lowongan magang aktif…")
        } else if (state.vacancies.isEmpty()) {
            SoftEmptyBlock(
                title = "Belum ada lowongan cocok",
                subtitle = "Coba ubah kata kunci pencarian atau filter mode kerja.",
                icon = Icons.Outlined.WorkOutline
            )
        } else {
            state.vacancies.forEach { vacancy ->
                StudentVacancyCard(
                    vacancy = vacancy,
                    onClick = { onOpenVacancyDetail(vacancy.id) }
                )
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun StudentVacancyCard(
    vacancy: VacancyDto,
    onClick: () -> Unit
) {
    SoftCard(
        modifier = Modifier.fillMaxWidth(),
        onClick = onClick
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Text(
                        text = vacancy.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Outlined.Apartment, contentDescription = null, tint = TextMuted, modifier = Modifier.size(14.dp))
                        Text(
                            text = vacancy.company?.name ?: "Perusahaan Mitra",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                }
                Spacer(modifier = Modifier.size(8.dp))
                val matching = vacancy.skillMatching
                if (matching != null) {
                    if (matching.isCalculable && matching.matchPercentage != null) {
                        val token = when {
                            matching.matchPercentage >= 70 -> ApplyTrackStatusColors.Accepted
                            matching.matchPercentage >= 40 -> ApplyTrackStatusColors.UnderReview
                            else -> ApplyTrackStatusColors.Draft
                        }
                        SoftStatusPill(
                            text = "${matching.matchPercentage}% Cocok",
                            containerColor = token.container,
                            contentColor = token.content,
                            borderColor = token.border
                        )
                    } else {
                        SoftStatusPill(
                            text = "Belum dihitung",
                            containerColor = ApplyTrackStatusColors.Draft.container,
                            contentColor = ApplyTrackStatusColors.Draft.content
                        )
                    }
                }
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Outlined.LocationOn, contentDescription = null, tint = TextMuted, modifier = Modifier.size(14.dp))
                    Text(vacancy.location, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Outlined.CalendarToday, contentDescription = null, tint = TextMuted, modifier = Modifier.size(14.dp))
                    Text("Tutup: ${formatIsoDate(vacancy.deadline)}", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                }
            }

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                SoftStatusPill(
                    text = vacancy.workMode,
                    containerColor = IndigoContainer,
                    contentColor = OnIndigoContainer
                )
                vacancy.existingApplication?.let { app ->
                    val token = applicationStatusToken(app.status)
                    SoftStatusPill(
                        text = "Lamaran: ${applicationStatusLabel(app.status)}",
                        containerColor = token.container,
                        contentColor = token.content,
                        borderColor = token.border
                    )
                }
                vacancy.requiredSkills.take(3).forEach { skill ->
                    SoftStatusPill(
                        text = skill.name,
                        containerColor = ApplyTrackStatusColors.Draft.container,
                        contentColor = ApplyTrackStatusColors.Draft.content
                    )
                }
                if (vacancy.requiredSkills.size > 3) {
                    SoftStatusPill(
                        text = "+${vacancy.requiredSkills.size - 3}",
                        containerColor = ApplyTrackStatusColors.Draft.container,
                        contentColor = ApplyTrackStatusColors.Draft.content
                    )
                }
            }
        }
    }
}
