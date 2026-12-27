package com.vmapps.cardstudio.core.engine

import org.junit.Assert.assertEquals
import org.junit.Test

class ImpositionEngineTest {

    @Test
    fun fiftyCr80CardsFitTenPerA4PortraitPageTotalFivePages() {
        val config = ImpositionConfig(
            sheetPreset = SheetPreset.A4_PORTRAIT,
            marginMm = 5.0,
            gapMm = 2.0
        )
        val plan = ImpositionEngine.calculatePlan(
            cardWidthMm = 85.6,
            cardHeightMm = 54.0,
            cardCount = 50,
            config = config
        )
        assertEquals(2, plan.cols)
        assertEquals(5, plan.rows)
        assertEquals(10, plan.cardsPerPage)
        assertEquals(5, plan.totalPages)
    }

    @Test
    fun duplexMirroringAlignsLongAndShortEdge() {
        val slot = CardSlot(indexOnPage = 0, xMm = 18.4, yMm = 9.5, widthMm = 85.6, heightMm = 54.0)
        val longEdge = ImpositionEngine.mirrorSlotForDuplex(slot, 210.0, 297.0, DuplexFlipEdge.LONG_EDGE)
        assertEquals(106.0, longEdge.xMm, 0.001)
        assertEquals(9.5, longEdge.yMm, 0.001)

        val shortEdge = ImpositionEngine.mirrorSlotForDuplex(slot, 210.0, 297.0, DuplexFlipEdge.SHORT_EDGE)
        assertEquals(18.4, shortEdge.xMm, 0.001)
        assertEquals(233.5, shortEdge.yMm, 0.001)
    }

    @Test
    fun sanitizeFileNameProducesIdUnderscoreName() {
        assertEquals("0012_Aarav_Sharma.pdf", ImpositionEngine.sanitizeFileName("0012", "Aarav Sharma", "pdf"))
    }
}
