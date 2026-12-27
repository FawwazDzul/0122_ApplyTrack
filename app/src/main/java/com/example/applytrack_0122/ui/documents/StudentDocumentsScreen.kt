package com.example.applytrack_0122.ui.documents

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.PictureAsPdf
import androidx.compose.material.icons.outlined.UploadFile
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.applytrack_0122.data.local.PickedPdfFile
import com.example.applytrack_0122.data.remote.dto.DocumentDto
import com.example.applytrack_0122.ui.components.SoftCard
import com.example.applytrack_0122.ui.components.SoftConfirmDialog
import com.example.applytrack_0122.ui.components.SoftEmptyBlock
import com.example.applytrack_0122.ui.components.SoftErrorBlock
import com.example.applytrack_0122.ui.components.SoftFilterChipRow
import com.example.applytrack_0122.ui.components.SoftFormField
import com.example.applytrack_0122.ui.components.SoftIconBadge
import com.example.applytrack_0122.ui.components.SoftInfoBanner
import com.example.applytrack_0122.ui.components.SoftLoadingBlock
import com.example.applytrack_0122.ui.components.SoftModalOverlay
import com.example.applytrack_0122.ui.components.SoftPdfViewerModal
import com.example.applytrack_0122.ui.components.SoftPrimaryButton
import com.example.applytrack_0122.ui.components.SoftSearchBar
import com.example.applytrack_0122.ui.components.SoftStatusPill
import com.example.applytrack_0122.ui.components.formatBytes
import com.example.applytrack_0122.ui.theme.ApplyTrackSpacing
import com.example.applytrack_0122.ui.theme.ApplyTrackStatusColors
import com.example.applytrack_0122.ui.theme.ErrorRed
import com.example.applytrack_0122.ui.theme.HairlineBorder
import com.example.applytrack_0122.ui.theme.IndigoContainer
import com.example.applytrack_0122.ui.theme.IndigoPrimary
import com.example.applytrack_0122.ui.theme.OnIndigoContainer
import com.example.applytrack_0122.ui.theme.SurfaceWhite
import com.example.applytrack_0122.ui.theme.TextMuted
import com.example.applytrack_0122.ui.theme.TextPrimary
import com.example.applytrack_0122.ui.theme.TextSecondary
import kotlinx.coroutines.launch

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun StudentDocumentsScreen(
    viewModel: DocumentsViewModel,
    modifier: Modifier = Modifier
) {
    val state by viewModel.uiState.collectAsState()
    val scope = rememberCoroutineScope()

    var showUploadModal by remember { mutableStateOf(false) }
    var editingDoc by remember { mutableStateOf<DocumentDto?>(null) }
    var docToDelete by remember { mutableStateOf<DocumentDto?>(null) }

    var docTypeInput by remember { mutableStateOf("CV") }
    var fileNameInput by remember { mutableStateOf("") }
    var pickedPdf by remember { mutableStateOf<PickedPdfFile?>(null) }
    var modalError by remember { mutableStateOf<String?>(null) }

    val pdfPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        scope.launch {
            val result = viewModel.stagePickedPdf(uri)
            result.onSuccess { staged ->
                pickedPdf?.file?.delete()
                pickedPdf = staged
                if (fileNameInput.isBlank() || editingDoc == null) {
                    fileNameInput = staged.displayName
                }
                modalError = null
            }.onFailure { err ->
                modalError = err.message ?: "Berkas tidak valid. Pastikan berformat PDF maks. 10 MB."
            }
        }
    }

    LaunchedEffect(Unit) {
        viewModel.loadDocuments()
    }

    val typeFilters = listOf(
        "" to "Semua",
        "CV" to "CV",
        "PORTFOLIO" to "Portofolio"
    )

    Box(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = ApplyTrackSpacing.ScreenHorizontal, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Dokumen PDF Saya",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = TextPrimary
                    )
                    Text(
                        text = "CRUDS #3 · PDF maks. 10 MB + simpan lokal & snapshot",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }
                Button(
                    onClick = {
                        editingDoc = null
                        docTypeInput = "CV"
                        fileNameInput = ""
                        pickedPdf?.file?.delete()
                        pickedPdf = null
                        modalError = null
                        showUploadModal = true
                    },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = IndigoPrimary)
                ) {
                    Icon(Icons.Outlined.UploadFile, contentDescription = null, modifier = Modifier.size(16.dp), tint = Color.White)
                    Spacer(modifier = Modifier.size(4.dp))
                    Text("Unggah", color = Color.White, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                }
            }

            SoftSearchBar(
                value = state.searchQuery,
                onValueChange = viewModel::onSearchChanged,
                placeholder = "Cari nama berkas PDF…"
            )

            SoftFilterChipRow(
                options = typeFilters,
                selectedKey = state.selectedType,
                onSelected = viewModel::onTypeChanged
            )

            if (state.errorMessage != null) {
                SoftErrorBlock(message = state.errorMessage.orEmpty(), onRetry = viewModel::loadDocuments)
            }
            if (state.infoMessage != null) {
                SoftInfoBanner(
                    text = state.infoMessage.orEmpty(),
                    icon = Icons.Outlined.CheckCircle,
                    containerColor = ApplyTrackStatusColors.Accepted.container,
                    contentColor = ApplyTrackStatusColors.Accepted.content,
                    borderColor = ApplyTrackStatusColors.Accepted.border
                )
            }

            if (state.isLoading) {
                SoftLoadingBlock(message = "Memuat pustaka dokumen PDF…")
            } else if (state.documents.isEmpty()) {
                SoftEmptyBlock(
                    title = "Belum ada dokumen PDF",
                    subtitle = "Unggah CV dan Portofolio PDF (maks. 10 MB) untuk melamar magang.",
                    icon = Icons.Outlined.Description,
                    actionLabel = "+ Unggah PDF Pertama",
                    onAction = {
                        editingDoc = null
                        docTypeInput = "CV"
                        fileNameInput = ""
                        pickedPdf = null
                        modalError = null
                        showUploadModal = true
                    }
                )
            } else {
                state.documents.forEach { doc ->
                    val isLocal = doc.id in state.localCopyIds
                    SoftCard(modifier = Modifier.fillMaxWidth()) {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                SoftIconBadge(
                                    icon = Icons.Outlined.PictureAsPdf,
                                    containerColor = ApplyTrackStatusColors.Rejected.container,
                                    iconTint = ApplyTrackStatusColors.Rejected.content
                                )
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(
                                        text = doc.originalFileName,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = TextPrimary
                                    )
                                    Text(
                                        text = "${doc.documentType} · ${formatBytes(doc.sizeBytes)}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextSecondary
                                    )
                                }
                            }

                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                SoftStatusPill(
                                    text = doc.documentType,
                                    containerColor = IndigoContainer,
                                    contentColor = OnIndigoContainer
                                )
                                if (isLocal) {
                                    SoftStatusPill(
                                        text = "Tersimpan Lokal",
                                        containerColor = ApplyTrackStatusColors.Accepted.container,
                                        contentColor = ApplyTrackStatusColors.Accepted.content,
                                        borderColor = ApplyTrackStatusColors.Accepted.border
                                    )
                                }
                                if (doc.isArchived || doc.isSnapshotLocked) {
                                    SoftStatusPill(
                                        text = if (doc.isArchived) "Arsip Snapshot" else "Terkunci Lamaran",
                                        containerColor = ApplyTrackStatusColors.UnderReview.container,
                                        contentColor = ApplyTrackStatusColors.UnderReview.content,
                                        borderColor = ApplyTrackStatusColors.UnderReview.border
                                    )
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                OutlinedButton(
                                    onClick = { viewModel.openDocumentPdf(doc) },
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(1.dp, IndigoPrimary)
                                ) {
                                    Icon(Icons.Outlined.Visibility, contentDescription = null, tint = IndigoPrimary, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.size(6.dp))
                                    Text("Buka PDF", color = IndigoPrimary, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                                }
                                Row {
                                    if (!doc.isArchived) {
                                        IconButton(
                                            onClick = {
                                                editingDoc = doc
                                                docTypeInput = doc.documentType
                                                fileNameInput = doc.originalFileName
                                                pickedPdf?.file?.delete()
                                                pickedPdf = null
                                                modalError = null
                                                showUploadModal = true
                                            }
                                        ) {
                                            Icon(Icons.Outlined.Edit, contentDescription = "Ubah / Ganti PDF", tint = IndigoPrimary)
                                        }
                                        IconButton(onClick = { docToDelete = doc }) {
                                            Icon(Icons.Outlined.DeleteOutline, contentDescription = "Hapus / Arsipkan", tint = ErrorRed)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
        }

        // Modal Unggah / Ubah Dokumen PDF (SAF File Picker)
        SoftModalOverlay(
            visible = showUploadModal,
            title = if (editingDoc == null) "Unggah Dokumen PDF Baru" else "Ubah Metadata / Ganti PDF",
            subtitle = "Format khusus application/pdf maksimal 10 MB (disimpan lokal & privat)",
            onDismiss = {
                pickedPdf?.file?.delete()
                pickedPdf = null
                showUploadModal = false
            }
        ) {
            if (modalError != null) {
                SoftErrorBlock(message = modalError.orEmpty())
            }
            if (editingDoc?.isSnapshotLocked == true) {
                SoftInfoBanner(
                    text = "Dokumen ini sudah terikat pada lamaran terkirim. Memperbaruinya akan mengarsipkan versi lama (Immutable Snapshot) dan membuat versi aktif baru."
                )
            }

            Text("Jenis Dokumen", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold, color = TextPrimary)
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("CV", "PORTFOLIO").forEach { type ->
                    val chosen = docTypeInput == type
                    Surface(
                        onClick = { docTypeInput = type },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        color = if (chosen) IndigoPrimary else SurfaceWhite,
                        border = BorderStroke(1.dp, if (chosen) IndigoPrimary else HairlineBorder)
                    ) {
                        Box(modifier = Modifier.padding(vertical = 10.dp), contentAlignment = Alignment.Center) {
                            Text(
                                text = if (type == "CV") "CV (Wajib Lamar)" else "Portofolio",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = if (chosen) Color.White else TextSecondary
                            )
                        }
                    }
                }
            }

            SoftFormField(
                label = "Nama Tampilan Dokumen",
                value = fileNameInput,
                onValueChange = { fileNameInput = it },
                placeholder = "CV_NamaMahasiswa_2026.pdf"
            )

            OutlinedButton(
                onClick = { pdfPickerLauncher.launch(arrayOf("application/pdf")) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, IndigoPrimary)
            ) {
                Icon(Icons.Outlined.UploadFile, contentDescription = null, tint = IndigoPrimary, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.size(8.dp))
                Text(
                    text = pickedPdf?.let { "${it.displayName} (${formatBytes(it.sizeBytes)})" }
                        ?: if (editingDoc == null) "Pilih Berkas PDF dari Perangkat" else "Pilih Berkas PDF Pengganti (Opsional)",
                    color = IndigoPrimary,
                    fontWeight = FontWeight.SemiBold
                )
            }

            SoftPrimaryButton(
                text = if (editingDoc == null) "Simpan Lokal & Unggah PDF" else "Simpan Perubahan",
                loadingText = "Mengunggah…",
                isLoading = state.isMutating,
                enabled = editingDoc != null || pickedPdf != null,
                onClick = {
                    val target = editingDoc
                    if (target == null) {
                        val file = pickedPdf
                        if (file == null) {
                            modalError = "Silakan pilih berkas PDF terlebih dahulu."
                            return@SoftPrimaryButton
                        }
                        viewModel.uploadPickedPdf(docTypeInput, fileNameInput, file) {
                            pickedPdf = null
                            showUploadModal = false
                        }
                    } else {
                        viewModel.updateDocument(target.id, docTypeInput, fileNameInput, pickedPdf) {
                            pickedPdf = null
                            showUploadModal = false
                        }
                    }
                }
            )
        }

        // Konfirmasi Hapus / Arsip Dokumen (BR-14)
        SoftConfirmDialog(
            visible = docToDelete != null,
            title = "Hapus / Arsipkan Dokumen?",
            message = "Dokumen \"${docToDelete?.originalFileName.orEmpty()}\" yang sudah terikat lamaran akan diarsipkan sebagai snapshot agar riwayat lamaran tidak rusak (BR-14).",
            confirmText = "Lanjutkan",
            cancelText = "Batal",
            isDestructive = true,
            onConfirm = {
                docToDelete?.let { viewModel.deleteOrArchiveDocument(it.id) }
                docToDelete = null
            },
            onDismiss = { docToDelete = null }
        )

        // In-App PDF Renderer Viewer Modal (Local Storage & Private Download)
        SoftPdfViewerModal(
            file = state.previewFile,
            title = state.previewTitle,
            sourceBadge = state.previewSourceNote,
            onDismiss = viewModel::closePreview
        )
    }
}
