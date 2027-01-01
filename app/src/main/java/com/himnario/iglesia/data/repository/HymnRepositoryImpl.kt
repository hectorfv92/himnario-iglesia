package com.himnario.iglesia.data.repository

import com.himnario.iglesia.data.local.dao.HymnDao
import com.himnario.iglesia.data.local.toDomain
import com.himnario.iglesia.data.local.toEntity
import com.himnario.iglesia.domain.model.Hymn
import com.himnario.iglesia.domain.repository.HymnRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class HymnRepositoryImpl(
    private val hymnDao: HymnDao,
    private val clock: () -> Long = System::currentTimeMillis
) : HymnRepository {

    override fun observeHymns(churchId: Long): Flow<List<Hymn>> =
        hymnDao.observeByChurch(churchId).map { entities -> entities.map { it.toDomain() } }

    override fun observeCounts(): Flow<Map<Long, Int>> =
        hymnDao.observeCounts().map { counts -> counts.associate { it.churchId to it.total } }

    override suspend fun getHymns(churchId: Long): List<Hymn> =
        hymnDao.getByChurch(churchId).map { it.toDomain() }

    override suspend fun getHymn(id: Long): Hymn? = hymnDao.getById(id)?.toDomain()

    override suspend fun saveHymn(hymn: Hymn): Long {
        val now = clock()
        val clean = hymn.copy(
            title = hymn.title.trim(),
            category = hymn.category.trim(),
            author = hymn.author.trim(),
            location = hymn.location.trim(),
            verses = hymn.verses.trim(),
            lyrics = hymn.lyrics.trim()
        )
        if (clean.id == 0L) {
            return hymnDao.insert(clean.copy(createdAt = now, updatedAt = now).toEntity())
        }
        val existing = hymnDao.getById(clean.id) ?: return hymnDao.insert(
            clean.copy(id = 0L, createdAt = now, updatedAt = now).toEntity()
        )
        hymnDao.update(
            clean.copy(createdAt = existing.createdAt, updatedAt = now).toEntity()
        )
        return clean.id
    }

    override suspend fun deleteHymn(id: Long) {
        hymnDao.deleteById(id)
    }
}
