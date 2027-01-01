package com.himnario.iglesia.data.repository

import com.himnario.iglesia.data.local.dao.ChurchDao
import com.himnario.iglesia.data.local.dao.HymnDao
import com.himnario.iglesia.data.local.toDomain
import com.himnario.iglesia.data.local.toEntity
import com.himnario.iglesia.domain.model.Church
import com.himnario.iglesia.domain.model.Hymn
import com.himnario.iglesia.domain.repository.ChurchRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class ChurchRepositoryImpl(
    private val churchDao: ChurchDao,
    private val hymnDao: HymnDao,
    private val clock: () -> Long = System::currentTimeMillis
) : ChurchRepository {

    override fun observeChurches(): Flow<List<Church>> =
        churchDao.observeAll().map { entities -> entities.map { it.toDomain() } }

    override suspend fun getChurch(id: Long): Church? = churchDao.getById(id)?.toDomain()

    override suspend fun findByName(name: String): Church? =
        churchDao.findByName(name.trim())?.toDomain()

    override suspend fun addChurch(name: String, location: String, notes: String): Long =
        churchDao.insert(
            Church(
                name = name.trim(),
                location = location.trim(),
                notes = notes.trim(),
                createdAt = clock()
            ).toEntity()
        )

    override suspend fun updateChurch(church: Church) {
        churchDao.update(church.toEntity())
    }

    override suspend fun deleteChurch(id: Long) {
        churchDao.deleteById(id)
    }

    override suspend fun ensureDefaultChurch(): Long {
        if (churchDao.count() > 0) {
            return churchDao.allIds().firstOrNull() ?: 0L
        }
        val now = clock()
        val churchId = churchDao.insert(
            Church(
                name = DEFAULT_CHURCH_NAME,
                location = "",
                notes = "Iglesia principal del himnario",
                createdAt = now
            ).toEntity()
        )
        hymnDao.insert(
            DEFAULT_HYMN.copy(churchId = churchId, createdAt = now, updatedAt = now).toEntity()
        )
        return churchId
    }

    private val DEFAULT_HYMN = Hymn(
        churchId = 0L,
        title = "Sublime gracia",
        category = "Adoración",
        author = "John Newton",
        location = "Himno de ejemplo",
        verses = "Efesios 2:8 · «Porque por gracia sois salvos por medio de la fe»",
        lyrics = """
            [G]Sublime gracia del Señor,
            [G7]que a un infeliz [C]salvó.
            [G]Fui ciego mas hoy [Em]veo yo,
            [D7]perdido y Él me [G]halló.

            [G]Su gracia me enseñó a temer,
            [G7]mis dudas ahuyentó.
            [C]¡Oh, cuán precioso fue a [G]mí,
            [D7]cuando Él se re[G]veló!
        """.trimIndent()
    )

    companion object {
        const val DEFAULT_CHURCH_NAME = "Mi Iglesia"
    }
}
