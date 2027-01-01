package com.example.applytrack_0122.ui.navigation

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.applytrack_0122.core.di.AppContainer
import com.example.applytrack_0122.core.session.UserRole
import com.example.applytrack_0122.ui.applications.ApplicationsViewModel
import com.example.applytrack_0122.ui.applications.RecruiterApplicantDetailScreen
import com.example.applytrack_0122.ui.applications.StudentApplicationDetailScreen
import com.example.applytrack_0122.ui.auth.AuthUiEvent
import com.example.applytrack_0122.ui.auth.AuthViewModel
import com.example.applytrack_0122.ui.auth.LoginScreen
import com.example.applytrack_0122.ui.auth.RegisterScreen
import com.example.applytrack_0122.ui.dashboard.RoleDashboardShell
import com.example.applytrack_0122.ui.theme.ApplyTrackMotion
import com.example.applytrack_0122.ui.theme.LocalReducedMotion
import com.example.applytrack_0122.ui.vacancies.StudentVacancyDetailScreen
import com.example.applytrack_0122.ui.vacancies.VacanciesViewModel

@Composable
fun ApplyTrackNavHost(
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController(),
    appContainer: AppContainer? = null
) {
    val context = LocalContext.current
    val container = remember(context, appContainer) {
        appContainer ?: AppContainer(context.applicationContext)
    }
    val authViewModel: AuthViewModel = viewModel(
        factory = AuthViewModel.factory(container.authRepository)
    )
    val uiState by authViewModel.uiState.collectAsState()

    var userReducedMotion by remember(container) {
        mutableStateOf(container.sessionStore.isReducedMotionEnabled())
    }
    val effectiveReducedMotion = userReducedMotion || remember(context) {
        ApplyTrackMotion.isSystemReducedMotion(context)
    }

    val startDestination = remember {
        when (container.sessionStore.getUserRole()) {
            UserRole.STUDENT -> if (container.sessionStore.isLoggedIn()) ApplyTrackRoutes.STUDENT_DASHBOARD else ApplyTrackRoutes.AUTH_LOGIN
            UserRole.RECRUITER -> if (container.sessionStore.isLoggedIn()) ApplyTrackRoutes.RECRUITER_DASHBOARD else ApplyTrackRoutes.AUTH_LOGIN
            null -> ApplyTrackRoutes.AUTH_LOGIN
        }
    }

    LaunchedEffect(container) {
        container.sessionExpiredEvents.collect {
            authViewModel.onSessionExpired()
        }
    }

    LaunchedEffect(authViewModel, navController) {
        authViewModel.events.collect { event ->
            when (event) {
                AuthUiEvent.NavigateToStudentDashboard -> {
                    navController.navigate(ApplyTrackRoutes.STUDENT_DASHBOARD) {
                        popUpTo(navController.graph.id) { inclusive = true }
                        launchSingleTop = true
                    }
                }
                AuthUiEvent.NavigateToRecruiterDashboard -> {
                    navController.navigate(ApplyTrackRoutes.RECRUITER_DASHBOARD) {
                        popUpTo(navController.graph.id) { inclusive = true }
                        launchSingleTop = true
                    }
                }
                is AuthUiEvent.NavigateToLogin -> {
                    navController.navigate(ApplyTrackRoutes.AUTH_LOGIN) {
                        popUpTo(navController.graph.id) { inclusive = true }
                        launchSingleTop = true
                    }
                }
            }
        }
    }

    CompositionLocalProvider(LocalReducedMotion provides effectiveReducedMotion) {
        NavHost(
            navController = navController,
            startDestination = startDestination,
            modifier = modifier.fillMaxSize()
        ) {
            composable(ApplyTrackRoutes.AUTH_LOGIN) {
                LoginScreen(
                    uiState = uiState,
                    onEmailChanged = authViewModel::onLoginEmailChanged,
                    onPasswordChanged = authViewModel::onLoginPasswordChanged,
                    onSubmitLogin = authViewModel::submitLogin,
                    onFillDemoStudent = authViewModel::fillDemoStudent,
                    onFillDemoRecruiter = authViewModel::fillDemoRecruiter,
                    onNavigateToRegister = {
                        authViewModel.clearMessages()
                        navController.navigate(ApplyTrackRoutes.AUTH_REGISTER)
                    }
                )
            }

            composable(ApplyTrackRoutes.AUTH_REGISTER) {
                RegisterScreen(
                    uiState = uiState,
                    onNameChanged = authViewModel::onRegisterNameChanged,
                    onEmailChanged = authViewModel::onRegisterEmailChanged,
                    onPhoneChanged = authViewModel::onRegisterPhoneChanged,
                    onPasswordChanged = authViewModel::onRegisterPasswordChanged,
                    onConfirmPasswordChanged = authViewModel::onRegisterConfirmPasswordChanged,
                    onSubmitRegister = authViewModel::submitRegister,
                    onNavigateBackToLogin = {
                        authViewModel.clearMessages()
                        navController.popBackStack()
                    }
                )
            }

            composable(ApplyTrackRoutes.STUDENT_DASHBOARD) {
                RoleDashboardShell(
                    role = UserRole.STUDENT,
                    session = uiState.currentSession,
                    container = container,
                    isReducedMotion = userReducedMotion,
                    onToggleReducedMotion = { enabled ->
                        userReducedMotion = enabled
                        container.sessionStore.setReducedMotionEnabled(enabled)
                    },
                    onConfirmLogout = authViewModel::logout,
                    onOpenVacancyDetail = { id ->
                        navController.navigate(ApplyTrackRoutes.studentVacancyDetail(id))
                    },
                    onOpenStudentApplicationDetail = { id ->
                        navController.navigate(ApplyTrackRoutes.studentApplicationDetail(id))
                    },
                    onOpenRecruiterApplicantDetail = {}
                )
            }

            composable(
                route = ApplyTrackRoutes.STUDENT_VACANCY_DETAIL,
                arguments = listOf(navArgument("id") { type = NavType.LongType })
            ) { backStackEntry ->
                val vacancyId = backStackEntry.arguments?.getLong("id") ?: return@composable
                val detailVm: VacanciesViewModel = viewModel(
                    key = "vacancy_detail_$vacancyId",
                    factory = VacanciesViewModel.factory(container.repository)
                )
                StudentVacancyDetailScreen(
                    vacancyId = vacancyId,
                    viewModel = detailVm,
                    onBack = { navController.popBackStack() },
                    onOpenApplicationDetail = { appId ->
                        navController.navigate(ApplyTrackRoutes.studentApplicationDetail(appId))
                    }
                )
            }

            composable(
                route = ApplyTrackRoutes.STUDENT_APPLICATION_DETAIL,
                arguments = listOf(navArgument("id") { type = NavType.LongType })
            ) { backStackEntry ->
                val appId = backStackEntry.arguments?.getLong("id") ?: return@composable
                val detailVm: ApplicationsViewModel = viewModel(
                    key = "student_app_detail_$appId",
                    factory = ApplicationsViewModel.factory(container.repository)
                )
                StudentApplicationDetailScreen(
                    applicationId = appId,
                    viewModel = detailVm,
                    onBack = { navController.popBackStack() }
                )
            }

            composable(ApplyTrackRoutes.RECRUITER_DASHBOARD) {
                RoleDashboardShell(
                    role = UserRole.RECRUITER,
                    session = uiState.currentSession,
                    container = container,
                    isReducedMotion = userReducedMotion,
                    onToggleReducedMotion = { enabled ->
                        userReducedMotion = enabled
                        container.sessionStore.setReducedMotionEnabled(enabled)
                    },
                    onConfirmLogout = authViewModel::logout,
                    onOpenVacancyDetail = {},
                    onOpenStudentApplicationDetail = {},
                    onOpenRecruiterApplicantDetail = { id ->
                        navController.navigate(ApplyTrackRoutes.recruiterApplicantDetail(id))
                    }
                )
            }

            composable(
                route = ApplyTrackRoutes.RECRUITER_APPLICANT_DETAIL,
                arguments = listOf(navArgument("id") { type = NavType.LongType })
            ) { backStackEntry ->
                val appId = backStackEntry.arguments?.getLong("id") ?: return@composable
                val detailVm: ApplicationsViewModel = viewModel(
                    key = "recruiter_app_detail_$appId",
                    factory = ApplicationsViewModel.factory(container.repository)
                )
                RecruiterApplicantDetailScreen(
                    applicationId = appId,
                    viewModel = detailVm,
                    onBack = { navController.popBackStack() }
                )
            }
        }
    }
}
