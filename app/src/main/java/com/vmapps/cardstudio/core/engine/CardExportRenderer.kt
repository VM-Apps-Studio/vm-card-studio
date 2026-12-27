package com.vmapps.cardstudio.core.engine

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.DashPathEffect
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.os.Build
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import com.vmapps.cardstudio.core.design.VmCardFonts
import com.vmapps.cardstudio.core.data.CardElement
import com.vmapps.cardstudio.core.data.CardProject
import com.vmapps.cardstudio.core.data.CardRecord
import com.vmapps.cardstudio.core.data.ElementType
import com.vmapps.cardstudio.core.data.HorizontalAlign
import com.vmapps.cardstudio.core.data.PageSide
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.io.File
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream
import kotlin.coroutines.coroutineContext

/**
 * Single Android Canvas / StaticLayout / PdfDocument renderer.
 * Ensures native HarfBuzz shaping for Devanagari/Hindi conjuncts (e.g. "क्षत्रिय विद्यालय")
 * across PDF, PNG, JPG, and WebP exports, plus offline SVG/HTML delegation.
 */
class CardExportRenderer(private val context: Context) {

    suspend fun exportPdfToUri(
        project: CardProject,
        records: List<CardRecord>,
        config: ImpositionConfig,
        targetUri: Uri,
        onProgress: (Int, Int) -> Unit
    ): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val activeRecords = records.filterNot { it.excluded }.ifEmpty {
                listOf(CardRecord(uniqueKey = "SAMPLE", values = emptyMap()))
            }
            val plan = ImpositionEngine.calculatePlan(
                cardWidthMm = project.setup.totalWidthMm,
                cardHeightMm = project.setup.totalHeightMm,
                cardCount = activeRecords.size,
                config = config
            )

            // Cache background bitmaps ONCE for the entire batch (light files, fast render)
            val frontBg = decodeBackground(project.id, project.frontBackground.localFileName)
            val backBg = decodeBackground(project.id, project.backBackground.localFileName)

            val pdf = PdfDocument()
            try {
                val pageWpt = UnitConverter.mmToPt(plan.sheetWidthMm).toInt().coerceAtLeast(1)
                val pageHpt = UnitConverter.mmToPt(plan.sheetHeightMm).toInt().coerceAtLeast(1)
                val totalSteps = if (config.duplexEnabled) plan.totalPages * 2 else plan.totalPages
                var doneSteps = 0

                val chunks = activeRecords.chunked(plan.cardsPerPage)
                chunks.forEach { pageRecords ->
                    coroutineContext.ensureActive()
                    val frontInfo = PdfDocument.PageInfo.Builder(pageWpt, pageHpt, pdf.pages.size + 1).create()
                    val frontPage = pdf.startPage(frontInfo)
                    drawSheet(
                        canvas = frontPage.canvas,
                        pageW = pageWpt.toFloat(),
                        pageH = pageHpt.toFloat(),
                        plan = plan,
                        project = project,
                        side = PageSide.FRONT,
                        records = pageRecords,
                        bgBitmap = frontBg,
                        config = config,
                        isBackDuplex = false
                    )
                    pdf.finishPage(frontPage)
                    onProgress(++doneSteps, totalSteps)

                    if (config.duplexEnabled && project.setup.doubleSided) {
                        coroutineContext.ensureActive()
                        val backInfo = PdfDocument.PageInfo.Builder(pageWpt, pageHpt, pdf.pages.size + 1).create()
                        val backPage = pdf.startPage(backInfo)
                        drawSheet(
                            canvas = backPage.canvas,
                            pageW = pageWpt.toFloat(),
                            pageH = pageHpt.toFloat(),
                            plan = plan,
                            project = project,
                            side = PageSide.BACK,
                            records = pageRecords,
                            bgBitmap = backBg,
                            config = config,
                            isBackDuplex = true
                        )
                        pdf.finishPage(backPage)
                        onProgress(++doneSteps, totalSteps)
                    }
                }

                val out = context.contentResolver.openOutputStream(targetUri)
                    ?: throw IllegalStateException("Cannot open PDF destination")
                out.use { pdf.writeTo(it) }
            } finally {
                pdf.close()
                frontBg?.recycle()
                backBg?.recycle()
            }
        }
    }

    suspend fun exportImagesZipToUri(
        project: CardProject,
        records: List<CardRecord>,
        format: ExportFormat,
        config: ImpositionConfig,
        targetUri: Uri,
        onProgress: (Int, Int) -> Unit
    ): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val activeRecords = records.filterNot { it.excluded }.ifEmpty {
                listOf(CardRecord(uniqueKey = "SAMPLE", values = emptyMap()))
            }
            val cardWpx = UnitConverter.mmToPx(project.setup.totalWidthMm, config.dpiPreset.dpi)
            val cardHpx = UnitConverter.mmToPx(project.setup.totalHeightMm, config.dpiPreset.dpi)
            val frontBg = decodeBackground(project.id, project.frontBackground.localFileName)

            val compressFormat = when (format) {
                ExportFormat.PNG -> Bitmap.CompressFormat.PNG
                ExportFormat.WEBP -> if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                    Bitmap.CompressFormat.WEBP_LOSSY
                } else {
                    @Suppress("DEPRECATION")
                    Bitmap.CompressFormat.WEBP
                }
                else -> Bitmap.CompressFormat.JPEG
            }
            val quality = if (format == ExportFormat.PNG) 100 else config.jpgQuality.coerceIn(30, 100)

            try {
                val out = context.contentResolver.openOutputStream(targetUri)
                    ?: throw IllegalStateException("Cannot open ZIP destination")
                out.use { stream ->
                    ZipOutputStream(stream).use { zip ->
                        activeRecords.forEachIndexed { idx, record ->
                            coroutineContext.ensureActive()
                            val bmp = Bitmap.createBitmap(cardWpx, cardHpx, Bitmap.Config.ARGB_8888)
                            val canvas = Canvas(bmp)
                            canvas.drawColor(Color.WHITE)
                            drawCard(
                                canvas = canvas,
                                dest = RectF(0f, 0f, cardWpx.toFloat(), cardHpx.toFloat()),
                                project = project,
                                side = PageSide.FRONT,
                                record = record,
                                bgBitmap = frontBg
                            )
                            val bytesOut = ByteArrayOutputStream()
                            bmp.compress(compressFormat, quality, bytesOut)
                            bmp.recycle()

                            val nameVal = record.values.entries.firstOrNull { it.key.contains("name", true) }?.value.orEmpty()
                            val entryName = ImpositionEngine.sanitizeFileName(record.uniqueKey, nameVal, format.ext)
                            zip.putNextEntry(ZipEntry(entryName))
                            zip.write(bytesOut.toByteArray())
                            zip.closeEntry()
                            onProgress(idx + 1, activeRecords.size)
                        }
                    }
                }
            } finally {
                frontBg?.recycle()
            }
        }
    }

    suspend fun exportTextFormatZipToUri(
        project: CardProject,
        records: List<CardRecord>,
        format: ExportFormat,
        targetUri: Uri,
        onProgress: (Int, Int) -> Unit
    ): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val activeRecords = records.filterNot { it.excluded }.ifEmpty {
                listOf(CardRecord(uniqueKey = "SAMPLE", values = emptyMap()))
            }
            val out = context.contentResolver.openOutputStream(targetUri)
                ?: throw IllegalStateException("Cannot open ZIP destination")
            out.use { stream ->
                ZipOutputStream(stream).use { zip ->
                    activeRecords.forEachIndexed { idx, record ->
                        coroutineContext.ensureActive()
                        val content = when (format) {
                            ExportFormat.SVG -> ExtraFormatRenderer.renderSvg(project, PageSide.FRONT, record)
                            ExportFormat.HTML -> ExtraFormatRenderer.renderHtml(project, PageSide.FRONT, record)
                            else -> error("Unsupported text export format: $format")
                        }
                        val nameVal = record.values.entries.firstOrNull { it.key.contains("name", true) }?.value.orEmpty()
                        val entryName = ImpositionEngine.sanitizeFileName(record.uniqueKey, nameVal, format.ext)
                        zip.putNextEntry(ZipEntry(entryName))
                        zip.write(content.toByteArray(Charsets.UTF_8))
                        zip.closeEntry()
                        onProgress(idx + 1, activeRecords.size)
                    }
                }
            }
        }
    }

    private fun drawSheet(
        canvas: Canvas,
        pageW: Float,
        pageH: Float,
        plan: ImpositionPlan,
        project: CardProject,
        side: PageSide,
        records: List<CardRecord>,
        bgBitmap: Bitmap?,
        config: ImpositionConfig,
        isBackDuplex: Boolean
    ) {
        canvas.drawColor(Color.WHITE)
        val pxPerMmX = pageW / plan.sheetWidthMm.toFloat()
        val pxPerMmY = pageH / plan.sheetHeightMm.toFloat()
        val markPaint = Paint().apply {
            color = Color.DKGRAY
            strokeWidth = 0.6f
            style = Paint.Style.STROKE
        }

        records.forEachIndexed { idx, record ->
            val baseSlot = plan.slots.getOrNull(idx) ?: return@forEachIndexed
            val slot = if (isBackDuplex) {
                ImpositionEngine.mirrorSlotForDuplex(
                    baseSlot, plan.sheetWidthMm, plan.sheetHeightMm,
                    config.flipEdge, config.duplexOffsetXMm, config.duplexOffsetYMm
                )
            } else {
                baseSlot
            }

            val dest = RectF(
                (slot.xMm * pxPerMmX).toFloat(),
                (slot.yMm * pxPerMmY).toFloat(),
                ((slot.xMm + slot.widthMm) * pxPerMmX).toFloat(),
                ((slot.yMm + slot.heightMm) * pxPerMmY).toFloat()
            )
            drawCard(canvas, dest, project, side, record, bgBitmap)

            if (config.cutMarks) {
                val len = 6f
                canvas.drawLine(dest.left - len, dest.top, dest.left, dest.top, markPaint)
                canvas.drawLine(dest.left, dest.top - len, dest.left, dest.top, markPaint)
                canvas.drawLine(dest.right, dest.top, dest.right + len, dest.top, markPaint)
                canvas.drawLine(dest.right, dest.top - len, dest.right, dest.top, markPaint)
                canvas.drawLine(dest.left - len, dest.bottom, dest.left, dest.bottom, markPaint)
                canvas.drawLine(dest.left, dest.bottom, dest.left, dest.bottom + len, markPaint)
                canvas.drawLine(dest.right, dest.bottom, dest.right + len, dest.bottom, markPaint)
                canvas.drawLine(dest.right, dest.bottom, dest.right, dest.bottom + len, markPaint)
            }
        }
    }

    private fun drawCard(
        canvas: Canvas,
        dest: RectF,
        project: CardProject,
        side: PageSide,
        record: CardRecord,
        bgBitmap: Bitmap?
    ) {
        val setup = project.setup
        canvas.save()
        canvas.clipRect(dest)
        val bgSolidColor = safeColor(project.backgroundFor(side).solidColorHex, Color.WHITE)
        canvas.drawPaint(Paint().apply { color = bgSolidColor })

        if (bgBitmap != null) {
            val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
            bgPaint.alpha = (project.backgroundFor(side).opacity.coerceIn(0f, 1f) * 255).toInt()
            canvas.drawBitmap(bgBitmap, null, dest, bgPaint)
        }

        val scaleX = dest.width() / setup.totalWidthMm.toFloat()
        val scaleY = dest.height() / setup.totalHeightMm.toFloat()

        val sorted = EditorEngine.sortedForRender(project.elementsFor(side))
        sorted.forEach { el ->
            val left = dest.left + ((setup.bleedMm + el.xMm) * scaleX).toFloat()
            val top = dest.top + ((setup.bleedMm + el.yMm) * scaleY).toFloat()
            val right = left + (el.widthMm * scaleX).toFloat()
            val bottom = top + (el.heightMm * scaleY).toFloat()
            val elRect = RectF(left, top, right, bottom)
            drawElement(canvas, el, elRect, project.id, record, scaleX, scaleY)
        }

        canvas.restore()
    }

    private fun drawElement(
        canvas: Canvas,
        el: CardElement,
        rect: RectF,
        projectId: String,
        record: CardRecord,
        scaleX: Float,
        scaleY: Float
    ) {
        val cornerPx = (el.boxStyle.radiusMm * scaleX).toFloat().coerceAtLeast(0f)
        if (el.boxStyle.fillEnabled) {
            val p = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = safeColor(el.boxStyle.fillColorHex, Color.LTGRAY)
                alpha = (el.boxStyle.opacity.coerceIn(0f, 1f) * 255).toInt()
            }
            if (cornerPx > 0f) canvas.drawRoundRect(rect, cornerPx, cornerPx, p) else canvas.drawRect(rect, p)
        }
        if (el.boxStyle.borderEnabled) {
            val p = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = safeColor(el.boxStyle.borderColorHex, Color.BLACK)
                style = Paint.Style.STROKE
                strokeWidth = (el.boxStyle.borderWidthMm * scaleX).toFloat().coerceAtLeast(1f)
                when (el.boxStyle.borderStyle) {
                    "dashed" -> pathEffect = DashPathEffect(floatArrayOf(strokeWidth * 4f, strokeWidth * 2.5f), 0f)
                    "dotted" -> pathEffect = DashPathEffect(floatArrayOf(strokeWidth * 1.2f, strokeWidth * 2f), 0f)
                }
            }
            if (cornerPx > 0f) canvas.drawRoundRect(rect, cornerPx, cornerPx, p) else canvas.drawRect(rect, p)
        }

        when (el.type) {
            ElementType.PHOTO -> {
                val pKey = record.photoKey ?: DataMergeEngine.normalizePhotoKey(record.uniqueKey)
                val photoBmp = findPhotoBitmap(projectId, pKey)
                if (photoBmp != null) {
                    canvas.drawBitmap(photoBmp, null, rect, Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG))
                    photoBmp.recycle()
                }
            }
            ElementType.STATIC_TEXT,
            ElementType.DYNAMIC_FIELD,
            ElementType.LABEL_VALUE,
            ElementType.AUTO_SERIAL,
            ElementType.ISSUE_DATE -> {
                val raw = resolveText(el, record)
                val textPx = (el.textStyle.fontSizePt * 0.3528f * scaleY).coerceAtLeast(4f)
                val style = when {
                    el.textStyle.bold && el.textStyle.italic -> Typeface.BOLD_ITALIC
                    el.textStyle.bold -> Typeface.BOLD
                    el.textStyle.italic -> Typeface.ITALIC
                    else -> Typeface.NORMAL
                }
                val tp = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = safeColor(el.textStyle.colorHex, Color.BLACK)
                    textSize = textPx
                    typeface = VmCardFonts.resolveAndroidTypeface(el.textStyle.fontFamily, el.textStyle.bold, el.textStyle.italic)
                    isUnderlineText = el.textStyle.underline
                }
                val align = when (el.textStyle.horizontalAlign) {
                    HorizontalAlign.START -> Layout.Alignment.ALIGN_NORMAL
                    HorizontalAlign.CENTER -> Layout.Alignment.ALIGN_CENTER
                    HorizontalAlign.END -> Layout.Alignment.ALIGN_OPPOSITE
                    HorizontalAlign.JUSTIFY -> Layout.Alignment.ALIGN_NORMAL
                }
                val curveDeg = el.textStyle.curveAngleDeg
                if (kotlin.math.abs(curveDeg) >= 2f && raw.isNotBlank()) {
                    val arcPath = Path()
                    val arcRect = RectF(
                        rect.left,
                        rect.top,
                        rect.right,
                        rect.top + rect.height().coerceAtLeast(rect.width() * 0.4f) * 2f
                    )
                    if (curveDeg > 0f) {
                        arcPath.addArc(arcRect, 180f + (180f - curveDeg) / 2f, curveDeg)
                    } else {
                        val absDeg = kotlin.math.abs(curveDeg)
                        arcPath.addArc(arcRect, (180f - absDeg) / 2f, absDeg)
                    }
                    tp.textAlign = when (el.textStyle.horizontalAlign) {
                        HorizontalAlign.START -> Paint.Align.LEFT
                        HorizontalAlign.CENTER -> Paint.Align.CENTER
                        HorizontalAlign.END -> Paint.Align.RIGHT
                        HorizontalAlign.JUSTIFY -> Paint.Align.LEFT
                    }
                    canvas.save()
                    canvas.drawTextOnPath(raw, arcPath, 0f, textPx * 0.35f, tp)
                    canvas.restore()
                } else {
                    val layoutW = rect.width().toInt().coerceAtLeast(1)
                    val staticLayout = StaticLayout.Builder.obtain(raw, 0, raw.length, tp, layoutW)
                        .setAlignment(align)
                        .setMaxLines(el.textStyle.maxLines.coerceAtLeast(1))
                        .build()
                    canvas.save()
                    canvas.translate(rect.left, rect.top)
                    staticLayout.draw(canvas)
                    canvas.restore()
                }
            }
            ElementType.TABLE -> {
                val tbl = TableEngine.ensureTable(el.tableConfig)
                val totalColW = tbl.colWeights.sum().coerceAtLeast(0.1f)
                val totalRowH = tbl.rowWeights.sum().coerceAtLeast(0.1f)
                val rectW = rect.width()
                val rectH = rect.height()
                val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    style = Paint.Style.STROKE
                    color = safeColor(tbl.borderColorHex, Color.DKGRAY)
                    strokeWidth = kotlin.math.max(1f, (el.boxStyle.borderWidthMm * scaleX).toFloat())
                }
                val headerFillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    style = Paint.Style.FILL
                    color = safeColor(tbl.headerBgHex, Color.LTGRAY)
                }
                val cellTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = safeColor(el.textStyle.colorHex, Color.BLACK)
                    textSize = (el.textStyle.fontSizePt * scaleY * (25.4f / 72f)).toFloat()
                    typeface = VmCardFonts.resolveAndroidTypeface(el.textStyle.fontFamily, el.textStyle.bold, el.textStyle.italic)
                    textAlign = when (tbl.cellAlign) {
                        HorizontalAlign.START, HorizontalAlign.JUSTIFY -> Paint.Align.LEFT
                        HorizontalAlign.CENTER -> Paint.Align.CENTER
                        HorizontalAlign.END -> Paint.Align.RIGHT
                    }
                }
                val hdrTextPaint = Paint(cellTextPaint).apply {
                    typeface = VmCardFonts.resolveAndroidTypeface(el.textStyle.fontFamily, true, el.textStyle.italic)
                }
                var curY = rect.top
                for (r in 0 until tbl.rows) {
                    val rowH = rectH * (tbl.rowWeights[r] / totalRowH)
                    var curX = rect.left
                    val isHeader = r == 0 && tbl.headerRow
                    for (c in 0 until tbl.cols) {
                        val colW = rectW * (tbl.colWeights[c] / totalColW)
                        if (TableEngine.isCoveredBySpan(tbl, r, c)) {
                            curX += colW
                            continue
                        }
                        val sp = TableEngine.spanFor(tbl, r, c)
                        val spanW = (c until (c + sp.colSpan).coerceAtMost(tbl.cols))
                            .sumOf { (rectW * (tbl.colWeights[it] / totalColW)).toDouble() }.toFloat()
                        val spanH = (r until (r + sp.rowSpan).coerceAtMost(tbl.rows))
                            .sumOf { (rectH * (tbl.rowWeights[it] / totalRowH)).toDouble() }.toFloat()
                        val cellRect = RectF(curX, curY, curX + spanW, curY + spanH)
                        if (isHeader) {
                            canvas.drawRect(cellRect, headerFillPaint)
                        }
                        if (tbl.borderEnabled) {
                            canvas.drawRect(cellRect, borderPaint)
                        }
                        val rawCell = tbl.cells.getOrNull(r)?.getOrNull(c).orEmpty()
                        val mergedCell = replaceTokens(rawCell, record)
                        val p = if (isHeader) hdrTextPaint else cellTextPaint
                        val tx = when (tbl.cellAlign) {
                            HorizontalAlign.START, HorizontalAlign.JUSTIFY -> cellRect.left + 6f
                            HorizontalAlign.CENTER -> cellRect.centerX()
                            HorizontalAlign.END -> cellRect.right - 6f
                        }
                        val fm = p.fontMetrics
                        val ty = cellRect.centerY() - (fm.ascent + fm.descent) / 2f
                        canvas.save()
                        canvas.clipRect(cellRect)
                        canvas.drawText(mergedCell, tx, ty, p)
                        canvas.restore()
                        curX += colW
                    }
                    curY += rowH
                }
            }
            else -> Unit
        }
    }

    private fun replaceTokens(raw: String, record: CardRecord): String {
        var result = raw
        record.values.forEach { (k, v) ->
            result = result.replace("{{$k}}", v, ignoreCase = true)
        }
        return result
    }

    private fun resolveText(el: CardElement, record: CardRecord): String {
        var result = if (el.type == ElementType.LABEL_VALUE) "${el.labelPrefix}${el.text}" else el.text
        record.values.forEach { (k, v) ->
            result = result.replace("{{$k}}", v, ignoreCase = true)
        }
        return result
    }

    private fun decodeBackground(projectId: String, fileName: String?): Bitmap? {
        if (fileName.isNullOrBlank()) return null
        val file = File(File(context.filesDir, "assets/$projectId"), fileName)
        return if (file.exists()) runCatching { BitmapFactory.decodeFile(file.absolutePath) }.getOrNull() else null
    }

    private fun findPhotoBitmap(projectId: String, photoKey: String): Bitmap? {
        if (photoKey.isBlank()) return null
        val dir = File(context.filesDir, "photos/$projectId")
        val match = dir.listFiles()?.firstOrNull {
            DataMergeEngine.normalizePhotoKey(it.name) == photoKey
        } ?: return null
        return runCatching { BitmapFactory.decodeFile(match.absolutePath) }.getOrNull()
    }

    private fun safeColor(hex: String, fallback: Int): Int =
        runCatching { Color.parseColor(hex) }.getOrDefault(fallback)
}
