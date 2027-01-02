package com.himnario.iglesia.domain.usecase

/** Reglas para ordenar la lista de himnos de un culto. */
object ServicePlanner {
    /** Devuelve una lista nueva con el elemento [from] movido a la posición [to]. */
    fun <T> move(items: List<T>, from: Int, to: Int): List<T> {
        if (from !in items.indices || to !in items.indices || from == to) return items
        val result = items.toMutableList()
        val item = result.removeAt(from)
        result.add(to, item)
        return result
    }
}
