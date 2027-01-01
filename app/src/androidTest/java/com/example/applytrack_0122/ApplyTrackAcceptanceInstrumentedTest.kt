package com.example.applytrack_0122

import android.graphics.pdf.PdfRenderer
import android.net.Uri
import android.os.ParcelFileDescriptor
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onLast
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.example.applytrack_0122.core.session.TokenManager
import com.example.applytrack_0122.core.session.UserRole
import com.example.applytrack_0122.data.local.LocalPdfStorage
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File

/**
 * Pengujian Acceptance End-to-End (AT-01 s.d. AT-12) langsung di Android Emulator / Android Studio
 * terhadap aplikasi Compose + LocalPdfStorage + Live Laravel REST API (http://10.0.2.2:8000/api/).
 */
@RunWith(AndroidJUnit4::class)
class ApplyTrackAcceptanceInstrumentedTest {

    @get:Rule
    val composeRule = createEmptyComposeRule()

    private val minimalValidPdf = (
        "%PDF-1.4\n" +
            "1 0 obj << /Type /Catalog /Pages 2 0 R >> endobj\n" +
            "2 0 obj << /Type /Pages /Kids [3 0 R] /Count 1 >> endobj\n" +
            "3 0 obj << /Type /Page /Parent 2 0 R /MediaBox [0 0 612 792] >> endobj\n" +
            "xref\n0 4\n0000000000 65535 f \n0000000009 00000 n \n0000000058 00000 n \n0000000115 00000 n \n" +
            "trailer << /Size 4 /Root 1 0 R >>\nstartxref\n190\n%%EOF\n"
        ).toByteArray(Charsets.US_ASCII)

    @Test
    fun at05_localPdfStorageValidatesLimitsPersistsAfterRestartAndRenders() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val storage = LocalPdfStorage(context)

        // 1. Reject fake non-PDF file (FR-DOC-01)
        val fakeFile = File(context.cacheDir, "fake_test.pdf").apply {
            writeText("Bukan berkas PDF valid")
        }
        val fakeResult = storage.validateAndStagePickedPdf(Uri.fromFile(fakeFile))
        assertTrue("Fake PDF harus ditolak", fakeResult.isFailure)
        fakeFile.delete()

        // 2. Reject oversize > 10 MB PDF (FR-DOC-01)
        val bigFile = File(context.cacheDir, "oversize_test.pdf").apply {
            outputStream().use { out ->
                out.write(minimalValidPdf)
                val chunk = ByteArray(1024 * 1024) { 'A'.code.toByte() }
                repeat(11) { out.write(chunk) }
            }
        }
        val bigResult = storage.validateAndStagePickedPdf(Uri.fromFile(bigFile))
        assertTrue("PDF > 10 MB harus ditolak", bigResult.isFailure)
        bigFile.delete()

        // 3. Accept valid PDF, persist permanently, verify after fresh instance (simulates app restart — FR-DOC-02)
        val validFile = File(context.cacheDir, "valid_cv_test.pdf").apply {
            writeBytes(minimalValidPdf)
        }
        val staged = storage.validateAndStagePickedPdf(Uri.fromFile(validFile)).getOrThrow()
        val testDocId = 999_999L
        storage.persistForDocument(testDocId, staged.file, staged.displayName)
        staged.file.delete()
        validFile.delete()

        val restartedStorage = LocalPdfStorage(context)
        assertTrue("Salinan PDF lokal harus tetap ada pasca-restart", restartedStorage.hasLocalCopy(testDocId))
        val persistedFile = restartedStorage.getLocalFile(testDocId)
        assertNotNull(persistedFile)

        // 4. Verify Android built-in PdfRenderer opens the local copy cleanly
        ParcelFileDescriptor.open(persistedFile!!, ParcelFileDescriptor.MODE_READ_ONLY).use { pfd ->
            PdfRenderer(pfd).use { renderer ->
                assertEquals(1, renderer.pageCount)
            }
        }

        restartedStorage.removeLocalCopy(testDocId)
        assertFalse(restartedStorage.hasLocalCopy(testDocId))
    }

    @Test
    fun seniorUx_rememberedEmailAndReducedMotionPersistAcrossLogout() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val tokenManager = TokenManager(context)
        val prevReduced = tokenManager.isReducedMotionEnabled()

        tokenManager.saveSession(
            accessToken = "dummy-access",
            refreshToken = "dummy-refresh",
            role = UserRole.STUDENT,
            userId = 1L,
            userName = "Test User",
            userEmail = "student@applytrack.test"
        )
        tokenManager.setReducedMotionEnabled(true)
        assertTrue(tokenManager.isLoggedIn())

        tokenManager.clearSession()
        assertFalse("Token wajib bersih setelah logout", tokenManager.isLoggedIn())
        assertEquals("student@applytrack.test", tokenManager.getLastLoginEmail())
        assertTrue("Reduced Motion harus persisten", tokenManager.isReducedMotionEnabled())

        tokenManager.setReducedMotionEnabled(prevReduced)
    }

    @Test
    fun at01_to_at12_liveStudentAndRecruiterComposeWalkthrough() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        TokenManager(context).clearSession()

        ActivityScenario.launch(MainActivity::class.java).use {
            // === STUDENT FLOW ===
            waitForText("Demo Student")
            composeRule.onNodeWithText("Demo Student").performClick()
            composeRule.onNodeWithText("Masuk").performClick()

            // Student Bento Dashboard + Floating Nav Bar
            waitForText("Halo, Muhammad", timeoutMs = 15_000)
            composeRule.onNodeWithText("Lowongan").assertIsDisplayed()
            composeRule.onNodeWithText("Lamaran").assertIsDisplayed()
            composeRule.onNodeWithText("Dokumen").assertIsDisplayed()
            composeRule.onNodeWithText("Profil").assertIsDisplayed()

            // Tab Lowongan -> Cek Fallback FR-MATCH-03 pada Mobile QA (General)
            composeRule.onNodeWithText("Lowongan").performClick()
            waitForText("Mobile QA & Release Intern (General)", timeoutMs = 12_000)
            composeRule.onNodeWithText("Mobile QA & Release Intern (General)").performScrollTo().performClick()
            waitForText("Kecocokan Skill (Berbasis Katalog)", timeoutMs = 12_000)
            waitForText("belum dapat dihitung", substring = true, timeoutMs = 8_000)
            composeRule.onNodeWithContentDescription("Kembali").performClick()

            // Tab Lamaran -> Buka Detail Android Intern (Timeline, Feedback Read-Only, Jadwal)
            waitForText("Lamaran")
            composeRule.onNodeWithText("Lamaran").performClick()
            waitForText("Android Developer Intern (Jetpack Compose)", timeoutMs = 12_000)
            composeRule.onNodeWithText("Android Developer Intern (Jetpack Compose)").performClick()
            waitForText("Feedback Recruiter (Read-Only)", timeoutMs = 12_000)
            composeRule.onNodeWithText("Timeline Riwayat Status").performScrollTo().assertIsDisplayed()
            composeRule.onNodeWithContentDescription("Kembali").performClick()

            // Tab Dokumen -> Buka PDF In-App Viewer (FR-DOC-02 & FR-DOC-05)
            waitForText("Dokumen")
            composeRule.onNodeWithText("Dokumen").performClick()
            waitForText("CV_Muhammad_Fawwaz_2026.pdf", timeoutMs = 12_000)
            composeRule.onAllNodesWithText("Buka PDF").onFirst().performClick()
            waitForText("Tutup Pratinjau PDF", timeoutMs = 12_000)
            composeRule.onNodeWithText("Tutup Pratinjau PDF").performClick()

            // Tab Profil -> CRUDS #1 Skill + Logout -> Remembered Email
            composeRule.onNodeWithText("Profil").performClick()
            waitForText("Keterampilan Saya", substring = true, timeoutMs = 12_000)
            composeRule.onNodeWithText("Keluar").performClick()
            waitForText("Konfirmasi Logout", timeoutMs = 5_000)
            composeRule.onAllNodesWithText("Keluar").onLast().performClick()

            // Verifikasi kembali ke Login + lencana Email terakhir diingat (@ux.kia)
            waitForText("Email terakhir diingat", timeoutMs = 10_000)

            // === RECRUITER FLOW ===
            composeRule.onNodeWithText("Demo Recruiter").performClick()
            composeRule.onNodeWithText("Masuk").performClick()

            waitForText("Halo, Raka", timeoutMs = 15_000)
            waitForText("PT Nusantara Digital Karya", timeoutMs = 10_000)

            // Origin-Anchored Quick Menu (Reel #2 & #3)
            composeRule.onNodeWithContentDescription("Menu cepat").performClick()
            waitForText("AKSI CEPAT", timeoutMs = 5_000)
            composeRule.onNodeWithText("Hemat Gerak").assertIsDisplayed()
            composeRule.onNodeWithText("Muat Ulang Dasbor").performClick()

            // Tab Lowongan Recruiter (CRUDS #2)
            composeRule.onNodeWithText("Lowongan").performClick()
            waitForText("Kelola Lowongan", timeoutMs = 10_000)

            // Tab Pelamar Recruiter (CRUDS #4 + State Machine + Feedback)
            composeRule.onNodeWithText("Pelamar").performClick()
            waitForText("Aisyah Putri Rahmawati", timeoutMs = 12_000)
            composeRule.onNodeWithText("Aisyah Putri Rahmawati").performClick()
            waitForText("Perbarui Status Seleksi", timeoutMs = 12_000)
            composeRule.onNodeWithText("Beri Feedback Terstruktur").performScrollTo().assertIsDisplayed()
            composeRule.onNodeWithContentDescription("Kembali").performClick()

            // Tab Wawancara Recruiter (CRUDS #5)
            waitForText("Wawancara")
            composeRule.onNodeWithContentDescription("Wawancara").performClick()
            waitForText("Jadwal Wawancara", timeoutMs = 10_000)

            // Tab Perusahaan (1 Recruiter = 1 Company)
            composeRule.onNodeWithContentDescription("Perusahaan").performClick()
            waitForText("1 RECRUITER = 1 COMPANY", timeoutMs = 12_000)
        }
    }

    private fun waitForText(text: String, substring: Boolean = false, timeoutMs: Long = 10_000) {
        composeRule.waitUntil(timeoutMs) {
            composeRule.onAllNodes(hasText(text, substring = substring))
                .fetchSemanticsNodes().isNotEmpty()
        }
    }
}
