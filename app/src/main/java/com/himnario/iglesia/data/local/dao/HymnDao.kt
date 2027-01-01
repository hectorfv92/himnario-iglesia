package com.himnario.iglesia.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.himnario.iglesia.data.local.entity.HymnEntity
import kotlinx.coroutines.flow.Flow

data class ChurchCount(
    val churchId: Long,
    val total: Int
)

@Dao
interface HymnDao {
    @Query("SELECT * FROM hymns WHERE churchId = :churchId ORDER BY title COLLATE NOCASE ASC")
    fun observeByChurch(churchId: Long): Flow<List<HymnEntity>>

    @Query("SELECT churchId, COUNT(*) AS total FROM hymns GROUP BY churchId")
    fun observeCounts(): Flow<List<ChurchCount>>

    @Query("SELECT * FROM hymns WHERE churchId = :churchId ORDER BY title COLLATE NOCASE ASC")
    suspend fun getByChurch(churchId: Long): List<HymnEntity>

    @Query("SELECT * FROM hymns WHERE id = :id LIMIT 1")
    suspend fun getById(id: Long): HymnEntity?

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(entity: HymnEntity): Long

    @Update
    suspend fun update(entity: HymnEntity)

    @Query("DELETE FROM hymns WHERE id = :id")
    suspend fun deleteById(id: Long)
}
