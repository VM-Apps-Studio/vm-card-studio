package com.vmapps.cardstudio.core.engine

import com.vmapps.cardstudio.core.data.CardElement
import com.vmapps.cardstudio.core.data.CardProject
import com.vmapps.cardstudio.core.data.DocumentSetup
import com.vmapps.cardstudio.core.data.ElementType
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class EditorEngineTest {

    @Test
    fun lockedElementCannotMoveOrResize() {
        val el = CardElement(
            id = "locked-1",
            name = "Logo",
            type = ElementType.LOGO,
            xMm = 10.0,
            yMm = 12.0,
            widthMm = 14.0,
            heightMm = 14.0,
            locked = true
        )
        val afterMove = EditorEngine.moveElement(el, targetXMm = 40.0, targetYMm = 30.0, snapGridMm = 1.0)
        val afterNudge = EditorEngine.nudgeElement(el, dxMm = 5.0, dyMm = -3.0)
        val afterResize = EditorEngine.resizeElement(el, newWidthMm = 25.0, newHeightMm = 25.0)

        assertEquals(10.0, afterMove.xMm, 0.001)
        assertEquals(12.0, afterMove.yMm, 0.001)
        assertEquals(10.0, afterNudge.xMm, 0.001)
        assertEquals(14.0, afterResize.widthMm, 0.001)
    }

    @Test
    fun layerOrderChangesRenderOutput() {
        val bottom = CardElement(id = "a", name = "Bottom", type = ElementType.RECTANGLE, zIndex = 0)
        val top = CardElement(id = "b", name = "Top", type = ElementType.STATIC_TEXT, zIndex = 1)
        val hidden = CardElement(id = "c", name = "Hidden", type = ElementType.LINE, zIndex = 2, visible = false)

        val initialRender = EditorEngine.sortedForRender(listOf(top, bottom, hidden))
        assertEquals(listOf("a", "b"), initialRender.map { it.id })

        val reordered = EditorEngine.sendToBack(listOf(bottom, top), "b")
        val updatedRender = EditorEngine.sortedForRender(reordered)
        assertEquals(listOf("b", "a"), updatedRender.map { it.id })
    }

    @Test
    fun templateRoundTripSerializationIsIdentical() {
        val json = Json { encodeDefaults = true; ignoreUnknownKeys = true }
        val setup = DocumentSetup()
        val el = EditorEngine.createDefaultElement(ElementType.DYNAMIC_FIELD, emptyList(), setup, "Student Name")
        val original = CardProject(id = "proj-1", name = "School ID", setup = setup, frontElements = listOf(el))

        val encoded = json.encodeToString(original)
        val decoded = json.decodeFromString<CardProject>(encoded)
        assertEquals(original, decoded)
    }

    @Test
    fun undoRedoRestoresPreviousState() {
        val stack = UndoRedoStack<Int>()
        assertFalse(stack.canUndo)
        stack.pushSnapshot(1)
        stack.pushSnapshot(2)
        assertTrue(stack.canUndo)
        assertEquals(2, stack.undo(3))
        assertEquals(1, stack.undo(2))
        assertEquals(2, stack.redo(1))
    }
}
