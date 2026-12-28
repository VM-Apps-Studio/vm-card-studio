package com.vmapps.cardstudio

import com.vmapps.cardstudio.core.data.CardElement
import com.vmapps.cardstudio.core.data.ElementType
import com.vmapps.cardstudio.core.engine.EditorEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class LayerEngineTest {

    private fun el(id: String, name: String, z: Int) = CardElement(
        id = id,
        name = name,
        type = ElementType.STATIC_TEXT,
        zIndex = z
    )

    @Test
    fun reorderByTopDownIds_reassignsZIndex() {
        val list = listOf(el("a", "A", 0), el("b", "B", 1), el("c", "C", 2))
        val reordered = EditorEngine.reorderByTopDownIds(list, listOf("a", "c", "b"))
        val byId = reordered.associateBy { it.id }
        assertEquals(2, byId["a"]!!.zIndex)
        assertEquals(1, byId["c"]!!.zIndex)
        assertEquals(0, byId["b"]!!.zIndex)
    }

    @Test
    fun groupWithAbove_createsAndJoinsGroup_andUngroupClearsOrphan() {
        val list = listOf(el("a", "A", 0), el("b", "B", 1), el("c", "C", 2))
        // Top-down order: c, b, a
        val grouped = EditorEngine.groupWithAbove(list, "b", "Group")
        val b = grouped.first { it.id == "b" }
        val c = grouped.first { it.id == "c" }
        assertNotNull(b.groupId)
        assertEquals(c.groupId, b.groupId)
        assertEquals("Group 1", b.groupName)

        // Rename group
        val renamed = EditorEngine.renameGroup(grouped, b.groupId!!, "Header")
        assertEquals("Header", renamed.first { it.id == "c" }.groupName)

        // Ungroup one leaves 1 -> clears orphan
        val ungrouped = EditorEngine.ungroupElement(renamed, "b")
        assertNull(ungrouped.first { it.id == "b" }.groupId)
        assertNull(ungrouped.first { it.id == "c" }.groupId)
    }
}
