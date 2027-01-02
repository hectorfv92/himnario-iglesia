package com.himnario.iglesia.ui.util

import java.time.Instant
import java.time.YearMonth
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import java.util.Locale

private val SPANISH: Locale = Locale.forLanguageTag("es-ES")
private val FULL_DATE = DateTimeFormatter.ofPattern("EEEE d 'de' MMMM", SPANISH)
private val SHORT_DATE = DateTimeFormatter.ofPattern("EEE d MMM", SPANISH)
private val TIME = DateTimeFormatter.ofPattern("HH:mm")
private val MONTH_SHORT = DateTimeFormatter.ofPattern("MMM", SPANISH)
private val MONTH_YEAR = DateTimeFormatter.ofPattern("MMMM 'de' yyyy", SPANISH)
private val DAY_MONTH = DateTimeFormatter.ofPattern("d MMM", SPANISH)
private val DAY_MONTH_YEAR = DateTimeFormatter.ofPattern("d MMM yyyy", SPANISH)

private fun capitalize(text: String): String =
    text.replaceFirstChar { if (it.isLowerCase()) it.titlecase(SPANISH) else it.toString() }

/** "Domingo, 4 de enero · 10:00" */
fun formatServiceDateTime(millis: Long): String {
    val zdt = Instant.ofEpochMilli(millis).atZone(ZoneId.systemDefault())
    return "${capitalize(zdt.format(FULL_DATE))} · ${zdt.format(TIME)}"
}

/** "Dom 4 ene" */
fun formatServiceDateOnly(millis: Long): String {
    val zdt = Instant.ofEpochMilli(millis).atZone(ZoneId.systemDefault())
    return capitalize(zdt.format(SHORT_DATE))
}

/** "10:00" */
fun formatServiceTimeOnly(millis: Long): String =
    Instant.ofEpochMilli(millis).atZone(ZoneId.systemDefault()).format(TIME)

/** "Dom 4 ene · 10:00" */
fun formatServiceShortDateTime(millis: Long): String =
    "${formatServiceDateOnly(millis)} · ${formatServiceTimeOnly(millis)}"

fun serviceDayNumber(millis: Long): String =
    Instant.ofEpochMilli(millis).atZone(ZoneId.systemDefault()).dayOfMonth.toString()

fun serviceMonthShort(millis: Long): String =
    Instant.ofEpochMilli(millis)
        .atZone(ZoneId.systemDefault())
        .format(MONTH_SHORT)
        .removeSuffix(".")
        .uppercase(SPANISH)

/**
 * Etiqueta del periodo del panel: "Enero de 2027" si es un mes completo;
 * si no, "3 ene – 28 feb 2027" (o con año en ambas fechas si cambia el año).
 */
fun formatPeriodLabel(startMillis: Long, endExclusiveMillis: Long): String {
    val zone = ZoneId.systemDefault()
    val start = Instant.ofEpochMilli(startMillis).atZone(zone).toLocalDate()
    val end = Instant.ofEpochMilli((endExclusiveMillis - 1).coerceAtLeast(startMillis)).atZone(zone).toLocalDate()
    val month = YearMonth.from(start)
    if (start == month.atDay(1) && end == month.atEndOfMonth()) {
        return capitalize(start.format(MONTH_YEAR))
    }
    return if (start.year == end.year) {
        "${start.format(DAY_MONTH).replace(".", "")} – " +
            "${end.format(DAY_MONTH).replace(".", "")} ${end.year}"
    } else {
        "${start.format(DAY_MONTH_YEAR).replace(".", "")} – " +
            "${end.format(DAY_MONTH_YEAR).replace(".", "")}"
    }
}

/** "3 ene 2027" para los botones de Desde y Hasta. */
fun formatDayMonthYear(millis: Long): String =
    capitalize(Instant.ofEpochMilli(millis).atZone(ZoneId.systemDefault()).format(DAY_MONTH_YEAR).replace(".", ""))

/** Etiqueta cercana: "Hoy", "Mañana", "En 5 días", "Ayer" o "Hace 3 días". */
fun relativeDayLabel(millis: Long, now: Long = System.currentTimeMillis()): String {
    val zone = ZoneId.systemDefault()
    val target = Instant.ofEpochMilli(millis).atZone(zone).toLocalDate()
    val today = Instant.ofEpochMilli(now).atZone(zone).toLocalDate()
    val days = ChronoUnit.DAYS.between(today, target)
    return when {
        days == 0L -> "Hoy"
        days == 1L -> "Mañana"
        days == -1L -> "Ayer"
        days > 1L -> "En $days días"
        else -> "Hace ${-days} días"
    }
}
