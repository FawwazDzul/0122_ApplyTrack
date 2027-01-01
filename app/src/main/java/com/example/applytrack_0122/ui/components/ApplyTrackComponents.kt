package com.example.applytrack_0122.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.applytrack_0122.ui.theme.ApplyTrackMotion
import com.example.applytrack_0122.ui.theme.ApplyTrackSpacing
import com.example.applytrack_0122.ui.theme.BrandContainer
import com.example.applytrack_0122.ui.theme.BrandPrimary
import com.example.applytrack_0122.ui.theme.ErrorRed
import com.example.applytrack_0122.ui.theme.HairlineBorder
import com.example.applytrack_0122.ui.theme.LocalReducedMotion
import com.example.applytrack_0122.ui.theme.OnBrandContainer
import com.example.applytrack_0122.ui.theme.OutlineStrong
import com.example.applytrack_0122.ui.theme.SurfaceWhite
import com.example.applytrack_0122.ui.theme.TextMuted
import com.example.applytrack_0122.ui.theme.TextPrimary
import com.example.applytrack_0122.ui.theme.TextSecondary
import com.example.applytrack_0122.ui.theme.applyTrackPressScale

@Composable
fun SoftCard(
    modifier: Modifier = Modifier,
    borderColor: Color = HairlineBorder,
    containerColor: Color = SurfaceWhite,
    cornerRadius: Dp = 20.dp,
    shadowElevation: Dp = 2.dp,
    contentPadding: Dp = ApplyTrackSpacing.CardPadding,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val shape = RoundedCornerShape(cornerRadius)
    val reducedMotion = LocalReducedMotion.current
    val layoutAnimModifier = if (reducedMotion) {
        Modifier
    } else {
        Modifier.animateContentSize(animationSpec = ApplyTrackMotion.snappySpring())
    }

    if (onClick != null) {
        val interactionSource = remember { MutableInteractionSource() }
        Surface(
            onClick = onClick,
            interactionSource = interactionSource,
            modifier = modifier
                .applyTrackPressScale(interactionSource = interactionSource, scaleDown = 0.97f)
                .then(layoutAnimModifier),
            shape = shape,
            color = containerColor,
            border = BorderStroke(1.dp, borderColor),
            shadowElevation = shadowElevation
        ) {
            Column(
                modifier = Modifier.padding(contentPadding),
                content = content
            )
        }
    } else {
        Surface(
            modifier = modifier.then(layoutAnimModifier),
            shape = shape,
            color = containerColor,
            border = BorderStroke(1.dp, borderColor),
            shadowElevation = shadowElevation
        ) {
            Column(
                modifier = Modifier.padding(contentPadding),
                content = content
            )
        }
    }
}

@Composable
fun SoftFormField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    leadingIcon: ImageVector? = null,
    trailingContent: (@Composable () -> Unit)? = null,
    errorText: String? = null,
    helperBadge: (@Composable () -> Unit)? = null,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    enabled: Boolean = true
) {
    val reducedMotion = LocalReducedMotion.current
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = TextPrimary,
                fontWeight = FontWeight.SemiBold
            )
            helperBadge?.invoke()
        }
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier.fillMaxWidth(),
            placeholder = {
                Text(
                    text = placeholder,
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextMuted
                )
            },
            leadingIcon = leadingIcon?.let { icon ->
                {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = if (errorText != null) MaterialTheme.colorScheme.error else TextMuted,
                        modifier = Modifier.size(20.dp)
                    )
                }
            },
            trailingIcon = trailingContent,
            visualTransformation = visualTransformation,
            isError = errorText != null,
            singleLine = true,
            shape = RoundedCornerShape(ApplyTrackSpacing.InputRadius),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = SurfaceWhite,
                unfocusedContainerColor = SurfaceWhite,
                disabledContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                focusedBorderColor = BrandPrimary,
                unfocusedBorderColor = OutlineStrong.copy(alpha = 0.85f),
                errorBorderColor = MaterialTheme.colorScheme.error,
                cursorColor = BrandPrimary
            ),
            keyboardOptions = keyboardOptions,
            keyboardActions = keyboardActions,
            enabled = enabled
        )
        AnimatedVisibility(
            visible = !errorText.isNullOrBlank(),
            enter = if (reducedMotion) fadeIn(tween(80)) else fadeIn(tween(ApplyTrackMotion.ENTER_MS, easing = ApplyTrackMotion.EaseOutDecel)) + expandVertically(),
            exit = if (reducedMotion) fadeOut(tween(80)) else fadeOut(tween(ApplyTrackMotion.EXIT_MS)) + shrinkVertically()
        ) {
            Text(
                text = errorText.orEmpty(),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.padding(start = 2.dp)
            )
        }
    }
}

/**
 * Primary CTA Button with editorial Deep Forest Pine fill, 0.96f tactile spring press (Reel #2),
 * haptic confirmation, and smooth Morph transition between idle & loading states (Reel #1 & #3).
 */
@Composable
fun SoftPrimaryButton(
    text: String,
    loadingText: String,
    isLoading: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    containerColor: Color = BrandPrimary
) {
    val shape = RoundedCornerShape(ApplyTrackSpacing.ButtonRadius)
    val interactionSource = remember { MutableInteractionSource() }
    val haptic = LocalHapticFeedback.current
    val reducedMotion = LocalReducedMotion.current

    Button(
        onClick = {
            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            onClick()
        },
        enabled = enabled && !isLoading,
        interactionSource = interactionSource,
        modifier = modifier
            .fillMaxWidth()
            .height(50.dp)
            .applyTrackPressScale(
                interactionSource = interactionSource,
                enabled = enabled && !isLoading,
                scaleDown = ApplyTrackMotion.PRESS_SCALE
            ),
        shape = shape,
        colors = ButtonDefaults.buttonColors(
            containerColor = containerColor,
            disabledContainerColor = containerColor.copy(alpha = 0.48f),
            contentColor = Color.White,
            disabledContentColor = Color.White.copy(alpha = 0.9f)
        ),
        contentPadding = PaddingValues(horizontal = 16.dp),
        elevation = ButtonDefaults.buttonElevation(
            defaultElevation = 2.dp,
            pressedElevation = 0.dp
        )
    ) {
        AnimatedContent(
            targetState = isLoading,
            transitionSpec = {
                if (reducedMotion) {
                    fadeIn(tween(80)) togetherWith fadeOut(tween(80))
                } else {
                    (fadeIn(tween(ApplyTrackMotion.ENTER_MS, easing = ApplyTrackMotion.EaseOutDecel)) +
                        scaleIn(initialScale = 0.92f, animationSpec = tween(ApplyTrackMotion.ENTER_MS))) togetherWith
                        (fadeOut(tween(ApplyTrackMotion.EXIT_MS)) +
                            scaleOut(targetScale = 0.92f, animationSpec = tween(ApplyTrackMotion.EXIT_MS)))
                }
            },
            label = "primary_button_morph"
        ) { loading ->
            if (loading) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        color = Color.White,
                        strokeWidth = 2.dp
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = loadingText,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White
                    )
                }
            } else {
                Text(
                    text = text,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }
        }
    }
}

@Composable
fun SoftIconButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    tint: Color = TextPrimary
) {
    val shape = RoundedCornerShape(14.dp)
    val interactionSource = remember { MutableInteractionSource() }
    Surface(
        onClick = onClick,
        enabled = enabled,
        interactionSource = interactionSource,
        modifier = modifier
            .size(ApplyTrackSpacing.MinTouchTarget)
            .applyTrackPressScale(interactionSource = interactionSource, enabled = enabled, scaleDown = 0.93f),
        shape = shape,
        color = SurfaceWhite,
        border = BorderStroke(1.dp, HairlineBorder),
        shadowElevation = 1.dp
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = if (enabled) tint else TextMuted,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
fun SoftIconBadge(
    icon: ImageVector,
    containerColor: Color,
    iconTint: Color,
    modifier: Modifier = Modifier,
    size: Dp = 42.dp,
    cornerRadius: Dp = 13.dp
) {
    Surface(
        modifier = modifier.size(size),
        shape = RoundedCornerShape(cornerRadius),
        color = containerColor
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
fun SoftAvatarBadge(
    initials: String,
    modifier: Modifier = Modifier,
    size: Dp = 46.dp
) {
    Surface(
        modifier = modifier.size(size),
        shape = RoundedCornerShape(15.dp),
        color = BrandContainer,
        border = BorderStroke(1.dp, BrandPrimary.copy(alpha = 0.18f))
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = initials,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.ExtraBold,
                color = OnBrandContainer
            )
        }
    }
}

@Composable
fun SoftInfoBanner(
    text: String,
    icon: ImageVector? = null,
    containerColor: Color = BrandContainer,
    contentColor: Color = OnBrandContainer,
    borderColor: Color = BrandPrimary.copy(alpha = 0.18f),
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = containerColor,
        border = BorderStroke(1.dp, borderColor)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.Top
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = contentColor,
                    modifier = Modifier
                        .padding(top = 1.dp)
                        .size(18.dp)
                )
            }
            Text(
                text = text,
                style = MaterialTheme.typography.bodySmall,
                color = contentColor
            )
        }
    }
}

@Composable
fun SoftStatusPill(
    text: String,
    containerColor: Color,
    contentColor: Color,
    borderColor: Color = Color.Transparent,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(50),
        color = containerColor,
        border = if (borderColor != Color.Transparent) BorderStroke(1.dp, borderColor) else null
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
            color = contentColor,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}

fun extractInitials(name: String?, fallback: String): String {
    val parts = name.orEmpty().trim().split(Regex("\\s+")).filter { it.isNotBlank() }
    return when {
        parts.size >= 2 -> "${parts[0].first()}${parts[1].first()}".uppercase()
        parts.size == 1 -> parts[0].take(2).uppercase()
        else -> fallback.take(2).uppercase()
    }
}

/**
 * In-window Soft UI Confirmation Modal with asymmetric Enter (260ms) / Exit (150ms) animation (Reel #3).
 * Immune to Android 16 separate Dialog-window compositor invisibility bugs.
 */
@Composable
fun SoftConfirmDialog(
    visible: Boolean,
    title: String,
    message: String,
    confirmText: String,
    cancelText: String,
    isDestructive: Boolean = true,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    val reducedMotion = LocalReducedMotion.current
    val haptic = LocalHapticFeedback.current

    AnimatedVisibility(
        visible = visible,
        enter = if (reducedMotion) {
            fadeIn(tween(100))
        } else {
            fadeIn(tween(ApplyTrackMotion.ENTER_MS, easing = ApplyTrackMotion.EaseOutDecel)) +
                scaleIn(initialScale = 0.94f, animationSpec = tween(ApplyTrackMotion.ENTER_MS, easing = ApplyTrackMotion.EaseOutDecel))
        },
        exit = if (reducedMotion) {
            fadeOut(tween(80))
        } else {
            fadeOut(tween(ApplyTrackMotion.EXIT_MS, easing = ApplyTrackMotion.EaseInAccel)) +
                scaleOut(targetScale = 0.96f, animationSpec = tween(ApplyTrackMotion.EXIT_MS, easing = ApplyTrackMotion.EaseInAccel))
        }
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0x7818181B))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onDismiss
                )
                .padding(horizontal = 24.dp),
            contentAlignment = Alignment.Center
        ) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {}
                    ),
                shape = RoundedCornerShape(24.dp),
                color = SurfaceWhite,
                border = BorderStroke(1.dp, HairlineBorder),
                shadowElevation = 10.dp
            ) {
                Column(
                    modifier = Modifier.padding(22.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                    Text(
                        text = message,
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = onDismiss,
                            modifier = Modifier
                                .weight(1f)
                                .height(ApplyTrackSpacing.MinTouchTarget),
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, OutlineStrong),
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = SurfaceWhite,
                                contentColor = TextPrimary
                            )
                        ) {
                            Text(
                                text = cancelText,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        Button(
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                onConfirm()
                            },
                            modifier = Modifier
                                .weight(1f)
                                .height(ApplyTrackSpacing.MinTouchTarget),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isDestructive) ErrorRed else BrandPrimary,
                                contentColor = Color.White
                            )
                        ) {
                            Text(
                                text = confirmText,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}
