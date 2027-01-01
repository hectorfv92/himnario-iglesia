package com.himnario.iglesia.domain.usecase

import com.himnario.iglesia.data.export.HymnShareCodec
import com.himnario.iglesia.domain.model.Hymn

/** Reglas de negocio para compartir himnos. */
object ShareHymnUseCase {
    fun readableText(churchName: String, hymn: Hymn): String =
        HymnShareCodec.formatHymnText(churchName, hymn)
}
