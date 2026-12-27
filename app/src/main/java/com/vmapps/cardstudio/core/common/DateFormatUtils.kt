package com.vmapps.cardstudio.core.common

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

/**
 * India-first date formatting: DD/MM/YYYY in Asia/Kolkata timezone.
 */
object DateFormatUtils {
    private val indiaTimeZone: TimeZone = TimeZone.getTimeZone("Asia/Kolkata")

    fun formatDateIndian(epochMs: Long): String {
        val formatter = SimpleDateFormat("dd/MM/yyyy", Locale.ENGLISH)
        formatter.timeZone = indiaTimeZone
        return formatter.format(Date(epochMs))
    }

    fun formatDateTimeIndian(epochMs: Long): String {
        val formatter = SimpleDateFormat("dd/MM/yyyy, hh:mm a", Locale.ENGLISH)
        formatter.timeZone = indiaTimeZone
        return formatter.format(Date(epochMs))
    }
}
