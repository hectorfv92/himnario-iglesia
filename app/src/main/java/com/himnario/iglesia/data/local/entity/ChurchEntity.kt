package com.himnario.iglesia.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "churches")
data class ChurchEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val name: String,
    val location: String = "",
    val notes: String = "",
    val createdAt: Long = 0L
)
