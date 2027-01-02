package com.himnario.iglesia.ui.util

import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import java.util.Locale

private val SPANISH: Locale = Locale.forLanguageTag("es-ES")
private val FULL_DATE = DateTimeFormatter.ofPattern("EEEE d 'de' MMMM", SPANISH)
private val SHORT_DATE = DateTimeFormatter.ofPattern("EEE d MMM", SPANISH)
private val TIME = DateTimeFormatter.ofPattern("HH:mm")
private val MONTH_SHORT = DateTimeFormatter.ofPattern("MMM", SPANISH)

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
