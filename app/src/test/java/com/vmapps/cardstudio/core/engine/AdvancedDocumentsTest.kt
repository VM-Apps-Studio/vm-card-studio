package com.vmapps.cardstudio.core.engine

import com.vmapps.cardstudio.core.data.CardRecord
import com.vmapps.cardstudio.core.data.ConditionalStyleRule
import com.vmapps.cardstudio.core.data.StarterTemplates
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AdvancedDocumentsTest {

    @Test
    fun marksheet45of50And30of50Give75And75Percent() {
        val subjects = listOf(
            SubjectSpec("s1", "Math", maxMarks = 50.0, passMarks = 17.0),
            SubjectSpec("s2", "Science", maxMarks = 50.0, passMarks = 17.0)
        )
        val result = MarksheetEngine.calculate(subjects, mapOf("s1" to "45", "s2" to "30"))
        assertEquals(75.0, result.totalObtained, 0.001)
        assertEquals(100.0, result.totalMax, 0.001)
        assertEquals("75.00%", result.formattedPercentage)
        assertEquals("A", result.grade)
        assertEquals("Pass", result.status)
        assertTrue(result.errors.isEmpty())
    }

    @Test
    fun marksheetFlagsOverMaxAndHandlesAbsent() {
        val subjects = listOf(
            SubjectSpec("s1", "Math", maxMarks = 50.0, passMarks = 17.0),
            SubjectSpec("s2", "English", maxMarks = 50.0, passMarks = 17.0)
        )
        val res = MarksheetEngine.calculate(subjects, mapOf("s1" to "55", "s2" to "AB"))
        assertTrue(res.errors.isNotEmpty())
        assertEquals(listOf("English"), res.absentSubjects)
        assertEquals("Fail", res.status)
    }

    @Test
    fun conditionalStyleMatchesFailInRed() {
        val rules = listOf(
            ConditionalStyleRule("Fail", textColorHex = "#C5221F", bold = true),
            ConditionalStyleRule("Pass", textColorHex = "#1A7A43", bold = true)
        )
        val rule = MarksheetEngine.resolveConditionalStyle("fail", rules)
        assertEquals("#C5221F", rule?.textColorHex)
    }

    @Test
    fun serialsNeverReuseAndDuplicatesWarned() {
        val existing = listOf(
            IssueRegisterEntry("27/12/2026", "School ID", "0012", "Aarav", "SR-0001", "PDF")
        )
        assertEquals("SR-0002", IssueRegisterEngine.nextUnusedSerial(existing))
        assertTrue(IssueRegisterEngine.findDuplicates(existing, "SR-0001", "0099").isNotEmpty())
        assertFalse(IssueRegisterEngine.findDuplicates(existing, "SR-0002", "0099").isNotEmpty())
    }

    @Test
    fun qrPayloadAndStarterTemplatesWork() {
        val rec = CardRecord(uniqueKey = "0012", values = mapOf("id" to "0012", "name" to "Aarav"))
        assertEquals("id=0012|name=Aarav", IssueRegisterEngine.buildQrPayload(rec, listOf("id", "name")))
        StarterTemplates.StarterKind.entries.forEach { kind ->
            val project = StarterTemplates.build(kind)
            assertTrue(project.frontElements.isNotEmpty())
        }
    }
}
