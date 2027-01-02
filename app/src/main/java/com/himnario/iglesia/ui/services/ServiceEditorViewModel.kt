package com.himnario.iglesia.ui.services

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.himnario.iglesia.data.prefs.ActiveChurchStore
import com.himnario.iglesia.domain.model.Hymn
import com.himnario.iglesia.domain.model.WorshipService
import com.himnario.iglesia.domain.repository.ChurchRepository
import com.himnario.iglesia.domain.repository.HymnRepository
import com.himnario.iglesia.domain.repository.WorshipServiceRepository
import com.himnario.iglesia.domain.usecase.ServicePlanner
import com.himnario.iglesia.domain.usecase.ServiceTime
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ServiceEditorUiState(
    val isLoading: Boolean = true,
    val isNew: Boolean = true,
    val serviceId: Long = 0L,
    val churchId: Long = 0L,
    val churchName: String = "",
    val name: String = "",
    val startsAt: Long = 0L,
    /** Himnos elegidos, en el orden en que se cantarán. */
    val hymns: List<Hymn> = emptyList(),
    /** Todos los himnos de la iglesia, para el selector. */
    val allHymns: List<Hymn> = emptyList(),
    val isDirty: Boolean = false,
    val isSaving: Boolean = false,
    val error: String? = null,
    val missing: Boolean = false
)

class ServiceEditorViewModel(
    private val churchRepository: ChurchRepository,
    private val hymnRepository: HymnRepository,
    private val serviceRepository: WorshipServiceRepository,
    private val activeChurchStore: ActiveChurchStore,
    savedStateHandle: SavedStateHandle,
    private val clock: () -> Long = System::currentTimeMillis
) : ViewModel() {

    private val serviceId: Long = savedStateHandle.get<Long>(ARG_SERVICE_ID) ?: NEW_SERVICE_ID
    private val _uiState = MutableStateFlow(
        ServiceEditorUiState(isLoading = true, isNew = serviceId <= 0L)
    )
    val uiState: StateFlow<ServiceEditorUiState> = _uiState.asStateFlow()

    // Valores guardados la última vez: sirven para saber si hay cambios sin guardar.
    private var baselineName: String = ""
    private var baselineStartsAt: Long = 0L
    private var baselineHymnIds: List<Long> = emptyList()

    init {
        viewModelScope.launch {
            loadInitialState()
        }
    }

    private suspend fun loadInitialState() {
        if (serviceId > 0L) {
            val service = serviceRepository.getService(serviceId)
            if (service == null) {
                _uiState.update { it.copy(isLoading = false, missing = true) }
                return
            }
            val hymns = serviceRepository.getHymns(serviceId)
            val church = churchRepository.getChurch(service.churchId)
            val allHymns = hymnRepository.getHymns(service.churchId)
            baselineName = service.name
            baselineStartsAt = service.startsAt
            baselineHymnIds = hymns.map { it.id }
            _uiState.update {
                it.copy(
                    isLoading = false,
                    isNew = false,
                    serviceId = service.id,
                    churchId = service.churchId,
                    churchName = church?.name.orEmpty(),
                    name = service.name,
                    startsAt = service.startsAt,
                    hymns = hymns,
                    allHymns = allHymns,
                    isDirty = false
                )
            }
        } else {
            val churchId = resolveChurchId()
            val church = churchRepository.getChurch(churchId)
            val allHymns = hymnRepository.getHymns(churchId)
            val startsAt = ServiceTime.defaultStartsAt(clock())
            baselineName = ""
            baselineStartsAt = startsAt
            baselineHymnIds = emptyList()
            _uiState.update {
                it.copy(
                    isLoading = false,
                    isNew = true,
                    serviceId = 0L,
                    churchId = churchId,
                    churchName = church?.name.orEmpty(),
                    startsAt = startsAt,
                    allHymns = allHymns,
                    isDirty = false
                )
            }
        }
    }

    private suspend fun resolveChurchId(): Long {
        val active = activeChurchStore.activeChurchId.value
        if (active != 0L && churchRepository.getChurch(active) != null) return active
        val id = churchRepository.ensureDefaultChurch()
        activeChurchStore.setActive(id)
        return id
    }

    fun onNameChange(value: String) = update { it.copy(name = value, error = null) }

    fun setDate(utcDateMillis: Long) = update {
        it.copy(startsAt = ServiceTime.withDate(it.startsAt, utcDateMillis), error = null)
    }

    fun setTime(hour: Int, minute: Int) = update {
        it.copy(startsAt = ServiceTime.withTime(it.startsAt, hour, minute), error = null)
    }

    /** Agrega un himno al final del orden. Ignora himnos repetidos. */
    fun addHymn(hymnId: Long) {
        val state = _uiState.value
        if (state.hymns.any { it.id == hymnId }) return
        val hymn = state.allHymns.firstOrNull { it.id == hymnId } ?: return
        update { it.copy(hymns = it.hymns + hymn, error = null) }
    }

    fun removeHymn(hymnId: Long) = update { state ->
        state.copy(hymns = state.hymns.filterNot { it.id == hymnId })
    }

    fun moveHymn(from: Int, to: Int) = update { state ->
        val moved = ServicePlanner.move(state.hymns, from, to)
        if (moved === state.hymns) state else state.copy(hymns = moved)
    }

    /** Guarda el culto y su orden. Al terminar llama a [onSaved] con el id del culto. */
    fun save(onSaved: (Long) -> Unit) {
        val state = _uiState.value
        if (state.isSaving || state.isLoading) return
        val name = state.name.trim()
        if (name.isEmpty()) {
            _uiState.update { it.copy(error = "Escribe el nombre del culto.") }
            return
        }
        if (state.startsAt <= 0L) {
            _uiState.update { it.copy(error = "Elige la fecha y la hora del culto.") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true, error = null) }
            try {
                val id = serviceRepository.savePlan(
                    service = WorshipService(
                        id = state.serviceId,
                        churchId = state.churchId,
                        name = name,
                        startsAt = state.startsAt
                    ),
                    hymnIds = state.hymns.map { it.id }
                )
                baselineName = name
                baselineStartsAt = state.startsAt
                baselineHymnIds = state.hymns.map { it.id }
                _uiState.update {
                    it.copy(
                        isSaving = false,
                        isNew = false,
                        serviceId = id,
                        name = name,
                        isDirty = false,
                        error = null
                    )
                }
                onSaved(id)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(isSaving = false, error = "No se pudo guardar el culto. Intenta de nuevo.")
                }
            }
        }
    }

    fun delete(onDeleted: () -> Unit) {
        val id = _uiState.value.serviceId
        if (id <= 0L) {
            onDeleted()
            return
        }
        viewModelScope.launch {
            serviceRepository.deleteService(id)
            onDeleted()
        }
    }

    private fun update(transform: (ServiceEditorUiState) -> ServiceEditorUiState) {
        _uiState.update { current ->
            val next = transform(current)
            val dirty = next.name.trim() != baselineName.trim() ||
                next.startsAt != baselineStartsAt ||
                next.hymns.map { it.id } != baselineHymnIds
            next.copy(isDirty = dirty)
        }
    }

    companion object {
        const val ARG_SERVICE_ID = "serviceId"
        const val NEW_SERVICE_ID = -1L
    }
}
