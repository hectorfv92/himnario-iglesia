package com.himnario.iglesia.domain.model

/** Un himno cantado dentro de un culto (una aparición en el periodo consultado). */
data class HymnOccurrence(
    val serviceId: Long,
    val hymnId: Long,
    val title: String,
    val category: String,
    val author: String
)

/** Cuántas veces se cantó un himno en el periodo. */
data class HymnStat(
    val hymnId: Long,
    val title: String,
    val category: String,
    val author: String,
    val times: Int
)

/** Cuántas veces se cantó una categoría de himnos en el periodo. */
data class CategoryStat(
    val category: String,
    val times: Int
)

/** Resumen del periodo: himnos y categorías ordenados de más a menos repetidos. */
data class ServiceStats(
    val hymnRanking: List<HymnStat> = emptyList(),
    val categoryRanking: List<CategoryStat> = emptyList(),
    val serviceCount: Int = 0,
    val totalHymns: Int = 0
)
