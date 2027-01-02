package com.himnario.iglesia.ui.services

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.himnario.iglesia.data.prefs.ActiveChurchStore
import com.himnario.iglesia.domain.model.Church
import com.himnario.iglesia.domain.model.ServiceSummary
import com.himnario.iglesia.domain.repository.ChurchRepository
import com.himnario.iglesia.domain.repository.WorshipServiceRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class ServiceListUiState(
    val isLoading: Boolean = true,
    val churchName: String = "",
    val upcoming: List<ServiceSummary> = emptyList(),
    val past: List<ServiceSummary> = emptyList(),
    val now: Long = 0L
) {
    val total: Int get() = upcoming.size + past.size
}

@OptIn(ExperimentalCoroutinesApi::class)
class ServiceListViewModel(
    private val churchRepository: ChurchRepository,
    private val serviceRepository: WorshipServiceRepository,
    private val activeChurchStore: ActiveChurchStore,
    private val clock: () -> Long = System::currentTimeMillis
) : ViewModel() {

    private val churchesFlow = churchRepository.observeChurches()
    private val activeIdFlow = activeChurchStore.activeChurchId

    /** Id de la iglesia activa; si ya no existe, se usa la primera. */
    private val resolvedChurchId = combine(churchesFlow, activeIdFlow) { churches, activeId ->
        churches.firstOrNull { it.id == activeId }?.id ?: churches.firstOrNull()?.id ?: 0L
    }.distinctUntilChanged()

    private val servicesFlow = resolvedChurchId.flatMapLatest { churchId ->
        if (churchId == 0L) flowOf(emptyList()) else serviceRepository.observeServices(churchId)
    }

    val uiState: StateFlow<ServiceListUiState> = combine(
        churchesFlow,
        resolvedChurchId,
        servicesFlow
    ) { churches: List<Church>, churchId: Long, services: List<ServiceSummary> ->
        val now = clock()
        val activeChurch = churches.firstOrNull { it.id == churchId }
        val (upcoming, past) = services.partition { it.service.startsAt >= now }
        ServiceListUiState(
            isLoading = false,
            churchName = activeChurch?.name.orEmpty(),
            upcoming = upcoming.sortedBy { it.service.startsAt },
            past = past.sortedByDescending { it.service.startsAt },
            now = now
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = ServiceListUiState()
    )

    init {
        viewModelScope.launch {
            val id = churchRepository.ensureDefaultChurch()
            if (activeChurchStore.activeChurchId.value == 0L) {
                activeChurchStore.setActive(id)
            }
        }
    }
}
