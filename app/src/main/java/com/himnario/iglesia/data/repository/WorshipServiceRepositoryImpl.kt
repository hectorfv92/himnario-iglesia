package com.himnario.iglesia.data.repository

import androidx.room.withTransaction
import com.himnario.iglesia.data.local.AppDatabase
import com.himnario.iglesia.data.local.entity.WorshipServiceHymnEntity
import com.himnario.iglesia.data.local.toDomain
import com.himnario.iglesia.data.local.toEntity
import com.himnario.iglesia.domain.model.Hymn
import com.himnario.iglesia.domain.model.HymnOccurrence
import com.himnario.iglesia.domain.model.ServiceStats
import com.himnario.iglesia.domain.model.ServiceSummary
import com.himnario.iglesia.domain.model.WorshipService
import com.himnario.iglesia.domain.repository.WorshipServiceRepository
import com.himnario.iglesia.domain.usecase.ServiceStatsCalculator
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map

class WorshipServiceRepositoryImpl(
    private val database: AppDatabase,
    private val clock: () -> Long = System::currentTimeMillis
) : WorshipServiceRepository {

    private val dao = database.worshipServiceDao()

    override fun observeServices(churchId: Long): Flow<List<ServiceSummary>> =
        dao.observeByChurch(churchId).map { rows ->
            rows.map { ServiceSummary(it.service.toDomain(), it.hymnCount) }
        }

    override suspend fun getService(id: Long): WorshipService? = dao.getById(id)?.toDomain()

    override suspend fun getHymns(serviceId: Long): List<Hymn> =
        dao.getHymns(serviceId).map { it.toDomain() }

    override suspend fun savePlan(service: WorshipService, hymnIds: List<Long>): Long {
        val now = clock()
        val cleanName = service.name.trim()
        return database.withTransaction {
            val id = if (service.id == 0L) {
                dao.insert(
                    service.copy(id = 0L, name = cleanName, createdAt = now, updatedAt = now).toEntity()
                )
            } else {
                val existing = dao.getById(service.id)
                if (existing == null) {
                    dao.insert(
                        service.copy(id = 0L, name = cleanName, createdAt = now, updatedAt = now).toEntity()
                    )
                } else {
                    dao.update(
                        service.copy(name = cleanName, createdAt = existing.createdAt, updatedAt = now)
                            .toEntity()
                    )
                    service.id
                }
            }
            dao.deleteHymns(id)
            hymnIds.distinct().forEachIndexed { index, hymnId ->
                if (dao.countHymnInChurch(hymnId, service.churchId) > 0) {
                    dao.insertHymn(
                        WorshipServiceHymnEntity(serviceId = id, hymnId = hymnId, position = index)
                    )
                }
            }
            id
        }
    }

    override suspend fun deleteService(id: Long) {
        dao.deleteById(id)
    }

    override fun observeStats(
        churchId: Long,
        startInclusive: Long,
        endExclusive: Long
    ): Flow<ServiceStats> = combine(
        dao.observeHymnsInPeriod(churchId, startInclusive, endExclusive),
        dao.observeServiceCount(churchId, startInclusive, endExclusive)
    ) { rows, serviceCount ->
        ServiceStatsCalculator.calculate(
            occurrences = rows.map {
                HymnOccurrence(
                    serviceId = it.serviceId,
                    hymnId = it.hymnId,
                    title = it.title,
                    category = it.category,
                    author = it.author
                )
            },
            serviceCount = serviceCount
        )
    }
}
