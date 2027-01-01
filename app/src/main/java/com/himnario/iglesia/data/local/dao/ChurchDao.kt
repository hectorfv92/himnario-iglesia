package com.himnario.iglesia.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.himnario.iglesia.data.local.entity.ChurchEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ChurchDao {
    @Query("SELECT * FROM churches ORDER BY name COLLATE NOCASE ASC")
    fun observeAll(): Flow<List<ChurchEntity>>

    @Query("SELECT * FROM churches WHERE id = :id LIMIT 1")
    suspend fun getById(id: Long): ChurchEntity?

    @Query("SELECT * FROM churches WHERE name = :name COLLATE NOCASE LIMIT 1")
    suspend fun findByName(name: String): ChurchEntity?

    @Query("SELECT COUNT(*) FROM churches")
    suspend fun count(): Int

    @Query("SELECT id FROM churches ORDER BY createdAt ASC, id ASC")
    suspend fun allIds(): List<Long>

    @Insert
    suspend fun insert(entity: ChurchEntity): Long

    @Update
    suspend fun update(entity: ChurchEntity)

    @Query("DELETE FROM churches WHERE id = :id")
    suspend fun deleteById(id: Long)
}
