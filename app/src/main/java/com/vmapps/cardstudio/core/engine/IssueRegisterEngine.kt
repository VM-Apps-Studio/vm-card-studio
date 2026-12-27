package com.vmapps.cardstudio.core.engine

import com.vmapps.cardstudio.core.data.CardRecord
import kotlinx.serialization.Serializable

/**
 * Pure Kotlin serial generator, issue register, and offline QR payload builder.
 */
@Serializable
data class IssueRegisterEntry(
    val dateDdMmYyyy: String,
    val templateName: String,
    val recordId: String,
    val holderName: String,
    val serial: String,
    val format: String
)

object IssueRegisterEngine {

    /** Formats a zero-padded serial (e.g. prefix="SR-", num=1 -> "SR-0001"). */
    fun formatSerial(prefix: String, number: Int, width: Int = 4): String =
        "$prefix${number.toString().padStart(width, '0')}"

    /** Computes the next unused serial strictly higher than any existing serial. */
    fun nextUnusedSerial(existing: List<IssueRegisterEntry>, prefix: String = "SR-", width: Int = 4): String {
        val maxUsed = existing.mapNotNull { entry ->
            entry.serial.removePrefix(prefix).toIntOrNull()
        }.maxOrNull() ?: 0
        return formatSerial(prefix, maxUsed + 1, width)
    }

    /** Returns true if a serial or recordId already exists in the register (warns, never reuses silently). */
    fun findDuplicates(
        existing: List<IssueRegisterEntry>,
        serial: String,
        recordId: String
    ): List<IssueRegisterEntry> =
        existing.filter {
            it.serial.equals(serial, ignoreCase = true) ||
                (recordId.isNotBlank() && it.recordId.equals(recordId, ignoreCase = true))
        }

    /** Builds deterministic QR payload from selected record fields. Offline QR does NOT prove authenticity. */
    fun buildQrPayload(record: CardRecord, fieldKeys: List<String>): String {
        val keys = if (fieldKeys.isNotEmpty()) fieldKeys else record.values.keys.toList()
        return keys.joinToString("|") { key -> "$key=${record.values[key].orEmpty()}" }
    }

    /** Exports the issue register as UTF-8 BOM CSV. */
    fun toCsv(entries: List<IssueRegisterEntry>): String {
        val header = "date,template,record_id,name,serial,format"
        val rows = entries.joinToString("\n") { e ->
            "${e.dateDdMmYyyy},${escape(e.templateName)},${escape(e.recordId)},${escape(e.holderName)},${e.serial},${e.format}"
        }
        return "\uFEFF$header\n$rows\n"
    }

    private fun escape(value: String): String =
        if (value.contains(',') || value.contains('"')) "\"${value.replace("\"", "\"\"")}\"" else value
}
