package com.vmapps.cardstudio.core.engine

import kotlin.math.abs
import kotlin.math.min
import kotlin.math.roundToInt

data class BackgroundCheckResult(
    val effectiveDpi: Int,
    val targetWidthPx: Int,
    val targetHeightPx: Int,
    val isLowDpi: Boolean,
    val aspectMismatchPercent: Int,
    val isAspectMismatch: Boolean
)

/**
 * Pure image quality analyzer for placed background artwork at print dimensions.
 */
object BackgroundAnalyzer {
    private const val ASPECT_THRESHOLD_PERCENT = 5

    fun analyze(
        imageWidthPx: Int,
        imageHeightPx: Int,
        targetWidthMm: Double,
        targetHeightMm: Double,
        recommendedDpi: Int = UnitConverter.DEFAULT_PRINT_DPI
    ): BackgroundCheckResult {
        val safeW = imageWidthPx.coerceAtLeast(1)
        val safeH = imageHeightPx.coerceAtLeast(1)
        val safeWm = targetWidthMm.coerceAtLeast(1.0)
        val safeHm = targetHeightMm.coerceAtLeast(1.0)

        val dpiX = safeW / (safeWm / UnitConverter.MM_PER_INCH)
        val dpiY = safeH / (safeHm / UnitConverter.MM_PER_INCH)
        val effectiveDpi = min(dpiX, dpiY).roundToInt()

        val imageRatio = safeW.toDouble() / safeH.toDouble()
        val targetRatio = safeWm / safeHm
        val mismatchRatio = abs(imageRatio - targetRatio) / maxOf(imageRatio, targetRatio)
        val mismatchPercent = (mismatchRatio * 100.0).roundToInt()

        return BackgroundCheckResult(
            effectiveDpi = effectiveDpi,
            targetWidthPx = UnitConverter.mmToPx(safeWm, recommendedDpi),
            targetHeightPx = UnitConverter.mmToPx(safeHm, recommendedDpi),
            isLowDpi = effectiveDpi < recommendedDpi,
            aspectMismatchPercent = mismatchPercent,
            isAspectMismatch = mismatchPercent >= ASPECT_THRESHOLD_PERCENT
        )
    }
}
