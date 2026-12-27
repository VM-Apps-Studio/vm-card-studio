package com.vmapps.cardstudio.core.engine

import com.vmapps.cardstudio.core.data.CardElement
import com.vmapps.cardstudio.core.data.CardProject
import com.vmapps.cardstudio.core.data.ElementType
import com.vmapps.cardstudio.core.data.TextStyleConfig
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class InlineMergeAndCurveTest {

    @Test
    fun extractDynamicFields_findsInlineTokensInsideLetterParagraph() {
        val letter = CardElement(
            name = "Letter Body",
            type = ElementType.STATIC_TEXT,
            text = "Dear {{name}}, S/o {{father_name}}, mobile {{mobile}}. Repeat {{name}}.",
            textStyle = TextStyleConfig(maxLines = 8)
        )
        val project = CardProject(
            name = "Sample Letter",
            frontElements = listOf(letter)
        )
        val fields = DataMergeEngine.extractDynamicFields(project)
        val keys = fields.map { it.key }
        assertEquals(listOf("name", "father_name", "mobile"), keys)
    }

    @Test
    fun textStyleConfig_defaultCurveAngleIsZero() {
        val style = TextStyleConfig()
        assertEquals(0f, style.curveAngleDeg, 0.001f)
        val curved = style.copy(curveAngleDeg = 120f)
        assertTrue(curved.curveAngleDeg > 0f)
    }
}
