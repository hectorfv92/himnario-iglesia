package com.himnario.iglesia

import com.himnario.iglesia.domain.model.Hymn
import com.himnario.iglesia.domain.model.WorshipService
import com.himnario.iglesia.domain.usecase.ServicePlanner
import com.himnario.iglesia.domain.usecase.ServiceShareUseCase
import com.himnario.iglesia.domain.usecase.ServiceTime
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.ZoneOffset

class ServicePlannerTest {

    private val utc: ZoneId = ZoneOffset.UTC

    private fun millis(year: Int, month: Int, day: Int, hour: Int, minute: Int = 0): Long =
        LocalDateTime.of(year, month, day, hour, minute).atZone(utc).toInstant().toEpochMilli()

    @Test
    fun moveMueveUnElementoAdelanteYAtras() {
        val list = listOf("A", "B", "C", "D")
        assertEquals(listOf("B", "C", "A", "D"), ServicePlanner.move(list, 0, 2))
        assertEquals(listOf("A", "D", "B", "C"), ServicePlanner.move(list, 3, 1))
        assertEquals(list, ServicePlanner.move(list, 1, 1))
        assertEquals(list, ServicePlanner.move(list, -1, 2))
        assertEquals(list, ServicePlanner.move(list, 0, 9))
    }

    @Test
    fun defaultStartsAtSugiereElProximoSabadoODomingo() {
        // Sábado 2 de enero de 2027, 15:00 -> domingo 3 de enero, 10:00.
        assertEquals(
            millis(2027, 1, 3, 10),
            ServiceTime.defaultStartsAt(millis(2027, 1, 2, 15), utc)
        )
        // Domingo 3 de enero, 08:00 -> hoy mismo a las 10:00.
        assertEquals(
            millis(2027, 1, 3, 10),
            ServiceTime.defaultStartsAt(millis(2027, 1, 3, 8), utc)
        )
        // Domingo 3 de enero, 11:00 -> domingo siguiente, 10:00.
        assertEquals(
            millis(2027, 1, 10, 10),
            ServiceTime.defaultStartsAt(millis(2027, 1, 3, 11), utc)
        )
    }

    @Test
    fun withDateConservaLaHoraYWithTimeConservaLaFecha() {
        val startsAt = millis(2027, 1, 3, 10, 30)
        val utcDate = millis(2027, 1, 10, 0, 0)
        assertEquals(millis(2027, 1, 10, 10, 30), ServiceTime.withDate(startsAt, utcDate, utc))
        assertEquals(millis(2027, 1, 3, 18, 45), ServiceTime.withTime(startsAt, 18, 45, utc))
    }

    @Test
    fun datePickerMillisDevuelveLaMedianocheUtcDelDiaLocal() {
        val startsAt = millis(2027, 1, 3, 10, 30)
        assertEquals(millis(2027, 1, 3, 0, 0), ServiceTime.datePickerMillis(startsAt, utc))
    }

    @Test
    fun formatOrderTextNumeraLosHimnosEnOrden() {
        val service = WorshipService(id = 1, churchId = 1, name = "Culto dominical", startsAt = 123L)
        val hymns = listOf(
            Hymn(id = 1, churchId = 1, title = "Sublime gracia", category = "Adoración", author = "John Newton"),
            Hymn(id = 2, churchId = 1, title = "Santo, santo, santo")
        )
        val text = ServiceShareUseCase.formatOrderText(
            service = service,
            churchName = "Mi Iglesia",
            hymns = hymns,
            dateText = "Domingo, 3 de enero · 10:00"
        )
        assertTrue(text.contains("ORDEN DEL CULTO"))
        assertTrue(text.contains("Culto dominical"))
        assertTrue(text.contains("1. Sublime gracia  (Adoración · John Newton)"))
        assertTrue(text.contains("2. Santo, santo, santo"))
    }
}
