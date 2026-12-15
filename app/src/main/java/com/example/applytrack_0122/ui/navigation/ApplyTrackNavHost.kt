package com.example.applytrack_0122.ui.navigation

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.applytrack_0122.core.di.AppContainer
import com.example.applytrack_0122.core.session.UserRole
import com.example.applytrack_0122.ui.auth.AuthUiEvent
import com.example.applytrack_0122.ui.auth.AuthViewModel
import com.example.applytrack_0122.ui.auth.LoginScreen
import com.example.applytrack_0122.ui.auth.RegisterScreen
import com.example.applytrack_0122.ui.dashboard.RoleDashboardShell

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

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = startDestination,
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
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
                    onConfirmLogout = authViewModel::logout
                )
            }

            composable(ApplyTrackRoutes.RECRUITER_DASHBOARD) {
                RoleDashboardShell(
                    role = UserRole.RECRUITER,
                    session = uiState.currentSession,
                    onConfirmLogout = authViewModel::logout
                )
            }
        }
    }
}
