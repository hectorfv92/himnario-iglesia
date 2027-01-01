package com.himnario.iglesia.domain.chords

/** Un trozo de línea: el acorde (opcional) que va encima del texto. */
data class LyricSegment(val chord: String?, val text: String)

/**
 * Convierte una línea con acordes entre corchetes en segmentos para dibujar.
 * "[G]Santo, [C]santo" -> [(G, "Santo, "), (C, "santo")]
 */
object ChordParser {
    private val BRACKET = Regex("\\[([^\\[\\]]*)]")

    fun parseLine(line: String): List<LyricSegment> {
        val matches = BRACKET.findAll(line).toList()
        if (matches.isEmpty()) return listOf(LyricSegment(null, line))

        val segments = mutableListOf<LyricSegment>()
        val leadingText = line.substring(0, matches.first().range.first)
        if (leadingText.isNotEmpty()) segments += LyricSegment(null, leadingText)

        matches.forEachIndexed { index, match ->
            val chord = match.groupValues[1].trim().ifEmpty { null }
            val textStart = match.range.last + 1
            val textEnd = if (index + 1 < matches.size) matches[index + 1].range.first else line.length
            val text = line.substring(textStart, textEnd)
            if (chord != null || text.isNotEmpty()) {
                segments += LyricSegment(chord, text)
            }
        }
        return segments
    }

    /** Parsea toda la letra en líneas de segmentos. Las líneas vacías quedan como lista vacía. */
    fun parse(lyrics: String): List<List<LyricSegment>> =
        lyrics.lines().map { parseLine(it) }
}
