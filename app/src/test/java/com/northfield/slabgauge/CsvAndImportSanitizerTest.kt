package com.northfield.slabgauge

import com.northfield.slabgauge.domain.export.BinderExportRow
import com.northfield.slabgauge.domain.export.CsvAndImportSanitizer
import com.northfield.slabgauge.domain.model.GradingCompany
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CsvAndImportSanitizerTest {
    @Test
    fun formulaPrefixesAreNeutralizedOnExportAndRestoredSafely() {
        val rows = listOf(
            BinderExportRow(
                id = 1L,
                cardName = "=CMD|'/C calc'!A0",
                setAndParallel = "+1999 Base Holo",
                binderName = "@Main",
                targetCompany = GradingCompany.PSA,
                leftPct = 51.0,
                rightPct = 49.0,
                topPct = 50.5,
                bottomPct = 49.5,
                projectedGrade = 10.0,
                declaredValue = 450.0,
                queuedForSubmission = true,
                notes = "-sharp corners",
            ),
        )
        val csv = CsvAndImportSanitizer.exportRowsToCsv(rows)
        assertTrue(csv.contains("\"'=CMD"))
        assertTrue(csv.contains("\"'+1999"))
        assertTrue(csv.contains("\"'@Main"))
        assertTrue(csv.contains("\"'-sharp"))

        val parsed = CsvAndImportSanitizer.parseImportedCsv(csv.encodeToByteArray())
        assertEquals(1, parsed.size)
        assertEquals(GradingCompany.PSA, parsed.first().targetCompany)
        assertEquals(450.0, parsed.first().declaredValue, 0.01)
    }

    @Test(expected = IllegalArgumentException::class)
    fun oversizeCsvImportIsRejected() {
        val huge = ByteArray(CsvAndImportSanitizer.MAX_IMPORT_BYTES + 1) { 'a'.code.toByte() }
        CsvAndImportSanitizer.parseImportedCsv(huge)
    }
}
