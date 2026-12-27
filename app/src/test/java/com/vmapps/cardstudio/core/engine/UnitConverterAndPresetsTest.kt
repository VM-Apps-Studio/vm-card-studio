package com.vmapps.cardstudio.core.engine

import com.vmapps.cardstudio.core.data.Orientation
import com.vmapps.cardstudio.core.data.PageSizePreset
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class UnitConverterAndPresetsTest {

    @Test
    fun cr80At300DpiMatches1011x638() {
        val dims = DocumentPresets.dimensionsFor(PageSizePreset.CR80, Orientation.LANDSCAPE)
        assertEquals(85.6, dims.widthMm, 0.001)
        assertEquals(54.0, dims.heightMm, 0.001)
        assertEquals(1011, UnitConverter.mmToPx(dims.widthMm, 300))
        assertEquals(638, UnitConverter.mmToPx(dims.heightMm, 300))
    }

    @Test
    fun backgroundAnalyzerFlagsLowDpiAndAspectMismatch() {
        val lowDpi = BackgroundAnalyzer.analyze(
            imageWidthPx = 500,
            imageHeightPx = 500,
            targetWidthMm = 85.6,
            targetHeightMm = 54.0
        )
        assertTrue(lowDpi.isLowDpi)
        assertTrue(lowDpi.isAspectMismatch)

        val sharp = BackgroundAnalyzer.analyze(
            imageWidthPx = 1011,
            imageHeightPx = 638,
            targetWidthMm = 85.6,
            targetHeightMm = 54.0
        )
        assertFalse(sharp.isLowDpi)
        assertFalse(sharp.isAspectMismatch)
    }
}
