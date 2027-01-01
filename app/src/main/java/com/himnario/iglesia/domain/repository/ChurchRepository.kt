package com.himnario.iglesia.domain.repository

import com.himnario.iglesia.domain.model.Church
import kotlinx.coroutines.flow.Flow

interface ChurchRepository {
    fun observeChurches(): Flow<List<Church>>
    suspend fun getChurch(id: Long): Church?
    suspend fun findByName(name: String): Church?
    suspend fun addChurch(name: String, location: String, notes: String): Long
    suspend fun updateChurch(church: Church)
    suspend fun deleteChurch(id: Long)
    /** Crea la iglesia por defecto con un himno de ejemplo si la base está vacía. */
    suspend fun ensureDefaultChurch(): Long
}
