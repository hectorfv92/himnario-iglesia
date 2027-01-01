package com.himnario.iglesia.ui.hymns

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.himnario.iglesia.data.export.HymnShareCodec
import com.himnario.iglesia.domain.model.Hymn
import com.himnario.iglesia.domain.repository.ChurchRepository
import com.himnario.iglesia.domain.repository.HymnRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class HymnDetailUiState(
    val isLoading: Boolean = true,
    val hymn: Hymn? = null,
    val churchName: String = "",
    val showChords: Boolean = true,
    val semitones: Int = 0,
    val isMissing: Boolean = false
)

class HymnDetailViewModel(
    private val hymnRepository: HymnRepository,
    private val churchRepository: ChurchRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val hymnId: Long = savedStateHandle.get<Long>(ARG_HYMN_ID) ?: 0L
    private val _uiState = MutableStateFlow(HymnDetailUiState())
    val uiState: StateFlow<HymnDetailUiState> = _uiState.asStateFlow()

    init {
        refresh()
    }

    /** Vuelve a leer el himno desde la base (por ejemplo, después de editarlo). */
    fun refresh() {
        viewModelScope.launch {
            val hymn = hymnRepository.getHymn(hymnId)
            if (hymn == null) {
                _uiState.update { it.copy(isLoading = false, isMissing = true, hymn = null) }
                return@launch
            }
            val churchName = churchRepository.getChurch(hymn.churchId)?.name.orEmpty()
            val keepChordsVisible = _uiState.value.showChords && hymn.hasChords
            _uiState.update {
                it.copy(
                    isLoading = false,
                    isMissing = false,
                    hymn = hymn,
                    churchName = churchName,
                    showChords = if (hymn.hasChords) keepChordsVisible else it.showChords
                )
            }
        }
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

    /** Texto legible para compartir el himno. */
    fun shareText(): String? {
        val hymn = _uiState.value.hymn ?: return null
        val churchName = _uiState.value.churchName.ifBlank { "la iglesia" }
        return HymnShareCodec.formatHymnText(churchName, hymn)
    }

    fun delete(onDeleted: () -> Unit) {
        viewModelScope.launch {
            hymnRepository.deleteHymn(hymnId)
            onDeleted()
        }
    }

    companion object {
        const val ARG_HYMN_ID = "hymnId"
    }
}
