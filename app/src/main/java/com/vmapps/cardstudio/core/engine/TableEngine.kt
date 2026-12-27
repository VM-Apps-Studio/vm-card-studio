package com.vmapps.cardstudio.core.engine

import com.vmapps.cardstudio.core.data.CardElement
import com.vmapps.cardstudio.core.data.CellSpan
import com.vmapps.cardstudio.core.data.HorizontalAlign
import com.vmapps.cardstudio.core.data.TableConfig
import kotlin.math.max

/**
 * Pure, unit-testable table manipulation engine for Marksheets, Bio-Data, and structured cards.
 * Keeps row/col weights, cell matrices, spans (merge/split), and selection synchronized safely.
 */
object TableEngine {

    const val MIN_ROWS = 1
    const val MAX_ROWS = 20
    const val MIN_COLS = 1
    const val MAX_COLS = 10
    const val MIN_WEIGHT = 0.4f
    const val MAX_WEIGHT = 4.0f

    fun ensureTable(cfg: TableConfig?): TableConfig {
        val base = cfg ?: TableConfig()
        val r = base.rows.coerceIn(MIN_ROWS, MAX_ROWS)
        val c = base.cols.coerceIn(MIN_COLS, MAX_COLS)

        val fixedCells = List(r) { rowIdx ->
            val srcRow = base.cells.getOrNull(rowIdx).orEmpty()
            List(c) { colIdx -> srcRow.getOrNull(colIdx).orEmpty() }
        }
        val fixedColWeights = List(c) { idx ->
            base.colWeights.getOrNull(idx)?.takeIf { it > 0.1f }?.coerceIn(MIN_WEIGHT, MAX_WEIGHT) ?: 1f
        }
        val fixedRowWeights = List(r) { idx ->
            base.rowWeights.getOrNull(idx)?.takeIf { it > 0.1f }?.coerceIn(MIN_WEIGHT, MAX_WEIGHT) ?: 1f
        }
        val fixedSpans = base.spans
            .filter { it.row in 0 until r && it.col in 0 until c && (it.rowSpan > 1 || it.colSpan > 1) }
            .map { sp ->
                sp.copy(
                    rowSpan = sp.rowSpan.coerceIn(1, r - sp.row),
                    colSpan = sp.colSpan.coerceIn(1, c - sp.col)
                )
            }
        return base.copy(
            rows = r,
            cols = c,
            cells = fixedCells,
            colWeights = fixedColWeights,
            rowWeights = fixedRowWeights,
            spans = fixedSpans,
            selectedRow = base.selectedRow.coerceIn(0, r - 1),
            selectedCol = base.selectedCol.coerceIn(0, c - 1)
        )
    }

    fun spanFor(t: TableConfig, row: Int, col: Int): CellSpan =
        t.spans.firstOrNull { it.row == row && it.col == col } ?: CellSpan(row, col, 1, 1)

    fun isCoveredBySpan(t: TableConfig, row: Int, col: Int): Boolean =
        t.spans.any { sp ->
            row in sp.row until (sp.row + sp.rowSpan) &&
                col in sp.col until (sp.col + sp.colSpan) &&
                !(row == sp.row && col == sp.col)
        }

    fun selectCell(cfg: TableConfig?, row: Int, col: Int): TableConfig {
        val t = ensureTable(cfg)
        return t.copy(
            selectedRow = row.coerceIn(0, t.rows - 1),
            selectedCol = col.coerceIn(0, t.cols - 1)
        )
    }

    fun mergeRight(cfg: TableConfig?): TableConfig {
        val t = ensureTable(cfg)
        val r = t.selectedRow
        val c = t.selectedCol
        if (isCoveredBySpan(t, r, c)) return t
        val cur = spanFor(t, r, c)
        val nextCol = c + cur.colSpan
        if (nextCol >= t.cols) return t
        val nextSpan = spanFor(t, r, nextCol)
        val newColSpan = (cur.colSpan + nextSpan.colSpan).coerceAtMost(t.cols - c)
        val cleaned = t.spans.filterNot {
            (it.row == r && it.col == c) ||
                (it.row in r until (r + cur.rowSpan) && it.col in nextCol until (c + newColSpan))
        }
        return t.copy(spans = cleaned + CellSpan(r, c, cur.rowSpan, newColSpan))
    }

    fun mergeDown(cfg: TableConfig?): TableConfig {
        val t = ensureTable(cfg)
        val r = t.selectedRow
        val c = t.selectedCol
        if (isCoveredBySpan(t, r, c)) return t
        val cur = spanFor(t, r, c)
        val nextRow = r + cur.rowSpan
        if (nextRow >= t.rows) return t
        val nextSpan = spanFor(t, nextRow, c)
        val newRowSpan = (cur.rowSpan + nextSpan.rowSpan).coerceAtMost(t.rows - r)
        val cleaned = t.spans.filterNot {
            (it.row == r && it.col == c) ||
                (it.row in nextRow until (r + newRowSpan) && it.col in c until (c + cur.colSpan))
        }
        return t.copy(spans = cleaned + CellSpan(r, c, newRowSpan, cur.colSpan))
    }

    fun splitSelected(cfg: TableConfig?): TableConfig {
        val t = ensureTable(cfg)
        val r = t.selectedRow
        val c = t.selectedCol
        val remaining = t.spans.filterNot { sp ->
            r in sp.row until (sp.row + sp.rowSpan) &&
                c in sp.col until (sp.col + sp.colSpan)
        }
        return t.copy(spans = remaining)
    }

    fun adjustRowWeight(cfg: TableConfig?, delta: Float): TableConfig {
        val t = ensureTable(cfg)
        val r = t.selectedRow
        val updated = t.rowWeights.mapIndexed { idx, w ->
            if (idx == r) (w + delta).coerceIn(MIN_WEIGHT, MAX_WEIGHT) else w
        }
        return t.copy(rowWeights = updated)
    }

    fun adjustColWeight(cfg: TableConfig?, delta: Float): TableConfig {
        val t = ensureTable(cfg)
        val c = t.selectedCol
        val updated = t.colWeights.mapIndexed { idx, w ->
            if (idx == c) (w + delta).coerceIn(MIN_WEIGHT, MAX_WEIGHT) else w
        }
        return t.copy(colWeights = updated)
    }

    fun addRow(cfg: TableConfig?): TableConfig {
        val t = ensureTable(cfg)
        if (t.rows >= MAX_ROWS) return t
        val newRow = List(t.cols) { "" }
        return t.copy(
            rows = t.rows + 1,
            cells = t.cells + listOf(newRow),
            rowWeights = t.rowWeights + 1f
        )
    }

    fun removeRow(cfg: TableConfig?): TableConfig {
        val t = ensureTable(cfg)
        if (t.rows <= MIN_ROWS) return t
        return ensureTable(
            t.copy(
                rows = t.rows - 1,
                cells = t.cells.dropLast(1),
                rowWeights = t.rowWeights.dropLast(1)
            )
        )
    }

    fun addCol(cfg: TableConfig?): TableConfig {
        val t = ensureTable(cfg)
        if (t.cols >= MAX_COLS) return t
        return t.copy(
            cols = t.cols + 1,
            cells = t.cells.map { it + "" },
            colWeights = t.colWeights + 1f
        )
    }

    fun removeCol(cfg: TableConfig?): TableConfig {
        val t = ensureTable(cfg)
        if (t.cols <= MIN_COLS) return t
        return ensureTable(
            t.copy(
                cols = t.cols - 1,
                cells = t.cells.map { it.dropLast(1) },
                colWeights = t.colWeights.dropLast(1)
            )
        )
    }

    fun updateCell(cfg: TableConfig?, row: Int, col: Int, value: String): TableConfig {
        val t = ensureTable(cfg)
        if (row !in 0 until t.rows || col !in 0 until t.cols) return t
        val updated = t.cells.mapIndexed { rIdx, rList ->
            if (rIdx != row) rList else rList.mapIndexed { cIdx, old ->
                if (cIdx == col) value else old
            }
        }
        return t.copy(cells = updated)
    }

    fun toggleHeaderRow(cfg: TableConfig?): TableConfig {
        val t = ensureTable(cfg)
        return t.copy(headerRow = !t.headerRow)
    }

    fun toggleBorder(cfg: TableConfig?): TableConfig {
        val t = ensureTable(cfg)
        return t.copy(borderEnabled = !t.borderEnabled)
    }

    fun setBorderColor(cfg: TableConfig?, colorHex: String): TableConfig {
        val t = ensureTable(cfg)
        return t.copy(borderColorHex = colorHex, borderEnabled = true)
    }

    fun setCellAlign(cfg: TableConfig?, align: HorizontalAlign): TableConfig {
        val t = ensureTable(cfg)
        return t.copy(cellAlign = align)
    }

    fun fitToWidth(el: CardElement, canvasWidthMm: Double, marginMm: Double = 4.0): CardElement {
        val safeMargin = marginMm.coerceAtLeast(0.0)
        val newW = max(10.0, canvasWidthMm - safeMargin * 2.0)
        return el.copy(
            xMm = safeMargin,
            widthMm = newW
        )
    }
}
