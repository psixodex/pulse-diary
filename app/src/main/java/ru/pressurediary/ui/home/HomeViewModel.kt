package ru.pressurediary.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import ru.pressurediary.domain.model.Measurement
import ru.pressurediary.domain.model.PressureAverage
import ru.pressurediary.domain.model.pressureAverage
import ru.pressurediary.domain.repository.MeasurementRepository
import ru.pressurediary.ui.util.toLocalDate
import java.time.LocalDate
import java.time.ZoneId
import javax.inject.Inject

data class HomeUiState(
    val isLoading: Boolean = true,
    val todayMeasurements: List<Measurement> = emptyList(),
    val lastMeasurement: Measurement? = null,
    val averageDay: PressureAverage? = null,
    val averageWeek: PressureAverage? = null,
    val averageMonth: PressureAverage? = null,
    val totalCount: Int = 0,
    val errorMessage: String? = null
)

@HiltViewModel
class HomeViewModel @Inject constructor(
    repository: MeasurementRepository
) : ViewModel() {

    val uiState: StateFlow<HomeUiState> = repository.observeAll()
        .map { measurements -> buildState(measurements) }
        .catch {
            emit(
                HomeUiState(
                    isLoading = false,
                    errorMessage = "Не удалось загрузить данные. Попробуйте позже."
                )
            )
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = HomeUiState()
        )

    private fun buildState(measurements: List<Measurement>): HomeUiState {
        val zone = ZoneId.systemDefault()
        val today = LocalDate.now(zone)

        val todayMeasurements = measurements
            .filter { it.timestamp.toLocalDate(zone) == today }
            .sortedByDescending { it.timestamp }

        val weekMeasurement = measurements.filter {
            val date = it.timestamp.toLocalDate(zone)
            !date.isBefore(today.minusDays(6)) && !date.isAfter(today)
        }

        val monthMeasurement = measurements.filter {
            val date = it.timestamp.toLocalDate(zone)
            !date.isBefore(today.minusDays(29)) && !date.isAfter(today)
        }

        return HomeUiState(
            isLoading = false,
            todayMeasurements = todayMeasurements,
            lastMeasurement = measurements.maxByOrNull { it.timestamp },
            averageDay = todayMeasurements.pressureAverage(),
            averageWeek = weekMeasurement.pressureAverage(),
            averageMonth = monthMeasurement.pressureAverage(),
            totalCount = measurements.size
        )
    }
}
