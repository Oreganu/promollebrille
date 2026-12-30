package com.example.ui

import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.max

object PegelFormatters {
    private val germanLocale = Locale.GERMAN
    private val symbols = DecimalFormatSymbols(germanLocale).apply {
        decimalSeparator = ','
        groupingSeparator = '.'
    }

    private val bacFormat = DecimalFormat("0.00", symbols)
    private val bacOneFormat = DecimalFormat("0.0", symbols)
    private val euroFormat = DecimalFormat("0.00", symbols)
    private val abvFormat = DecimalFormat("0.#", symbols)
    private val gramsFormat = DecimalFormat("0", symbols)
    private val timeFormat = SimpleDateFormat("HH:mm", germanLocale)
    private val dateShortFormat = SimpleDateFormat("EE, dd.MM.", germanLocale)
    private val fullDateFormat = SimpleDateFormat("dd. MMM yyyy", germanLocale)

    fun formatBac(value: Double): String = bacFormat.format(max(0.0, value))

    fun formatBacShort(value: Double): String = bacOneFormat.format(max(0.0, value))

    fun formatBacWithUnit(value: Double): String = "${formatBac(value)} ‰"

    fun formatEuro(value: Double): String = "${euroFormat.format(max(0.0, value))} €"

    fun formatAbv(value: Double): String = "${abvFormat.format(max(0.0, value))} %"

    fun formatGrams(value: Double): String = "${gramsFormat.format(max(0.0, value))} g"

    fun formatVolume(ml: Int): String {
        return if (ml >= 1000) {
            val l = ml / 1000.0
            "${abvFormat.format(l)} l"
        } else {
            "$ml ml"
        }
    }

    fun formatTime(millis: Long): String = "${timeFormat.format(Date(millis))} Uhr"

    fun formatTimeCompact(millis: Long): String = timeFormat.format(Date(millis))

    fun formatRelativeDuration(targetMillis: Long, nowMillis: Long): String {
        val diffMin = ((targetMillis - nowMillis) / 60_000L).coerceAtLeast(0L)
        if (diffMin < 1L) return "jetzt"
        val hours = diffMin / 60L
        val mins = diffMin % 60L
        return when {
            hours == 0L -> "in $mins Min."
            mins == 0L -> "in $hours Std."
            else -> "in $hours Std. $mins Min."
        }
    }

    fun formatSessionDateLabel(startMillis: Long, nowMillis: Long): String {
        val nowCal = Calendar.getInstance().apply { timeInMillis = nowMillis }
        val startCal = Calendar.getInstance().apply { timeInMillis = startMillis }

        val sameYear = nowCal.get(Calendar.YEAR) == startCal.get(Calendar.YEAR)
        val dayDiff = nowCal.get(Calendar.DAY_OF_YEAR) - startCal.get(Calendar.DAY_OF_YEAR)

        return when {
            sameYear && dayDiff == 0 -> "Heute"
            sameYear && dayDiff == 1 -> "Gestern"
            sameYear -> dateShortFormat.format(Date(startMillis))
            else -> fullDateFormat.format(Date(startMillis))
        }
    }

    /** Parses German or English decimal input safely (e.g. "4,5" or "4.5"). */
    fun parseLocalizedDouble(raw: String): Double? {
        val cleaned = raw.trim().replace(',', '.')
        return cleaned.toDoubleOrNull()
    }
}
