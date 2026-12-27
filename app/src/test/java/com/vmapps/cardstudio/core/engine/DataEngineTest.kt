package com.vmapps.cardstudio.core.engine

import com.vmapps.cardstudio.core.data.CardRecord
import com.vmapps.cardstudio.core.data.DataFieldDef
import com.vmapps.cardstudio.core.data.FieldType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class DataEngineTest {

    private val fields = listOf(
        DataFieldDef(key = "id", label = "ID", type = FieldType.TEXT, required = true, isIdField = true),
        DataFieldDef(key = "name", label = "Name", type = FieldType.TEXT, required = true),
        DataFieldDef(key = "dob", label = "DOB", type = FieldType.DATE, required = false),
        DataFieldDef(key = "photo", label = "Photo", type = FieldType.IMAGE, required = false)
    )

    @Test
    fun csvPreservesLeadingZerosAndDates() {
        val csv = DataMergeEngine.generateCsvTemplate(fields)
        val parsed = DataMergeEngine.parseCsv(csv)
        assertEquals(listOf("id", "name", "dob", "photo"), parsed.headers)
        assertEquals("0012", parsed.rows[0][0])
        assertEquals("27/12/2026", parsed.rows[0][2])
    }

    @Test
    fun xlsxRoundTripPreservesLeadingZerosAndDates() {
        val bytes = DataMergeEngine.generateXlsxTemplateBytes(fields)
        val parsed = DataMergeEngine.parseXlsx(bytes)
        assertEquals(listOf("id", "name", "dob", "photo"), parsed.headers)
        assertEquals("0012", parsed.rows[0][0])
        assertEquals("27/12/2026", parsed.rows[0][2])
    }

    @Test
    fun validates50RowsDetectsDuplicatesAndMissingPhotos() {
        val records = (1..50).map { i ->
            val id = if (i == 50) "0001" else i.toString().padStart(4, '0')
            CardRecord(
                uniqueKey = id,
                values = mapOf("id" to id, "name" to "Student $i", "dob" to "27/12/2026"),
                photoKey = if (i <= 48) id else null
            )
        }
        val photos = (1..48).map { it.toString().padStart(4, '0') }.toSet()
        val summary = DataMergeEngine.validateRecords(records, fields, photos)
        assertEquals(50, summary.totalRows)
        assertTrue(summary.duplicateCount >= 2)
        assertEquals(1, summary.missingPhotoCount)
    }

    @Test
    fun photoKeyMatchingIsCaseInsensitive() {
        assertEquals("0012", DataMergeEngine.normalizePhotoKey("0012.JPG"))
        assertEquals("abc_9", DataMergeEngine.normalizePhotoKey("folder/ABC_9.png"))
    }
}
