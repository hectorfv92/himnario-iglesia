package com.himnario.iglesia.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "hymns",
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
data class HymnEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val churchId: Long,
    val title: String,
    val category: String = "",
    val author: String = "",
    val location: String = "",
    val verses: String = "",
    val lyrics: String = "",
    val createdAt: Long = 0L,
    val updatedAt: Long = 0L
)
