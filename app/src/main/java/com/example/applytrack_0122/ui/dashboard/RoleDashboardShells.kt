package com.example.applytrack_0122.ui.dashboard

import androidx.annotation.StringRes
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Apartment
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material.icons.outlined.FolderCopy
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.WorkOutline
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.applytrack_0122.R
import com.example.applytrack_0122.core.di.AppContainer
import com.example.applytrack_0122.core.session.SessionSnapshot
import com.example.applytrack_0122.core.session.UserRole
import com.example.applytrack_0122.data.remote.dto.DashboardDto
import com.example.applytrack_0122.ui.applications.ApplicationsViewModel
import com.example.applytrack_0122.ui.applications.RecruiterApplicantsScreen
import com.example.applytrack_0122.ui.applications.StudentApplicationsScreen
import com.example.applytrack_0122.ui.company.CompanyProfileScreen
import com.example.applytrack_0122.ui.company.CompanyProfileViewModel
import com.example.applytrack_0122.ui.components.SoftAvatarBadge
import com.example.applytrack_0122.ui.components.SoftCard
import com.example.applytrack_0122.ui.components.SoftConfirmDialog
import com.example.applytrack_0122.ui.components.SoftErrorBlock
import com.example.applytrack_0122.ui.components.SoftIconBadge
import com.example.applytrack_0122.ui.components.SoftIconButton
import com.example.applytrack_0122.ui.components.SoftLoadingBlock
import com.example.applytrack_0122.ui.components.SoftStatusPill
import com.example.applytrack_0122.ui.components.applicationStatusLabel
import com.example.applytrack_0122.ui.components.applicationStatusToken
import com.example.applytrack_0122.ui.components.extractInitials
import com.example.applytrack_0122.ui.components.formatIsoDateTime
import com.example.applytrack_0122.ui.documents.DocumentsViewModel
import com.example.applytrack_0122.ui.documents.StudentDocumentsScreen
import com.example.applytrack_0122.ui.interviews.InterviewsViewModel
import com.example.applytrack_0122.ui.interviews.RecruiterInterviewsScreen
import com.example.applytrack_0122.ui.profile.StudentProfileScreen
import com.example.applytrack_0122.ui.profile.StudentProfileViewModel
import com.example.applytrack_0122.ui.theme.ApplyTrackSpacing
import com.example.applytrack_0122.ui.theme.ApplyTrackStatusColors
import com.example.applytrack_0122.ui.theme.HairlineBorder
import com.example.applytrack_0122.ui.theme.HeroIndigoMid
import com.example.applytrack_0122.ui.theme.HeroVioletEnd
import com.example.applytrack_0122.ui.theme.IndigoContainer
import com.example.applytrack_0122.ui.theme.IndigoPrimary
import com.example.applytrack_0122.ui.theme.OnIndigoContainer
import com.example.applytrack_0122.ui.theme.SurfaceWhite
import com.example.applytrack_0122.ui.theme.TextMuted
import com.example.applytrack_0122.ui.theme.TextPrimary
import com.example.applytrack_0122.ui.theme.TextSecondary
import com.example.applytrack_0122.ui.vacancies.RecruiterVacanciesScreen
import com.example.applytrack_0122.ui.vacancies.StudentVacanciesScreen
import com.example.applytrack_0122.ui.vacancies.VacanciesViewModel

private data class RoleNavItem(
    @param:StringRes val labelRes: Int,
    val icon: ImageVector
)

@Composable
fun RoleDashboardShell(
    role: UserRole,
    session: SessionSnapshot?,
    container: AppContainer,
    onConfirmLogout: () -> Unit,
    onOpenVacancyDetail: (Long) -> Unit,
    onOpenStudentApplicationDetail: (Long) -> Unit,
    onOpenRecruiterApplicantDetail: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedTab by rememberSaveable(role) { mutableIntStateOf(0) }
    var showLogoutDialog by rememberSaveable { mutableStateOf(false) }

    val dashboardViewModel: DashboardViewModel = viewModel(
        key = "dashboard_${role.name}",
        factory = DashboardViewModel.factory(container.repository)
    )

    val dashboardState by dashboardViewModel.uiState.collectAsState()

    LaunchedEffect(selectedTab, role) {
        if (selectedTab == 0) {
            dashboardViewModel.loadDashboard()
        }
    }

    val navItems = remember(role) {
        if (role == UserRole.STUDENT) {
            listOf(
                RoleNavItem(R.string.nav_home, Icons.Outlined.Home),
                RoleNavItem(R.string.nav_vacancies, Icons.Outlined.WorkOutline),
                RoleNavItem(R.string.nav_applications, Icons.Outlined.FolderCopy),
                RoleNavItem(R.string.nav_documents, Icons.Outlined.Description),
                RoleNavItem(R.string.nav_profile, Icons.Outlined.Person)
            )
        } else {
            listOf(
                RoleNavItem(R.string.nav_home, Icons.Outlined.Home),
                RoleNavItem(R.string.nav_vacancies, Icons.Outlined.WorkOutline),
                RoleNavItem(R.string.nav_applicants, Icons.Outlined.Groups),
                RoleNavItem(R.string.nav_interviews, Icons.Outlined.CalendarMonth),
                RoleNavItem(R.string.nav_company, Icons.Outlined.Apartment)
            )
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = MaterialTheme.colorScheme.background,
            bottomBar = {
                Column {
                    HorizontalDivider(color = HairlineBorder)
                    NavigationBar(
                        containerColor = SurfaceWhite,
                        tonalElevation = 0.dp
                    ) {
                        navItems.forEachIndexed { index, item ->
                            val label = stringResource(item.labelRes)
                            NavigationBarItem(
                                selected = selectedTab == index,
                                onClick = { selectedTab = index },
                                icon = {
                                    Icon(
                                        imageVector = item.icon,
                                        contentDescription = label,
                                        modifier = Modifier.size(22.dp)
                                    )
                                },
                                label = {
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = if (selectedTab == index) FontWeight.Bold else FontWeight.Medium,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = IndigoPrimary,
                                    selectedTextColor = IndigoPrimary,
                                    indicatorColor = IndigoContainer,
                                    unselectedIconColor = TextMuted,
                                    unselectedTextColor = TextMuted
                                )
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background)
                    .padding(innerPadding)
            ) {
                if (role == UserRole.STUDENT) {
                    when (selectedTab) {
                        0 -> BentoHomeContent(
                            role = UserRole.STUDENT,
                            session = session,
                            uiState = dashboardState,
                            onRefresh = dashboardViewModel::loadDashboard,
                            onSelectTab = { selectedTab = it },
                            onOpenApplication = onOpenStudentApplicationDetail,
                            onRequestLogout = { showLogoutDialog = true }
                        )
                        1 -> {
                            val vacanciesViewModel: VacanciesViewModel = viewModel(
                                key = "vacancies_${role.name}",
                                factory = VacanciesViewModel.factory(container.repository)
                            )
                            StudentVacanciesScreen(
                                viewModel = vacanciesViewModel,
                                onOpenVacancyDetail = onOpenVacancyDetail
                            )
                        }
                        2 -> {
                            val applicationsViewModel: ApplicationsViewModel = viewModel(
                                key = "applications_${role.name}",
                                factory = ApplicationsViewModel.factory(container.repository)
                            )
                            StudentApplicationsScreen(
                                viewModel = applicationsViewModel,
                                onOpenApplicationDetail = onOpenStudentApplicationDetail
                            )
                        }
                        3 -> {
                            val documentsViewModel: DocumentsViewModel = viewModel(
                                key = "documents_${role.name}",
                                factory = DocumentsViewModel.factory(container.repository)
                            )
                            StudentDocumentsScreen(viewModel = documentsViewModel)
                        }
                        4 -> {
                            val profileViewModel: StudentProfileViewModel = viewModel(
                                key = "profile_${role.name}",
                                factory = StudentProfileViewModel.factory(container.repository)
                            )
                            StudentProfileScreen(
                                viewModel = profileViewModel,
                                onRequestLogout = { showLogoutDialog = true }
                            )
                        }
                    }
                } else {
                    when (selectedTab) {
                        0 -> BentoHomeContent(
                            role = UserRole.RECRUITER,
                            session = session,
                            uiState = dashboardState,
                            onRefresh = dashboardViewModel::loadDashboard,
                            onSelectTab = { selectedTab = it },
                            onOpenApplication = onOpenRecruiterApplicantDetail,
                            onRequestLogout = { showLogoutDialog = true }
                        )
                        1 -> {
                            val vacanciesViewModel: VacanciesViewModel = viewModel(
                                key = "vacancies_${role.name}",
                                factory = VacanciesViewModel.factory(container.repository)
                            )
                            RecruiterVacanciesScreen(viewModel = vacanciesViewModel)
                        }
                        2 -> {
                            val applicationsViewModel: ApplicationsViewModel = viewModel(
                                key = "applications_${role.name}",
                                factory = ApplicationsViewModel.factory(container.repository)
                            )
                            RecruiterApplicantsScreen(
                                viewModel = applicationsViewModel,
                                onOpenApplicantDetail = onOpenRecruiterApplicantDetail
                            )
                        }
                        3 -> {
                            val interviewsViewModel: InterviewsViewModel = viewModel(
                                key = "interviews_${role.name}",
                                factory = InterviewsViewModel.factory(container.repository)
                            )
                            RecruiterInterviewsScreen(
                                viewModel = interviewsViewModel,
                                onOpenApplicantDetail = onOpenRecruiterApplicantDetail
                            )
                        }
                        4 -> {
                            val companyViewModel: CompanyProfileViewModel = viewModel(
                                key = "company_${role.name}",
                                factory = CompanyProfileViewModel.factory(container.repository)
                            )
                            CompanyProfileScreen(
                                viewModel = companyViewModel,
                                onRequestLogout = { showLogoutDialog = true }
                            )
                        }
                    }
                }
            }
        }

        SoftConfirmDialog(
            visible = showLogoutDialog,
            title = stringResource(R.string.dialog_logout_title),
            message = stringResource(R.string.dialog_logout_message, role.name),
            confirmText = stringResource(R.string.btn_logout),
            cancelText = stringResource(R.string.btn_cancel),
            isDestructive = true,
            onConfirm = {
                showLogoutDialog = false
                onConfirmLogout()
            },
            onDismiss = { showLogoutDialog = false }
        )
    }
}

@Composable
private fun BentoHomeContent(
    role: UserRole,
    session: SessionSnapshot?,
    uiState: DashboardUiState,
    onRefresh: () -> Unit,
    onSelectTab: (Int) -> Unit,
    onOpenApplication: (Long) -> Unit,
    onRequestLogout: () -> Unit
) {
    val displayName = session?.name?.trim()?.takeIf { it.isNotBlank() } ?: role.name
    val firstName = displayName.substringBefore(" ")
    val roleLabel = if (role == UserRole.STUDENT) "Student" else "Recruiter"
    val dashboard = uiState.dashboard
    val subtitleLine = when {
        role == UserRole.RECRUITER && !dashboard?.company?.name.isNullOrBlank() ->
            dashboard?.company?.name.orEmpty()
        !session?.email.isNullOrBlank() -> "$roleLabel · ${session?.email}"
        else -> roleLabel
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = ApplyTrackSpacing.ScreenHorizontal, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Top Greeting Bar (Avatar + Name + Refresh + Logout)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            SoftAvatarBadge(initials = extractInitials(displayName, roleLabel))
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = stringResource(R.string.dashboard_greeting, firstName),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.ExtraBold,
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitleLine,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            SoftIconButton(
                icon = Icons.Outlined.Refresh,
                contentDescription = "Muat ulang dasbor",
                onClick = onRefresh,
                tint = TextSecondary
            )
            SoftIconButton(
                icon = Icons.AutoMirrored.Outlined.Logout,
                contentDescription = stringResource(R.string.cd_logout),
                onClick = onRequestLogout,
                tint = TextSecondary
            )
        }

        if (uiState.errorMessage != null) {
            SoftErrorBlock(message = uiState.errorMessage, onRetry = onRefresh)
        }

        if (uiState.isLoading && dashboard == null) {
            SoftLoadingBlock(message = "Memuat ringkasan dasbor…")
        }

        val summary = dashboard?.summary

        // Bento Hero Gradient Card
        BentoHeroCard(
            role = role,
            dashboard = dashboard,
            onActionClick = { onSelectTab(2) }
        )

        // Asymmetric 2-Column Bento Stat Cards
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(ApplyTrackSpacing.CardGap)
        ) {
            if (role == UserRole.STUDENT) {
                BentoMetricTile(
                    icon = Icons.Outlined.EditNote,
                    iconBg = ApplyTrackStatusColors.UnderReview.container,
                    iconTint = ApplyTrackStatusColors.UnderReview.content,
                    value = (summary?.draftCount ?: 0).toString(),
                    label = stringResource(R.string.stat_saved_drafts),
                    onClick = { onSelectTab(2) },
                    modifier = Modifier.weight(1f)
                )
                BentoMetricTile(
                    icon = Icons.Outlined.CalendarMonth,
                    iconBg = ApplyTrackStatusColors.Interview.container,
                    iconTint = ApplyTrackStatusColors.Interview.content,
                    value = (summary?.interviewCount ?: 0).toString(),
                    label = stringResource(R.string.stat_interview_schedule),
                    onClick = { onSelectTab(2) },
                    modifier = Modifier.weight(1f)
                )
            } else {
                BentoMetricTile(
                    icon = Icons.Outlined.WorkOutline,
                    iconBg = ApplyTrackStatusColors.VacancyOpen.container,
                    iconTint = ApplyTrackStatusColors.VacancyOpen.content,
                    value = (summary?.openVacanciesCount ?: 0).toString(),
                    label = stringResource(R.string.stat_active_vacancies),
                    onClick = { onSelectTab(1) },
                    modifier = Modifier.weight(1f)
                )
                BentoMetricTile(
                    icon = Icons.Outlined.CalendarMonth,
                    iconBg = ApplyTrackStatusColors.Interview.container,
                    iconTint = ApplyTrackStatusColors.Interview.content,
                    value = (summary?.scheduledInterviewsCount ?: 0).toString(),
                    label = stringResource(R.string.stat_scheduled_interviews),
                    onClick = { onSelectTab(3) },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Nearest Interview Highlight Card
        val nearest = dashboard?.nearestInterview
        SoftCard(
            modifier = Modifier.fillMaxWidth(),
            borderColor = IndigoPrimary.copy(alpha = 0.22f),
            cornerRadius = 20.dp,
            onClick = nearest?.let { iv -> { onOpenApplication(iv.applicationId) } }
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    SoftStatusPill(
                        text = stringResource(R.string.card_nearest_interview),
                        containerColor = ApplyTrackStatusColors.Interview.container,
                        contentColor = ApplyTrackStatusColors.Interview.content
                    )
                    Text(
                        text = nearest?.status ?: stringResource(R.string.badge_scheduled),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = IndigoPrimary
                    )
                }
                if (nearest == null) {
                    Text(
                        text = stringResource(R.string.card_no_interview_yet),
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
                } else {
                    Text(
                        text = if (role == UserRole.STUDENT) {
                            "${nearest.vacancyTitle.orEmpty()} · ${nearest.companyName.orEmpty()}"
                        } else {
                            "${nearest.studentName.orEmpty()} · ${nearest.vacancyTitle.orEmpty()}"
                        },
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                    Text(
                        text = "${formatIsoDateTime(nearest.interviewAt)} · ${nearest.locationOrLink}",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }
            }
        }

        // Recruiter Quick Action Card (+ Buat Lowongan Baru)
        if (role == UserRole.RECRUITER) {
            SoftCard(
                modifier = Modifier.fillMaxWidth(),
                containerColor = IndigoContainer.copy(alpha = 0.55f),
                borderColor = IndigoPrimary.copy(alpha = 0.28f),
                cornerRadius = 20.dp,
                shadowElevation = 0.dp,
                onClick = { onSelectTab(1) }
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    SoftIconBadge(
                        icon = Icons.Outlined.Add,
                        containerColor = IndigoPrimary,
                        iconTint = Color.White,
                        size = 44.dp,
                        cornerRadius = 14.dp
                    )
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.card_create_vacancy_title),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = OnIndigoContainer
                        )
                        Text(
                            text = stringResource(R.string.card_create_vacancy_sub),
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                    Icon(
                        imageVector = Icons.AutoMirrored.Outlined.KeyboardArrowRight,
                        contentDescription = null,
                        tint = IndigoPrimary
                    )
                }
            }
        }

        // Recent Activity / Recent Applicants Section
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = stringResource(
                    if (role == UserRole.STUDENT) R.string.section_recent_updates else R.string.section_recent_applicants
                ),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )
            TextButton(onClick = { onSelectTab(2) }) {
                Text(
                    text = stringResource(R.string.btn_all_short),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = IndigoPrimary
                )
            }
        }

        if (role == UserRole.STUDENT) {
            val histories = dashboard?.recentHistories.orEmpty()
            if (histories.isEmpty()) {
                SoftCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 18.dp) {
                    Text(
                        text = "Belum ada pembaruan status. Mulai jelajahi lowongan magang untuk mengirim lamaran pertamamu.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }
            } else {
                histories.forEach { item ->
                    val token = applicationStatusToken(item.toStatus)
                    SoftCard(
                        modifier = Modifier.fillMaxWidth(),
                        cornerRadius = 16.dp,
                        contentPadding = 14.dp,
                        onClick = { onOpenApplication(item.applicationId) }
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(item.vacancyTitle.orEmpty(), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = TextPrimary)
                                Text("${item.companyName.orEmpty()} · ${formatIsoDateTime(item.changedAt)}", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                            }
                            SoftStatusPill(applicationStatusLabel(item.toStatus), token.container, token.content, token.border)
                        }
                    }
                }
            }
        } else {
            val applicants = dashboard?.recentApplicants.orEmpty()
            if (applicants.isEmpty()) {
                SoftCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 18.dp) {
                    Text(
                        text = "Belum ada pelamar masuk untuk perusahaanmu.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }
            } else {
                applicants.forEach { app ->
                    val token = applicationStatusToken(app.status)
                    SoftCard(
                        modifier = Modifier.fillMaxWidth(),
                        cornerRadius = 16.dp,
                        contentPadding = 14.dp,
                        onClick = { onOpenApplication(app.id) }
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(app.studentName.orEmpty(), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = TextPrimary)
                                Text(app.vacancyTitle.orEmpty(), style = MaterialTheme.typography.labelSmall, color = TextMuted)
                            }
                            SoftStatusPill(applicationStatusLabel(app.status), token.container, token.content, token.border)
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))
    }
}

@Composable
private fun BentoHeroCard(
    role: UserRole,
    dashboard: DashboardDto?,
    onActionClick: () -> Unit
) {
    val summary = dashboard?.summary
    val heroNumber = if (role == UserRole.STUDENT) {
        summary?.activeApplications ?: 0
    } else {
        summary?.needsReviewCount ?: 0
    }
    val metaText = if (role == UserRole.STUDENT) {
        "${summary?.totalApplications ?: 0} total lamaran · ${summary?.acceptedCount ?: 0} diterima · ${summary?.skillsCount ?: 0} skill"
    } else {
        "${summary?.totalApplicants ?: 0} total pelamar · ${summary?.acceptedCount ?: 0} diterima · Draft disembunyikan"
    }
    val progress = if (role == UserRole.STUDENT) {
        val total = (summary?.totalApplications ?: 0).coerceAtLeast(1)
        val progressed = (summary?.activeApplications ?: 0) + (summary?.acceptedCount ?: 0)
        (progressed.toFloat() / total.toFloat()).coerceIn(0.1f, 1f)
    } else {
        0.5f
    }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        shadowElevation = 4.dp
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(
                        colors = listOf(IndigoPrimary, HeroIndigoMid, HeroVioletEnd)
                    )
                )
                .padding(20.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = stringResource(
                                if (role == UserRole.STUDENT) R.string.hero_student_label else R.string.hero_recruiter_label
                            ),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.8.sp,
                            color = Color.White.copy(alpha = 0.88f)
                        )
                        Text(
                            text = heroNumber.toString(),
                            style = MaterialTheme.typography.displaySmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White
                        )
                    }
                    Surface(
                        onClick = onActionClick,
                        shape = RoundedCornerShape(12.dp),
                        color = Color.White.copy(alpha = 0.18f),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.28f))
                    ) {
                        Text(
                            text = stringResource(
                                if (role == UserRole.STUDENT) R.string.btn_see_all else R.string.btn_review
                            ),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp)
                        )
                    }
                }

                Text(
                    text = metaText,
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.90f)
                )

                if (role == UserRole.STUDENT) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(50))
                            .background(Color.White.copy(alpha = 0.24f))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(progress)
                                .height(6.dp)
                                .clip(RoundedCornerShape(50))
                                .background(Color(0xFFFBBF24))
                        )
                    }
                    Text(
                        text = stringResource(R.string.hero_student_stages),
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White.copy(alpha = 0.84f)
                    )
                }
            }
        }
    }
}

@Composable
private fun BentoMetricTile(
    icon: ImageVector,
    iconBg: Color,
    iconTint: Color,
    value: String,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    SoftCard(
        modifier = modifier,
        cornerRadius = 20.dp,
        contentPadding = 16.dp,
        shadowElevation = 2.dp,
        onClick = onClick
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                SoftIconBadge(
                    icon = icon,
                    containerColor = iconBg,
                    iconTint = iconTint
                )
                Icon(
                    imageVector = Icons.AutoMirrored.Outlined.KeyboardArrowRight,
                    contentDescription = null,
                    tint = TextMuted,
                    modifier = Modifier.size(20.dp)
                )
            }
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = value,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = TextPrimary
                )
                Text(
                    text = label,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
