package com.example.applytrack_0122.ui.dashboard

import androidx.annotation.StringRes
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.outlined.AccessibilityNew
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Apartment
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material.icons.outlined.FolderCopy
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.MoreVert
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.WorkOutline
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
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
import com.example.applytrack_0122.ui.theme.ApplyTrackMotion
import com.example.applytrack_0122.ui.theme.ApplyTrackSpacing
import com.example.applytrack_0122.ui.theme.ApplyTrackStatusColors
import com.example.applytrack_0122.ui.theme.BrandContainer
import com.example.applytrack_0122.ui.theme.BrandCoral
import com.example.applytrack_0122.ui.theme.BrandCoralSoft
import com.example.applytrack_0122.ui.theme.BrandPrimary
import com.example.applytrack_0122.ui.theme.ErrorRed
import com.example.applytrack_0122.ui.theme.HairlineBorder
import com.example.applytrack_0122.ui.theme.HeroForestEnd
import com.example.applytrack_0122.ui.theme.HeroForestMid
import com.example.applytrack_0122.ui.theme.HeroForestStart
import com.example.applytrack_0122.ui.theme.LocalReducedMotion
import com.example.applytrack_0122.ui.theme.OnBrandContainer
import com.example.applytrack_0122.ui.theme.OnBrandCoralSoft
import com.example.applytrack_0122.ui.theme.RollingCounterText
import com.example.applytrack_0122.ui.theme.SurfaceWhite
import com.example.applytrack_0122.ui.theme.TextMuted
import com.example.applytrack_0122.ui.theme.TextPrimary
import com.example.applytrack_0122.ui.theme.TextSecondary
import com.example.applytrack_0122.ui.theme.applyTrackPressScale
import com.example.applytrack_0122.ui.theme.staggeredEntrance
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
    isReducedMotion: Boolean,
    onToggleReducedMotion: (Boolean) -> Unit,
    onConfirmLogout: () -> Unit,
    onOpenVacancyDetail: (Long) -> Unit,
    onOpenStudentApplicationDetail: (Long) -> Unit,
    onOpenRecruiterApplicantDetail: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedTab by rememberSaveable(role) { mutableIntStateOf(0) }
    var showLogoutDialog by rememberSaveable { mutableStateOf(false) }
    var showOriginMenu by remember { mutableStateOf(false) }

    val dashboardViewModel: DashboardViewModel = viewModel(
        key = "dashboard_${role.name}",
        factory = DashboardViewModel.factory(container.repository)
    )

    val dashboardState by dashboardViewModel.uiState.collectAsState()
    val reducedMotion = LocalReducedMotion.current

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

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Main Tab Content with clean safe-area clearance above the Floating Capsule Nav Bar
        Box(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(bottom = 86.dp)
        ) {
            AnimatedContent(
                targetState = selectedTab,
                transitionSpec = {
                    if (reducedMotion) {
                        fadeIn(tween(90)) togetherWith fadeOut(tween(80))
                    } else {
                        (fadeIn(tween(ApplyTrackMotion.ENTER_MS, easing = ApplyTrackMotion.EaseOutDecel)) +
                            slideInVertically(tween(ApplyTrackMotion.ENTER_MS, easing = ApplyTrackMotion.EaseOutDecel)) { 14 }) togetherWith
                            fadeOut(tween(ApplyTrackMotion.EXIT_MS, easing = ApplyTrackMotion.EaseInAccel))
                    }
                },
                label = "tab_content_transition"
            ) { currentTab ->
                if (role == UserRole.STUDENT) {
                    when (currentTab) {
                        0 -> BentoHomeContent(
                            role = UserRole.STUDENT,
                            session = session,
                            uiState = dashboardState,
                            onSelectTab = { selectedTab = it },
                            onOpenApplication = onOpenStudentApplicationDetail,
                            onOpenOriginMenu = { showOriginMenu = !showOriginMenu },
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
                    when (currentTab) {
                        0 -> BentoHomeContent(
                            role = UserRole.RECRUITER,
                            session = session,
                            uiState = dashboardState,
                            onSelectTab = { selectedTab = it },
                            onOpenApplication = onOpenRecruiterApplicantDetail,
                            onOpenOriginMenu = { showOriginMenu = !showOriginMenu },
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

        // Floating Capsule Bottom Navigation Bar ("Menu Bar Mengambang")
        ApplyTrackFloatingNavBar(
            items = navItems,
            selectedIndex = selectedTab,
            onSelect = { index ->
                showOriginMenu = false
                selectedTab = index
            },
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(horizontal = 14.dp, vertical = 12.dp)
        )

        // Origin-Anchored Quick Menu Popover (opens from top-right tapped button — Reel #2 Rule 05 & Reel #3 Rule 08)
        if (showOriginMenu) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = { showOriginMenu = false }
                    )
            )
        }
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .statusBarsPadding()
                .padding(top = 68.dp, end = ApplyTrackSpacing.ScreenHorizontal)
        ) {
            AnimatedVisibility(
                visible = showOriginMenu,
                enter = if (reducedMotion) {
                    fadeIn(tween(90))
                } else {
                    fadeIn(tween(ApplyTrackMotion.ENTER_MS, easing = ApplyTrackMotion.EaseOutDecel)) +
                        scaleIn(
                            initialScale = 0.78f,
                            transformOrigin = TransformOrigin(1f, 0f),
                            animationSpec = ApplyTrackMotion.snappySpring()
                        )
                },
                exit = if (reducedMotion) {
                    fadeOut(tween(80))
                } else {
                    fadeOut(tween(ApplyTrackMotion.EXIT_MS, easing = ApplyTrackMotion.EaseInAccel)) +
                        scaleOut(
                            targetScale = 0.85f,
                            transformOrigin = TransformOrigin(1f, 0f),
                            animationSpec = tween(ApplyTrackMotion.EXIT_MS)
                        )
                }
            ) {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = SurfaceWhite,
                    border = BorderStroke(1.dp, HairlineBorder),
                    shadowElevation = 12.dp,
                    modifier = Modifier.width(248.dp)
                ) {
                    Column(modifier = Modifier.padding(vertical = 8.dp)) {
                        Text(
                            text = "AKSI CEPAT",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.8.sp,
                            color = BrandCoral,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    showOriginMenu = false
                                    dashboardViewModel.loadDashboard()
                                }
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Outlined.Refresh, contentDescription = null, tint = BrandPrimary, modifier = Modifier.size(20.dp))
                            Text("Muat Ulang Dasbor", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold, color = TextPrimary)
                        }
                        HorizontalDivider(color = HairlineBorder, modifier = Modifier.padding(horizontal = 14.dp))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onToggleReducedMotion(!isReducedMotion) }
                                .padding(horizontal = 16.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Outlined.AccessibilityNew, contentDescription = null, tint = BrandPrimary, modifier = Modifier.size(20.dp))
                                Column {
                                    Text("Hemat Gerak", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold, color = TextPrimary)
                                    Text("Reduced motion", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                                }
                            }
                            Switch(
                                checked = isReducedMotion,
                                onCheckedChange = onToggleReducedMotion,
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = Color.White,
                                    checkedTrackColor = BrandPrimary
                                )
                            )
                        }
                        HorizontalDivider(color = HairlineBorder, modifier = Modifier.padding(horizontal = 14.dp))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    showOriginMenu = false
                                    showLogoutDialog = true
                                }
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.AutoMirrored.Outlined.Logout, contentDescription = null, tint = ErrorRed, modifier = Modifier.size(20.dp))
                            Text("Keluar Sesi", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold, color = ErrorRed)
                        }
                    }
                }
            }
        }

        // In-Window Logout Confirmation Dialog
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

/**
 * Floating Capsule Bottom Navigation Bar ("Menu Bar Mengambang").
 * Detached pill dock with elevated shadow, spring press scale, haptic feedback,
 * and unmistakable ApplyTrack Deep Forest Pine + Signal Terracotta active identity.
 */
@Composable
private fun ApplyTrackFloatingNavBar(
    items: List<RoleNavItem>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(28.dp),
        color = SurfaceWhite.copy(alpha = 0.98f),
        border = BorderStroke(1.dp, HairlineBorder),
        shadowElevation = 12.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            items.forEachIndexed { index, item ->
                val isSelected = selectedIndex == index
                val label = stringResource(item.labelRes)
                val interactionSource = remember { MutableInteractionSource() }

                val pillColor by animateColorAsState(
                    targetValue = if (isSelected) BrandPrimary else Color.Transparent,
                    animationSpec = tween(ApplyTrackMotion.ENTER_MS, easing = ApplyTrackMotion.EaseOutDecel),
                    label = "nav_pill_color"
                )
                val iconTint by animateColorAsState(
                    targetValue = if (isSelected) Color.White else TextMuted,
                    animationSpec = tween(ApplyTrackMotion.ENTER_MS, easing = ApplyTrackMotion.EaseOutDecel),
                    label = "nav_icon_tint"
                )
                val labelColor by animateColorAsState(
                    targetValue = if (isSelected) BrandPrimary else TextMuted,
                    animationSpec = tween(ApplyTrackMotion.ENTER_MS, easing = ApplyTrackMotion.EaseOutDecel),
                    label = "nav_label_color"
                )

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(20.dp))
                        .applyTrackPressScale(interactionSource, scaleDown = 0.92f)
                        .semantics {
                            selected = isSelected
                            contentDescription = label
                        }
                        .clickable(
                            interactionSource = interactionSource,
                            indication = null,
                            role = Role.Tab,
                            onClick = {
                                if (!isSelected) {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onSelect(index)
                                }
                            }
                        )
                        .padding(vertical = 4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(16.dp))
                            .background(pillColor)
                            .padding(horizontal = 14.dp, vertical = 5.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = item.icon,
                            contentDescription = null,
                            tint = iconTint,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                        fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.Medium,
                        color = labelColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
private fun BentoHomeContent(
    role: UserRole,
    session: SessionSnapshot?,
    uiState: DashboardUiState,
    onSelectTab: (Int) -> Unit,
    onOpenApplication: (Long) -> Unit,
    onOpenOriginMenu: () -> Unit,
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
        // Top Greeting Bar (Avatar + Editorial Greeting + Logout + Origin-Anchored Menu)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .staggeredEntrance(0, role),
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
                icon = Icons.AutoMirrored.Outlined.Logout,
                contentDescription = stringResource(R.string.cd_logout),
                onClick = onRequestLogout,
                tint = TextSecondary
            )
            SoftIconButton(
                icon = Icons.Outlined.MoreVert,
                contentDescription = "Menu cepat",
                onClick = onOpenOriginMenu,
                tint = BrandPrimary
            )
        }

        if (uiState.errorMessage != null) {
            SoftErrorBlock(message = uiState.errorMessage, onRetry = onOpenOriginMenu)
        }

        if (uiState.isLoading && dashboard == null) {
            SoftLoadingBlock(message = "Memuat ringkasan dasbor…")
        }

        val summary = dashboard?.summary

        // Signature ApplyTrack Deep Forest Bento Hero Card (Zero AI Purple!)
        BentoHeroCard(
            role = role,
            dashboard = dashboard,
            onActionClick = { onSelectTab(2) },
            modifier = Modifier.staggeredEntrance(1, role)
        )

        // Asymmetric 2-Column Bento Stat Cards with Rolling Tabular Numbers
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .staggeredEntrance(2, role),
            horizontalArrangement = Arrangement.spacedBy(ApplyTrackSpacing.CardGap)
        ) {
            if (role == UserRole.STUDENT) {
                BentoMetricTile(
                    icon = Icons.Outlined.EditNote,
                    iconBg = ApplyTrackStatusColors.UnderReview.container,
                    iconTint = ApplyTrackStatusColors.UnderReview.content,
                    value = summary?.draftCount ?: 0,
                    label = stringResource(R.string.stat_saved_drafts),
                    onClick = { onSelectTab(2) },
                    modifier = Modifier.weight(1f)
                )
                BentoMetricTile(
                    icon = Icons.Outlined.CalendarMonth,
                    iconBg = BrandCoralSoft,
                    iconTint = OnBrandCoralSoft,
                    value = summary?.interviewCount ?: 0,
                    label = stringResource(R.string.stat_interview_schedule),
                    onClick = { onSelectTab(2) },
                    modifier = Modifier.weight(1f)
                )
            } else {
                BentoMetricTile(
                    icon = Icons.Outlined.WorkOutline,
                    iconBg = BrandContainer,
                    iconTint = OnBrandContainer,
                    value = summary?.openVacanciesCount ?: 0,
                    label = stringResource(R.string.stat_active_vacancies),
                    onClick = { onSelectTab(1) },
                    modifier = Modifier.weight(1f)
                )
                BentoMetricTile(
                    icon = Icons.Outlined.CalendarMonth,
                    iconBg = BrandCoralSoft,
                    iconTint = OnBrandCoralSoft,
                    value = summary?.scheduledInterviewsCount ?: 0,
                    label = stringResource(R.string.stat_scheduled_interviews),
                    onClick = { onSelectTab(3) },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Nearest Interview Highlight Card (Signal Terracotta editorial border accent)
        val nearest = dashboard?.nearestInterview
        SoftCard(
            modifier = Modifier
                .fillMaxWidth()
                .staggeredEntrance(3, role),
            borderColor = BrandCoral.copy(alpha = 0.28f),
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
                        containerColor = BrandCoralSoft,
                        contentColor = OnBrandCoralSoft
                    )
                    Text(
                        text = nearest?.status ?: stringResource(R.string.badge_scheduled),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = BrandPrimary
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
                modifier = Modifier
                    .fillMaxWidth()
                    .staggeredEntrance(4, role),
                containerColor = BrandContainer.copy(alpha = 0.65f),
                borderColor = BrandPrimary.copy(alpha = 0.28f),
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
                        containerColor = BrandPrimary,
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
                            color = OnBrandContainer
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
                        tint = BrandPrimary
                    )
                }
            }
        }

        // Recent Activity / Recent Applicants Section
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 4.dp)
                .staggeredEntrance(5, role),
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
                    fontWeight = FontWeight.Bold,
                    color = BrandPrimary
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
                histories.forEachIndexed { idx, item ->
                    val token = applicationStatusToken(item.toStatus)
                    SoftCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .staggeredEntrance(idx + 5, histories.size),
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
                applicants.forEachIndexed { idx, app ->
                    val token = applicationStatusToken(app.status)
                    SoftCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .staggeredEntrance(idx + 5, applicants.size),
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

        Spacer(modifier = Modifier.height(10.dp))
    }
}

@Composable
private fun BentoHeroCard(
    role: UserRole,
    dashboard: DashboardDto?,
    onActionClick: () -> Unit,
    modifier: Modifier = Modifier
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
    val rawProgress = if (role == UserRole.STUDENT) {
        val total = (summary?.totalApplications ?: 0).coerceAtLeast(1)
        val progressed = (summary?.activeApplications ?: 0) + (summary?.acceptedCount ?: 0)
        (progressed.toFloat() / total.toFloat()).coerceIn(0.12f, 1f)
    } else {
        val total = (summary?.totalApplicants ?: 0).coerceAtLeast(1)
        val reviewed = (summary?.totalApplicants ?: 0) - (summary?.needsReviewCount ?: 0)
        (reviewed.toFloat() / total.toFloat()).coerceIn(0.18f, 1f)
    }
    val reducedMotion = LocalReducedMotion.current
    val animatedProgress by animateFloatAsState(
        targetValue = rawProgress,
        animationSpec = if (reducedMotion) tween(100) else ApplyTrackMotion.bouncySpring(),
        label = "hero_progress"
    )
    val ctaInteraction = remember { MutableInteractionSource() }

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        shadowElevation = 6.dp
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(
                        colors = listOf(HeroForestStart, HeroForestMid, HeroForestEnd)
                    )
                )
                .padding(20.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .clip(CircleShape)
                                    .background(BrandCoral)
                            )
                            Text(
                                text = stringResource(
                                    if (role == UserRole.STUDENT) R.string.hero_student_label else R.string.hero_recruiter_label
                                ),
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.9.sp,
                                color = Color.White.copy(alpha = 0.88f)
                            )
                        }
                        RollingCounterText(
                            count = heroNumber,
                            style = MaterialTheme.typography.displaySmall,
                            color = Color.White
                        )
                    }
                    Surface(
                        onClick = onActionClick,
                        interactionSource = ctaInteraction,
                        modifier = Modifier.applyTrackPressScale(ctaInteraction, scaleDown = 0.94f),
                        shape = RoundedCornerShape(14.dp),
                        color = BrandCoral,
                        shadowElevation = 2.dp
                    ) {
                        Text(
                            text = stringResource(
                                if (role == UserRole.STUDENT) R.string.btn_see_all else R.string.btn_review
                            ),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                        )
                    }
                }

                Text(
                    text = metaText,
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.90f)
                )

                // Editorial Progress Track with Signal Terracotta / Warm Amber Fill
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(50))
                        .background(Color.White.copy(alpha = 0.20f))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(animatedProgress)
                            .height(6.dp)
                            .clip(RoundedCornerShape(50))
                            .background(BrandCoral)
                    )
                }
                Text(
                    text = if (role == UserRole.STUDENT) {
                        stringResource(R.string.hero_student_stages)
                    } else {
                        "Submitted · Review · Interview · Decision"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White.copy(alpha = 0.80f)
                )
            }
        }
    }
}

@Composable
private fun BentoMetricTile(
    icon: ImageVector,
    iconBg: Color,
    iconTint: Color,
    value: Int,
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
                RollingCounterText(
                    count = value,
                    style = MaterialTheme.typography.headlineSmall,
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
