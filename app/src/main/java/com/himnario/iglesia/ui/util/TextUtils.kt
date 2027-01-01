package com.himnario.iglesia.ui.util

import java.text.Normalizer
import java.util.Locale

/** "Adoración" -> "adoracion": sirve para buscar sin importar acentos ni mayúsculas. */
fun normalizeForSearch(text: String): String =
    Normalizer.normalize(text, Normalizer.Form.NFD)
        .replace(Regex("\\p{Mn}+"), "")
        .lowercase(Locale.getDefault())
