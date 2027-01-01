package com.himnario.iglesia.domain.model

/** Iglesias o congregaciones que usan el himnario. Cada una tiene sus propios himnos. */
data class Church(
    val id: Long = 0L,
    val name: String,
    val location: String = "",
    val notes: String = "",
    val createdAt: Long = 0L
)
