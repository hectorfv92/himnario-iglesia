package com.himnario.iglesia.domain.model

/**
 * Culto programado de una iglesia.
 *
 * @param startsAt fecha y hora de inicio en milisegundos (epoch).
 */
data class WorshipService(
    val id: Long = 0L,
    val churchId: Long,
    val name: String,
    val startsAt: Long = 0L,
    val createdAt: Long = 0L,
    val updatedAt: Long = 0L
)

/** Resumen para la lista de cultos: el culto y cuántos himnos tiene. */
data class ServiceSummary(
    val service: WorshipService,
    val hymnCount: Int
)
