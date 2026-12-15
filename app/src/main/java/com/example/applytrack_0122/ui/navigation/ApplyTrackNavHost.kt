package com.example.applytrack_0122.ui.navigation

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.applytrack_0122.ui.theme.ApplyTrackSpacing
import com.example.applytrack_0122.ui.theme.HairlineBorder

@Composable
fun ApplyTrackNavHost(
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController(),
    startDestination: String = ApplyTrackRoutes.AUTH_LOGIN
) {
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
                FoundationPlaceholderScreen(
                    badge = "AUTH · UC-02",
                    title = "Masuk ke ApplyTrack",
                    subtitle = "Fondasi Compose, Design System, dan Navigation Compose siap digunakan untuk modul Autentikasi.",
                    primaryActionLabel = "Ke Halaman Register",
                    onPrimaryAction = { navController.navigate(ApplyTrackRoutes.AUTH_REGISTER) }
                )
            }
            composable(ApplyTrackRoutes.AUTH_REGISTER) {
                FoundationPlaceholderScreen(
                    badge = "AUTH · UC-01",
                    title = "Daftar Akun Mahasiswa",
                    subtitle = "Registrasi mandiri khusus peran STUDENT. Akun Recruiter disediakan melalui provisioning.",
                    primaryActionLabel = "Kembali ke Login",
                    onPrimaryAction = { navController.popBackStack() }
                )
            }
        }
    }
}

@Composable
private fun FoundationPlaceholderScreen(
    badge: String,
    title: String,
    subtitle: String,
    primaryActionLabel: String,
    onPrimaryAction: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = ApplyTrackSpacing.ScreenHorizontal),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.large,
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, HairlineBorder),
            shadowElevation = 2.dp
        ) {
            Column(
                modifier = Modifier.padding(ApplyTrackSpacing.CardPadding),
                verticalArrangement = Arrangement.spacedBy(ApplyTrackSpacing.ItemGap)
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.primaryContainer
                ) {
                    Text(
                        text = badge,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
                Text(
                    text = title,
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(4.dp))
                Button(
                    onClick = onPrimaryAction,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(ApplyTrackSpacing.MinTouchTarget),
                    shape = RoundedCornerShape(ApplyTrackSpacing.ButtonRadius)
                ) {
                    Text(
                        text = primaryActionLabel,
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        }
    }
}
