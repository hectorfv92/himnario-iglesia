package com.himnario.iglesia.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "worship_services",
    foreignKeys = [
        ForeignKey(
            entity = ChurchEntity::class,
            parentColumns = ["id"],
            childColumns = ["churchId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("churchId")]
)
data class WorshipServiceEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val churchId: Long,
    val name: String,
    val startsAt: Long = 0L,
    val createdAt: Long = 0L,
    val updatedAt: Long = 0L
)
