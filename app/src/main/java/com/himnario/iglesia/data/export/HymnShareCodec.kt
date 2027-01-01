package com.himnario.iglesia.data.export

import com.himnario.iglesia.domain.model.Church
import com.himnario.iglesia.domain.model.Hymn
import kotlinx.serialization.json.Json

/**
 * Codifica y decodifica himnos para compartir o respaldar.
 * Formato: JSON con la marca "himnario-iglesia".
 */
object HymnShareCodec {
    const val FORMAT = "himnario-iglesia"
    const val VERSION = 1

    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
        prettyPrint = true
    }

    fun encodeChurch(church: Church, hymns: List<Hymn>, now: Long): String {
        val payload = ExportPayload(
            exportedAt = now,
            church = ExportChurch(
                name = church.name,
                location = church.location,
                notes = church.notes
            ),
            hymns = hymns.map { hymn ->
                ExportHymn(
                    title = hymn.title,
                    category = hymn.category,
                    author = hymn.author,
                    location = hymn.location,
                    verses = hymn.verses,
                    lyrics = hymn.lyrics
                )
            }
        )
        return json.encodeToString(ExportPayload.serializer(), payload)
    }

    fun decodePayload(raw: String): Result<ExportPayload> = runCatching {
        val text = raw.trim()
        require(text.isNotEmpty()) { "El texto está vacío." }
        val payload = json.decodeFromString(ExportPayload.serializer(), text)
        require(payload.format == FORMAT) {
            "El texto no es un respaldo del himnario."
        }
        require(payload.church.name.isNotBlank()) {
            "El respaldo no tiene nombre de iglesia."
        }
        payload
    }

    /** Texto legible para compartir un himno por WhatsApp, correo, etc. */
    fun formatHymnText(churchName: String, hymn: Hymn): String = buildString {
        appendLine(hymn.title)
        appendLine("═".repeat(minOf(hymn.title.length.coerceAtLeast(8), 32)))
        if (hymn.category.isNotBlank()) appendLine("Categoría: ${hymn.category}")
        if (hymn.author.isNotBlank()) appendLine("Autor: ${hymn.author}")
        if (hymn.location.isNotBlank()) appendLine("Ubicación: ${hymn.location}")
        if (hymn.verses.isNotBlank()) appendLine("Versículo: ${hymn.verses}")
        if (hymn.lyrics.isNotBlank()) {
            appendLine()
            appendLine(hymn.lyrics)
        }
        appendLine()
        append("Compartido desde el himnario de $churchName")
    }
}
