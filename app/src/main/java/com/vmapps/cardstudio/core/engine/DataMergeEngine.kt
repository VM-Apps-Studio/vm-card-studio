package com.vmapps.cardstudio.core.engine

import com.vmapps.cardstudio.core.data.CardProject
import com.vmapps.cardstudio.core.data.CardRecord
import com.vmapps.cardstudio.core.data.DataFieldDef
import com.vmapps.cardstudio.core.data.ElementType
import com.vmapps.cardstudio.core.data.FieldType
import com.vmapps.cardstudio.core.data.ParsedTable
import com.vmapps.cardstudio.core.data.ValidationIssue
import com.vmapps.cardstudio.core.data.ValidationIssueType
import com.vmapps.cardstudio.core.data.ValidationSummary
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.util.zip.ZipEntry
import java.util.zip.ZipInputStream
import java.util.zip.ZipOutputStream

/**
 * Pure Kotlin mail-merge engine:
 * - Zero external Apache POI bloat (keeps arm64-v8a APK tiny).
 * - Preserves leading zeros ("0012") and DD/MM/YYYY dates verbatim as strings.
 * - Drives CSV / OpenXML .xlsx generation, upload parsing, mapping, validation, and photo matching.
 */
object DataMergeEngine {

    private val DYNAMIC_ELEMENT_TYPES = setOf(
        ElementType.DYNAMIC_FIELD,
        ElementType.LABEL_VALUE,
        ElementType.PHOTO,
        ElementType.QR_CODE,
        ElementType.BARCODE_128,
        ElementType.ISSUE_DATE
    )

    fun extractDynamicFields(project: CardProject): List<DataFieldDef> {
        val seen = LinkedHashMap<String, DataFieldDef>()
        val allElements = project.frontElements + project.backElements
        val tokenRegex = Regex("\\{\\{\\s*([^{}]+?)\\s*\\}\\}")
        allElements.forEach { el ->
            // Extract inline {{token}} placeholders from ANY element (letters, resumes, notices, cards)
            val tableText = el.tableConfig?.cells?.flatten()?.joinToString(" ").orEmpty()
            val combinedText = "${el.labelPrefix} ${el.text} $tableText"
            val inlineTokens = tokenRegex.findAll(combinedText)
                .map { it.groupValues[1].trim() }
                .filter { it.isNotEmpty() }
                .toList()
            if (inlineTokens.isNotEmpty()) {
                inlineTokens.forEach { rawTok ->
                    val normKey = rawTok.lowercase().replace(Regex("[^a-z0-9\u0900-\u097F]+"), "_").trim('_')
                    if (normKey.isNotEmpty() && !seen.containsKey(normKey)) {
                        val isId = normKey.equals("id", true) || normKey.contains("roll", true) || normKey.contains("emp", true)
                        seen[normKey] = DataFieldDef(
                            key = normKey,
                            label = rawTok,
                            type = if (el.type == ElementType.PHOTO) FieldType.IMAGE else el.fieldMeta.type,
                            required = isId,
                            isIdField = isId
                        )
                    }
                }
            } else if (el.type in DYNAMIC_ELEMENT_TYPES) {
                val rawKey = el.fieldMeta.key.trim().ifEmpty {
                    el.name.lowercase().replace(Regex("[^a-z0-9\u0900-\u097F]+"), "_").trim('_')
                }
                if (rawKey.isNotEmpty() && !seen.containsKey(rawKey)) {
                    val isId = rawKey.equals("id", true) || rawKey.contains("roll", true) || rawKey.contains("emp", true)
                    seen[rawKey] = DataFieldDef(
                        key = rawKey,
                        label = el.fieldMeta.label.ifBlank { el.name },
                        type = el.fieldMeta.type,
                        required = el.fieldMeta.required || isId,
                        isIdField = isId
                    )
                }
            }
        }
        if (seen.isEmpty()) {
            seen["id"] = DataFieldDef(key = "id", label = "ID", type = FieldType.TEXT, required = true, isIdField = true)
            seen["name"] = DataFieldDef(key = "name", label = "Name", type = FieldType.TEXT, required = true)
        }
        return seen.values.toList()
    }

    /** Generates UTF-8 BOM CSV template so Microsoft Excel displays Devanagari properly. */
    fun generateCsvTemplate(fields: List<DataFieldDef>): String {
        val header = fields.joinToString(",") { escapeCsv(it.key) }
        val example = fields.joinToString(",") { field ->
            escapeCsv(exampleValueFor(field))
        }
        return "\uFEFF$header\n$example\n"
    }

    /** Generates a real lightweight OpenXML .xlsx workbook with Data + Instructions sheets. */
    fun generateXlsxTemplateBytes(fields: List<DataFieldDef>): ByteArray {
        val out = ByteArrayOutputStream()
        ZipOutputStream(out).use { zip ->
            writeZipEntry(zip, "[Content_Types].xml", CONTENT_TYPES_XML)
            writeZipEntry(zip, "_rels/.rels", ROOT_RELS_XML)
            writeZipEntry(zip, "xl/workbook.xml", WORKBOOK_XML)
            writeZipEntry(zip, "xl/_rels/workbook.xml.rels", WORKBOOK_RELS_XML)
            writeZipEntry(zip, "xl/styles.xml", STYLES_XML)
            writeZipEntry(zip, "xl/worksheets/sheet1.xml", buildDataSheetXml(fields))
            writeZipEntry(zip, "xl/worksheets/sheet2.xml", buildInstructionsSheetXml(fields))
        }
        return out.toByteArray()
    }

    /** Parses RFC-4180 CSV text keeping leading zeros and raw DD/MM/YYYY strings untouched. */
    fun parseCsv(rawText: String): ParsedTable {
        val cleaned = rawText.removePrefix("\uFEFF").replace("\r\n", "\n").replace("\r", "\n")
        val allRows = mutableListOf<List<String>>()
        var currentRow = mutableListOf<String>()
        val cell = StringBuilder()
        var inQuotes = false
        var i = 0

        while (i < cleaned.length) {
            val ch = cleaned[i]
            when {
                inQuotes -> {
                    if (ch == '"') {
                        if (i + 1 < cleaned.length && cleaned[i + 1] == '"') {
                            cell.append('"')
                            i++
                        } else {
                            inQuotes = false
                        }
                    } else {
                        cell.append(ch)
                    }
                }
                ch == '"' -> inQuotes = true
                ch == ',' -> {
                    currentRow.add(cell.toString().trim())
                    cell.clear()
                }
                ch == '\n' -> {
                    currentRow.add(cell.toString().trim())
                    cell.clear()
                    if (currentRow.any { it.isNotEmpty() }) allRows.add(currentRow)
                    currentRow = mutableListOf()
                }
                else -> cell.append(ch)
            }
            i++
        }
        if (cell.isNotEmpty() || currentRow.isNotEmpty()) {
            currentRow.add(cell.toString().trim())
            if (currentRow.any { it.isNotEmpty() }) allRows.add(currentRow)
        }

        if (allRows.isEmpty()) return ParsedTable(emptyList(), emptyList())
        return ParsedTable(headers = allRows.first(), rows = allRows.drop(1))
    }

    /** Parses lightweight OpenXML .xlsx sheets preserving raw string values and leading zeros. */
    fun parseXlsx(bytes: ByteArray): ParsedTable {
        val entries = mutableMapOf<String, String>()
        ZipInputStream(ByteArrayInputStream(bytes)).use { zis ->
            var entry = zis.nextEntry
            while (entry != null) {
                if (!entry.isDirectory && entry.name.endsWith(".xml")) {
                    entries[entry.name] = zis.readBytes().toString(Charsets.UTF_8)
                }
                entry = zis.nextEntry
            }
        }

        val sharedStrings = entries["xl/sharedStrings.xml"]?.let { parseSharedStrings(it) } ?: emptyList()
        val sheetXml = entries["xl/worksheets/sheet1.xml"] ?: return ParsedTable(emptyList(), emptyList())
        val rows = parseSheetRows(sheetXml, sharedStrings)
        if (rows.isEmpty()) return ParsedTable(emptyList(), emptyList())
        return ParsedTable(headers = rows.first(), rows = rows.drop(1))
    }

    fun autoMapColumns(headers: List<String>, fields: List<DataFieldDef>): Map<String, Int> {
        val normalizedHeaders = headers.mapIndexed { idx, h ->
            idx to h.lowercase().replace(Regex("[^a-z0-9]+"), "")
        }
        val mapping = mutableMapOf<String, Int>()
        fields.forEach { field ->
            val targetKey = field.key.lowercase().replace(Regex("[^a-z0-9]+"), "")
            val targetLabel = field.label.lowercase().replace(Regex("[^a-z0-9]+"), "")
            val match = normalizedHeaders.firstOrNull { (_, norm) ->
                norm == targetKey || norm == targetLabel || norm.contains(targetKey)
            }
            if (match != null) mapping[field.key] = match.first
        }
        return mapping
    }

    fun buildRecordsFromTable(
        table: ParsedTable,
        fields: List<DataFieldDef>,
        mapping: Map<String, Int>,
        availablePhotoKeys: Set<String>
    ): List<CardRecord> {
        val idFieldKey = fields.firstOrNull { it.isIdField }?.key ?: fields.firstOrNull()?.key ?: "id"
        return table.rows.map { row ->
            val values = mutableMapOf<String, String>()
            fields.forEach { field ->
                val colIdx = mapping[field.key]
                values[field.key] = if (colIdx != null && colIdx in row.indices) row[colIdx] else ""
            }
            val uniqueKey = values[idFieldKey].orEmpty().trim()
            val normalizedPhoto = normalizePhotoKey(uniqueKey)
            val matchedPhoto = if (normalizedPhoto.isNotEmpty() && normalizedPhoto in availablePhotoKeys) {
                normalizedPhoto
            } else {
                null
            }
            CardRecord(uniqueKey = uniqueKey, values = values, photoKey = matchedPhoto)
        }
    }

    fun validateRecords(
        records: List<CardRecord>,
        fields: List<DataFieldDef>,
        availablePhotoKeys: Set<String>
    ): ValidationSummary {
        val issues = mutableListOf<ValidationIssue>()
        val byRecord = mutableMapOf<String, MutableList<ValidationIssue>>()
        val idCounts = records.filter { !it.excluded && it.uniqueKey.isNotBlank() }
            .groupingBy { it.uniqueKey.lowercase() }
            .eachCount()
        val requiresPhoto = fields.any { it.type == FieldType.IMAGE }
        var duplicateCount = 0
        var missingPhotoCount = 0

        records.forEachIndexed { idx, rec ->
            if (rec.excluded) return@forEachIndexed
            val recIssues = mutableListOf<ValidationIssue>()

            fields.filter { it.required && it.type != FieldType.IMAGE }.forEach { field ->
                if (rec.values[field.key].isNullOrBlank()) {
                    recIssues.add(
                        ValidationIssue(idx + 1, rec.recordId, ValidationIssueType.MISSING_REQUIRED, field.key, field.label)
                    )
                }
            }

            if (rec.uniqueKey.isNotBlank() && (idCounts[rec.uniqueKey.lowercase()] ?: 0) > 1) {
                duplicateCount++
                recIssues.add(
                    ValidationIssue(idx + 1, rec.recordId, ValidationIssueType.DUPLICATE_ID, "id", rec.uniqueKey)
                )
            }

            if (requiresPhoto) {
                val pKey = rec.photoKey ?: normalizePhotoKey(rec.uniqueKey)
                if (pKey.isBlank() || pKey !in availablePhotoKeys) {
                    missingPhotoCount++
                    recIssues.add(
                        ValidationIssue(idx + 1, rec.recordId, ValidationIssueType.MISSING_PHOTO, "photo", rec.uniqueKey)
                    )
                }
            }

            fields.forEach { field ->
                val v = rec.values[field.key].orEmpty()
                if (v.length > field.maxRecommendedChars) {
                    recIssues.add(
                        ValidationIssue(idx + 1, rec.recordId, ValidationIssueType.OVERFLOW_RISK, field.key, "${v.length} chars")
                    )
                }
            }

            if (recIssues.isNotEmpty()) {
                issues.addAll(recIssues)
                byRecord[rec.recordId] = recIssues
            }
        }

        val activeCount = records.count { !it.excluded }
        val errorRowCount = byRecord.count { (_, list) ->
            list.any { it.type == ValidationIssueType.MISSING_REQUIRED || it.type == ValidationIssueType.DUPLICATE_ID }
        }
        return ValidationSummary(
            totalRows = records.size,
            validRows = (activeCount - errorRowCount).coerceAtLeast(0),
            errorRows = errorRowCount,
            duplicateCount = duplicateCount,
            missingPhotoCount = missingPhotoCount,
            issues = issues,
            issuesByRecordId = byRecord
        )
    }

    /** Case-insensitive stem key for photo filename matching ("0012.JPG" → "0012"). */
    fun normalizePhotoKey(fileName: String): String {
        val base = fileName.substringAfterLast('/').substringAfterLast('\\')
        return base.substringBeforeLast('.').trim().lowercase()
    }

    private fun exampleValueFor(field: DataFieldDef): String = when {
        field.isIdField -> "0012"
        field.type == FieldType.DATE -> "27/12/2026"
        field.type == FieldType.NUMBER -> "95"
        field.type == FieldType.IMAGE -> "0012.jpg"
        else -> "Aarav Sharma"
    }

    private fun escapeCsv(value: String): String =
        if (value.contains(',') || value.contains('"') || value.contains('\n')) {
            "\"${value.replace("\"", "\"\"")}\""
        } else {
            value
        }

    private fun escapeXml(value: String): String =
        value.replace("&", "&amp;")
            .replace("<", "&lt;")
            .replace(">", "&gt;")
            .replace("\"", "&quot;")

    private fun unescapeXml(value: String): String =
        value.replace("&lt;", "<")
            .replace("&gt;", ">")
            .replace("&quot;", "\"")
            .replace("&amp;", "&")

    private fun writeZipEntry(zip: ZipOutputStream, name: String, content: String) {
        zip.putNextEntry(ZipEntry(name))
        zip.write(content.toByteArray(Charsets.UTF_8))
        zip.closeEntry()
    }

    private fun columnRef(colIndex: Int): String {
        var n = colIndex
        val sb = StringBuilder()
        while (n >= 0) {
            sb.insert(0, ('A' + (n % 26)))
            n = (n / 26) - 1
        }
        return sb.toString()
    }

    private fun buildDataSheetXml(fields: List<DataFieldDef>): String {
        val headerCells = fields.mapIndexed { idx, f ->
            """<c r="${columnRef(idx)}1" t="inlineStr" s="1"><is><t>${escapeXml(f.key)}</t></is></c>"""
        }.joinToString("")
        val exampleCells = fields.mapIndexed { idx, f ->
            """<c r="${columnRef(idx)}2" t="inlineStr" s="1"><is><t>${escapeXml(exampleValueFor(f))}</t></is></c>"""
        }.joinToString("")
        return """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<worksheet xmlns="http://schemas.openxmlformats.org/spreadsheetml/2006/main">
  <sheetData>
    <row r="1">$headerCells</row>
    <row r="2">$exampleCells</row>
  </sheetData>
</worksheet>"""
    }

    private fun buildInstructionsSheetXml(fields: List<DataFieldDef>): String {
        val lines = listOf(
            "VM CardStudio - Data Import Instructions",
            "1. Keep Row 1 headers exactly as generated in the Data sheet.",
            "2. ID, Roll No, and Mobile columns are formatted as Text so leading zeros (e.g. 0012) stay intact.",
            "3. Enter dates strictly as DD/MM/YYYY (example: 27/12/2026).",
            "4. Name photo files using the exact Unique ID (example: 0012.jpg).",
            "Columns: ${fields.joinToString(", ") { it.key }}"
        )
        val rows = lines.mapIndexed { i, text ->
            val r = i + 1
            """<row r="$r"><c r="A$r" t="inlineStr"><is><t>${escapeXml(text)}</t></is></c></row>"""
        }.joinToString("")
        return """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<worksheet xmlns="http://schemas.openxmlformats.org/spreadsheetml/2006/main">
  <sheetData>$rows</sheetData>
</worksheet>"""
    }

    private fun parseSharedStrings(xml: String): List<String> {
        val siRegex = Regex("<si[^>]*>(.*?)</si>", RegexOption.DOT_MATCHES_ALL)
        val tRegex = Regex("<t[^>]*>(.*?)</t>", RegexOption.DOT_MATCHES_ALL)
        return siRegex.findAll(xml).map { siMatch ->
            tRegex.findAll(siMatch.groupValues[1]).joinToString("") { unescapeXml(it.groupValues[1]) }
        }.toList()
    }

    private fun parseSheetRows(xml: String, sharedStrings: List<String>): List<List<String>> {
        val rowRegex = Regex("<row[^>]*>(.*?)</row>", RegexOption.DOT_MATCHES_ALL)
        val cellRegex = Regex("<c\\b([^>]*)>(.*?)</c>", RegexOption.DOT_MATCHES_ALL)
        val tAttrRegex = Regex("""t="([^"]+)"""")
        val vRegex = Regex("<v[^>]*>(.*?)</v>", RegexOption.DOT_MATCHES_ALL)
        val isTRegex = Regex("<t[^>]*>(.*?)</t>", RegexOption.DOT_MATCHES_ALL)

        return rowRegex.findAll(xml).mapNotNull { rowMatch ->
            val cells = cellRegex.findAll(rowMatch.groupValues[1]).map { cMatch ->
                val attrs = cMatch.groupValues[1]
                val body = cMatch.groupValues[2]
                val cellType = tAttrRegex.find(attrs)?.groupValues?.get(1).orEmpty()
                when (cellType) {
                    "s" -> {
                        val idx = vRegex.find(body)?.groupValues?.get(1)?.toIntOrNull() ?: -1
                        if (idx in sharedStrings.indices) sharedStrings[idx] else ""
                    }
                    "inlineStr" -> isTRegex.findAll(body).joinToString("") { unescapeXml(it.groupValues[1]) }
                    else -> vRegex.find(body)?.groupValues?.get(1)?.let { unescapeXml(it) }.orEmpty()
                }.trim()
            }.toList()
            if (cells.any { it.isNotEmpty() }) cells else null
        }.toList()
    }

    private const val CONTENT_TYPES_XML = """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<Types xmlns="http://schemas.openxmlformats.org/package/2006/content-types">
  <Default Extension="rels" ContentType="application/vnd.openxmlformats-package.relationships+xml"/>
  <Default Extension="xml" ContentType="application/xml"/>
  <Override PartName="/xl/workbook.xml" ContentType="application/vnd.openxmlformats-officedocument.spreadsheetml.sheet.main+xml"/>
  <Override PartName="/xl/styles.xml" ContentType="application/vnd.openxmlformats-officedocument.spreadsheetml.styles+xml"/>
  <Override PartName="/xl/worksheets/sheet1.xml" ContentType="application/vnd.openxmlformats-officedocument.spreadsheetml.worksheet+xml"/>
  <Override PartName="/xl/worksheets/sheet2.xml" ContentType="application/vnd.openxmlformats-officedocument.spreadsheetml.worksheet+xml"/>
</Types>"""

    private const val ROOT_RELS_XML = """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships">
  <Relationship Id="rId1" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/officeDocument" Target="xl/workbook.xml"/>
</Relationships>"""

    private const val WORKBOOK_XML = """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<workbook xmlns="http://schemas.openxmlformats.org/spreadsheetml/2006/main" xmlns:r="http://schemas.openxmlformats.org/officeDocument/2006/relationships">
  <sheets>
    <sheet name="Data" sheetId="1" r:id="rId1"/>
    <sheet name="Instructions" sheetId="2" r:id="rId2"/>
  </sheets>
</workbook>"""

    private const val WORKBOOK_RELS_XML = """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships">
  <Relationship Id="rId1" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/worksheet" Target="worksheets/sheet1.xml"/>
  <Relationship Id="rId2" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/worksheet" Target="worksheets/sheet2.xml"/>
  <Relationship Id="rId3" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/styles" Target="styles.xml"/>
</Relationships>"""

    private const val STYLES_XML = """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<styleSheet xmlns="http://schemas.openxmlformats.org/spreadsheetml/2006/main">
  <fonts count="1"><font><sz val="11"/><name val="Calibri"/></font></fonts>
  <fills count="1"><fill><patternFill patternType="none"/></fill></fills>
  <borders count="1"><border/></borders>
  <cellStyleXfs count="1"><xf numFmtId="0" fontId="0" fillId="0" borderId="0"/></cellStyleXfs>
  <cellXfs count="2">
    <xf numFmtId="0" fontId="0" fillId="0" borderId="0" xfId="0"/>
    <xf numFmtId="49" fontId="0" fillId="0" borderId="0" xfId="0" applyNumberFormat="1"/>
  </cellXfs>
</styleSheet>"""
}
