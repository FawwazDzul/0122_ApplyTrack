package com.example.applytrack_0122

import com.example.applytrack_0122.data.local.LocalPdfStorage
import com.example.applytrack_0122.ui.components.applicationStatusLabel
import com.example.applytrack_0122.ui.components.formatBytes
import com.example.applytrack_0122.ui.components.formatIsoDate
import com.example.applytrack_0122.ui.components.formatIsoDateTime
import org.junit.Assert.assertEquals
import org.junit.Test

class ApplyTrackFeatureHelpersTest {

    @Test
    fun allSevenApplicationStatusesMapToExpectedLabels() {
        assertEquals("Draft", applicationStatusLabel("DRAFT"))
        assertEquals("Terkirim", applicationStatusLabel("SUBMITTED"))
        assertEquals("Ditinjau", applicationStatusLabel("UNDER_REVIEW"))
        assertEquals("Wawancara", applicationStatusLabel("INTERVIEW"))
        assertEquals("Diterima", applicationStatusLabel("ACCEPTED"))
        assertEquals("Ditolak", applicationStatusLabel("REJECTED"))
        assertEquals("Ditarik", applicationStatusLabel("WITHDRAWN"))
    }

    @Test
    fun pdfLimitMatchesSrsTenMegabytes() {
        assertEquals(10L * 1024L * 1024L, LocalPdfStorage.MAX_PDF_BYTES)
    }

    @Test
    fun dateAndByteFormattersHandleNullAndValidValues() {
        assertEquals("-", formatIsoDate(null))
        assertEquals("2026-12-27", formatIsoDate("2026-12-27T10:30:00.000000Z"))
        assertEquals("2026-12-27 10:30", formatIsoDateTime("2026-12-27T10:30:00.000000Z"))
        assertEquals("0 KB", formatBytes(0))
        assertEquals("2.00 MB", formatBytes(2L * 1024L * 1024L))
    }
}
