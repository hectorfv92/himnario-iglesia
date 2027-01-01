package com.himnario.iglesia.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.himnario.iglesia.domain.chords.ChordParser
import com.himnario.iglesia.domain.chords.ChordTransposer
import com.himnario.iglesia.domain.chords.LyricSegment

/**
 * Dibuja la letra de un himno. Si [showChords] es true, cada acorde aparece encima
 * de la sílaba donde fue escrito y se transporta [semitones] semitonos.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ChordLyrics(
    lyrics: String,
    showChords: Boolean,
    semitones: Int = 0,
    modifier: Modifier = Modifier,
    textStyle: TextStyle = MaterialTheme.typography.bodyLarge
) {
    val lines = remember(lyrics, showChords, semitones) {
        val prepared = if (showChords) {
            ChordTransposer.transpose(lyrics, semitones)
        } else {
            ChordTransposer.stripChords(lyrics)
        }
        prepared.lines().map { ChordParser.parseLine(it) }
    }
    val chordStyle = MaterialTheme.typography.labelMedium.copy(
        fontFamily = FontFamily.Monospace,
        fontWeight = FontWeight.Bold,
        letterSpacing = 0.5.sp
    )

    Column(modifier = modifier) {
        lines.forEach { segments ->
            if (segments.isEmpty()) {
                Spacer(Modifier.height(10.dp))
            } else {
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Start
                ) {
                    segments.forEach { segment ->
                        SegmentView(
                            segment = segment,
                            showChords = showChords,
                            chordStyle = chordStyle,
                            textStyle = textStyle
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SegmentView(
    segment: LyricSegment,
    showChords: Boolean,
    chordStyle: TextStyle,
    textStyle: TextStyle
) {
    Column {
        if (showChords) {
            Text(
                text = segment.chord ?: " ",
                style = chordStyle,
                color = MaterialTheme.colorScheme.tertiary,
                maxLines = 1
            )
        }
        if (segment.text.isNotEmpty()) {
            // Un espacio al final se cambia por uno duro para que no se pierda el ancho.
            val visibleText = if (segment.text.endsWith(" ")) {
                segment.text.dropLast(1) + "\u00A0"
            } else {
                segment.text
            }
            Text(
                text = visibleText,
                style = textStyle,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}
