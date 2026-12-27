package com.vmapps.cardstudio.core.engine

import com.vmapps.cardstudio.core.data.CardElement
import com.vmapps.cardstudio.core.data.CardProject
import com.vmapps.cardstudio.core.data.CardRecord
import com.vmapps.cardstudio.core.data.ElementType
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ExtraFormatRendererTest {

    private val sampleProject = CardProject(
        name = "School ID",
        frontElements = listOf(
            CardElement(
                name = "School",
                type = ElementType.STATIC_TEXT,
                xMm = 4.0,
                yMm = 4.0,
                widthMm = 60.0,
                heightMm = 8.0,
                text = "क्षत्रिय विद्यालय"
            ),
            CardElement(
                name = "Student",
                type = ElementType.DYNAMIC_FIELD,
                xMm = 4.0,
                yMm = 14.0,
                widthMm = 60.0,
                heightMm = 8.0,
                text = "{{name}}"
            )
        )
    )
    private val sampleRecord = CardRecord(uniqueKey = "0012", values = mapOf("name" to "Aarav"))

    @Test
    fun svgIsSelfContainedAndPreservesDevanagari() {
        val svg = ExtraFormatRenderer.renderSvg(sampleProject, com.vmapps.cardstudio.core.data.PageSide.FRONT, sampleRecord)
        assertTrue(svg.contains("width=\"85.6mm\""))
        assertTrue(svg.contains("क्षत्रिय विद्यालय"))
        assertTrue(svg.contains("Aarav"))
        assertFalse(svg.contains("http://cdn"))
        assertFalse(svg.contains("https://"))
    }

    @Test
    fun htmlIsSelfContainedAndPrintReadyOffline() {
        val html = ExtraFormatRenderer.renderHtml(sampleProject, com.vmapps.cardstudio.core.data.PageSide.FRONT, sampleRecord)
        assertTrue(html.contains("@page { size: 85.6mm 54.0mm; margin: 0; }"))
        assertTrue(html.contains("क्षत्रिय विद्यालय"))
        assertTrue(html.contains("Aarav"))
        assertFalse(html.contains("<script"))
        assertFalse(html.contains("https://"))
    }
}
