package com.vmapps.cardstudio.core.engine

import com.vmapps.cardstudio.core.data.DataFieldDef
import com.vmapps.cardstudio.core.data.DocumentSetup
import com.vmapps.cardstudio.core.data.ElementType
import com.vmapps.cardstudio.core.data.HorizontalAlign
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AutoLayoutEngineTest {

    private val cr80 = DocumentSetup(widthMm = 85.6, heightMm = 54.0, safeMarginMm = 3.0)

    @Test
    fun generateFromColumns_placesPhotoQrAndTextInsideSafeArea() {
        val els = AutoLayoutEngine.generateFromColumns(
            listOf("Photo", "Name", "Class", "Roll No", "QR"),
            cr80
        )
        assertTrue(els.any { it.type == ElementType.PHOTO })
        assertTrue(els.any { it.type == ElementType.QR_CODE })
        assertEquals(3, els.count { it.type == ElementType.DYNAMIC_FIELD || it.type == ElementType.LABEL_VALUE })
        assertTrue(els.all { it.xMm >= 2.0 && it.yMm >= 2.0 })
        assertTrue(els.all { it.xMm + it.widthMm <= cr80.widthMm + 0.5 })
    }

    @Test
    fun parseSvgBlueprint_extractsPlaceholdersAndStyles() {
        val svg = """
            <svg viewBox="0 0 85.6 54" xmlns="http://www.w3.org/2000/svg">
              <rect x="4" y="10" width="18" height="22" id="photo" stroke="#14161A" fill="none" rx="2"/>
              <text x="26" y="16" font-size="4.5" fill="#1A7A43" font-weight="bold" text-anchor="start">{{name}}</text>
              <text x="42.8" y="48" font-size="3.5" fill="#555555" text-anchor="middle">School ID</text>
            </svg>
        """.trimIndent()
        val els = AutoLayoutEngine.parseSvgBlueprint(svg, cr80)
        assertEquals(3, els.size)
        assertEquals(ElementType.PHOTO, els[0].type)
        assertEquals(ElementType.DYNAMIC_FIELD, els[1].type)
        assertEquals("#1A7A43", els[1].textStyle.colorHex)
        assertTrue(els[1].textStyle.bold)
        assertEquals(ElementType.STATIC_TEXT, els[2].type)
        assertEquals(HorizontalAlign.CENTER, els[2].textStyle.horizontalAlign)
    }

    @Test
    fun parseHtmlBlueprint_convertsInlineCssUnits() {
        val html = """
            <div style="left:5mm; top:10mm; width:50mm; height:8mm; font-size:12pt; color:#000000; text-align:center;">{{roll_no}}</div>
        """.trimIndent()
        val els = AutoLayoutEngine.parseHtmlBlueprint(html, cr80)
        assertEquals(1, els.size)
        assertEquals(ElementType.DYNAMIC_FIELD, els[0].type)
        assertEquals(5.0, els[0].xMm, 0.1)
        assertEquals(10.0, els[0].yMm, 0.1)
        assertEquals(50.0, els[0].widthMm, 0.1)
        assertEquals(HorizontalAlign.CENTER, els[0].textStyle.horizontalAlign)
    }

    @Test
    fun isExactAutoMatch_handlesReorderedColumnsAndMissingFields() {
        val fields = listOf(
            DataFieldDef(key = "name", label = "Name"),
            DataFieldDef(key = "roll", label = "Roll")
        )
        assertTrue(
            AutoLayoutEngine.isExactAutoMatch(
                headers = listOf("Roll", "Extra", "Name"),
                fields = fields,
                mapping = mapOf("name" to 2, "roll" to 0)
            )
        )
        assertFalse(
            AutoLayoutEngine.isExactAutoMatch(
                headers = listOf("Name"),
                fields = fields,
                mapping = mapOf("name" to 0)
            )
        )
    }
}
