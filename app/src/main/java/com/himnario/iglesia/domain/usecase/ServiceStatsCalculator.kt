package com.himnario.iglesia.domain.usecase

import com.himnario.iglesia.domain.model.CategoryStat
import com.himnario.iglesia.domain.model.HymnOccurrence
import com.himnario.iglesia.domain.model.HymnStat
import com.himnario.iglesia.domain.model.ServiceStats

/** Calcula los himnos y categorías más repetidos de un periodo de cultos. */
object ServiceStatsCalculator {
    const val UNCATEGORIZED = "Sin categoría"

    fun calculate(occurrences: List<HymnOccurrence>, serviceCount: Int): ServiceStats {
        val hymns = occurrences
            .groupBy { it.hymnId }
            .map { (hymnId, rows) ->
                val first = rows.first()
                HymnStat(
                    hymnId = hymnId,
                    title = first.title,
                    category = first.category.trim(),
                    author = first.author.trim(),
                    times = rows.size
                )
            }
            .sortedWith(
                compareByDescending<HymnStat> { it.times }
                    .thenBy { it.title.lowercase() }
                    .thenBy { it.hymnId }
            )
        val categories = occurrences
            .groupBy { it.category.trim().ifBlank { UNCATEGORIZED } }
            .map { (category, rows) -> CategoryStat(category = category, times = rows.size) }
            .sortedWith(
                compareByDescending<CategoryStat> { it.times }
                    .thenBy { it.category.lowercase() }
            )
        return ServiceStats(
            hymnRanking = hymns,
            categoryRanking = categories,
            serviceCount = serviceCount,
            totalHymns = occurrences.size
        )
    }
}
