package com.himnario.iglesia.data.local.dao

import androidx.room.Dao
import androidx.room.Embedded
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.himnario.iglesia.data.local.entity.HymnEntity
import com.himnario.iglesia.data.local.entity.WorshipServiceEntity
import com.himnario.iglesia.data.local.entity.WorshipServiceHymnEntity
import kotlinx.coroutines.flow.Flow

/** Fila de la lista de cultos: el culto y la cantidad de himnos que tiene. */
data class ServiceWithCountRow(
    @Embedded val service: WorshipServiceEntity,
    val hymnCount: Int
)

@Dao
interface WorshipServiceDao {
    @Query(
        "SELECT s.*, (SELECT COUNT(*) FROM worship_service_hymns sh WHERE sh.serviceId = s.id) AS hymnCount " +
            "FROM worship_services s WHERE s.churchId = :churchId ORDER BY s.startsAt ASC, s.id ASC"
    )
    fun observeByChurch(churchId: Long): Flow<List<ServiceWithCountRow>>

    @Query("SELECT * FROM worship_services WHERE id = :id LIMIT 1")
    suspend fun getById(id: Long): WorshipServiceEntity?

    @Insert
    suspend fun insert(entity: WorshipServiceEntity): Long

    @Update
    suspend fun update(entity: WorshipServiceEntity)

    @Query("DELETE FROM worship_services WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query(
        "SELECT h.* FROM hymns h INNER JOIN worship_service_hymns sh ON sh.hymnId = h.id " +
            "WHERE sh.serviceId = :serviceId ORDER BY sh.position ASC, sh.id ASC"
    )
    suspend fun getHymns(serviceId: Long): List<HymnEntity>

    @Query("SELECT COUNT(*) FROM hymns WHERE id = :hymnId AND churchId = :churchId")
    suspend fun countHymnInChurch(hymnId: Long, churchId: Long): Int

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertHymn(entity: WorshipServiceHymnEntity): Long

    @Query("DELETE FROM worship_service_hymns WHERE serviceId = :serviceId")
    suspend fun deleteHymns(serviceId: Long)
}
