package ru.pressurediary.ui.history

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import ru.pressurediary.domain.model.Measurement
import ru.pressurediary.domain.repository.MeasurementRepository
import ru.pressurediary.ui.util.toLocalDate
import java.time.LocalDate
import java.time.ZoneId
import javax.inject.Inject

enum class DateFilter(val label: String) {
    ALL("Все"),
    TODAY("Сегодня"),
    WEEK("7 дней"),
    MONTH("30 дней"),
    CUSTOM("Дата")
}

enum class SortOrder(val label: String) {
    DATE_DESC("Сначала новые"),
    DATE_ASC("Сначала старые"),
    SYS_DESC("Давление по убыванию"),
    SYS_ASC("Давление по возрастанию")
}

data class HistoryUiState(
    val query: String = "",
    val filter: DateFilter = DateFilter.ALL,
    val customDate: LocalDate? = null,
    val sort: SortOrder = SortOrder.DATE_DESC,
    val items: List<Measurement> = emptyList(),
    val dayCounts: Map<LocalDate, Int> = emptyMap(),
    val totalCount: Int = 0,
    val isLoading: Boolean = true
)

@HiltViewModel
class HistoryViewModel @Inject constructor(
    repository: MeasurementRepository
) : ViewModel() {

    private val query = MutableStateFlow("")
    private val filter = MutableStateFlow(DateFilter.ALL)
    private val customDate = MutableStateFlow<LocalDate?>(null)
    private val sort = MutableStateFlow(SortOrder.DATE_DESC)

    val uiState: StateFlow<HistoryUiState> = combine(
        repository.observeAll(),
        query,
        filter,
        customDate,
        sort
    ) { all, searchQuery, dateFilter, pickedDate, sortOrder ->
        val filtered = all
            .filter { matchesQuery(it, searchQuery) }
            .filter { matchesDate(it, dateFilter, pickedDate) }

        val sorted = when (sortOrder) {
            SortOrder.DATE_DESC -> filtered.sortedByDescending { it.timestamp }
            SortOrder.DATE_ASC -> filtered.sortedBy { it.timestamp }
            SortOrder.SYS_DESC -> filtered.sortedByDescending { it.systolic }
            SortOrder.SYS_ASC -> filtered.sortedBy { it.systolic }
        }

        val zone = ZoneId.systemDefault()
        val counts = all.groupingBy { it.timestamp.toLocalDate(zone) }.eachCount()

        HistoryUiState(
            query = searchQuery,
            filter = dateFilter,
            customDate = pickedDate,
            sort = sortOrder,
            items = sorted,
            dayCounts = counts,
            totalCount = all.size,
            isLoading = false
        )
    }
        .catch { emit(HistoryUiState(isLoading = false)) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = HistoryUiState()
        )

    fun onQueryChange(value: String) {
        query.value = value
    }

    fun onFilterChange(value: DateFilter) {
        filter.value = value
        if (value != DateFilter.CUSTOM) {
            customDate.value = null
        }
    }

    fun onCustomDateChange(date: LocalDate) {
        customDate.value = date
        filter.value = DateFilter.CUSTOM
    }

    fun onDaySelected(date: LocalDate) {
        if (filter.value == DateFilter.CUSTOM && customDate.value == date) {
            filter.value = DateFilter.ALL
            customDate.value = null
        } else {
            customDate.value = date
            filter.value = DateFilter.CUSTOM
        }
    }

    fun onSortChange(value: SortOrder) {
        sort.value = value
    }

    fun clearFilters() {
        query.value = ""
        filter.value = DateFilter.ALL
        customDate.value = null
        sort.value = SortOrder.DATE_DESC
    }

    private fun matchesQuery(measurement: Measurement, rawQuery: String): Boolean {
        val normalized = rawQuery.trim().lowercase()
        if (normalized.isEmpty()) return true

        return measurement.note.lowercase().contains(normalized) ||
            measurement.medicationName.lowercase().contains(normalized) ||
            measurement.medicationDose.lowercase().contains(normalized) ||
            measurement.symptoms.any { it.lowercase().contains(normalized) } ||
            measurement.systolic.toString().contains(normalized) ||
            measurement.diastolic.toString().contains(normalized) ||
            measurement.pulse.toString().contains(normalized)
    }

    private fun matchesDate(
        measurement: Measurement,
        dateFilter: DateFilter,
        pickedDate: LocalDate?
    ): Boolean {
        val zone = ZoneId.systemDefault()
        val date = measurement.timestamp.toLocalDate(zone)
        val today = LocalDate.now(zone)

        return when (dateFilter) {
            DateFilter.ALL -> true
            DateFilter.TODAY -> date == today
            DateFilter.WEEK -> !date.isBefore(today.minusDays(6)) && !date.isAfter(today)
            DateFilter.MONTH -> !date.isBefore(today.minusDays(29)) && !date.isAfter(today)
            DateFilter.CUSTOM -> pickedDate != null && date == pickedDate
        }
    }
}
