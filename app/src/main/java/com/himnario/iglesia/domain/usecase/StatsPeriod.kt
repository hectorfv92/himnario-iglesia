package com.himnario.iglesia.domain.usecase

import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId

/** Periodo de fechas del panel; el día final se incluye completo. */
data class DatePeriod(
    val start: LocalDate,
    val endInclusive: LocalDate
)

/** Cálculos de periodo para el panel de estadísticas. */
object StatsPeriod {
    /** Periodo que cubre el mes completo de [date]. */
    fun monthOf(date: LocalDate): DatePeriod {
        val month = YearMonth.from(date)
        return DatePeriod(start = month.atDay(1), endInclusive = month.atEndOfMonth())
    }

    /** Si el fin es anterior al inicio, intercambia las fechas. */
    fun normalized(start: LocalDate, endInclusive: LocalDate): DatePeriod =
        if (endInclusive.isBefore(start)) {
            DatePeriod(endInclusive, start)
        } else {
            DatePeriod(start, endInclusive)
        }

    /** Milisegundos [inicio, fin exclusivo) para consultar cultos por su fecha de inicio. */
    fun bounds(period: DatePeriod, zone: ZoneId = ZoneId.systemDefault()): Pair<Long, Long> {
        val start = period.start.atStartOfDay(zone).toInstant().toEpochMilli()
        val end = period.endInclusive.plusDays(1).atStartOfDay(zone).toInstant().toEpochMilli()
        return start to end
    }
}
