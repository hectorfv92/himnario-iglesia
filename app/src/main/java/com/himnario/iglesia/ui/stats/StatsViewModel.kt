package com.himnario.iglesia.ui.stats

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.himnario.iglesia.data.prefs.ActiveChurchStore
import com.himnario.iglesia.domain.model.Church
import com.himnario.iglesia.domain.model.ServiceStats
import com.himnario.iglesia.domain.repository.ChurchRepository
import com.himnario.iglesia.domain.repository.WorshipServiceRepository
import com.himnario.iglesia.domain.usecase.DatePeriod
import com.himnario.iglesia.domain.usecase.StatsPeriod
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
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

data class StatsUiState(
    val isLoading: Boolean = true,
    val churchName: String = "",
    val startDate: LocalDate = LocalDate.now(),
    val endDate: LocalDate = LocalDate.now(),
    val periodStartMillis: Long = 0L,
    val periodEndExclusiveMillis: Long = 0L,
    val stats: ServiceStats = ServiceStats()
)

@OptIn(ExperimentalCoroutinesApi::class)
class StatsViewModel(
    private val churchRepository: ChurchRepository,
    private val serviceRepository: WorshipServiceRepository,
    private val activeChurchStore: ActiveChurchStore,
    private val clock: () -> Long = System::currentTimeMillis
) : ViewModel() {

    private fun today(): LocalDate =
        Instant.ofEpochMilli(clock()).atZone(ZoneId.systemDefault()).toLocalDate()

    /** Periodo elegido; por defecto, el mes actual completo. */
    private val period = MutableStateFlow(StatsPeriod.monthOf(today()))

    private val churchesFlow = churchRepository.observeChurches()
    private val activeIdFlow = activeChurchStore.activeChurchId

    /** Id de la iglesia activa; si ya no existe, se usa la primera. */
    private val resolvedChurchId = combine(churchesFlow, activeIdFlow) { churches, activeId ->
        churches.firstOrNull { it.id == activeId }?.id ?: churches.firstOrNull()?.id ?: 0L
    }.distinctUntilChanged()

    private val statsFlow = combine(resolvedChurchId, period) { churchId, selected ->
        churchId to selected
    }.flatMapLatest { (churchId, selected) ->
        if (churchId == 0L) {
            flowOf(ServiceStats())
        } else {
            val (start, end) = StatsPeriod.bounds(selected)
            serviceRepository.observeStats(churchId, start, end)
        }
    }

    val uiState: StateFlow<StatsUiState> = combine(
        churchesFlow,
        resolvedChurchId,
        period,
        statsFlow
    ) { churches: List<Church>, churchId: Long, selected: DatePeriod, stats: ServiceStats ->
        val activeChurch = churches.firstOrNull { it.id == churchId }
        val (start, end) = StatsPeriod.bounds(selected)
        StatsUiState(
            isLoading = false,
            churchName = activeChurch?.name.orEmpty(),
            startDate = selected.start,
            endDate = selected.endInclusive,
            periodStartMillis = start,
            periodEndExclusiveMillis = end,
            stats = stats
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = StatsUiState()
    )

    init {
        viewModelScope.launch {
            val id = churchRepository.ensureDefaultChurch()
            if (activeChurchStore.activeChurchId.value == 0L) {
                activeChurchStore.setActive(id)
            }
        }
    }

    fun previousMonth() {
        period.value = StatsPeriod.monthOf(period.value.start.minusMonths(1))
    }

    fun nextMonth() {
        period.value = StatsPeriod.monthOf(period.value.start.plusMonths(1))
    }

    fun currentMonth() {
        period.value = StatsPeriod.monthOf(today())
    }

    fun setStartDate(date: LocalDate) {
        period.value = StatsPeriod.normalized(date, period.value.endInclusive)
    }

    fun setEndDate(date: LocalDate) {
        period.value = StatsPeriod.normalized(period.value.start, date)
    }
}
