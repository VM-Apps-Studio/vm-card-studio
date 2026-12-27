package com.vmapps.cardstudio.core.engine

import kotlin.math.roundToInt

/**
 * Pure conversion utilities for physical print units (mm, inches, points, pixels).
 * Never depends on Android UI framework so it can be unit-tested on JVM directly.
 */
object UnitConverter {
    const val MM_PER_INCH: Double = 25.4
    const val PT_PER_INCH: Double = 72.0
    const val DEFAULT_PRINT_DPI: Int = 300
    const val SHARE_DPI: Int = 150
    const val HIGH_PRINT_DPI: Int = 600

    /** Converts millimetres to rounded integer pixels at the given DPI. */
    fun mmToPx(mm: Double, dpi: Int = DEFAULT_PRINT_DPI): Int {
        require(dpi > 0) { "DPI must be positive" }
        return ((mm / MM_PER_INCH) * dpi).roundToInt()
    }

    /** Converts millimetres to exact floating-point pixels at the given DPI. */
    fun mmToPxExact(mm: Double, dpi: Int = DEFAULT_PRINT_DPI): Double {
        require(dpi > 0) { "DPI must be positive" }
        return (mm / MM_PER_INCH) * dpi
    }

    /** Converts pixels back to millimetres at the given DPI. */
    fun pxToMm(px: Int, dpi: Int = DEFAULT_PRINT_DPI): Double {
        require(dpi > 0) { "DPI must be positive" }
        return (px / dpi.toDouble()) * MM_PER_INCH
    }

    /** Converts millimetres to PostScript points (PDF native unit). */
    fun mmToPt(mm: Double): Double = (mm / MM_PER_INCH) * PT_PER_INCH

    /** Formats mm cleanly without trailing .0 when whole number. */
    fun formatMm(value: Double): String {
        val rounded = (value * 10.0).roundToInt() / 10.0
        return if (rounded == rounded.toLong().toDouble()) {
            rounded.toLong().toString()
        } else {
            rounded.toString()
        }
    }
}
