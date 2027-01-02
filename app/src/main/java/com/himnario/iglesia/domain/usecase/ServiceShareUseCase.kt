package com.himnario.iglesia.domain.usecase

import com.himnario.iglesia.domain.model.Hymn
import com.himnario.iglesia.domain.model.WorshipService

/** Texto legible con el orden del culto para compartir por WhatsApp, correo, etc. */
object ServiceShareUseCase {
    fun formatOrderText(
        service: WorshipService,
        churchName: String,
        hymns: List<Hymn>,
        dateText: String
    ): String = buildString {
        appendLine("ORDEN DEL CULTO")
        appendLine("═".repeat(16))
        appendLine(service.name)
        appendLine(dateText)
        if (churchName.isNotBlank()) appendLine(churchName)
        appendLine()
        if (hymns.isEmpty()) {
            appendLine("(Sin himnos todavía)")
        } else {
            hymns.forEachIndexed { index, hymn ->
                append("${index + 1}. ${hymn.title}")
                val meta = listOf(hymn.category, hymn.author)
                    .filter { it.isNotBlank() }
                    .joinToString(" · ")
                if (meta.isNotBlank()) append("  ($meta)")
                appendLine()
            }
        }
        appendLine()
        append("Compartido desde el Himnario")
    }
}
