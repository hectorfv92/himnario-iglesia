package com.himnario.iglesia.ui.churches

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.himnario.iglesia.data.export.HymnShareCodec
import com.himnario.iglesia.data.prefs.ActiveChurchStore
import com.himnario.iglesia.domain.model.Church
import com.himnario.iglesia.domain.model.Hymn
import com.himnario.iglesia.domain.repository.ChurchRepository
import com.himnario.iglesia.domain.repository.HymnRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ChurchItem(val church: Church, val hymnCount: Int)

data class ChurchUiState(
    val items: List<ChurchItem> = emptyList(),
    val activeChurchId: Long = 0L,
    val isBusy: Boolean = false,
    val message: String? = null,
    val shareText: String? = null
)

class ChurchViewModel(
    private val churchRepository: ChurchRepository,
    private val hymnRepository: HymnRepository,
    private val activeChurchStore: ActiveChurchStore
) : ViewModel() {

    private val message = MutableStateFlow<String?>(null)
    private val shareText = MutableStateFlow<String?>(null)
    private val isBusy = MutableStateFlow(false)

    private val itemsFlow = combine(
        churchRepository.observeChurches(),
        hymnRepository.observeCounts()
    ) { churches, counts ->
        churches.map { ChurchItem(it, counts[it.id] ?: 0) }
    }

    val uiState: StateFlow<ChurchUiState> = combine(
        itemsFlow,
        activeChurchStore.activeChurchId,
        message,
        shareText,
        isBusy
    ) { items, activeId, msg, share, busy ->
        ChurchUiState(
            items = items,
            activeChurchId = activeId,
            isBusy = busy,
            message = msg,
            shareText = share
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ChurchUiState())

    init {
        viewModelScope.launch {
            val id = churchRepository.ensureDefaultChurch()
            if (activeChurchStore.activeChurchId.value == 0L) activeChurchStore.setActive(id)
        }
    }

    fun selectChurch(id: Long) {
        activeChurchStore.setActive(id)
    }

    fun addChurch(name: String, location: String, notes: String, onDone: () -> Unit = {}) {
        val cleanName = name.trim()
        if (cleanName.isEmpty()) {
            message.value = "Escribe el nombre de la iglesia."
            return
        }
        viewModelScope.launch {
            if (churchRepository.findByName(cleanName) != null) {
                message.value = "Ya existe una iglesia con ese nombre."
                return@launch
            }
            churchRepository.addChurch(cleanName, location, notes)
            message.value = "Iglesia «$cleanName» agregada."
            onDone()
        }
    }

    fun updateChurch(church: Church) {
        val cleanName = church.name.trim()
        if (cleanName.isEmpty()) {
            message.value = "Escribe el nombre de la iglesia."
            return
        }
        viewModelScope.launch {
            val repeated = churchRepository.findByName(cleanName)
            if (repeated != null && repeated.id != church.id) {
                message.value = "Ya existe una iglesia con ese nombre."
                return@launch
            }
            churchRepository.updateChurch(church.copy(name = cleanName, location = church.location.trim(), notes = church.notes.trim()))
            message.value = "Iglesia actualizada."
        }
    }

    fun deleteChurch(church: Church) {
        viewModelScope.launch {
            churchRepository.deleteChurch(church.id)
            message.value = "Iglesia «${church.name}» eliminada con sus himnos."
            val remaining = uiState.value.items.filter { it.church.id != church.id }
            if (activeChurchStore.activeChurchId.value == church.id) {
                val next = remaining.firstOrNull()?.church?.id ?: churchRepository.ensureDefaultChurch()
                activeChurchStore.setActive(next)
            }
        }
    }

    /** Prepara el respaldo JSON de una iglesia para compartirlo o copiarlo. */
    fun exportChurch(churchId: Long) {
        viewModelScope.launch {
            isBusy.value = true
            val church = churchRepository.getChurch(churchId)
            if (church == null) {
                message.value = "La iglesia ya no existe."
                isBusy.value = false
                return@launch
            }
            val hymns = hymnRepository.getHymns(churchId)
            val json = HymnShareCodec.encodeChurch(church, hymns, System.currentTimeMillis())
            shareText.value = json
            message.value = "Respaldo de «${church.name}» listo (${hymns.size} himnos)."
            isBusy.value = false
        }
    }

    /** Importa un respaldo JSON. Si ya existe una iglesia con ese nombre, suma los himnos. */
    fun importFromJson(raw: String, onDone: () -> Unit = {}) {
        viewModelScope.launch {
            isBusy.value = true
            val payload = HymnShareCodec.decodePayload(raw).getOrElse { error ->
                message.value = "No se pudo importar: ${error.message ?: "texto no válido."}"
                isBusy.value = false
                return@launch
            }
            val existing = churchRepository.findByName(payload.church.name)
            val churchId = existing?.id ?: churchRepository.addChurch(
                payload.church.name,
                payload.church.location,
                payload.church.notes
            )
            val existingTitles = hymnRepository.getHymns(churchId)
                .map { it.title.trim().lowercase() }
                .toMutableSet()
            var imported = 0
            var skipped = 0
            payload.hymns.forEach { item ->
                val title = item.title.trim()
                if (title.isEmpty() || item.lyrics.isBlank()) return@forEach
                if (title.lowercase() in existingTitles) {
                    skipped++
                    return@forEach
                }
                hymnRepository.saveHymn(
                    Hymn(
                        churchId = churchId,
                        title = title,
                        category = item.category,
                        author = item.author,
                        location = item.location,
                        verses = item.verses,
                        lyrics = item.lyrics
                    )
                )
                existingTitles += title.lowercase()
                imported++
            }
            activeChurchStore.setActive(churchId)
            message.value = buildString {
                append("Iglesia «${payload.church.name}»: $imported himnos importados.")
                if (skipped > 0) append(" $skipped repetidos se omitieron.")
            }
            isBusy.value = false
            onDone()
        }
    }

    fun consumeMessage() {
        message.value = null
    }

    fun consumeShareText() {
        shareText.value = null
    }
}
