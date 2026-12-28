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

    /** Reassigns zIndex sequentially from a top-down (front-most first) list of element IDs. */
    fun reorderByTopDownIds(elements: List<CardElement>, topDownIds: List<String>): List<CardElement> {
        val byId = elements.associateBy { it.id }
        val orderedTopDown = topDownIds.mapNotNull { byId[it] }
        val missing = elements.filterNot { it.id in topDownIds }.sortedByDescending { it.zIndex }
        val combinedBottomUp = (orderedTopDown + missing).reversed()
        return combinedBottomUp.mapIndexed { index, el -> el.copy(zIndex = index) }
    }

    /** Groups elementId with the layer immediately above it in top-down zIndex order. */
    fun groupWithAbove(
        elements: List<CardElement>,
        elementId: String,
        defaultGroupPrefix: String
    ): List<CardElement> {
        val topDown = elements.sortedByDescending { it.zIndex }
        val idx = topDown.indexOfFirst { it.id == elementId }
        if (idx <= 0) return elements
        val above = topDown[idx - 1]
        val existingGroupId = above.groupId
        if (existingGroupId != null) {
            return elements.map { el ->
                if (el.id == elementId) el.copy(groupId = existingGroupId, groupName = above.groupName) else el
            }
        }
        val existingNumbers = elements.mapNotNull { it.groupName }
            .filter { it.startsWith("$defaultGroupPrefix ") }
            .mapNotNull { it.removePrefix("$defaultGroupPrefix ").trim().toIntOrNull() }
        val nextNum = (existingNumbers.maxOrNull() ?: 0) + 1
        val newGroupId = UUID.randomUUID().toString()
        val newGroupName = "$defaultGroupPrefix $nextNum"
        return elements.map { el ->
            if (el.id == elementId || el.id == above.id) {
                el.copy(groupId = newGroupId, groupName = newGroupName)
            } else {
                el
            }
        }
    }

    /** Removes elementId from its group; clears any remaining single-item orphan group. */
    fun ungroupElement(elements: List<CardElement>, elementId: String): List<CardElement> {
        val target = elements.firstOrNull { it.id == elementId } ?: return elements
        val oldGroupId = target.groupId ?: return elements
        val updated = elements.map { el ->
            if (el.id == elementId) el.copy(groupId = null, groupName = null) else el
        }
        val remaining = updated.count { it.groupId == oldGroupId }
        return if (remaining <= 1) {
            updated.map { el ->
                if (el.groupId == oldGroupId) el.copy(groupId = null, groupName = null) else el
            }
        } else {
            updated
        }
    }

    /** Updates the display name for every element belonging to groupId. */
    fun renameGroup(elements: List<CardElement>, groupId: String, newName: String): List<CardElement> {
        val trimmed = newName.trim()
        if (trimmed.isEmpty()) return elements
        return elements.map { el ->
            if (el.groupId == groupId) el.copy(groupName = trimmed) else el
        }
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

    /**
     * 1-tap Fit Box to Object: trims dead empty space around text, QR, barcode, photos, and tables
     * while clamping safely within canvas dimensions.
     */
    fun fitToContent(el: CardElement, canvasWidthMm: Double, canvasHeightMm: Double): CardElement {
        val maxW = (canvasWidthMm - el.xMm).coerceAtLeast(6.0)
        val maxH = (canvasHeightMm - el.yMm).coerceAtLeast(4.0)
        val pad2 = el.boxStyle.paddingMm * 2.0
        return when (el.type) {
            ElementType.STATIC_TEXT,
            ElementType.DYNAMIC_FIELD,
            ElementType.LABEL_VALUE,
            ElementType.AUTO_SERIAL,
            ElementType.ISSUE_DATE -> {
                val raw = if (el.type == ElementType.LABEL_VALUE) "${el.labelPrefix}${el.text}" else el.text
                val lines = raw.split("\n").ifEmpty { listOf("A") }
                val longestLine = lines.maxOfOrNull { it.length }?.coerceAtLeast(1) ?: 1
                val hasDevanagari = raw.any { it in '\u0900'..'\u097F' }
                val boldFactor = if (el.textStyle.bold) 1.12 else 1.0
                val scriptFactor = if (hasDevanagari) 1.15 else 1.0
                val mmPerChar = el.textStyle.fontSizePt * 0.22 * boldFactor * scriptFactor
                val targetW = (longestLine * mmPerChar + pad2 + 2.4).coerceIn(8.0, maxW)
                val lineH = el.textStyle.fontSizePt * 0.44 * el.textStyle.lineSpacing
                val targetH = (lines.size * lineH + pad2 + 1.6).coerceIn(5.0, maxH)
                el.copy(widthMm = targetW, heightMm = targetH)
            }
            ElementType.QR_CODE,
            ElementType.LOGO,
            ElementType.SEAL -> {
                val sq = minOf(el.widthMm, el.heightMm, maxW, maxH).coerceAtLeast(6.0)
                el.copy(widthMm = sq, heightMm = sq)
            }
            ElementType.BARCODE_128 -> {
                val targetW = el.widthMm.coerceIn(18.0, maxW)
                val targetH = (targetW / 2.6).coerceIn(6.0, maxH)
                el.copy(widthMm = targetW, heightMm = targetH)
            }
            ElementType.SIGNATURE -> {
                val targetW = el.widthMm.coerceIn(16.0, maxW)
                val targetH = (targetW / 3.0).coerceIn(5.0, maxH)
                el.copy(widthMm = targetW, heightMm = targetH)
            }
            ElementType.PHOTO -> {
                val targetH = el.heightMm.coerceIn(10.0, maxH)
                val targetW = (targetH * 0.8).coerceIn(8.0, maxW)
                el.copy(widthMm = targetW, heightMm = targetH)
            }
            ElementType.TABLE -> {
                val tbl = TableEngine.ensureTable(el.tableConfig)
                val idealRowH = (el.textStyle.fontSizePt * 0.55 + 2.4).coerceAtLeast(5.0)
                val targetH = (tbl.rowWeights.sum() * idealRowH).coerceIn(10.0, maxH)
                el.copy(heightMm = targetH)
            }
            else -> el
        }
    }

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
