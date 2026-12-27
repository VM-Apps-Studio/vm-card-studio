package com.vmapps.cardstudio.core.data

import com.vmapps.cardstudio.core.engine.ImpositionConfig
import com.vmapps.cardstudio.core.engine.ImpositionEngine
import com.vmapps.cardstudio.core.engine.MarksheetConfig
import com.vmapps.cardstudio.core.engine.MarksheetEngine
import com.vmapps.cardstudio.core.engine.SheetPreset
import com.vmapps.cardstudio.core.engine.SubjectSpec
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ReleaseBackupAndScaleTest {

    @Test
    fun backupEraseRestoreRoundTripPreservesProjectsAndRecords() {
        val records = listOf(
            CardRecord(uniqueKey = "0001", values = mapOf("id" to "0001", "name" to "Aarav Sharma")),
            CardRecord(uniqueKey = "0002", values = mapOf("id" to "0002", "name" to "Priya Verma"))
        )
        val project = CardProject(
            name = "Class 10 ID Cards",
            records = records
        )
        val encoded = BackupCodec.encode(listOf(project), appVersion = "0.7.0", nowMs = 1766800000000L)

        // Simulate erase all in memory
        var store: List<CardProject> = emptyList()
        assertEquals(0, store.size)

        // Restore from preview
        val preview = BackupCodec.decodePreview(encoded).getOrThrow()
        assertEquals(1, preview.projectCount)
        assertEquals(2, preview.totalRecordCount)
        store = preview.bundle.projects

        assertEquals(1, store.size)
        assertEquals("Class 10 ID Cards", store.first().name)
        assertEquals("0001", store.first().records.first().uniqueKey)
        assertEquals("Priya Verma", store.first().records.last().values["name"])
    }

    @Test
    fun scale500RecordsImpositionAndMarksheet() {
        val records = (1..500).map { i ->
            val key = i.toString().padStart(4, '0')
            CardRecord(
                uniqueKey = key,
                values = mapOf("id" to key, "name" to "Student $i")
            )
        }
        assertEquals(500, records.size)

        // 500 CR80 landscape cards (85.6 × 54 mm) on A4 portrait (210 × 297 mm), 5 mm margin, 2 mm gap
        val plan = ImpositionEngine.calculatePlan(
            cardWidthMm = 85.6,
            cardHeightMm = 54.0,
            cardCount = records.size,
            config = ImpositionConfig(sheetPreset = SheetPreset.A4_PORTRAIT, marginMm = 5.0, gapMm = 2.0)
        )
        assertEquals(10, plan.cardsPerPage)
        assertEquals(50, plan.totalPages)

        val msCfg = MarksheetConfig(
            subjects = listOf(
                SubjectSpec(key = "math", label = "Math", maxMarks = 50.0, passMarks = 17.0),
                SubjectSpec(key = "sci", label = "Science", maxMarks = 50.0, passMarks = 17.0)
            )
        )
        val results = records.map {
            MarksheetEngine.calculate(mapOf("math" to "45", "sci" to "30"), msCfg)
        }
        assertTrue(results.all { it.totalObtained == 75.0 && it.percentage == 75.0 })
    }
}
