package com.himnario.iglesia.data.export

import kotlinx.serialization.Serializable

@Serializable
data class ExportChurch(
    val name: String,
    val location: String = "",
    val notes: String = ""
)

@Serializable
data class ExportHymn(
    val title: String,
    val category: String = "",
    val author: String = "",
    val location: String = "",
    val verses: String = "",
    val lyrics: String = ""
)

/** Paquete de exportación / importación de una iglesia con todos sus himnos. */
@Serializable
data class ExportPayload(
    val format: String = HymnShareCodec.FORMAT,
    val version: Int = HymnShareCodec.VERSION,
    val exportedAt: Long = 0L,
    val church: ExportChurch,
    val hymns: List<ExportHymn> = emptyList()
)
