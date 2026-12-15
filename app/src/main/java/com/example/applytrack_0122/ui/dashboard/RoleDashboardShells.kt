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
import androidx.compose.material.icons.outlined.WorkOutline
import androidx.compose.material3.AlertDialog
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
import com.example.applytrack_0122.R
import com.example.applytrack_0122.core.session.SessionSnapshot
import com.example.applytrack_0122.core.session.UserRole
import com.example.applytrack_0122.ui.components.SoftAvatarBadge
import com.example.applytrack_0122.ui.components.SoftCard
import com.example.applytrack_0122.ui.components.SoftIconBadge
import com.example.applytrack_0122.ui.components.SoftIconButton
import com.example.applytrack_0122.ui.components.SoftStatusPill
import com.example.applytrack_0122.ui.components.extractInitials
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

private data class RoleNavItem(
    @param:StringRes val labelRes: Int,
    val icon: ImageVector
)

@Composable
fun RoleDashboardShell(
    role: UserRole,
    session: SessionSnapshot?,
    onConfirmLogout: () -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedTab by rememberSaveable(role) { mutableIntStateOf(0) }
    var showLogoutDialog by rememberSaveable { mutableStateOf(false) }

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

    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            containerColor = SurfaceWhite,
            shape = RoundedCornerShape(22.dp),
            title = {
                Text(
                    text = stringResource(R.string.dialog_logout_title),
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    text = stringResource(R.string.dialog_logout_message, role.name),
                    color = TextSecondary
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showLogoutDialog = false
                        onConfirmLogout()
                    }
                ) {
                    Text(
                        text = stringResource(R.string.btn_logout),
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { showLogoutDialog = false }) {
                    Text(
                        text = stringResource(R.string.btn_cancel),
                        color = TextSecondary
                    )
                }
            }
        )
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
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
        val displayName = session?.name?.trim()?.takeIf { it.isNotBlank() } ?: role.name
        val firstName = displayName.substringBefore(" ")
        val roleLabel = if (role == UserRole.STUDENT) "Student" else "Recruiter"
        val subtitleLine = if (!session?.email.isNullOrBlank()) {
            "$roleLabel · ${session?.email}"
        } else {
            roleLabel
        }
        val activeTabLabel = stringResource(navItems[selectedTab].labelRes)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = ApplyTrackSpacing.ScreenHorizontal, vertical = 18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Top Greeting Bar (Avatar + Name + Logout) — matches Prototype Gambar 4.3 & 4.15
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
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
                    onClick = { showLogoutDialog = true },
                    tint = TextSecondary
                )
            }

            // Bento Hero Gradient Card
            BentoHeroCard(
                role = role,
                onActionClick = {
                    selectedTab = 2 // Lamaran (Student) / Pelamar (Recruiter)
                }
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
                        value = "0",
                        label = stringResource(R.string.stat_saved_drafts),
                        onClick = { selectedTab = 2 },
                        modifier = Modifier.weight(1f)
                    )
                    BentoMetricTile(
                        icon = Icons.Outlined.CalendarMonth,
                        iconBg = ApplyTrackStatusColors.Interview.container,
                        iconTint = ApplyTrackStatusColors.Interview.content,
                        value = "0",
                        label = stringResource(R.string.stat_interview_schedule),
                        onClick = { selectedTab = 2 },
                        modifier = Modifier.weight(1f)
                    )
                } else {
                    BentoMetricTile(
                        icon = Icons.Outlined.WorkOutline,
                        iconBg = ApplyTrackStatusColors.VacancyOpen.container,
                        iconTint = ApplyTrackStatusColors.VacancyOpen.content,
                        value = "0",
                        label = stringResource(R.string.stat_active_vacancies),
                        onClick = { selectedTab = 1 },
                        modifier = Modifier.weight(1f)
                    )
                    BentoMetricTile(
                        icon = Icons.Outlined.CalendarMonth,
                        iconBg = ApplyTrackStatusColors.Interview.container,
                        iconTint = ApplyTrackStatusColors.Interview.content,
                        value = "0",
                        label = stringResource(R.string.stat_scheduled_interviews),
                        onClick = { selectedTab = 3 },
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Nearest Interview Highlight Card (matches Prototype Gambar 4.3 & 4.15)
            SoftCard(
                modifier = Modifier.fillMaxWidth(),
                borderColor = IndigoPrimary.copy(alpha = 0.22f),
                cornerRadius = 20.dp
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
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
                            text = stringResource(R.string.badge_scheduled),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = IndigoPrimary
                        )
                    }
                    Text(
                        text = stringResource(R.string.card_no_interview_yet),
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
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
                    onClick = { selectedTab = 1 }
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

            // Recent Activity Section Header + Clean Placeholder State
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
                TextButton(onClick = { selectedTab = 2 }) {
                    Text(
                        text = stringResource(R.string.btn_all_short),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = IndigoPrimary
                    )
                }
            }

            SoftCard(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 18.dp,
                shadowElevation = 1.dp
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = stringResource(
                            if (role == UserRole.STUDENT) R.string.dashboard_student_summary else R.string.dashboard_recruiter_summary
                        ),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = TextPrimary
                    )
                    Text(
                        text = stringResource(R.string.dashboard_active_tab_note, activeTabLabel),
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))
        }
    }
}

@Composable
private fun BentoHeroCard(
    role: UserRole,
    onActionClick: () -> Unit
) {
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
                            text = "0",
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
                    text = stringResource(
                        if (role == UserRole.STUDENT) R.string.hero_student_meta else R.string.hero_recruiter_meta
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.90f)
                )

                if (role == UserRole.STUDENT) {
                    // Subtle Progress Track (matches Prototype Gambar 4.3)
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(50))
                            .background(Color.White.copy(alpha = 0.24f))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(0.18f)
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
