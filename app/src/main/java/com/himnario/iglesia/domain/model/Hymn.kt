package com.himnario.iglesia.domain.model

/**
 * Himno de la iglesia.
 *
 * @param lyrics letra en formato con acordes entre corchetes, por ejemplo: "[G]Santo, [C]santo".
 * @param verses versículo o versículos bíblicos relacionados (texto libre).
 * @param location ubicación del himno (por ejemplo "Himno 25" o "Culto de adoración").
 */
data class Hymn(
    val id: Long = 0L,
    val churchId: Long,
    val title: String,
    val category: String = "",
    val author: String = "",
    val location: String = "",
    val verses: String = "",
    val lyrics: String = "",
    val createdAt: Long = 0L,
    val updatedAt: Long = 0L
) {
    /** Devuelve true si el himno tiene al menos un acorde entre corchetes. */
    val hasChords: Boolean
        get() = CHORD_BRACKET.containsMatchIn(lyrics)

    companion object {
        private val CHORD_BRACKET = Regex("\\[[A-G][^\\[\\]]*]")
    }
}
