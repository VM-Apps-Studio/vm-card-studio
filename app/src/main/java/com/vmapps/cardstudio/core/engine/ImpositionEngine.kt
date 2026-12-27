package com.vmapps.cardstudio.core.engine

import kotlin.math.ceil
import kotlin.math.floor
import kotlin.math.max

enum class SheetPreset(val label: String, val widthMm: Double, val heightMm: Double) {
    SINGLE_CARD("1 / Page", 0.0, 0.0),
    A4_PORTRAIT("A4 Portrait", 210.0, 297.0),
    A4_LANDSCAPE("A4 Landscape", 297.0, 210.0),
    A3_PORTRAIT("A3 Portrait", 297.0, 420.0),
    A3_LANDSCAPE("A3 Landscape", 420.0, 297.0)
}

enum class ExportFormat(
    val ext: String,
    val mime: String,
    val isEditable: Boolean = false
) {
    PDF("pdf", "application/pdf", isEditable = false),
    PNG("png", "image/png", isEditable = false),
    JPG("jpg", "image/jpeg", isEditable = false),
    WEBP("webp", "image/webp", isEditable = false),
    SVG("svg", "image/svg+xml", isEditable = true),
    HTML("html", "text/html", isEditable = true)
}

enum class ExportDpiPreset(val dpi: Int) {
    SHARE_150(150),
    PRINT_300(300),
    HIGH_600(600)
}

enum class DuplexFlipEdge {
    LONG_EDGE,
    SHORT_EDGE
}

data class ImpositionConfig(
    val sheetPreset: SheetPreset = SheetPreset.A4_PORTRAIT,
    val marginMm: Double = 5.0,
    val gapMm: Double = 2.0,
    val cutMarks: Boolean = true,
    val duplexEnabled: Boolean = false,
    val flipEdge: DuplexFlipEdge = DuplexFlipEdge.LONG_EDGE,
    val duplexOffsetXMm: Double = 0.0,
    val duplexOffsetYMm: Double = 0.0,
    val dpiPreset: ExportDpiPreset = ExportDpiPreset.PRINT_300,
    val jpgQuality: Int = 90
)

data class CardSlot(
    val indexOnPage: Int,
    val xMm: Double,
    val yMm: Double,
    val widthMm: Double,
    val heightMm: Double
)

data class ImpositionPlan(
    val sheetWidthMm: Double,
    val sheetHeightMm: Double,
    val cols: Int,
    val rows: Int,
    val cardsPerPage: Int,
    val totalPages: Int,
    val slots: List<CardSlot>
)

/**
 * Pure imposition math engine:
 * - A4 Portrait (210 × 297 mm) with 5 mm margin & 2 mm gap fits 2×5 = 10 CR80 landscape cards (85.6 × 54 mm).
 * - 50 CR80 cards = exactly 5 A4 pages.
 */
object ImpositionEngine {

    fun calculatePlan(
        cardWidthMm: Double,
        cardHeightMm: Double,
        cardCount: Int,
        config: ImpositionConfig
    ): ImpositionPlan {
        val safeCount = max(cardCount, 1)
        if (config.sheetPreset == SheetPreset.SINGLE_CARD) {
            return ImpositionPlan(
                sheetWidthMm = cardWidthMm,
                sheetHeightMm = cardHeightMm,
                cols = 1,
                rows = 1,
                cardsPerPage = 1,
                totalPages = safeCount,
                slots = listOf(CardSlot(0, 0.0, 0.0, cardWidthMm, cardHeightMm))
            )
        }

        val sheetW = config.sheetPreset.widthMm
        val sheetH = config.sheetPreset.heightMm
        val availW = (sheetW - config.marginMm * 2.0).coerceAtLeast(cardWidthMm)
        val availH = (sheetH - config.marginMm * 2.0).coerceAtLeast(cardHeightMm)

        val cols = floor((availW + config.gapMm) / (cardWidthMm + config.gapMm)).toInt().coerceAtLeast(1)
        val rows = floor((availH + config.gapMm) / (cardHeightMm + config.gapMm)).toInt().coerceAtLeast(1)
        val perPage = cols * rows
        val totalPages = ceil(safeCount.toDouble() / perPage.toDouble()).toInt().coerceAtLeast(1)

        val gridW = cols * cardWidthMm + (cols - 1) * config.gapMm
        val gridH = rows * cardHeightMm + (rows - 1) * config.gapMm
        val startX = (sheetW - gridW) / 2.0
        val startY = (sheetH - gridH) / 2.0

        val slots = mutableListOf<CardSlot>()
        var idx = 0
        for (r in 0 until rows) {
            for (c in 0 until cols) {
                slots.add(
                    CardSlot(
                        indexOnPage = idx++,
                        xMm = startX + c * (cardWidthMm + config.gapMm),
                        yMm = startY + r * (cardHeightMm + config.gapMm),
                        widthMm = cardWidthMm,
                        heightMm = cardHeightMm
                    )
                )
            }
        }
        return ImpositionPlan(sheetW, sheetH, cols, rows, perPage, totalPages, slots)
    }

    /** Computes mirrored back slot coordinates for duplex printing with calibration offset. */
    fun mirrorSlotForDuplex(
        slot: CardSlot,
        sheetWidthMm: Double,
        sheetHeightMm: Double,
        flipEdge: DuplexFlipEdge,
        offsetXMm: Double = 0.0,
        offsetYMm: Double = 0.0
    ): CardSlot {
        return when (flipEdge) {
            DuplexFlipEdge.LONG_EDGE -> slot.copy(
                xMm = (sheetWidthMm - slot.xMm - slot.widthMm) + offsetXMm,
                yMm = slot.yMm + offsetYMm
            )
            DuplexFlipEdge.SHORT_EDGE -> slot.copy(
                xMm = slot.xMm + offsetXMm,
                yMm = (sheetHeightMm - slot.yMm - slot.heightMm) + offsetYMm
            )
        }
    }

    /** Estimates output file size in KB before running export. */
    fun estimateSizeKb(
        plan: ImpositionPlan,
        format: ExportFormat,
        config: ImpositionConfig
    ): Int {
        val dpiScale = (config.dpiPreset.dpi / 150.0)
        val pages = if (config.duplexEnabled) plan.totalPages * 2 else plan.totalPages
        val perPageKb = when (format) {
            ExportFormat.PDF -> 180.0 * dpiScale
            ExportFormat.PNG -> 420.0 * dpiScale * dpiScale
            ExportFormat.JPG -> (120.0 * (config.jpgQuality / 90.0)) * dpiScale * dpiScale
            ExportFormat.WEBP -> (85.0 * (config.jpgQuality / 90.0)) * dpiScale * dpiScale
            ExportFormat.SVG -> 18.0
            ExportFormat.HTML -> 16.0
        }
        return (pages * perPageKb).toInt().coerceAtLeast(10)
    }

    fun sanitizeFileName(id: String, name: String, ext: String): String {
        val cleanId = id.trim().replace(Regex("[^A-Za-z0-9_-]"), "_").ifEmpty { "card" }
        val cleanName = name.trim().replace(Regex("[^A-Za-z0-9_-]"), "_").take(24).ifEmpty { "record" }
        return "${cleanId}_${cleanName}.$ext"
    }
}
