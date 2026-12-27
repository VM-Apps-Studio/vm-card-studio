package com.vmapps.cardstudio.core.engine

import com.vmapps.cardstudio.core.data.BoxStyleConfig
import com.vmapps.cardstudio.core.data.CardElement
import com.vmapps.cardstudio.core.data.DocumentSetup
import com.vmapps.cardstudio.core.data.ElementType
import com.vmapps.cardstudio.core.data.FieldMeta
import com.vmapps.cardstudio.core.data.FieldType
import com.vmapps.cardstudio.core.data.PhotoShape
import com.vmapps.cardstudio.core.data.TableConfig
import com.vmapps.cardstudio.core.data.TextStyleConfig
import java.util.UUID
import kotlin.math.roundToInt

enum class AlignEdge {
    LEFT,
    CENTER_X,
    RIGHT,
    TOP,
    CENTER_Y,
    BOTTOM
}

/**
 * Pure, UI-free editor operations: element creation, snap-to-grid movement, lock enforcement,
 * alignment, layer ordering, and render ordering.
 */
object EditorEngine {
    const val MIN_SIZE_MM = 2.0
    const val DEFAULT_GRID_MM = 1.0

    fun createDefaultElement(
        type: ElementType,
        existing: List<CardElement>,
        setup: DocumentSetup,
        displayName: String
    ): CardElement {
        val nextZ = (existing.maxOfOrNull { it.zIndex } ?: -1) + 1
        val offset = ((existing.size % 5) * 2.0)
        val baseX = (setup.safeMarginMm + offset).coerceAtMost((setup.widthMm - 10.0).coerceAtLeast(0.0))
        val baseY = (setup.safeMarginMm + offset).coerceAtMost((setup.heightMm - 8.0).coerceAtLeast(0.0))

        return when (type) {
            ElementType.STATIC_TEXT -> CardElement(
                name = displayName,
                type = type,
                xMm = baseX,
                yMm = baseY,
                widthMm = 34.0,
                heightMm = 7.0,
                zIndex = nextZ,
                text = "Institution Name",
                textStyle = TextStyleConfig(fontSizePt = 10f, bold = true)
            )
            ElementType.DYNAMIC_FIELD -> CardElement(
                name = displayName,
                type = type,
                xMm = baseX,
                yMm = baseY,
                widthMm = 36.0,
                heightMm = 6.5,
                zIndex = nextZ,
                text = "{{Name}}",
                fieldMeta = FieldMeta(key = "name_${existing.size + 1}", label = "Name", type = FieldType.TEXT, required = true)
            )
            ElementType.LABEL_VALUE -> CardElement(
                name = displayName,
                type = type,
                xMm = baseX,
                yMm = baseY,
                widthMm = 40.0,
                heightMm = 6.5,
                zIndex = nextZ,
                labelPrefix = "ID: ",
                text = "{{ID}}",
                fieldMeta = FieldMeta(key = "id_${existing.size + 1}", label = "ID", type = FieldType.TEXT, required = true)
            )
            ElementType.PHOTO -> CardElement(
                name = displayName,
                type = type,
                xMm = baseX,
                yMm = baseY,
                widthMm = 20.0,
                heightMm = 24.0,
                zIndex = nextZ,
                photoShape = PhotoShape.ROUNDED,
                boxStyle = BoxStyleConfig(borderEnabled = true, borderWidthMm = 0.3, radiusMm = 2.0, fillEnabled = true),
                fieldMeta = FieldMeta(key = "photo", label = "Photo", type = FieldType.IMAGE)
            )
            ElementType.LOGO, ElementType.SEAL -> CardElement(
                name = displayName,
                type = type,
                xMm = baseX,
                yMm = baseY,
                widthMm = 14.0,
                heightMm = 14.0,
                zIndex = nextZ,
                boxStyle = BoxStyleConfig(fillEnabled = true, radiusMm = 1.0)
            )
            ElementType.SIGNATURE -> CardElement(
                name = displayName,
                type = type,
                xMm = baseX,
                yMm = baseY,
                widthMm = 24.0,
                heightMm = 9.0,
                zIndex = nextZ,
                boxStyle = BoxStyleConfig(borderEnabled = true, borderWidthMm = 0.2)
            )
            ElementType.QR_CODE -> CardElement(
                name = displayName,
                type = type,
                xMm = baseX,
                yMm = baseY,
                widthMm = 15.0,
                heightMm = 15.0,
                zIndex = nextZ,
                text = "{{ID}}",
                fieldMeta = FieldMeta(key = "qr_data", label = "QR Data", type = FieldType.TEXT)
            )
            ElementType.BARCODE_128 -> CardElement(
                name = displayName,
                type = type,
                xMm = baseX,
                yMm = baseY,
                widthMm = 34.0,
                heightMm = 9.0,
                zIndex = nextZ,
                text = "{{ID}}",
                fieldMeta = FieldMeta(key = "barcode_data", label = "Barcode", type = FieldType.TEXT)
            )
            ElementType.AUTO_SERIAL -> CardElement(
                name = displayName,
                type = type,
                xMm = baseX,
                yMm = baseY,
                widthMm = 22.0,
                heightMm = 6.0,
                zIndex = nextZ,
                text = "SR-0001",
                fieldMeta = FieldMeta(key = "serial", label = "Serial", type = FieldType.NUMBER, format = "SR-0000")
            )
            ElementType.ISSUE_DATE -> CardElement(
                name = displayName,
                type = type,
                xMm = baseX,
                yMm = baseY,
                widthMm = 24.0,
                heightMm = 6.0,
                zIndex = nextZ,
                text = "DD/MM/YYYY",
                fieldMeta = FieldMeta(key = "issue_date", label = "Issue Date", type = FieldType.DATE, format = "DD/MM/YYYY")
            )
            ElementType.TABLE -> CardElement(
                name = displayName,
                type = type,
                xMm = baseX,
                yMm = baseY,
                widthMm = 50.0,
                heightMm = 20.0,
                zIndex = nextZ,
                boxStyle = BoxStyleConfig(borderEnabled = true, borderWidthMm = 0.25, fillEnabled = true),
                tableConfig = TableConfig()
            )
            ElementType.LINE -> CardElement(
                name = displayName,
                type = type,
                xMm = baseX,
                yMm = baseY,
                widthMm = 36.0,
                heightMm = 2.0,
                zIndex = nextZ,
                boxStyle = BoxStyleConfig(fillEnabled = true, fillColorHex = "#1A7A43")
            )
            ElementType.RECTANGLE -> CardElement(
                name = displayName,
                type = type,
                xMm = baseX,
                yMm = baseY,
                widthMm = 28.0,
                heightMm = 14.0,
                zIndex = nextZ,
                boxStyle = BoxStyleConfig(borderEnabled = true, borderWidthMm = 0.3, radiusMm = 1.5, fillEnabled = true)
            )
        }
    }

    /** Strictly respects `element.locked` — locked items never move. */
    fun moveElement(
        element: CardElement,
        targetXMm: Double,
        targetYMm: Double,
        snapGridMm: Double? = null
    ): CardElement {
        if (element.locked) return element
        val x = if (snapGridMm != null && snapGridMm > 0.0) snap(targetXMm, snapGridMm) else targetXMm
        val y = if (snapGridMm != null && snapGridMm > 0.0) snap(targetYMm, snapGridMm) else targetYMm
        return element.copy(xMm = roundMm(x), yMm = roundMm(y))
    }

    fun nudgeElement(element: CardElement, dxMm: Double, dyMm: Double): CardElement {
        if (element.locked) return element
        return element.copy(xMm = roundMm(element.xMm + dxMm), yMm = roundMm(element.yMm + dyMm))
    }

    fun resizeElement(element: CardElement, newWidthMm: Double, newHeightMm: Double): CardElement {
        if (element.locked) return element
        return element.copy(
            widthMm = roundMm(newWidthMm.coerceAtLeast(MIN_SIZE_MM)),
            heightMm = roundMm(newHeightMm.coerceAtLeast(MIN_SIZE_MM))
        )
    }

    fun alignElement(element: CardElement, edge: AlignEdge, setup: DocumentSetup): CardElement {
        if (element.locked) return element
        val margin = setup.safeMarginMm
        return when (edge) {
            AlignEdge.LEFT -> element.copy(xMm = roundMm(margin))
            AlignEdge.CENTER_X -> element.copy(xMm = roundMm((setup.widthMm - element.widthMm) / 2.0))
            AlignEdge.RIGHT -> element.copy(xMm = roundMm((setup.widthMm - margin - element.widthMm).coerceAtLeast(0.0)))
            AlignEdge.TOP -> element.copy(yMm = roundMm(margin))
            AlignEdge.CENTER_Y -> element.copy(yMm = roundMm((setup.heightMm - element.heightMm) / 2.0))
            AlignEdge.BOTTOM -> element.copy(yMm = roundMm((setup.heightMm - margin - element.heightMm).coerceAtLeast(0.0)))
        }
    }

    /** Returns elements sorted bottom-to-top strictly by zIndex (drives preview and all exports). */
    fun sortedForRender(elements: List<CardElement>): List<CardElement> =
        elements.filter { it.visible }.sortedBy { it.zIndex }

    /** Normalizes zIndex values sequentially (0..size-1). */
    fun normalizeZ(elements: List<CardElement>): List<CardElement> =
        elements.sortedBy { it.zIndex }.mapIndexed { index, el -> el.copy(zIndex = index) }

    fun moveForward(elements: List<CardElement>, elementId: String): List<CardElement> {
        val sorted = normalizeZ(elements).toMutableList()
        val idx = sorted.indexOfFirst { it.id == elementId }
        if (idx in 0 until sorted.lastIndex) {
            val item = sorted.removeAt(idx)
            sorted.add(idx + 1, item)
        }
        return sorted.mapIndexed { index, el -> el.copy(zIndex = index) }
    }

    fun moveBackward(elements: List<CardElement>, elementId: String): List<CardElement> {
        val sorted = normalizeZ(elements).toMutableList()
        val idx = sorted.indexOfFirst { it.id == elementId }
        if (idx > 0) {
            val item = sorted.removeAt(idx)
            sorted.add(idx - 1, item)
        }
        return sorted.mapIndexed { index, el -> el.copy(zIndex = index) }
    }

    fun sendToFront(elements: List<CardElement>, elementId: String): List<CardElement> {
        val sorted = normalizeZ(elements).toMutableList()
        val idx = sorted.indexOfFirst { it.id == elementId }
        if (idx >= 0) {
            val item = sorted.removeAt(idx)
            sorted.add(item)
        }
        return sorted.mapIndexed { index, el -> el.copy(zIndex = index) }
    }

    fun sendToBack(elements: List<CardElement>, elementId: String): List<CardElement> {
        val sorted = normalizeZ(elements).toMutableList()
        val idx = sorted.indexOfFirst { it.id == elementId }
        if (idx >= 0) {
            val item = sorted.removeAt(idx)
            sorted.add(0, item)
        }
        return sorted.mapIndexed { index, el -> el.copy(zIndex = index) }
    }

    fun duplicateElement(elements: List<CardElement>, elementId: String, copySuffix: String): Pair<List<CardElement>, String?> {
        val source = elements.firstOrNull { it.id == elementId } ?: return elements to null
        val newId = UUID.randomUUID().toString()
        val cloned = source.copy(
            id = newId,
            name = "${source.name} ($copySuffix)",
            xMm = roundMm(source.xMm + 2.0),
            yMm = roundMm(source.yMm + 2.0),
            locked = false,
            zIndex = (elements.maxOfOrNull { it.zIndex } ?: -1) + 1
        )
        return normalizeZ(elements + cloned) to newId
    }

    private fun snap(value: Double, step: Double): Double =
        (value / step).roundToInt() * step

    private fun roundMm(value: Double): Double =
        (value * 100.0).roundToInt() / 100.0
}

/**
 * Immutable bounded undo/redo history stack.
 */
class UndoRedoStack<T>(private val maxDepth: Int = 50) {
    private val undoStack = ArrayDeque<T>()
    private val redoStack = ArrayDeque<T>()

    val canUndo: Boolean get() = undoStack.isNotEmpty()
    val canRedo: Boolean get() = redoStack.isNotEmpty()

    fun pushSnapshot(snapshot: T) {
        if (undoStack.size >= maxDepth) undoStack.removeFirst()
        undoStack.addLast(snapshot)
        redoStack.clear()
    }

    fun undo(current: T): T? {
        if (undoStack.isEmpty()) return null
        redoStack.addLast(current)
        return undoStack.removeLast()
    }

    fun redo(current: T): T? {
        if (redoStack.isEmpty()) return null
        undoStack.addLast(current)
        return redoStack.removeLast()
    }

    fun clear() {
        undoStack.clear()
        redoStack.clear()
    }
}
