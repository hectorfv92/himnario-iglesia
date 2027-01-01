package com.himnario.iglesia.domain.chords

/**
 * Transporta (sube o baja) los acordes escritos entre corchetes.
 * Ejemplo: transpose("[G]Santo", 2) = "[A]Santo".
 */
object ChordTransposer {
    private val SHARP_NAMES = listOf("C", "C#", "D", "D#", "E", "F", "F#", "G", "G#", "A", "A#", "B")
    private val FLAT_NAMES = listOf("C", "Db", "D", "Eb", "E", "F", "Gb", "G", "Ab", "A", "Bb", "B")
    private val BASE_PITCH = mapOf('C' to 0, 'D' to 2, 'E' to 4, 'F' to 5, 'G' to 7, 'A' to 9, 'B' to 11)

    private val BRACKET = Regex("\\[([^\\[\\]]+)]")
    private val ROOT = Regex("^([A-G])([#b]?)(.*)$")
    private val SUFFIX = Regex("^[majdsugbinM#b0-9()+\\-°ø]*$")

    /** Recorre la letra y transporta solo el contenido de los corchetes que son acordes. */
    fun transpose(lyrics: String, semitones: Int): String {
        if (semitones == 0) return lyrics
        return BRACKET.replace(lyrics) { match ->
            "[" + transposeChord(match.groupValues[1].trim(), semitones) + "]"
        }
    }

    /** Quita los acordes entre corchetes y deja solo la letra. */
    fun stripChords(lyrics: String): String =
        BRACKET.replace(lyrics) { match ->
            if (isChord(match.groupValues[1].trim())) "" else match.value
        }

    /** True si el texto entre corchetes es un acorde (G, F#m7, C/E...). */
    fun isChord(token: String): Boolean {
        val parts = token.split("/")
        return parts.all { looksLikeRoot(it.trim()) }
    }

    /** Transporta un acorde como "G", "F#m7" o "C/E". Si no es un acorde, lo devuelve igual. */
    fun transposeChord(chord: String, semitones: Int): String {
        if (semitones == 0) return chord
        val parts = chord.split("/")
        val root = transposeRoot(parts[0], semitones) ?: return chord
        if (parts.size == 1) return root
        val bass = transposeRoot(parts[1], semitones) ?: return chord
        return "$root/$bass"
    }

    private fun looksLikeRoot(token: String): Boolean {
        val match = ROOT.matchEntire(token) ?: return false
        return SUFFIX.matches(match.groupValues[3])
    }

    private fun transposeRoot(token: String, semitones: Int): String? {
        val match = ROOT.matchEntire(token.trim()) ?: return null
        val letter = match.groupValues[1][0]
        val accidental = match.groupValues[2]
        val suffix = match.groupValues[3]
        if (!SUFFIX.matches(suffix)) return null
        val offset = when (accidental) {
            "#" -> 1
            "b" -> -1
            else -> 0
        }
        val pitch = BASE_PITCH.getValue(letter) + offset + semitones
        val index = Math.floorMod(pitch, 12)
        val names = if (accidental == "b") FLAT_NAMES else SHARP_NAMES
        return names[index] + suffix
    }
}
