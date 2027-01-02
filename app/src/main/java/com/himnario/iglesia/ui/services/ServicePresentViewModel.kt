package com.himnario.iglesia.ui.services

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.himnario.iglesia.domain.model.Hymn
import com.himnario.iglesia.domain.model.WorshipService
import com.himnario.iglesia.domain.repository.ChurchRepository
import com.himnario.iglesia.domain.repository.WorshipServiceRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ServicePresentUiState(
    val isLoading: Boolean = true,
    val missing: Boolean = false,
    val service: WorshipService? = null,
    val churchName: String = "",
    val hymns: List<Hymn> = emptyList(),
    val index: Int = 0,
    val showChords: Boolean = true,
    val semitones: Int = 0,
    val isFinished: Boolean = false
) {
    val current: Hymn? get() = hymns.getOrNull(index)
    val hasNext: Boolean get() = index < hymns.lastIndex
}

/** Controla el "Modo culto": recorre los himnos del culto en su orden. */
class ServicePresentViewModel(
    private val serviceRepository: WorshipServiceRepository,
    private val churchRepository: ChurchRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val serviceId: Long = savedStateHandle.get<Long>(ARG_SERVICE_ID) ?: 0L
    private val _uiState = MutableStateFlow(ServicePresentUiState())
    val uiState: StateFlow<ServicePresentUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            load()
        }
    }

    private suspend fun load() {
        val service = serviceRepository.getService(serviceId)
        if (service == null) {
            _uiState.update { it.copy(isLoading = false, missing = true) }
            return
        }
        val hymns = serviceRepository.getHymns(serviceId)
        val churchName = churchRepository.getChurch(service.churchId)?.name.orEmpty()
        _uiState.update {
            it.copy(
                isLoading = false,
                missing = false,
                service = service,
                churchName = churchName,
                hymns = hymns,
                index = 0,
                isFinished = false,
                semitones = 0
            )
        }
    }

    fun next() {
        _uiState.update { state ->
            when {
                state.hymns.isEmpty() || state.isFinished -> state
                state.hasNext -> state.copy(index = state.index + 1, semitones = 0)
                else -> state.copy(isFinished = true, semitones = 0)
            }
        }
    }

    fun previous() {
        _uiState.update { state ->
            when {
                state.hymns.isEmpty() -> state
                state.isFinished -> state.copy(
                    isFinished = false,
                    index = state.hymns.lastIndex,
                    semitones = 0
                )
                state.index > 0 -> state.copy(index = state.index - 1, semitones = 0)
                else -> state
            }
        }
    }

    fun restart() {
        _uiState.update { it.copy(index = 0, isFinished = false, semitones = 0) }
    }

    fun toggleChords() {
        _uiState.update { it.copy(showChords = !it.showChords) }
    }

    fun transposeUp() {
        _uiState.update { it.copy(showChords = true, semitones = it.semitones + 1) }
    }

    fun transposeDown() {
        _uiState.update { it.copy(showChords = true, semitones = it.semitones - 1) }
    }

    fun resetTranspose() {
        _uiState.update { it.copy(semitones = 0) }
    }

    companion object {
        const val ARG_SERVICE_ID = "serviceId"
    }
}
