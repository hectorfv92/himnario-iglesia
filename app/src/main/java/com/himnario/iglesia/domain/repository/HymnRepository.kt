package com.himnario.iglesia.domain.repository

import com.himnario.iglesia.domain.model.Hymn
import kotlinx.coroutines.flow.Flow

interface HymnRepository {
    fun observeHymns(churchId: Long): Flow<List<Hymn>>
    fun observeCounts(): Flow<Map<Long, Int>>
    suspend fun getHymns(churchId: Long): List<Hymn>
    suspend fun getHymn(id: Long): Hymn?
    /** Guarda un himno nuevo (id = 0) o actualiza uno existente. Devuelve el id. */
    suspend fun saveHymn(hymn: Hymn): Long
    suspend fun deleteHymn(id: Long)
}
