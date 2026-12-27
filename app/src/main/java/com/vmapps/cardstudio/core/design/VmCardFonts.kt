package com.vmapps.cardstudio.core.design

import android.graphics.Typeface
import androidx.compose.ui.text.font.FontFamily

/**
 * Shared font preset registry for both live Compose canvas preview
 * and high-DPI Android Canvas export rendering (PDF / PNG / JPG / WEBP).
 */
object VmCardFonts {
    data class FontPreset(
        val key: String,
        val labelEn: String,
        val labelHi: String
    )

    val presets: List<FontPreset> = listOf(
        FontPreset("sans", "Sans (EN)", "सैन्स (EN)"),
        FontPreset("serif", "Serif (EN)", "सेरिफ़ (EN)"),
        FontPreset("mono", "Mono (Code)", "मोनो (कोड)"),
        FontPreset("cursive", "Script", "कर्सिव"),
        FontPreset("devanagari_sans", "Hindi Clean", "हिंदी साफ़"),
        FontPreset("devanagari_serif", "Hindi Classic", "हिंदी क्लासिक")
    )

    fun resolveComposeFont(key: String): FontFamily = when (key) {
        "serif", "devanagari_serif" -> FontFamily.Serif
        "mono" -> FontFamily.Monospace
        "cursive" -> FontFamily.Cursive
        else -> FontFamily.SansSerif
    }

    fun resolveAndroidTypeface(key: String, bold: Boolean, italic: Boolean): Typeface {
        val style = when {
            bold && italic -> Typeface.BOLD_ITALIC
            bold -> Typeface.BOLD
            italic -> Typeface.ITALIC
            else -> Typeface.NORMAL
        }
        val base = when (key) {
            "serif", "devanagari_serif" -> Typeface.SERIF
            "mono" -> Typeface.MONOSPACE
            "cursive" -> Typeface.create("cursive", style)
            else -> Typeface.SANS_SERIF
        }
        return Typeface.create(base, style)
    }
}
