package com.himnario.iglesia.data.local

import com.himnario.iglesia.data.local.entity.ChurchEntity
import com.himnario.iglesia.data.local.entity.HymnEntity
import com.himnario.iglesia.domain.model.Church
import com.himnario.iglesia.domain.model.Hymn

fun ChurchEntity.toDomain() = Church(
    id = id,
    name = name,
    location = location,
    notes = notes,
    createdAt = createdAt
)

fun Church.toEntity() = ChurchEntity(
    id = id,
    name = name,
    location = location,
    notes = notes,
    createdAt = createdAt
)

fun HymnEntity.toDomain() = Hymn(
    id = id,
    churchId = churchId,
    title = title,
    category = category,
    author = author,
    location = location,
    verses = verses,
    lyrics = lyrics,
    createdAt = createdAt,
    updatedAt = updatedAt
)

fun Hymn.toEntity() = HymnEntity(
    id = id,
    churchId = churchId,
    title = title,
    category = category,
    author = author,
    location = location,
    verses = verses,
    lyrics = lyrics,
    createdAt = createdAt,
    updatedAt = updatedAt
)
