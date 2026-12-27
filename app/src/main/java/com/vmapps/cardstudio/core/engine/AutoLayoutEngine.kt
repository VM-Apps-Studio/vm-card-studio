package com.vmapps.cardstudio.core.engine

import com.vmapps.cardstudio.core.data.BoxStyleConfig
import com.vmapps.cardstudio.core.data.CardElement
import com.vmapps.cardstudio.core.data.DataFieldDef
import com.vmapps.cardstudio.core.data.DocumentSetup
import com.vmapps.cardstudio.core.data.ElementType
import com.vmapps.cardstudio.core.data.FieldMeta
import com.vmapps.cardstudio.core.data.FieldType
import com.vmapps.cardstudio.core.data.HorizontalAlign
import com.vmapps.cardstudio.core.data.PhotoShape
import com.vmapps.cardstudio.core.data.TextStyleConfig
import kotlin.math.max
import kotlin.math.min

/**
 * Offline smart layout engine for VM CardStudio:
 * 1) Generates balanced card layouts directly from Excel/CSV column headers.
 * 2) Parses SVG and HTML blueprints with {{placeholder}} tags into exact mm-positioned elements.
 * 3) Detects 100% auto-matched Excel/CSV imports so users can skip manual column mapping.
 */
object AutoLayoutEngine {

    private val PLACEHOLDER_REGEX = Regex("""\{\{\s*([^{}]+?)\s*\}\}""")

    fun normalizeKey(raw: String): String =
        raw.trim().lowercase().replace(Regex("""[^a-z0-9\u0900-\u097F]+"""), "_").trim('_')

    /**
     * Returns true when every dynamic field on the card is matched to a valid distinct column index
     * in the uploaded Excel/CSV file.
     */
    fun isExactAutoMatch(
        headers: List<String>,
        fields: List<DataFieldDef>,
        mapping: Map<String, Int>
    ): Boolean {
        if (fields.isEmpty() || headers.isEmpty()) return false
        val usedIndices = mutableSetOf<Int>()
        for (field in fields) {
            val idx = mapping[field.key] ?: return false
            if (idx !in headers.indices) return false
            if (!usedIndices.add(idx)) return false
        }
        return true
    }

    /**
     * Creates a clean, non-overlapping card layout inside the document's safe margins
     * from a list of Excel/CSV column headers.
     */
    fun generateFromColumns(
        headers: List<String>,
        setup: DocumentSetup
    ): List<CardElement> {
        val cleanHeaders = headers.map { it.trim() }.filter { it.isNotEmpty() }
        if (cleanHeaders.isEmpty()) return emptyList()

        val safeX = setup.safeMarginMm.coerceAtLeast(2.0)
        val safeY = setup.safeMarginMm.coerceAtLeast(2.0)
        val safeW = max(12.0, setup.widthMm - safeX * 2.0)
        val safeH = max(10.0, setup.heightMm - safeY * 2.0)

        var photoHeader: String? = null
        var qrHeader: String? = null
        var barcodeHeader: String? = null
        val textHeaders = mutableListOf<String>()

        for (h in cleanHeaders) {
            val low = h.lowercase()
            when {
                photoHeader == null && (low.contains("photo") || low.contains("image") || low.contains("pic") || low.contains("avatar") || low.contains("फ़ोटो") || low.contains("फोटो")) -> {
                    photoHeader = h
                }
                qrHeader == null && low.contains("qr") -> {
                    qrHeader = h
                }
                barcodeHeader == null && low.contains("barcode") -> {
                    barcodeHeader = h
                }
                else -> textHeaders.add(h)
            }
        }

        val elements = mutableListOf<CardElement>()
        var z = 1

        var contentX = safeX
        var contentW = safeW

        if (photoHeader != null) {
            val photoSizeW = min(safeW * 0.28, safeH * 0.62).coerceIn(10.0, 32.0)
            val photoSizeH = min(safeH * 0.68, photoSizeW * 1.22).coerceIn(12.0, 38.0)
            val key = normalizeKey(photoHeader).ifEmpty { "photo" }
            elements.add(
                CardElement(
                    name = photoHeader,
                    type = ElementType.PHOTO,
                    xMm = safeX,
                    yMm = safeY + (safeH - photoSizeH) * 0.25,
                    widthMm = photoSizeW,
                    heightMm = photoSizeH,
                    zIndex = z++,
                    photoShape = PhotoShape.ROUNDED,
                    fieldMeta = FieldMeta(key = key, label = photoHeader, type = FieldType.IMAGE),
                    boxStyle = BoxStyleConfig(borderEnabled = true, borderWidthMm = 0.25, radiusMm = 2.0)
                )
            )
            val gap = min(4.0, safeW * 0.05)
            contentX = safeX + photoSizeW + gap
            contentW = max(12.0, safeW - photoSizeW - gap)
        }

        val qrSize = if (qrHeader != null) min(safeW * 0.22, safeH * 0.42).coerceIn(9.0, 24.0) else 0.0
        if (qrHeader != null) {
            val key = normalizeKey(qrHeader).ifEmpty { "qr" }
            elements.add(
                CardElement(
                    name = qrHeader,
                    type = ElementType.QR_CODE,
                    xMm = safeX + safeW - qrSize,
                    yMm = safeY + safeH - qrSize,
                    widthMm = qrSize,
                    heightMm = qrSize,
                    zIndex = z++,
                    text = "{{$key}}",
                    fieldMeta = FieldMeta(key = key, label = qrHeader, type = FieldType.TEXT)
                )
            )
        }

        if (barcodeHeader != null) {
            val bw = min(safeW * 0.48, contentW).coerceAtLeast(14.0)
            val bh = min(8.0, safeH * 0.2)
            val key = normalizeKey(barcodeHeader).ifEmpty { "barcode" }
            elements.add(
                CardElement(
                    name = barcodeHeader,
                    type = ElementType.BARCODE_128,
                    xMm = contentX,
                    yMm = safeY + safeH - bh,
                    widthMm = bw,
                    heightMm = bh,
                    zIndex = z++,
                    text = "{{$key}}",
                    fieldMeta = FieldMeta(key = key, label = barcodeHeader, type = FieldType.TEXT)
                )
            )
        }

        if (textHeaders.isNotEmpty()) {
            val reservedBottom = when {
                barcodeHeader != null -> min(10.0, safeH * 0.24)
                qrHeader != null && photoHeader == null -> qrSize * 0.35
                else -> 0.0
            }
            val availH = max(8.0, safeH - reservedBottom)
            val count = textHeaders.size
            val gapY = if (count > 1) min(2.2, availH * 0.06) else 0.0
            val rowH = max(4.2, (availH - gapY * (count - 1)) / count)
            val fontPt = (rowH * 1.15).toFloat().coerceIn(6.5f, 14f)

            textHeaders.forEachIndexed { idx, header ->
                val key = normalizeKey(header).ifEmpty { "field_${idx + 1}" }
                val isFirst = idx == 0
                elements.add(
                    CardElement(
                        name = header,
                        type = if (isFirst) ElementType.DYNAMIC_FIELD else ElementType.LABEL_VALUE,
                        xMm = contentX,
                        yMm = safeY + idx * (rowH + gapY),
                        widthMm = if (qrHeader != null && idx >= count - 2 && photoHeader == null) {
                            max(12.0, contentW - qrSize - 2.0)
                        } else {
                            contentW
                        },
                        heightMm = rowH,
                        zIndex = z++,
                        text = "{{$key}}",
                        labelPrefix = if (isFirst) "" else "$header: ",
                        textStyle = TextStyleConfig(
                            fontSizePt = if (isFirst) min(fontPt + 1.5f, 16f) else fontPt,
                            bold = isFirst,
                            horizontalAlign = HorizontalAlign.START
                        ),
                        fieldMeta = FieldMeta(
                            key = key,
                            label = header,
                            type = FieldType.TEXT,
                            required = isFirst
                        )
                    )
                )
            }
        }

        return elements
    }

    /**
     * Parses an SVG blueprint containing <text> and <rect> elements with {{placeholder}} tags
     * into exact millimeter-positioned CardElements.
     */
    fun parseSvgBlueprint(svgText: String, setup: DocumentSetup): List<CardElement> {
        val viewBoxMatch = Regex("""viewBox\s*=\s*["']\s*([-\d.]+)[\s,]+([-\d.]+)[\s,]+([\d.]+)[\s,]+([\d.]+)\s*["']""", RegexOption.IGNORE_CASE)
            .find(svgText)
        val vbW = viewBoxMatch?.groupValues?.get(3)?.toDoubleOrNull()
            ?: extractSvgAttr(svgText, "width")
            ?: setup.widthMm
        val vbH = viewBoxMatch?.groupValues?.get(4)?.toDoubleOrNull()
            ?: extractSvgAttr(svgText, "height")
            ?: setup.heightMm

        val scaleX = if (vbW > 0.0) setup.widthMm / vbW else 1.0
        val scaleY = if (vbH > 0.0) setup.heightMm / vbH else 1.0
        val elements = mutableListOf<CardElement>()
        var z = 1

        // Parse <rect> placeholders (e.g., boxes, photo/qr areas)
        val rectRegex = Regex("""<rect\b([^>]*)/?>""", RegexOption.IGNORE_CASE)
        for (match in rectRegex.findAll(svgText)) {
            val attrs = match.groupValues[1]
            val x = (extractAttrDouble(attrs, "x") ?: 0.0) * scaleX
            val y = (extractAttrDouble(attrs, "y") ?: 0.0) * scaleY
            val w = (extractAttrDouble(attrs, "width") ?: 0.0) * scaleX
            val h = (extractAttrDouble(attrs, "height") ?: 0.0) * scaleY
            if (w <= 1.0 || h <= 1.0) continue
            // Skip full-canvas background rect
            if (w >= setup.widthMm * 0.96 && h >= setup.heightMm * 0.96) continue

            val idAttr = extractAttrString(attrs, "id").orEmpty()
            val fill = extractAttrString(attrs, "fill")
            val stroke = extractAttrString(attrs, "stroke")
            val rx = (extractAttrDouble(attrs, "rx") ?: 0.0) * scaleX
            val lowId = idAttr.lowercase()

            val type = when {
                lowId.contains("photo") -> ElementType.PHOTO
                lowId.contains("qr") -> ElementType.QR_CODE
                lowId.contains("barcode") -> ElementType.BARCODE_128
                else -> ElementType.RECTANGLE
            }
            val key = normalizeKey(idAttr.ifEmpty { if (type == ElementType.PHOTO) "photo" else if (type == ElementType.QR_CODE) "qr" else "" })

            elements.add(
                CardElement(
                    name = idAttr.ifBlank { type.name.lowercase().replaceFirstChar { it.uppercase() } },
                    type = type,
                    xMm = x.coerceIn(0.0, setup.widthMm),
                    yMm = y.coerceIn(0.0, setup.heightMm),
                    widthMm = w.coerceIn(3.0, setup.widthMm),
                    heightMm = h.coerceIn(3.0, setup.heightMm),
                    zIndex = z++,
                    text = if (key.isNotEmpty() && type != ElementType.RECTANGLE) "{{$key}}" else "",
                    fieldMeta = if (key.isNotEmpty()) FieldMeta(key = key, label = idAttr.ifBlank { key }) else FieldMeta(),
                    boxStyle = BoxStyleConfig(
                        fillEnabled = fill != null && !fill.equals("none", true) && fill.startsWith("#"),
                        fillColorHex = if (fill != null && fill.startsWith("#")) fill else "#EEF0F4",
                        borderEnabled = stroke != null && !stroke.equals("none", true) && stroke.startsWith("#"),
                        borderColorHex = if (stroke != null && stroke.startsWith("#")) stroke else "#14161A",
                        radiusMm = rx.coerceIn(0.0, 12.0)
                    )
                )
            )
        }

        // Parse <text> nodes
        val textRegex = Regex("""<text\b([^>]*)>(.*?)</text>""", setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL))
        for (match in textRegex.findAll(svgText)) {
            val attrs = match.groupValues[1]
            val rawInner = match.groupValues[2]
                .replace(Regex("""<[^>]+>"""), "")
                .replace("&amp;", "&")
                .replace("&lt;", "<")
                .replace("&gt;", ">")
                .trim()
            if (rawInner.isEmpty()) continue

            val x = (extractAttrDouble(attrs, "x") ?: 2.0) * scaleX
            val fontSizeUnits = extractAttrDouble(attrs, "font-size") ?: 4.0
            val fontSizePt = (fontSizeUnits * scaleY * 2.835).toFloat().coerceIn(5f, 48f)
            val baselineY = (extractAttrDouble(attrs, "y") ?: 6.0) * scaleY
            val boxH = max(5.0, fontSizeUnits * scaleY * 1.45)
            val y = (baselineY - boxH * 0.78).coerceAtLeast(0.0)
            val fill = extractAttrString(attrs, "fill")?.takeIf { it.startsWith("#") } ?: "#14161A"
            val anchor = extractAttrString(attrs, "text-anchor").orEmpty().lowercase()
            val hAlign = when (anchor) {
                "middle" -> HorizontalAlign.CENTER
                "end" -> HorizontalAlign.END
                else -> HorizontalAlign.START
            }
            val weight = extractAttrString(attrs, "font-weight").orEmpty().lowercase()
            val isBold = weight == "bold" || weight == "700" || weight == "600"

            val placeholderMatch = PLACEHOLDER_REGEX.find(rawInner)
            val rawKey = placeholderMatch?.groupValues?.get(1)?.trim().orEmpty()
            val normKey = normalizeKey(rawKey)
            val isPhoto = normKey.contains("photo") || normKey.contains("image")
            val isQr = normKey.contains("qr")
            val isBarcode = normKey.contains("barcode")

            val type = when {
                isPhoto -> ElementType.PHOTO
                isQr -> ElementType.QR_CODE
                isBarcode -> ElementType.BARCODE_128
                placeholderMatch != null -> ElementType.DYNAMIC_FIELD
                else -> ElementType.STATIC_TEXT
            }

            val boxW = when (type) {
                ElementType.PHOTO -> min(24.0, setup.widthMm * 0.3)
                ElementType.QR_CODE -> min(18.0, setup.widthMm * 0.25)
                else -> min(setup.widthMm - 4.0, max(18.0, rawInner.length * fontSizeUnits * scaleX * 0.62))
            }
            val adjustedX = when (hAlign) {
                HorizontalAlign.CENTER -> (x - boxW / 2.0).coerceAtLeast(0.0)
                HorizontalAlign.END -> (x - boxW).coerceAtLeast(0.0)
                HorizontalAlign.START, HorizontalAlign.JUSTIFY -> x.coerceAtLeast(0.0)
            }

            elements.add(
                CardElement(
                    name = if (rawKey.isNotEmpty()) rawKey else rawInner.take(24),
                    type = type,
                    xMm = adjustedX.coerceIn(0.0, max(0.0, setup.widthMm - 4.0)),
                    yMm = y.coerceIn(0.0, max(0.0, setup.heightMm - 4.0)),
                    widthMm = boxW,
                    heightMm = if (type == ElementType.PHOTO) boxW * 1.2 else if (type == ElementType.QR_CODE) boxW else boxH,
                    zIndex = z++,
                    text = if (placeholderMatch != null) rawInner else rawInner,
                    textStyle = TextStyleConfig(
                        fontSizePt = fontSizePt,
                        colorHex = fill,
                        bold = isBold,
                        horizontalAlign = hAlign
                    ),
                    fieldMeta = if (normKey.isNotEmpty()) FieldMeta(key = normKey, label = rawKey) else FieldMeta()
                )
            )
        }

        return elements
    }

    /**
     * Parses a simple HTML card blueprint with inline-styled absolute elements
     * (left/top/width/height/font-size/color/text-align) and {{placeholder}} text.
     */
    fun parseHtmlBlueprint(htmlText: String, setup: DocumentSetup): List<CardElement> {
        val elRegex = Regex(
            """<(div|span|p)\b[^>]*style\s*=\s*["']([^"']+)["'][^>]*>(.*?)</\1>""",
            setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL)
        )
        val elements = mutableListOf<CardElement>()
        var z = 1

        for (match in elRegex.findAll(htmlText)) {
            val style = match.groupValues[2]
            val inner = match.groupValues[3].replace(Regex("""<[^>]+>"""), "").trim()
            if (inner.isEmpty()) continue

            val css = parseCssDeclarations(style)
            val x = parseCssLengthToMm(css["left"], setup.widthMm) ?: continue
            val y = parseCssLengthToMm(css["top"], setup.heightMm) ?: continue
            val w = parseCssLengthToMm(css["width"], setup.widthMm) ?: (setup.widthMm * 0.45)
            val h = parseCssLengthToMm(css["height"], setup.heightMm) ?: 8.0
            val fontSizePt = css["font-size"]?.let { raw ->
                Regex("""([\d.]+)""").find(raw)?.groupValues?.get(1)?.toFloatOrNull()
            }?.coerceIn(5f, 48f) ?: 10f
            val colorHex = css["color"]?.takeIf { it.startsWith("#") } ?: "#14161A"
            val align = when (css["text-align"]?.lowercase()) {
                "center" -> HorizontalAlign.CENTER
                "right", "end" -> HorizontalAlign.END
                else -> HorizontalAlign.START
            }
            val isBold = css["font-weight"]?.let { it.equals("bold", true) || (it.toIntOrNull() ?: 400) >= 600 } ?: false

            val placeholder = PLACEHOLDER_REGEX.find(inner)
            val rawKey = placeholder?.groupValues?.get(1)?.trim().orEmpty()
            val normKey = normalizeKey(rawKey)
            val type = when {
                normKey.contains("photo") -> ElementType.PHOTO
                normKey.contains("qr") -> ElementType.QR_CODE
                normKey.contains("barcode") -> ElementType.BARCODE_128
                placeholder != null -> ElementType.DYNAMIC_FIELD
                else -> ElementType.STATIC_TEXT
            }

            elements.add(
                CardElement(
                    name = if (rawKey.isNotEmpty()) rawKey else inner.take(24),
                    type = type,
                    xMm = x.coerceIn(0.0, max(0.0, setup.widthMm - 4.0)),
                    yMm = y.coerceIn(0.0, max(0.0, setup.heightMm - 4.0)),
                    widthMm = w.coerceIn(4.0, setup.widthMm),
                    heightMm = h.coerceIn(4.0, setup.heightMm),
                    zIndex = z++,
                    text = inner,
                    textStyle = TextStyleConfig(
                        fontSizePt = fontSizePt,
                        colorHex = colorHex,
                        bold = isBold,
                        horizontalAlign = align
                    ),
                    fieldMeta = if (normKey.isNotEmpty()) FieldMeta(key = normKey, label = rawKey) else FieldMeta()
                )
            )
        }
        return elements
    }

    private fun extractSvgAttr(tagText: String, name: String): Double? {
        val m = Regex("""<svg\b[^>]*\b$name\s*=\s*["']\s*([\d.]+)""", RegexOption.IGNORE_CASE).find(tagText)
        return m?.groupValues?.get(1)?.toDoubleOrNull()
    }

    private fun extractAttrDouble(attrs: String, name: String): Double? {
        val m = Regex("""\b$name\s*=\s*["']\s*([-\d.]+)""", RegexOption.IGNORE_CASE).find(attrs)
        return m?.groupValues?.get(1)?.toDoubleOrNull()
    }

    private fun extractAttrString(attrs: String, name: String): String? {
        val m = Regex("""\b$name\s*=\s*["']([^"']+)["']""", RegexOption.IGNORE_CASE).find(attrs)
        return m?.groupValues?.get(1)?.trim()
    }

    private fun parseCssDeclarations(style: String): Map<String, String> =
        style.split(";")
            .mapNotNull { decl ->
                val idx = decl.indexOf(":")
                if (idx <= 0) null
                else decl.substring(0, idx).trim().lowercase() to decl.substring(idx + 1).trim()
            }.toMap()

    private fun parseCssLengthToMm(raw: String?, refMm: Double): Double? {
        if (raw == null) return null
        val m = Regex("""([-\d.]+)\s*(mm|cm|%|px|pt)?""", RegexOption.IGNORE_CASE).find(raw.trim()) ?: return null
        val value = m.groupValues[1].toDoubleOrNull() ?: return null
        val unit = m.groupValues[2].lowercase()
        return when (unit) {
            "mm" -> value
            "cm" -> value * 10.0
            "%" -> (value / 100.0) * refMm
            "pt" -> value * 0.3528
            "px" -> value * 0.2646
            else -> value
        }
    }
}
