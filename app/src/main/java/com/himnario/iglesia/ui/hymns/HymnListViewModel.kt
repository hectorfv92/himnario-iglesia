package com.himnario.iglesia.ui.hymns

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.himnario.iglesia.data.prefs.ActiveChurchStore
import com.himnario.iglesia.domain.model.Church
import com.himnario.iglesia.domain.model.Hymn
import com.himnario.iglesia.domain.model.ServiceSummary
import com.himnario.iglesia.domain.model.WorshipService
import com.himnario.iglesia.domain.repository.ChurchRepository
import com.himnario.iglesia.domain.repository.HymnRepository
import com.himnario.iglesia.domain.repository.WorshipServiceRepository
import com.himnario.iglesia.ui.util.normalizeForSearch
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class HymnListUiState(
    val isLoading: Boolean = true,
    val churchName: String = "",
    val churches: List<Church> = emptyList(),
    val activeChurchId: Long = 0L,
    val query: String = "",
    val selectedCategory: String? = null,
    val categories: List<String> = emptyList(),
    val hymns: List<Hymn> = emptyList(),
    val totalHymns: Int = 0,
    val nextService: WorshipService? = null
)

@OptIn(ExperimentalCoroutinesApi::class)
class HymnListViewModel(
    private val churchRepository: ChurchRepository,
    private val hymnRepository: HymnRepository,
    private val worshipServiceRepository: WorshipServiceRepository,
    private val activeChurchStore: ActiveChurchStore,
    private val clock: () -> Long = System::currentTimeMillis
) : ViewModel() {

    private val query = MutableStateFlow("")
    private val selectedCategory = MutableStateFlow<String?>(null)

    private val churchesFlow = churchRepository.observeChurches()
    private val activeIdFlow = activeChurchStore.activeChurchId

    /** Id de la iglesia activa; si ya no existe, se usa la primera. */
    private val resolvedChurchId = combine(churchesFlow, activeIdFlow) { churches, activeId ->
        churches.firstOrNull { it.id == activeId }?.id ?: churches.firstOrNull()?.id ?: 0L
    }.distinctUntilChanged()

    private val hymnsAndServicesFlow = resolvedChurchId.flatMapLatest { churchId ->
        if (churchId == 0L) {
            flowOf(emptyList<Hymn>() to emptyList<ServiceSummary>())
        } else {
            combine(
                hymnRepository.observeHymns(churchId),
                worshipServiceRepository.observeServices(churchId)
            ) { hymns, services -> hymns to services }
        }
    }

    val uiState: StateFlow<HymnListUiState> = combine(
        churchesFlow,
        resolvedChurchId,
        hymnsAndServicesFlow,
        query,
        selectedCategory
    ) { churches, churchId, hymnsAndServices, text, category ->
        val (hymns, services) = hymnsAndServices
        val activeChurch = churches.firstOrNull { it.id == churchId }
        val categories = hymns
            .map { it.category.trim() }
            .filter { it.isNotEmpty() }
            .distinct()
            .sortedBy { normalizeForSearch(it) }
        val activeCategory = category?.takeIf { it in categories }
        val filtered = hymns.filter { hymn ->
            (activeCategory == null || hymn.category.trim() == activeCategory) &&
                matchesQuery(hymn, text)
        }
        val now = clock()
        val nextService = services
            .map { it.service }
            .filter { it.startsAt >= now }
            .minByOrNull { it.startsAt }
        HymnListUiState(
            isLoading = false,
            churchName = activeChurch?.name.orEmpty(),
            churches = churches,
            activeChurchId = churchId,
            query = text,
            selectedCategory = activeCategory,
            categories = categories,
            hymns = filtered,
            totalHymns = hymns.size,
            nextService = nextService
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = HymnListUiState()
    )

    init {
        viewModelScope.launch {
            val id = churchRepository.ensureDefaultChurch()
            if (activeChurchStore.activeChurchId.value == 0L) {
                activeChurchStore.setActive(id)
            }
        }
    }

    fun onQueryChange(text: String) {
        query.value = text
    }

    fun onCategorySelected(category: String?) {
        selectedCategory.value = category
    }

    fun onChurchSelected(churchId: Long) {
        selectedCategory.value = null
        query.value = ""
        activeChurchStore.setActive(churchId)
    }

    private fun matchesQuery(hymn: Hymn, rawQuery: String): Boolean {
        val needle = normalizeForSearch(rawQuery.trim())
        if (needle.isEmpty()) return true
        val haystack = normalizeForSearch(
            listOf(hymn.title, hymn.category, hymn.author, hymn.verses, hymn.location, hymn.lyrics)
                .joinToString(" ")
        )
        return haystack.contains(needle)
    }
}
