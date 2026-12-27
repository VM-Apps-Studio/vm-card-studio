package com.vmapps.cardstudio.core.engine

import com.vmapps.cardstudio.core.data.CardElement
import com.vmapps.cardstudio.core.data.ElementType
import com.vmapps.cardstudio.core.data.TableConfig
import com.vmapps.cardstudio.core.data.TextStyleConfig
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class FitToContentTest {

    @Test
    fun textBoxShrinksTightlyAroundShortText() {
        val el = CardElement(
            name = "Short",
            type = ElementType.STATIC_TEXT,
            xMm = 5.0,
            yMm = 5.0,
            widthMm = 70.0,
            heightMm = 30.0,
            text = "Ram",
            textStyle = TextStyleConfig(fontSizePt = 10f)
        )
        val fitted = EditorEngine.fitToContent(el, 85.6, 54.0)
        assertTrue(fitted.widthMm < 25.0)
        assertTrue(fitted.heightMm < 15.0)
    }

    @Test
    fun qrCodeFitsToSquare() {
        val el = CardElement(name = "QR", type = ElementType.QR_CODE, xMm = 10.0, yMm = 10.0, widthMm = 30.0, heightMm = 18.0)
        val fitted = EditorEngine.fitToContent(el, 85.6, 54.0)
        assertEquals(18.0, fitted.widthMm, 0.01)
        assertEquals(18.0, fitted.heightMm, 0.01)
    }

    @Test
    fun tableHeightFitsRowsSafely() {
        val el = CardElement(name = "T", type = ElementType.TABLE, xMm = 5.0, yMm = 10.0, widthMm = 180.0, heightMm = 180.0, tableConfig = TableConfig(rows = 3, cols = 3))
        val fitted = EditorEngine.fitToContent(el, 210.0, 297.0)
        assertTrue(fitted.heightMm < 100.0)
        assertEquals(180.0, fitted.widthMm, 0.01)
    }
}
