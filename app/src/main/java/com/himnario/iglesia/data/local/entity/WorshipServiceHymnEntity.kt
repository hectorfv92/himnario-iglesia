package com.himnario.iglesia.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "worship_service_hymns",
    foreignKeys = [
        ForeignKey(
            entity = WorshipServiceEntity::class,
            parentColumns = ["id"],
            childColumns = ["serviceId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = HymnEntity::class,
            parentColumns = ["id"],
            childColumns = ["hymnId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index("serviceId"),
        Index("hymnId"),
        Index(value = ["serviceId", "hymnId"], unique = true)
    ]
)
data class WorshipServiceHymnEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val serviceId: Long,
    val hymnId: Long,
    val position: Int
)
