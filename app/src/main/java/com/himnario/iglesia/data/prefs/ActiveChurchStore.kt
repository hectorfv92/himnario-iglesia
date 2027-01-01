package com.himnario.iglesia.data.prefs

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** Guarda en preferencias cuál es la iglesia activa (la que se está viendo). */
class ActiveChurchStore(context: Context) {
    private val prefs = context.applicationContext
        .getSharedPreferences("himnario_settings", Context.MODE_PRIVATE)

    private val _activeChurchId = MutableStateFlow(prefs.getLong(KEY_ACTIVE_CHURCH, 0L))
    val activeChurchId: StateFlow<Long> = _activeChurchId.asStateFlow()

    fun setActive(churchId: Long) {
        if (_activeChurchId.value == churchId) return
        _activeChurchId.value = churchId
        prefs.edit().putLong(KEY_ACTIVE_CHURCH, churchId).apply()
    }

    companion object {
        private const val KEY_ACTIVE_CHURCH = "active_church_id"
    }
}
