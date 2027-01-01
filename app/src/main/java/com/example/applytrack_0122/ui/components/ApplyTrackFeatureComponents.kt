package com.example.applytrack_0122.ui.components

import android.graphics.Bitmap
import android.graphics.pdf.PdfRenderer
import android.os.ParcelFileDescriptor
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.Inbox
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.applytrack_0122.ui.theme.ApplyTrackMotion
import com.example.applytrack_0122.ui.theme.ApplyTrackSpacing
import com.example.applytrack_0122.ui.theme.ApplyTrackStatusColors
import com.example.applytrack_0122.ui.theme.ErrorContainer
import com.example.applytrack_0122.ui.theme.HairlineBorder
import com.example.applytrack_0122.ui.theme.IndigoContainer
import com.example.applytrack_0122.ui.theme.IndigoPrimary
import com.example.applytrack_0122.ui.theme.LocalReducedMotion
import com.example.applytrack_0122.ui.theme.OnErrorContainer
import com.example.applytrack_0122.ui.theme.OnIndigoContainer
import com.example.applytrack_0122.ui.theme.OutlineStrong
import com.example.applytrack_0122.ui.theme.StatusColorToken
import com.example.applytrack_0122.ui.theme.SurfaceSubtle
import com.example.applytrack_0122.ui.theme.SurfaceWhite
import com.example.applytrack_0122.ui.theme.TextMuted
import com.example.applytrack_0122.ui.theme.TextPrimary
import com.example.applytrack_0122.ui.theme.TextSecondary
import com.example.applytrack_0122.ui.theme.applyTrackPressScale
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.util.Locale

@Composable
fun SoftSearchBar(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier.fillMaxWidth(),
        placeholder = {
            Text(
                text = placeholder,
                style = MaterialTheme.typography.bodyMedium,
                color = TextMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        },
        leadingIcon = {
            Icon(
                imageVector = Icons.Outlined.Search,
                contentDescription = null,
                tint = TextMuted,
                modifier = Modifier.size(20.dp)
            )
        },
        trailingIcon = if (value.isNotEmpty()) {
            {
                IconButton(onClick = { onValueChange("") }) {
                    Icon(
                        imageVector = Icons.Outlined.Close,
                        contentDescription = "Hapus pencarian",
                        tint = TextMuted,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        } else {
            null
        },
        singleLine = true,
        shape = RoundedCornerShape(16.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = SurfaceWhite,
            unfocusedContainerColor = SurfaceWhite,
            focusedBorderColor = IndigoPrimary,
            unfocusedBorderColor = HairlineBorder,
            cursorColor = IndigoPrimary
        )
    )
}

@Composable
fun SoftFilterChipRow(
    options: List<Pair<String, String>>,
    selectedKey: String,
    onSelected: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        options.forEach { (key, label) ->
            val isSelected = selectedKey == key
            val interactionSource = remember { MutableInteractionSource() }
            val bgColor by animateColorAsState(
                targetValue = if (isSelected) IndigoPrimary else SurfaceWhite,
                animationSpec = tween(ApplyTrackMotion.ENTER_MS, easing = ApplyTrackMotion.EaseOutDecel),
                label = "chip_bg"
            )
            val txtColor by animateColorAsState(
                targetValue = if (isSelected) Color.White else TextSecondary,
                animationSpec = tween(ApplyTrackMotion.ENTER_MS, easing = ApplyTrackMotion.EaseOutDecel),
                label = "chip_text"
            )
            Surface(
                onClick = { onSelected(key) },
                interactionSource = interactionSource,
                modifier = Modifier.applyTrackPressScale(interactionSource, scaleDown = 0.95f),
                shape = RoundedCornerShape(50),
                color = bgColor,
                border = BorderStroke(1.dp, if (isSelected) IndigoPrimary else HairlineBorder)
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                    color = txtColor,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                )
            }
        }
    }
}

@Composable
fun SoftMultilineField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    minLines: Int = 3,
    maxLines: Int = 5,
    errorText: String? = null,
    helperText: String? = null,
    enabled: Boolean = true
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = TextPrimary,
            fontWeight = FontWeight.SemiBold
        )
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
            isError = errorText != null,
            minLines = minLines,
            maxLines = maxLines,
            shape = RoundedCornerShape(ApplyTrackSpacing.InputRadius),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = SurfaceWhite,
                unfocusedContainerColor = SurfaceWhite,
                focusedBorderColor = IndigoPrimary,
                unfocusedBorderColor = OutlineStrong.copy(alpha = 0.85f),
                errorBorderColor = MaterialTheme.colorScheme.error,
                cursorColor = IndigoPrimary
            ),
            enabled = enabled
        )
        if (!errorText.isNullOrBlank()) {
            Text(
                text = errorText,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error
            )
        } else if (!helperText.isNullOrBlank()) {
            Text(
                text = helperText,
                style = MaterialTheme.typography.bodySmall,
                color = TextMuted
            )
        }
    }
}

@Composable
fun SoftTopBackBar(
    title: String,
    subtitle: String? = null,
    onBack: () -> Unit,
    trailing: (@Composable () -> Unit)? = null
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        SoftIconButton(
            icon = Icons.AutoMirrored.Outlined.ArrowBack,
            contentDescription = "Kembali",
            onClick = onBack
        )
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = TextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        trailing?.invoke()
    }
}

@Composable
fun SoftLoadingBlock(
    message: String = "Memuat data…",
    modifier: Modifier = Modifier
) {
    SoftCard(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            CircularProgressIndicator(
                modifier = Modifier.size(22.dp),
                color = IndigoPrimary,
                strokeWidth = 2.5.dp
            )
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary
            )
        }
    }
}

@Composable
fun SoftEmptyBlock(
    title: String,
    subtitle: String,
    icon: ImageVector = Icons.Outlined.Inbox,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    SoftCard(modifier = modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            SoftIconBadge(
                icon = icon,
                containerColor = SurfaceSubtle,
                iconTint = TextMuted,
                size = 48.dp,
                cornerRadius = 16.dp
            )
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary
            )
            if (actionLabel != null && onAction != null) {
                Spacer(modifier = Modifier.height(4.dp))
                OutlinedButton(
                    onClick = onAction,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, IndigoPrimary)
                ) {
                    Text(
                        text = actionLabel,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = IndigoPrimary
                    )
                }
            }
        }
    }
}

@Composable
fun SoftErrorBlock(
    message: String,
    onRetry: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = ErrorContainer,
        border = BorderStroke(1.dp, OnErrorContainer.copy(alpha = 0.25f))
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Outlined.ErrorOutline,
                contentDescription = null,
                tint = OnErrorContainer,
                modifier = Modifier.size(20.dp)
            )
            Text(
                text = message,
                style = MaterialTheme.typography.bodySmall,
                color = OnErrorContainer,
                modifier = Modifier.weight(1f)
            )
            if (onRetry != null) {
                IconButton(onClick = onRetry) {
                    Icon(
                        imageVector = Icons.Outlined.Refresh,
                        contentDescription = "Coba lagi",
                        tint = OnErrorContainer,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

/**
 * In-window scrollable Soft UI Modal Overlay (safe on Android 16 emulator).
 */
@Composable
fun SoftModalOverlay(
    visible: Boolean,
    title: String,
    subtitle: String? = null,
    onDismiss: () -> Unit,
    content: @Composable ColumnScope.() -> Unit
) {
    val reducedMotion = LocalReducedMotion.current
    AnimatedVisibility(
        visible = visible,
        enter = if (reducedMotion) {
            fadeIn(tween(100))
        } else {
            fadeIn(tween(ApplyTrackMotion.ENTER_MS, easing = ApplyTrackMotion.EaseOutDecel)) +
                scaleIn(initialScale = 0.95f, animationSpec = tween(ApplyTrackMotion.ENTER_MS, easing = ApplyTrackMotion.EaseOutDecel))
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
                .background(Color(0x780F172A))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onDismiss
                )
                .padding(horizontal = 16.dp, vertical = 28.dp),
            contentAlignment = Alignment.Center
        ) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 680.dp)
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
                Column(modifier = Modifier.padding(20.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = title,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary
                            )
                            if (!subtitle.isNullOrBlank()) {
                                Text(
                                    text = subtitle,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary
                                )
                            }
                        }
                        IconButton(onClick = onDismiss) {
                            Icon(
                                imageVector = Icons.Outlined.Close,
                                contentDescription = "Tutup",
                                tint = TextMuted
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        content = content
                    )
                }
            }
        }
    }
}

/**
 * In-App PDF Renderer Viewer Modal (API 21+, zero external PDF reader dependency).
 */
@Composable
fun SoftPdfViewerModal(
    file: File?,
    title: String,
    sourceBadge: String? = null,
    onDismiss: () -> Unit
) {
    var pageIndex by remember(file) { mutableIntStateOf(0) }
    var pageCount by remember(file) { mutableIntStateOf(0) }
    var renderedBitmap by remember(file) { mutableStateOf<Bitmap?>(null) }
    var renderError by remember(file) { mutableStateOf<String?>(null) }
    var isRendering by remember(file) { mutableStateOf(false) }

    LaunchedEffect(file, pageIndex) {
        if (file == null) return@LaunchedEffect
        isRendering = true
        renderError = null
        val result = withContext(Dispatchers.IO) {
            runCatching {
                ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_ONLY).use { pfd ->
                    PdfRenderer(pfd).use { renderer ->
                        val total = renderer.pageCount
                        if (total <= 0) throw IllegalStateException("Dokumen PDF tidak memiliki halaman.")
                        val clamped = pageIndex.coerceIn(0, total - 1)
                        renderer.openPage(clamped).use { page ->
                            val scale = 2
                            val width = (page.width * scale).coerceIn(400, 1600)
                            val height = (page.height * scale).coerceIn(500, 2200)
                            val bmp = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
                            bmp.eraseColor(android.graphics.Color.WHITE)
                            page.render(bmp, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                            Pair(total, bmp)
                        }
                    }
                }
            }
        }
        result.onSuccess { (total, bmp) ->
            pageCount = total
            renderedBitmap = bmp
        }.onFailure { err ->
            renderError = err.message ?: "Gagal merender dokumen PDF."
        }
        isRendering = false
    }

    DisposableEffect(file) {
        onDispose {
            renderedBitmap = null
        }
    }

    SoftModalOverlay(
        visible = file != null,
        title = title,
        subtitle = sourceBadge ?: file?.let { formatBytes(it.length()) },
        onDismiss = onDismiss
    ) {
        when {
            isRendering -> SoftLoadingBlock(message = "Membuka halaman PDF…")
            renderError != null -> SoftErrorBlock(message = renderError.orEmpty())
            renderedBitmap != null -> {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, HairlineBorder),
                    color = SurfaceWhite,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Image(
                        bitmap = renderedBitmap!!.asImageBitmap(),
                        contentDescription = title,
                        contentScale = ContentScale.FillWidth,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                if (pageCount > 1) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedButton(
                            onClick = { if (pageIndex > 0) pageIndex-- },
                            enabled = pageIndex > 0,
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("Sebelumnya")
                        }
                        Text(
                            text = "Hal. ${pageIndex + 1} / $pageCount",
                            style = MaterialTheme.typography.labelMedium,
                            color = TextSecondary
                        )
                        OutlinedButton(
                            onClick = { if (pageIndex < pageCount - 1) pageIndex++ },
                            enabled = pageIndex < pageCount - 1,
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("Berikutnya")
                        }
                    }
                }
            }
        }
        Button(
            onClick = onDismiss,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(containerColor = IndigoPrimary)
        ) {
            Text("Tutup Pratinjau PDF", color = Color.White, fontWeight = FontWeight.SemiBold)
        }
    }
}

// --- Semantic Status & Formatting Helpers ---

fun applicationStatusToken(status: String): StatusColorToken = when (status.uppercase(Locale.ROOT)) {
    "DRAFT" -> ApplyTrackStatusColors.Draft
    "SUBMITTED" -> ApplyTrackStatusColors.Submitted
    "UNDER_REVIEW" -> ApplyTrackStatusColors.UnderReview
    "INTERVIEW" -> ApplyTrackStatusColors.Interview
    "ACCEPTED" -> ApplyTrackStatusColors.Accepted
    "REJECTED" -> ApplyTrackStatusColors.Rejected
    "WITHDRAWN" -> ApplyTrackStatusColors.Withdrawn
    else -> ApplyTrackStatusColors.Draft
}

fun applicationStatusLabel(status: String): String = when (status.uppercase(Locale.ROOT)) {
    "DRAFT" -> "Draft"
    "SUBMITTED" -> "Terkirim"
    "UNDER_REVIEW" -> "Ditinjau"
    "INTERVIEW" -> "Wawancara"
    "ACCEPTED" -> "Diterima"
    "REJECTED" -> "Ditolak"
    "WITHDRAWN" -> "Ditarik"
    else -> status
}

fun vacancyStatusToken(status: String): StatusColorToken = when (status.uppercase(Locale.ROOT)) {
    "OPEN" -> ApplyTrackStatusColors.VacancyOpen
    "CLOSED" -> ApplyTrackStatusColors.VacancyClosed
    else -> ApplyTrackStatusColors.VacancyDraft
}

fun interviewStatusToken(status: String): StatusColorToken = when (status.uppercase(Locale.ROOT)) {
    "SCHEDULED" -> ApplyTrackStatusColors.InterviewScheduled
    "COMPLETED" -> ApplyTrackStatusColors.InterviewCompleted
    "CANCELLED" -> ApplyTrackStatusColors.InterviewCancelled
    else -> ApplyTrackStatusColors.Draft
}

fun formatIsoDate(iso: String?): String {
    if (iso.isNullOrBlank()) return "-"
    return iso.take(10)
}

fun formatIsoDateTime(iso: String?): String {
    if (iso.isNullOrBlank()) return "-"
    val clean = iso.replace("T", " ").replace("Z", "")
    return if (clean.length >= 16) clean.take(16) else clean
}

fun formatBytes(bytes: Long): String {
    if (bytes <= 0) return "0 KB"
    val kb = bytes / 1024.0
    return if (kb >= 1024.0) {
        String.format(Locale.US, "%.2f MB", kb / 1024.0)
    } else {
        String.format(Locale.US, "%.0f KB", kb.coerceAtLeast(1.0))
    }
}
