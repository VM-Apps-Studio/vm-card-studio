package com.vmapps.cardstudio.core.engine

import com.vmapps.cardstudio.core.data.CardElement
import com.vmapps.cardstudio.core.data.ElementType
import com.vmapps.cardstudio.core.data.HorizontalAlign
import com.vmapps.cardstudio.core.data.TableConfig
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class TableEngineTest {

    @Test
    fun addAndRemoveRowAndColRespectBounds() {
        var t = TableEngine.ensureTable(TableConfig(rows = 2, cols = 2, cells = emptyList()))
        assertEquals(2, t.rows)
        assertEquals(2, t.cols)

        t = TableEngine.addRow(t)
        assertEquals(3, t.rows)
        assertEquals(3, t.cells.size)

        t = TableEngine.addCol(t)
        assertEquals(3, t.cols)
        assertTrue(t.cells.all { it.size == 3 })

        repeat(10) { t = TableEngine.removeRow(t) }
        repeat(10) { t = TableEngine.removeCol(t) }
        assertEquals(TableEngine.MIN_ROWS, t.rows)
        assertEquals(TableEngine.MIN_COLS, t.cols)
    }

    @Test
    fun mergeSplitAndCoverageWorkCleanly() {
        var t = TableEngine.ensureTable(TableConfig(rows = 3, cols = 3))
        t = TableEngine.selectCell(t, 0, 0)
        t = TableEngine.mergeRight(t)
        assertEquals(2, TableEngine.spanFor(t, 0, 0).colSpan)
        assertTrue(TableEngine.isCoveredBySpan(t, 0, 1))
        assertFalse(TableEngine.isCoveredBySpan(t, 0, 2))

        t = TableEngine.mergeDown(t)
        assertEquals(2, TableEngine.spanFor(t, 0, 0).rowSpan)
        assertTrue(TableEngine.isCoveredBySpan(t, 1, 0))
        assertTrue(TableEngine.isCoveredBySpan(t, 1, 1))

        t = TableEngine.splitSelected(t)
        assertEquals(1, TableEngine.spanFor(t, 0, 0).colSpan)
        assertEquals(1, TableEngine.spanFor(t, 0, 0).rowSpan)
        assertFalse(TableEngine.isCoveredBySpan(t, 0, 1))
    }

    @Test
    fun rowHeightAndColWidthWeightsRespectLimits() {
        var t = TableEngine.ensureTable(TableConfig(rows = 3, cols = 3))
        t = TableEngine.selectCell(t, 1, 2)
        t = TableEngine.adjustRowWeight(t, 0.5f)
        assertEquals(1.5f, t.rowWeights[1], 0.01f)

        t = TableEngine.adjustColWeight(t, -0.3f)
        assertEquals(0.7f, t.colWeights[2], 0.01f)

        repeat(20) { t = TableEngine.adjustRowWeight(t, -1f) }
        assertEquals(TableEngine.MIN_WEIGHT, t.rowWeights[1], 0.01f)
    }

    @Test
    fun updateCellAndStylesWorkCleanly() {
        var t = TableEngine.ensureTable(TableConfig())
        t = TableEngine.updateCell(t, 1, 2, "{{maths_score}}")
        assertEquals("{{maths_score}}", t.cells[1][2])

        t = TableEngine.toggleHeaderRow(t)
        assertFalse(t.headerRow)

        t = TableEngine.toggleBorder(t)
        assertFalse(t.borderEnabled)

        t = TableEngine.setBorderColor(t, "#1A7A43")
        assertTrue(t.borderEnabled)
        assertEquals("#1A7A43", t.borderColorHex)

        t = TableEngine.setCellAlign(t, HorizontalAlign.START)
        assertEquals(HorizontalAlign.START, t.cellAlign)
    }

    @Test
    fun fitToWidthCentersWithMargins() {
        val el = CardElement(name = "Marks", type = ElementType.TABLE, xMm = 20.0, yMm = 40.0, widthMm = 50.0, heightMm = 30.0)
        val fitted = TableEngine.fitToWidth(el, canvasWidthMm = 210.0, marginMm = 10.0)
        assertEquals(10.0, fitted.xMm, 0.01)
        assertEquals(190.0, fitted.widthMm, 0.01)
    }
}
