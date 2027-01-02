package com.himnario.iglesia.domain.usecase

import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZoneOffset

/** Cálculos de fecha y hora para los cultos. */
object ServiceTime {
    private val DEFAULT_TIME = LocalTime.of(10, 0)

    /**
     * Fecha y hora sugerida para un culto nuevo: el próximo domingo a las 10:00.
     * Si hoy es domingo antes de las 10:00, sugiere hoy mismo.
     */
    fun defaultStartsAt(now: Long, zone: ZoneId = ZoneId.systemDefault()): Long {
        val nowZdt = Instant.ofEpochMilli(now).atZone(zone)
        var date = nowZdt.toLocalDate()
        val daysUntilSunday = (DayOfWeek.SUNDAY.value - date.dayOfWeek.value + 7) % 7
        if (daysUntilSunday == 0) {
            if (!nowZdt.toLocalTime().isBefore(DEFAULT_TIME)) {
                date = date.plusWeeks(1)
            }
        } else {
            date = date.plusDays(daysUntilSunday.toLong())
        }
        return LocalDateTime.of(date, DEFAULT_TIME).atZone(zone).toInstant().toEpochMilli()
    }

    /** Cambia solo la fecha (la que devuelve el selector de fecha, en UTC) y conserva la hora. */
    fun withDate(startsAt: Long, utcDateMillis: Long, zone: ZoneId = ZoneId.systemDefault()): Long {
        val date = Instant.ofEpochMilli(utcDateMillis).atZone(ZoneOffset.UTC).toLocalDate()
        val time = Instant.ofEpochMilli(startsAt).atZone(zone).toLocalTime()
        return LocalDateTime.of(date, time).atZone(zone).toInstant().toEpochMilli()
    }

    /** Cambia solo la hora y los minutos, y conserva la fecha. */
    fun withTime(startsAt: Long, hour: Int, minute: Int, zone: ZoneId = ZoneId.systemDefault()): Long {
        val date = Instant.ofEpochMilli(startsAt).atZone(zone).toLocalDate()
        return LocalDateTime.of(date, LocalTime.of(hour, minute)).atZone(zone).toInstant().toEpochMilli()
    }

    /** Milisegundos UTC que espera el selector de fecha para el día de [startsAt]. */
    fun datePickerMillis(startsAt: Long, zone: ZoneId = ZoneId.systemDefault()): Long =
        Instant.ofEpochMilli(startsAt)
            .atZone(zone)
            .toLocalDate()
            .atStartOfDay(ZoneOffset.UTC)
            .toInstant()
            .toEpochMilli()

    fun hour(startsAt: Long, zone: ZoneId = ZoneId.systemDefault()): Int =
        Instant.ofEpochMilli(startsAt).atZone(zone).hour

    fun minute(startsAt: Long, zone: ZoneId = ZoneId.systemDefault()): Int =
        Instant.ofEpochMilli(startsAt).atZone(zone).minute
}
