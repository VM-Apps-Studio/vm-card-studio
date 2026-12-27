package com.vmapps.cardstudio.core.engine

import com.vmapps.cardstudio.core.data.CardElement
import com.vmapps.cardstudio.core.data.CardProject
import com.vmapps.cardstudio.core.data.CardRecord
import com.vmapps.cardstudio.core.data.ElementType
import com.vmapps.cardstudio.core.data.HorizontalAlign
import com.vmapps.cardstudio.core.data.PageSide

/**
 * Pure Kotlin self-contained SVG & HTML renderer (zero external libraries or CDN URLs).
 * Works 100% offline with exact mm dimensions and UTF-8 Devanagari text.
 * Note: SVG and HTML are editable formats and are NOT recommended for issued documents.
 */
object ExtraFormatRenderer {

    fun renderSvg(
        project: CardProject,
        side: PageSide,
        record: CardRecord
    ): String {
        val w = project.setup.totalWidthMm
        val h = project.setup.totalHeightMm
        val bleed = project.setup.bleedMm
        val sorted = EditorEngine.sortedForRender(project.elementsFor(side))

        val bgHex = esc(project.backgroundFor(side).solidColorHex.ifBlank { "#FFFFFF" })
        val body = buildString {
            appendLine("""<rect x="0" y="0" width="$w" height="$h" fill="$bgHex"/>""")
            sorted.forEach { el ->
                val x = bleed + el.xMm
                val y = bleed + el.yMm
                if (el.boxStyle.fillEnabled) {
                    appendLine("""<rect x="$x" y="$y" width="${el.widthMm}" height="${el.heightMm}" rx="${el.boxStyle.radiusMm}" ry="${el.boxStyle.radiusMm}" fill="${esc(el.boxStyle.fillColorHex)}" fill-opacity="${el.boxStyle.opacity}"/>""")
                }
                if (el.boxStyle.borderEnabled) {
                    appendLine("""<rect x="$x" y="$y" width="${el.widthMm}" height="${el.heightMm}" rx="${el.boxStyle.radiusMm}" ry="${el.boxStyle.radiusMm}" fill="none" stroke="${esc(el.boxStyle.borderColorHex)}" stroke-width="${el.boxStyle.borderWidthMm}"/>""")
                }
                if (isTextElement(el.type)) {
                    val content = resolveText(el, record)
                    val fontSizeMm = (el.textStyle.fontSizePt * 0.3528).coerceAtLeast(1.5)
                    val weight = if (el.textStyle.bold) "bold" else "normal"
                    val style = if (el.textStyle.italic) "italic" else "normal"
                    val anchor = when (el.textStyle.horizontalAlign) {
                        HorizontalAlign.START -> "start"
                        HorizontalAlign.CENTER -> "middle"
                        HorizontalAlign.END -> "end"
                        HorizontalAlign.JUSTIFY -> "start"
                    }
                    val tx = when (el.textStyle.horizontalAlign) {
                        HorizontalAlign.START -> x + el.boxStyle.paddingMm
                        HorizontalAlign.CENTER -> x + el.widthMm / 2.0
                        HorizontalAlign.END -> x + el.widthMm - el.boxStyle.paddingMm
                        HorizontalAlign.JUSTIFY -> x + el.boxStyle.paddingMm
                    }
                    val ty = y + (el.heightMm / 2.0) + (fontSizeMm * 0.35)
                    appendLine(
                        """<text x="$tx" y="$ty" font-family="sans-serif" font-size="${"%.2f".format(fontSizeMm)}" font-weight="$weight" font-style="$style" text-anchor="$anchor" fill="${esc(el.textStyle.colorHex)}">${esc(content)}</text>"""
                    )
                }
            }
        }

        return """<?xml version="1.0" encoding="UTF-8"?>
<svg xmlns="http://www.w3.org/2000/svg" width="${w}mm" height="${h}mm" viewBox="0 0 $w $h">
$body</svg>"""
    }

    fun renderHtml(
        project: CardProject,
        side: PageSide,
        record: CardRecord
    ): String {
        val w = project.setup.totalWidthMm
        val h = project.setup.totalHeightMm
        val bleed = project.setup.bleedMm
        val sorted = EditorEngine.sortedForRender(project.elementsFor(side))

        val nodes = sorted.joinToString("\n") { el ->
            val left = bleed + el.xMm
            val top = bleed + el.yMm
            val fillCss = if (el.boxStyle.fillEnabled) "background:${esc(el.boxStyle.fillColorHex)};" else ""
            val borderCss = if (el.boxStyle.borderEnabled) "border:${el.boxStyle.borderWidthMm}mm solid ${esc(el.boxStyle.borderColorHex)};" else ""
            val radiusCss = if (el.boxStyle.radiusMm > 0.0) "border-radius:${el.boxStyle.radiusMm}mm;" else ""
            val align = when (el.textStyle.horizontalAlign) {
                HorizontalAlign.START -> "left"
                HorizontalAlign.CENTER -> "center"
                HorizontalAlign.END -> "right"
                HorizontalAlign.JUSTIFY -> "justify"
            }
            val textHtml = if (isTextElement(el.type)) esc(resolveText(el, record)) else ""
            val fw = if (el.textStyle.bold) "700" else "400"
            val fs = if (el.textStyle.italic) "italic" else "normal"
            val deco = if (el.textStyle.underline) "underline" else "none"
            """  <div style="position:absolute;left:${left}mm;top:${top}mm;width:${el.widthMm}mm;height:${el.heightMm}mm;color:${esc(el.textStyle.colorHex)};font-size:${el.textStyle.fontSizePt}pt;font-weight:$fw;font-style:$fs;text-decoration:$deco;text-align:$align;box-sizing:border-box;$fillCss$borderCss$radiusCss">$textHtml</div>"""
        }

        return """<!DOCTYPE html>
<html lang="hi">
<head>
<meta charset="UTF-8"/>
<title>${esc(project.name)} - ${esc(record.uniqueKey)}</title>
<style>
@page { size: ${w}mm ${h}mm; margin: 0; }
body { margin: 0; padding: 0; font-family: sans-serif; }
.card { position: relative; width: ${w}mm; height: ${h}mm; background: ${esc(project.backgroundFor(side).solidColorHex.ifBlank { "#FFFFFF" })}; overflow: hidden; }
</style>
</head>
<body>
<div class="card">
$nodes
</div>
</body>
</html>"""
    }

    private fun isTextElement(type: ElementType): Boolean = type in setOf(
        ElementType.STATIC_TEXT,
        ElementType.DYNAMIC_FIELD,
        ElementType.LABEL_VALUE,
        ElementType.AUTO_SERIAL,
        ElementType.ISSUE_DATE
    )

    private fun resolveText(el: CardElement, record: CardRecord): String {
        var result = if (el.type == ElementType.LABEL_VALUE) "${el.labelPrefix}${el.text}" else el.text
        record.values.forEach { (k, v) ->
            result = result.replace("{{$k}}", v, ignoreCase = true)
        }
        return result
    }

    private fun esc(s: String): String =
        s.replace("&", "&amp;")
            .replace("<", "&lt;")
            .replace(">", "&gt;")
            .replace("\"", "&quot;")
}
