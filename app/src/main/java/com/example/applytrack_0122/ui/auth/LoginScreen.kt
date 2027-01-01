package com.example.applytrack_0122.ui.auth

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.Layers
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.applytrack_0122.R
import com.example.applytrack_0122.ui.components.SoftCard
import com.example.applytrack_0122.ui.components.SoftFormField
import com.example.applytrack_0122.ui.components.SoftInfoBanner
import com.example.applytrack_0122.ui.components.SoftPrimaryButton
import com.example.applytrack_0122.ui.components.SoftStatusPill
import com.example.applytrack_0122.ui.theme.ApplyTrackMotion
import com.example.applytrack_0122.ui.theme.ApplyTrackSpacing
import com.example.applytrack_0122.ui.theme.ApplyTrackStatusColors
import com.example.applytrack_0122.ui.theme.BrandContainer
import com.example.applytrack_0122.ui.theme.BrandCoral
import com.example.applytrack_0122.ui.theme.BrandCoralSoft
import com.example.applytrack_0122.ui.theme.BrandPrimary
import com.example.applytrack_0122.ui.theme.ErrorContainer
import com.example.applytrack_0122.ui.theme.HairlineBorder
import com.example.applytrack_0122.ui.theme.OnBrandContainer
import com.example.applytrack_0122.ui.theme.OnBrandCoralSoft
import com.example.applytrack_0122.ui.theme.OnErrorContainer
import com.example.applytrack_0122.ui.theme.OutlineStrong
import com.example.applytrack_0122.ui.theme.SurfaceWhite
import com.example.applytrack_0122.ui.theme.TextMuted
import com.example.applytrack_0122.ui.theme.TextPrimary
import com.example.applytrack_0122.ui.theme.TextSecondary
import com.example.applytrack_0122.ui.theme.applyTrackPressScale
import com.example.applytrack_0122.ui.theme.staggeredEntrance

@Composable
fun LoginScreen(
    uiState: AuthUiState,
    onEmailChanged: (String) -> Unit,
    onPasswordChanged: (String) -> Unit,
    onSubmitLogin: () -> Unit,
    onFillDemoStudent: () -> Unit,
    onFillDemoRecruiter: () -> Unit,
    onNavigateToRegister: () -> Unit,
    modifier: Modifier = Modifier
) {
    var passwordVisible by rememberSaveable { mutableStateOf(false) }
    val focusManager = LocalFocusManager.current

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = ApplyTrackSpacing.ScreenHorizontal, vertical = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Signature Editorial ApplyTrack Mark (Deep Forest Pine + Signal Terracotta dot)
        Column(
            modifier = Modifier.staggeredEntrance(0),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(contentAlignment = Alignment.TopEnd) {
                Surface(
                    modifier = Modifier.size(64.dp),
                    shape = RoundedCornerShape(20.dp),
                    color = BrandPrimary,
                    shadowElevation = 6.dp
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Outlined.Layers,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(30.dp)
                        )
                    }
                }
                Box(
                    modifier = Modifier
                        .offset(x = 3.dp, y = (-3).dp)
                        .size(16.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.background)
                        .padding(3.dp)
                        .clip(CircleShape)
                        .background(BrandCoral)
                )
            }
            Spacer(modifier = Modifier.height(2.dp))
            Row(
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Apply",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = TextPrimary
                )
                Text(
                    text = "Track",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = BrandPrimary
                )
            }
            Text(
                text = stringResource(R.string.login_subtitle),
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 20.dp)
            )
        }

        // Animated Feedback Banners (260ms EaseOut enter / 150ms fast exit)
        AnimatedVisibility(
            visible = !uiState.infoMessage.isNullOrBlank(),
            enter = fadeIn(tween(ApplyTrackMotion.ENTER_MS, easing = ApplyTrackMotion.EaseOutDecel)) + expandVertically(),
            exit = fadeOut(tween(ApplyTrackMotion.EXIT_MS)) + shrinkVertically()
        ) {
            SoftInfoBanner(
                text = uiState.infoMessage.orEmpty(),
                icon = Icons.Outlined.CheckCircle,
                containerColor = ApplyTrackStatusColors.Accepted.container,
                contentColor = ApplyTrackStatusColors.Accepted.content,
                borderColor = ApplyTrackStatusColors.Accepted.border
            )
        }

        AnimatedVisibility(
            visible = !uiState.errorMessage.isNullOrBlank(),
            enter = fadeIn(tween(ApplyTrackMotion.ENTER_MS, easing = ApplyTrackMotion.EaseOutDecel)) + expandVertically(),
            exit = fadeOut(tween(ApplyTrackMotion.EXIT_MS)) + shrinkVertically()
        ) {
            SoftInfoBanner(
                text = uiState.errorMessage.orEmpty(),
                icon = Icons.Outlined.ErrorOutline,
                containerColor = ErrorContainer,
                contentColor = OnErrorContainer,
                borderColor = OnErrorContainer.copy(alpha = 0.28f)
            )
        }

        // Main Login SoftCard (Senior UX: Persistent labels, remembered email badge, morphing button)
        SoftCard(
            modifier = Modifier
                .fillMaxWidth()
                .staggeredEntrance(1),
            cornerRadius = 24.dp,
            contentPadding = 20.dp
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Text(
                    text = stringResource(R.string.login_card_title),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )

                SoftFormField(
                    label = stringResource(R.string.label_email),
                    value = uiState.loginEmail,
                    onValueChange = onEmailChanged,
                    placeholder = stringResource(R.string.placeholder_email),
                    errorText = uiState.loginEmailError,
                    helperBadge = if (uiState.isRememberedEmail) {
                        {
                            SoftStatusPill(
                                text = "Email terakhir diingat",
                                containerColor = BrandContainer,
                                contentColor = OnBrandContainer
                            )
                        }
                    } else {
                        null
                    },
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Email,
                        imeAction = ImeAction.Next
                    ),
                    keyboardActions = KeyboardActions(
                        onNext = { focusManager.moveFocus(FocusDirection.Down) }
                    ),
                    enabled = !uiState.isLoading
                )

                SoftFormField(
                    label = stringResource(R.string.label_password),
                    value = uiState.loginPassword,
                    onValueChange = onPasswordChanged,
                    placeholder = stringResource(R.string.placeholder_password),
                    errorText = uiState.loginPasswordError,
                    visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                    trailingContent = {
                        IconButton(onClick = { passwordVisible = !passwordVisible }) {
                            Icon(
                                imageVector = if (passwordVisible) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                                contentDescription = stringResource(
                                    if (passwordVisible) R.string.cd_hide_password else R.string.cd_show_password
                                ),
                                tint = TextMuted
                            )
                        }
                    },
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Password,
                        imeAction = ImeAction.Done
                    ),
                    keyboardActions = KeyboardActions(
                        onDone = {
                            focusManager.clearFocus()
                            onSubmitLogin()
                        }
                    ),
                    enabled = !uiState.isLoading
                )

                Spacer(modifier = Modifier.height(2.dp))

                SoftPrimaryButton(
                    text = stringResource(R.string.btn_login),
                    loadingText = stringResource(R.string.btn_verifying),
                    isLoading = uiState.isLoading,
                    onClick = {
                        focusManager.clearFocus()
                        onSubmitLogin()
                    }
                )

                // Editorial "atau" divider (inspired by @ux.kia)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    HorizontalDivider(modifier = Modifier.weight(1f), color = HairlineBorder)
                    Text(
                        text = "akses demo cepat",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Medium,
                        color = TextMuted
                    )
                    HorizontalDivider(modifier = Modifier.weight(1f), color = HairlineBorder)
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    val studentBtnSource = remember { MutableInteractionSource() }
                    OutlinedButton(
                        onClick = onFillDemoStudent,
                        interactionSource = studentBtnSource,
                        modifier = Modifier
                            .weight(1f)
                            .height(ApplyTrackSpacing.MinTouchTarget)
                            .applyTrackPressScale(studentBtnSource),
                        shape = RoundedCornerShape(13.dp),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = BrandContainer,
                            contentColor = OnBrandContainer
                        ),
                        border = BorderStroke(1.dp, BrandPrimary.copy(alpha = 0.25f)),
                        contentPadding = PaddingValues(horizontal = 8.dp),
                        enabled = !uiState.isLoading
                    ) {
                        Text(
                            text = stringResource(R.string.btn_demo_student),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1
                        )
                    }

                    val recruiterBtnSource = remember { MutableInteractionSource() }
                    OutlinedButton(
                        onClick = onFillDemoRecruiter,
                        interactionSource = recruiterBtnSource,
                        modifier = Modifier
                            .weight(1f)
                            .height(ApplyTrackSpacing.MinTouchTarget)
                            .applyTrackPressScale(recruiterBtnSource),
                        shape = RoundedCornerShape(13.dp),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = BrandCoralSoft,
                            contentColor = OnBrandCoralSoft
                        ),
                        border = BorderStroke(1.dp, BrandCoral.copy(alpha = 0.30f)),
                        contentPadding = PaddingValues(horizontal = 8.dp),
                        enabled = !uiState.isLoading
                    ) {
                        Text(
                            text = stringResource(R.string.btn_demo_recruiter),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1
                        )
                    }
                }
            }
        }

        // Separate Register CTA Card
        SoftCard(
            modifier = Modifier
                .fillMaxWidth()
                .staggeredEntrance(2),
            cornerRadius = 18.dp,
            contentPadding = 10.dp,
            shadowElevation = 1.dp
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.login_no_account),
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
                TextButton(
                    onClick = onNavigateToRegister,
                    enabled = !uiState.isLoading
                ) {
                    Text(
                        text = stringResource(R.string.btn_register_student),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = BrandPrimary
                    )
                }
            }
        }

        // Security & Provisioning Footer Note
        SoftInfoBanner(
            modifier = Modifier.staggeredEntrance(3),
            text = stringResource(R.string.login_security_notice),
            icon = Icons.Outlined.Shield,
            containerColor = BrandContainer.copy(alpha = 0.72f),
            contentColor = OnBrandContainer,
            borderColor = BrandPrimary.copy(alpha = 0.16f)
        )
    }
}
