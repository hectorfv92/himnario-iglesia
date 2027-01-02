package com.himnario.iglesia

import com.himnario.iglesia.domain.model.HymnOccurrence
import com.himnario.iglesia.domain.usecase.ServiceStatsCalculator
import com.himnario.iglesia.domain.usecase.StatsPeriod
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.ZoneOffset

class ServiceStatsTest {

    private val utc = ZoneOffset.UTC

    private fun occurrence(
        serviceId: Long,
        hymnId: Long,
        title: String,
        category: String,
        author: String = ""
    ) = HymnOccurrence(serviceId, hymnId, title, category, author)

    @Test
    fun ordenaHimnosDeMasAMenosRepetidosYDesempataPorTitulo() {
        val stats = ServiceStatsCalculator.calculate(
            occurrences = listOf(
                occurrence(1, 1, "Sublime gracia", "Adoración"),
                occurrence(1, 2, "Santo, santo, santo", "Adoración"),
                occurrence(2, 1, "Sublime gracia", "Adoración"),
                occurrence(2, 3, "Cerca de ti", "Consagración"),
                occurrence(3, 1, "Sublime gracia", "Adoración"),
                occurrence(3, 4, "Alabanzas", "Adoración")
            ),
            serviceCount = 3
        )
        assertEquals(3, stats.serviceCount)
        assertEquals(6, stats.totalHymns)
        assertEquals(listOf(1L, 4L, 3L, 2L), stats.hymnRanking.map { it.hymnId })
        assertEquals(listOf(3, 1, 1, 1), stats.hymnRanking.map { it.times })
        assertEquals("Santo, santo, santo", stats.hymnRanking.last().title)
    }

    @Test
    fun agrupaCategoriasYUsaSinCategoriaParaLasVacias() {
        val stats = ServiceStatsCalculator.calculate(
            occurrences = listOf(
                occurrence(1, 1, "A", "Adoración"),
                occurrence(1, 2, "B", "Adoración"),
                occurrence(2, 3, "C", "  "),
                occurrence(2, 4, "D", "Consagración"),
                occurrence(3, 5, "E", "Consagración")
            ),
            serviceCount = 3
        )
        assertEquals(
            listOf("Adoración" to 2, "Consagración" to 2, ServiceStatsCalculator.UNCATEGORIZED to 1),
            stats.categoryRanking.map { it.category to it.times }
        )
    }

    @Test
    fun periodoVacioDevuelveRankingsVacios() {
        val stats = ServiceStatsCalculator.calculate(emptyList(), serviceCount = 0)
        assertTrue(stats.hymnRanking.isEmpty())
        assertTrue(stats.categoryRanking.isEmpty())
        assertEquals(0, stats.totalHymns)
    }

    @Test
    fun monthOfCubreElMesCompletoYPasaBienABounds() {
        val period = StatsPeriod.monthOf(LocalDate.of(2027, 2, 15))
        assertEquals(LocalDate.of(2027, 2, 1), period.start)
        assertEquals(LocalDate.of(2027, 2, 28), period.endInclusive)
        val (start, end) = StatsPeriod.bounds(period, utc)
        assertEquals(1801440000000L, start) // 2027-02-01T00:00:00Z
        assertEquals(1803859200000L, end)   // 2027-03-01T00:00:00Z
    }

    @Test
    fun normalizedIntercambiaFechasSiElFinEsAnterior() {
        val period = StatsPeriod.normalized(LocalDate.of(2027, 3, 10), LocalDate.of(2027, 1, 5))
        assertEquals(LocalDate.of(2027, 1, 5), period.start)
        assertEquals(LocalDate.of(2027, 3, 10), period.endInclusive)
        val same = StatsPeriod.normalized(LocalDate.of(2027, 1, 5), LocalDate.of(2027, 1, 5))
        assertEquals(LocalDate.of(2027, 1, 5), same.start)
        assertEquals(LocalDate.of(2027, 1, 5), same.endInclusive)
    }
}
