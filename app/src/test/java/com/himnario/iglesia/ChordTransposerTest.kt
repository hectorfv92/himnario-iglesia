package com.himnario.iglesia

import com.himnario.iglesia.domain.chords.ChordParser
import com.himnario.iglesia.domain.chords.ChordTransposer
import org.junit.Assert.assertEquals
import org.junit.Test

class ChordTransposerTest {

    @Test
    fun subeYbajaAcordesSimples() {
        assertEquals("A", ChordTransposer.transposeChord("G", 2))
        assertEquals("F", ChordTransposer.transposeChord("G", -2))
        assertEquals("C", ChordTransposer.transposeChord("B", 1))
        assertEquals("C", ChordTransposer.transposeChord("C", 12))
    }

    @Test
    fun conservaCualidadYbemoles() {
        assertEquals("Am7", ChordTransposer.transposeChord("Gm7", 2))
        assertEquals("A#maj7", ChordTransposer.transposeChord("G#maj7", 2))
        assertEquals("Db", ChordTransposer.transposeChord("Eb", -2))
    }

    @Test
    fun transportaBajoDeAcordeConBarra() {
        assertEquals("D/F#", ChordTransposer.transposeChord("C/E", 2))
        assertEquals("G/B", ChordTransposer.transposeChord("G/B", 0))
    }

    @Test
    fun noTocaTextoQueNoEsAcorde() {
        assertEquals("[Coro]", ChordTransposer.transpose("[Coro]", 2))
        assertEquals("[N.C.]", ChordTransposer.transpose("[N.C.]", 2))
        assertEquals(
            "[A]Santo, [D]santo",
            ChordTransposer.transpose("[G]Santo, [C]santo", 2)
        )
    }

    @Test
    fun quitaAcordesYDejaLetra() {
        assertEquals("Santo, santo", ChordTransposer.stripChords("[G]Santo, [C]santo"))
        assertEquals("Coro:", ChordTransposer.stripChords("Coro:"))
    }

    @Test
    fun parteLaLineaEnSegmentos() {
        val segments = ChordParser.parseLine("[G]Santo, [C]santo")
        assertEquals(2, segments.size)
        assertEquals("G", segments[0].chord)
        assertEquals("Santo, ", segments[0].text)
        assertEquals("C", segments[1].chord)
        assertEquals("santo", segments[1].text)
    }
}
