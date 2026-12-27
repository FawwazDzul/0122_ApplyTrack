package com.example.applytrack_0122.data.local

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import java.io.File
import java.io.InputStream

data class PickedPdfFile(
    val file: File,
    val displayName: String,
    val sizeBytes: Long
)

/**
 * Penyimpanan berkas PDF lokal pada penyimpanan internal aplikasi Android (context.filesDir).
 * Memenuhi SRS FR-DOC-01 (validasi MIME/header %PDF- & maks. 10 MB) dan FR-DOC-02 (persisten pasca-restart).
 * Tidak menggunakan Room DB sesuai ketentuan Pedoman PAM 2026.
 */
class LocalPdfStorage(private val context: Context) {

    companion object {
        const val MAX_PDF_BYTES: Long = 10L * 1024L * 1024L // 10 MB
        private const val PREFS_NAME = "applytrack_local_pdfs"
        private const val PDF_DIR_NAME = "applytrack_pdfs"
        private const val PREVIEW_DIR_NAME = "preview_pdfs"
    }

    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val pdfDir: File
        get() = File(context.filesDir, PDF_DIR_NAME).apply { mkdirs() }

    private val previewDir: File
        get() = File(context.cacheDir, PREVIEW_DIR_NAME).apply { mkdirs() }

    /**
     * Validasi berkas dari Android Storage Access Framework (SAF) dan salin sementara untuk diunggah.
     */
    fun validateAndStagePickedPdf(uri: Uri): Result<PickedPdfFile> {
        return runCatching {
            val resolver = context.contentResolver
            val mime = resolver.getType(uri)?.lowercase().orEmpty()
            var displayName = "dokumen.pdf"
            var reportedSize = -1L

            resolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME, OpenableColumns.SIZE), null, null, null)?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val nameIdx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    val sizeIdx = cursor.getColumnIndex(OpenableColumns.SIZE)
                    if (nameIdx >= 0) {
                        displayName = cursor.getString(nameIdx)?.takeIf { it.isNotBlank() } ?: displayName
                    }
                    if (sizeIdx >= 0 && !cursor.isNull(sizeIdx)) {
                        reportedSize = cursor.getLong(sizeIdx)
                    }
                }
            }

            if (mime.isNotBlank() && mime != "application/pdf" && !displayName.endsWith(".pdf", ignoreCase = true)) {
                throw IllegalArgumentException("Hanya berkas berformat PDF (application/pdf) yang diizinkan.")
            }

            if (reportedSize > MAX_PDF_BYTES) {
                throw IllegalArgumentException("Ukuran berkas PDF melebihi batas maksimal 10 MB.")
            }

            val staged = File(previewDir, "staged_${System.currentTimeMillis()}.pdf")
            var totalBytes = 0L

            resolver.openInputStream(uri)?.use { input ->
                staged.outputStream().use { output ->
                    val buffer = ByteArray(8192)
                    var read: Int
                    while (input.read(buffer).also { read = it } != -1) {
                        totalBytes += read
                        if (totalBytes > MAX_PDF_BYTES) {
                            staged.delete()
                            throw IllegalArgumentException("Ukuran berkas PDF melebihi batas maksimal 10 MB.")
                        }
                        output.write(buffer, 0, read)
                    }
                }
            } ?: throw IllegalArgumentException("Gagal membaca berkas dari perangkat.")

            if (totalBytes < 5 || !hasPdfMagicHeader(staged)) {
                staged.delete()
                throw IllegalArgumentException("Isi berkas bukan dokumen PDF yang valid (%PDF-).")
            }

            val normalizedName = if (displayName.endsWith(".pdf", ignoreCase = true)) displayName else "$displayName.pdf"
            PickedPdfFile(file = staged, displayName = normalizedName, sizeBytes = totalBytes)
        }
    }

    /**
     * Simpan salinan permanen di internal storage agar terbaca ulang pasca-restart (FR-DOC-02).
     */
    fun persistForDocument(documentId: Long, sourceFile: File, displayName: String): File {
        val safeName = displayName.replace(Regex("[^a-zA-Z0-9._-]"), "_")
        val target = File(pdfDir, "doc_${documentId}_$safeName")
        sourceFile.copyTo(target, overwrite = true)
        prefs.edit().putString(keyFor(documentId), target.name).apply()
        return target
    }

    fun persistStreamForDocument(documentId: Long, input: InputStream, displayName: String, permanent: Boolean): File {
        val safeName = displayName.replace(Regex("[^a-zA-Z0-9._-]"), "_")
        val dir = if (permanent) pdfDir else previewDir
        val target = File(dir, "doc_${documentId}_$safeName")
        input.use { src ->
            target.outputStream().use { dst ->
                src.copyTo(dst)
            }
        }
        if (permanent) {
            prefs.edit().putString(keyFor(documentId), target.name).apply()
        }
        return target
    }

    fun getLocalFile(documentId: Long): File? {
        val filename = prefs.getString(keyFor(documentId), null) ?: return null
        val file = File(pdfDir, filename)
        return if (file.exists() && file.length() > 0) file else null
    }

    fun hasLocalCopy(documentId: Long): Boolean = getLocalFile(documentId) != null

    fun removeLocalCopy(documentId: Long) {
        getLocalFile(documentId)?.delete()
        prefs.edit().remove(keyFor(documentId)).apply()
    }

    private fun keyFor(documentId: Long): String = "doc_file_$documentId"

    private fun hasPdfMagicHeader(file: File): Boolean {
        val header = ByteArray(5)
        val count = file.inputStream().use { it.read(header) }
        return count == 5 && String(header, Charsets.US_ASCII) == "%PDF-"
    }
}
