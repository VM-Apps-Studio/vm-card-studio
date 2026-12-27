package com.vmapps.cardstudio.core.engine

import com.vmapps.cardstudio.core.data.Orientation
import com.vmapps.cardstudio.core.data.PageSizePreset

data class PresetDimensionsMm(
    val widthMm: Double,
    val heightMm: Double
)

/**
 * Standard print document presets in millimetres.
 * Only utility/institutional sizes — no government ID templates.
 */
object DocumentPresets {
    fun dimensionsFor(preset: PageSizePreset, orientation: Orientation): PresetDimensionsMm {
        val base = when (preset) {
            PageSizePreset.CR80 -> PresetDimensionsMm(85.6, 54.0)
            PageSizePreset.A4 -> PresetDimensionsMm(297.0, 210.0)
            PageSizePreset.A5 -> PresetDimensionsMm(210.0, 148.0)
            PageSizePreset.CUSTOM -> PresetDimensionsMm(85.6, 54.0)
        }
        return when (orientation) {
            Orientation.LANDSCAPE -> {
                val w = maxOf(base.widthMm, base.heightMm)
                val h = minOf(base.widthMm, base.heightMm)
                PresetDimensionsMm(w, h)
            }
            Orientation.PORTRAIT -> {
                val w = minOf(base.widthMm, base.heightMm)
                val h = maxOf(base.widthMm, base.heightMm)
                PresetDimensionsMm(w, h)
            }
        }
    }
}
