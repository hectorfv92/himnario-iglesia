package com.himnario.iglesia.domain.repository

import com.himnario.iglesia.domain.model.Hymn
import com.himnario.iglesia.domain.model.ServiceStats
import com.himnario.iglesia.domain.model.ServiceSummary
import com.himnario.iglesia.domain.model.WorshipService
import kotlinx.coroutines.flow.Flow

interface WorshipServiceRepository {
    fun observeServices(churchId: Long): Flow<List<ServiceSummary>>
    suspend fun getService(id: Long): WorshipService?
    /** Himnos del culto en el orden en que se cantarán. */
    suspend fun getHymns(serviceId: Long): List<Hymn>
    /**
     * Guarda un culto nuevo (id = 0) o actualiza uno existente junto con su lista
     * ordenada de himnos. Devuelve el id del culto.
     */
    suspend fun savePlan(service: WorshipService, hymnIds: List<Long>): Long
    suspend fun deleteService(id: Long)
    /**
     * Estadísticas de los cultos de la iglesia con fecha en [startInclusive, endExclusive):
     * himnos y categorías más repetidos, ordenados de mayor a menor.
     */
    fun observeStats(churchId: Long, startInclusive: Long, endExclusive: Long): Flow<ServiceStats>
}
