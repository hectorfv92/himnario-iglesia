package com.himnario.iglesia.ui.hymns

import androidx.compose.ui.text.TextRange
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.himnario.iglesia.data.prefs.ActiveChurchStore
import com.himnario.iglesia.domain.model.Hymn
import com.himnario.iglesia.domain.repository.ChurchRepository
import com.himnario.iglesia.domain.repository.HymnRepository
import com.himnario.iglesia.ui.util.normalizeForSearch
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class HymnFormState(
    val id: Long = 0L,
    val churchId: Long = 0L,
    val title: String = "",
    val category: String = "",
    val author: String = "",
    val location: String = "",
    val verses: String = "",
    val lyrics: String = ""
)

data class HymnEditorUiState(
    val isLoading: Boolean = true,
    val isEditing: Boolean = false,
    val form: HymnFormState = HymnFormState(),
    val lyricsSelection: TextRange = TextRange.Zero,
    val categories: List<String> = emptyList(),
    val error: String? = null,
    val saved: Boolean = false
)

class HymnEditorViewModel(
    private val churchRepository: ChurchRepository,
    private val hymnRepository: HymnRepository,
    private val activeChurchStore: ActiveChurchStore,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val hymnId: Long = savedStateHandle.get<Long>(ARG_HYMN_ID) ?: NEW_HYMN_ID
    private val _uiState = MutableStateFlow(HymnEditorUiState(isEditing = hymnId > 0L))
    val uiState: StateFlow<HymnEditorUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            loadInitialState()
        }
    }

    private suspend fun loadInitialState() {
        if (hymnId > 0L) {
            val hymn = hymnRepository.getHymn(hymnId)
            if (hymn == null) {
                _uiState.update { it.copy(isLoading = false, error = "El himno ya no existe.") }
                return
            }
            val churchId = hymn.churchId
            _uiState.update {
                it.copy(
                    isLoading = false,
                    isEditing = true,
                    form = HymnFormState(
                        id = hymn.id,
                        churchId = churchId,
                        title = hymn.title,
                        category = hymn.category,
                        author = hymn.author,
                        location = hymn.location,
                        verses = hymn.verses,
                        lyrics = hymn.lyrics
                    ),
                    lyricsSelection = TextRange(hymn.lyrics.length)
                )
            }
            collectCategories(churchId)
        } else {
            val churchId = resolveChurchId()
            _uiState.update {
                it.copy(isLoading = false, isEditing = false, form = it.form.copy(churchId = churchId))
            }
            collectCategories(churchId)
        }
    }

    private suspend fun resolveChurchId(): Long {
        val active = activeChurchStore.activeChurchId.value
        if (active != 0L && churchRepository.getChurch(active) != null) return active
        val id = churchRepository.ensureDefaultChurch()
        activeChurchStore.setActive(id)
        return id
    }

    private suspend fun collectCategories(churchId: Long) {
        if (churchId == 0L) return
        hymnRepository.observeHymns(churchId).collect { hymns ->
            val categories = hymns
                .map { it.category.trim() }
                .filter { it.isNotEmpty() }
                .distinct()
                .sortedBy { normalizeForSearch(it) }
            _uiState.update { it.copy(categories = categories) }
        }
    }

    fun onTitleChange(value: String) = updateForm { it.copy(title = value) }
    fun onCategoryChange(value: String) = updateForm { it.copy(category = value) }
    fun onAuthorChange(value: String) = updateForm { it.copy(author = value) }
    fun onLocationChange(value: String) = updateForm { it.copy(location = value) }
    fun onVersesChange(value: String) = updateForm { it.copy(verses = value) }

    fun onLyricsChange(text: String, selection: TextRange) {
        _uiState.update {
            it.copy(form = it.form.copy(lyrics = text), lyricsSelection = selection, error = null)
        }
    }

    /** Inserta "[acorde]" en la posición del cursor de la letra. */
    fun insertChord(chord: String) {
        if (chord.isBlank()) return
        val state = _uiState.value
        val text = state.form.lyrics
        val start = state.lyricsSelection.min.coerceIn(0, text.length)
        val end = state.lyricsSelection.max.coerceIn(start, text.length)
        val token = "[${chord.trim()}]"
        val newText = text.replaceRange(start, end, token)
        _uiState.update {
            it.copy(
                form = it.form.copy(lyrics = newText),
                lyricsSelection = TextRange(start + token.length)
            )
        }
    }

    fun save() {
        val state = _uiState.value
        val form = state.form
        val title = form.title.trim()
        if (title.isEmpty()) {
            _uiState.update { it.copy(error = "Escribe el nombre del himno.") }
            return
        }
        if (form.lyrics.isBlank()) {
            _uiState.update { it.copy(error = "Escribe la letra del himno.") }
            return
        }
        viewModelScope.launch {
            hymnRepository.saveHymn(
                Hymn(
                    id = form.id,
                    churchId = form.churchId,
                    title = title,
                    category = form.category,
                    author = form.author,
                    location = form.location,
                    verses = form.verses,
                    lyrics = form.lyrics
                )
            )
            _uiState.update { it.copy(saved = true, error = null) }
        }
    }

    private fun updateForm(transform: (HymnFormState) -> HymnFormState) {
        _uiState.update { it.copy(form = transform(it.form), error = null) }
    }

    companion object {
        const val ARG_HYMN_ID = "hymnId"
        const val NEW_HYMN_ID = -1L
    }
}
