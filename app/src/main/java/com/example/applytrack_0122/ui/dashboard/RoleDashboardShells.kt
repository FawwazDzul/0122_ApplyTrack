package com.example.applytrack_0122.ui.dashboard

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.outlined.Apartment
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.FolderCopy
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.WorkOutline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.annotation.StringRes
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.applytrack_0122.R
import com.example.applytrack_0122.core.session.SessionSnapshot
import com.example.applytrack_0122.core.session.UserRole
import com.example.applytrack_0122.ui.theme.ApplyTrackSpacing
import com.example.applytrack_0122.ui.theme.ApplyTrackStatusColors
import com.example.applytrack_0122.ui.theme.HairlineBorder
import com.example.applytrack_0122.ui.theme.IndigoContainer
import com.example.applytrack_0122.ui.theme.OnIndigoContainer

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
    var selectedTab by remember { mutableIntStateOf(0) }
    var showLogoutDialog by remember { mutableStateOf(false) }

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
            title = { Text(stringResource(R.string.dialog_logout_title)) },
            text = { Text(stringResource(R.string.dialog_logout_message, role.name)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        showLogoutDialog = false
                        onConfirmLogout()
                    }
                ) {
                    Text(stringResource(R.string.btn_logout), color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showLogoutDialog = false }) {
                    Text(stringResource(R.string.btn_cancel))
                }
            }
        )
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surface,
                tonalElevation = 0.dp
            ) {
                navItems.forEachIndexed { index, item ->
                    val label = stringResource(item.labelRes)
                    NavigationBarItem(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        icon = { Icon(item.icon, contentDescription = label) },
                        label = { Text(label, style = MaterialTheme.typography.labelSmall) }
                    )
                }
            }
        }
    ) { innerPadding ->
        val activeTabLabel = stringResource(navItems[selectedTab].labelRes)
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = ApplyTrackSpacing.ScreenHorizontal, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(ApplyTrackSpacing.CardGap)
        ) {
            // Greeting Header + Logout
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = IndigoContainer
                    ) {
                        Text(
                            text = stringResource(
                                if (role == UserRole.STUDENT) R.string.role_badge_student else R.string.role_badge_recruiter
                            ),
                            style = MaterialTheme.typography.labelSmall,
                            color = OnIndigoContainer,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = stringResource(
                            R.string.dashboard_greeting,
                            session?.name?.ifBlank { role.name } ?: role.name
                        ),
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = session?.email.orEmpty(),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(onClick = { showLogoutDialog = true }) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Outlined.Logout,
                        contentDescription = stringResource(R.string.cd_logout),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Bento Grid Overview
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.large,
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, HairlineBorder),
                shadowElevation = 2.dp
            ) {
                Column(
                    modifier = Modifier.padding(ApplyTrackSpacing.CardPadding),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = stringResource(
                            if (role == UserRole.STUDENT) R.string.dashboard_student_summary else R.string.dashboard_recruiter_summary
                        ),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = stringResource(R.string.dashboard_active_tab_note, activeTabLabel),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(ApplyTrackSpacing.CardGap)
            ) {
                BentoStatCard(
                    label = stringResource(
                        if (role == UserRole.STUDENT) R.string.stat_draft else R.string.stat_active_vacancies
                    ),
                    value = "0",
                    badgeText = stringResource(
                        if (role == UserRole.STUDENT) R.string.badge_draft else R.string.badge_open
                    ),
                    badgeBg = if (role == UserRole.STUDENT) ApplyTrackStatusColors.Draft.container else ApplyTrackStatusColors.VacancyOpen.container,
                    badgeFg = if (role == UserRole.STUDENT) ApplyTrackStatusColors.Draft.content else ApplyTrackStatusColors.VacancyOpen.content,
                    modifier = Modifier.weight(1f)
                )
                BentoStatCard(
                    label = stringResource(R.string.stat_interviews),
                    value = "0",
                    badgeText = stringResource(R.string.badge_scheduled),
                    badgeBg = ApplyTrackStatusColors.Interview.container,
                    badgeFg = ApplyTrackStatusColors.Interview.content,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun BentoStatCard(
    label: String,
    value: String,
    badgeText: String,
    badgeBg: androidx.compose.ui.graphics.Color,
    badgeFg: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, HairlineBorder),
        shadowElevation = 1.dp
    ) {
        Column(
            modifier = Modifier.padding(ApplyTrackSpacing.CardPaddingCompact),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(50),
                color = badgeBg
            ) {
                Text(
                    text = badgeText,
                    style = MaterialTheme.typography.labelSmall,
                    color = badgeFg,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                )
            }
            Text(
                text = value,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
