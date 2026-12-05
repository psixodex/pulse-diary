package ru.pressurediary.ui.stats

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import ru.pressurediary.domain.model.ChartPoint
import ru.pressurediary.domain.model.Measurement
import ru.pressurediary.domain.model.MeasurementStats
import ru.pressurediary.domain.repository.MeasurementRepository
import ru.pressurediary.ui.util.formatDayMonth
import ru.pressurediary.ui.util.formatMonth
import ru.pressurediary.ui.util.formatTime
import ru.pressurediary.ui.util.toLocalDate
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId
import javax.inject.Inject
import kotlin.math.roundToInt

enum class StatsPeriod(val label: String) {
    DAY("День"),
    WEEK("Неделя"),
    MONTH("Месяц"),
    YEAR("Год")
}

/** Точка графика веса. */
data class WeightPoint(
    val label: String,
    val value: Float
)

data class StatsUiState(
    val period: StatsPeriod = StatsPeriod.MONTH,
    val points: List<ChartPoint> = emptyList(),
    val weightPoints: List<WeightPoint> = emptyList(),
    val stats: MeasurementStats = MeasurementStats(),
    val previous: MeasurementStats = MeasurementStats(),
    val morning: MeasurementStats = MeasurementStats(),
    val evening: MeasurementStats = MeasurementStats(),
    val isLoading: Boolean = true
)

@HiltViewModel
class StatsViewModel @Inject constructor(
    repository: MeasurementRepository
) : ViewModel() {

    private val period = MutableStateFlow(StatsPeriod.MONTH)

    val uiState: StateFlow<StatsUiState> = combine(
        repository.observeAll(),
        period
    ) { measurements, selectedPeriod ->
        buildState(measurements, selectedPeriod)
    }
        .catch { emit(StatsUiState(isLoading = false)) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = StatsUiState()
        )

    fun onPeriodChange(value: StatsPeriod) {
        period.value = value
    }

    private fun buildState(all: List<Measurement>, selectedPeriod: StatsPeriod): StatsUiState {
        val zone = ZoneId.systemDefault()
        val today = LocalDate.now(zone)

        return when (selectedPeriod) {
            StatsPeriod.DAY -> {
                val filtered = all
                    .filter { it.timestamp.toLocalDate(zone) == today }
                    .sortedBy { it.timestamp }
                val previous = previousPeriod(all, zone, today, selectedPeriod)
                val (morning, evening) = filtered.partition {
                    it.timestamp.atZone(zone).hour < 12
                }
                StatsUiState(
                    period = selectedPeriod,
                    points = filtered.map {
                        ChartPoint(
                            label = it.timestamp.formatTime(zone),
                            systolic = it.systolic,
                            diastolic = it.diastolic,
                            pulse = it.pulse
                        )
                    },
                    weightPoints = filtered.mapNotNull { measurement ->
                        measurement.weightKg?.let { weight ->
                            WeightPoint(
                                label = measurement.timestamp.formatTime(zone),
                                value = weight.toFloat()
                            )
                        }
                    },
                    stats = MeasurementStats.from(filtered),
                    previous = MeasurementStats.from(previous),
                    morning = MeasurementStats.from(morning),
                    evening = MeasurementStats.from(evening),
                    isLoading = false
                )
            }

            StatsPeriod.WEEK -> {
                val from = today.minusDays(6)
                val filtered = all.filter {
                    val date = it.timestamp.toLocalDate(zone)
                    !date.isBefore(from) && !date.isAfter(today)
                }
                val previous = previousPeriod(all, zone, today, selectedPeriod)
                val (morning, evening) = filtered.partition {
                    it.timestamp.atZone(zone).hour < 12
                }
                StatsUiState(
                    period = selectedPeriod,
                    points = dailyPoints(filtered, zone, from, today),
                    weightPoints = weightDailyPoints(filtered, zone, from, today),
                    stats = MeasurementStats.from(filtered),
                    previous = MeasurementStats.from(previous),
                    morning = MeasurementStats.from(morning),
                    evening = MeasurementStats.from(evening),
                    isLoading = false
                )
            }

            StatsPeriod.MONTH -> {
                val from = today.minusDays(29)
                val filtered = all.filter {
                    val date = it.timestamp.toLocalDate(zone)
                    !date.isBefore(from) && !date.isAfter(today)
                }
                val previous = previousPeriod(all, zone, today, selectedPeriod)
                val (morning, evening) = filtered.partition {
                    it.timestamp.atZone(zone).hour < 12
                }
                StatsUiState(
                    period = selectedPeriod,
                    points = dailyPoints(filtered, zone, from, today),
                    weightPoints = weightDailyPoints(filtered, zone, from, today),
                    stats = MeasurementStats.from(filtered),
                    previous = MeasurementStats.from(previous),
                    morning = MeasurementStats.from(morning),
                    evening = MeasurementStats.from(evening),
                    isLoading = false
                )
            }

            StatsPeriod.YEAR -> {
                val from = today.minusMonths(11).withDayOfMonth(1)
                val filtered = all.filter {
                    val date = it.timestamp.toLocalDate(zone)
                    !date.isBefore(from) && !date.isAfter(today)
                }
                val previous = previousPeriod(all, zone, today, selectedPeriod)
                val (morning, evening) = filtered.partition {
                    it.timestamp.atZone(zone).hour < 12
                }
                StatsUiState(
                    period = selectedPeriod,
                    points = monthlyPoints(filtered, zone, today),
                    weightPoints = weightMonthlyPoints(filtered, zone, today),
                    stats = MeasurementStats.from(filtered),
                    previous = MeasurementStats.from(previous),
                    morning = MeasurementStats.from(morning),
                    evening = MeasurementStats.from(evening),
                    isLoading = false
                )
            }
        }
    }

    private fun previousPeriod(
        all: List<Measurement>,
        zone: ZoneId,
        today: LocalDate,
        period: StatsPeriod
    ): List<Measurement> {
        val currentFrom = when (period) {
            StatsPeriod.DAY -> today
            StatsPeriod.WEEK -> today.minusDays(6)
            StatsPeriod.MONTH -> today.minusDays(29)
            StatsPeriod.YEAR -> today.minusMonths(11).withDayOfMonth(1)
        }
        val previousFrom = when (period) {
            StatsPeriod.DAY -> currentFrom.minusDays(1)
            StatsPeriod.WEEK -> currentFrom.minusDays(7)
            StatsPeriod.MONTH -> currentFrom.minusDays(30)
            StatsPeriod.YEAR -> currentFrom.minusMonths(12)
        }
        val previousTo = currentFrom.minusDays(1)
        return all.filter {
            val date = it.timestamp.toLocalDate(zone)
            !date.isBefore(previousFrom) && !date.isAfter(previousTo)
        }
    }

    private fun dailyPoints(
        items: List<Measurement>,
        zone: ZoneId,
        from: LocalDate,
        to: LocalDate
    ): List<ChartPoint> {
        val byDate = items.groupBy { it.timestamp.toLocalDate(zone) }
        val result = mutableListOf<ChartPoint>()
        var date = from
        while (!date.isAfter(to)) {
            val dayItems = byDate[date].orEmpty()
            if (dayItems.isNotEmpty()) {
                result += ChartPoint(
                    label = date.formatDayMonth(),
                    systolic = dayItems.map { it.systolic }.average().roundToInt(),
                    diastolic = dayItems.map { it.diastolic }.average().roundToInt(),
                    pulse = dayItems.map { it.pulse }.average().roundToInt()
                )
            }
            date = date.plusDays(1)
        }
        return result
    }

    private fun monthlyPoints(
        items: List<Measurement>,
        zone: ZoneId,
        today: LocalDate
    ): List<ChartPoint> {
        val byMonth = items.groupBy { YearMonth.from(it.timestamp.toLocalDate(zone)) }
        val result = mutableListOf<ChartPoint>()
        val lastMonth = YearMonth.from(today)
        var month = lastMonth.minusMonths(11)
        while (!month.isAfter(lastMonth)) {
            val monthItems = byMonth[month].orEmpty()
            if (monthItems.isNotEmpty()) {
                result += ChartPoint(
                    label = month.atDay(1).formatMonth(),
                    systolic = monthItems.map { it.systolic }.average().roundToInt(),
                    diastolic = monthItems.map { it.diastolic }.average().roundToInt(),
                    pulse = monthItems.map { it.pulse }.average().roundToInt()
                )
            }
            month = month.plusMonths(1)
        }
        return result
    }

    private fun weightDailyPoints(
        items: List<Measurement>,
        zone: ZoneId,
        from: LocalDate,
        to: LocalDate
    ): List<WeightPoint> {
        val byDate = items
            .mapNotNull { measurement ->
                measurement.weightKg?.let { weight ->
                    measurement.timestamp.toLocalDate(zone) to weight
                }
            }
            .groupBy({ it.first }, { it.second })

        val result = mutableListOf<WeightPoint>()
        var date = from
        while (!date.isAfter(to)) {
            val weights = byDate[date].orEmpty()
            if (weights.isNotEmpty()) {
                result += WeightPoint(
                    label = date.formatDayMonth(),
                    value = weights.average().toFloat()
                )
            }
            date = date.plusDays(1)
        }
        return result
    }

    private fun weightMonthlyPoints(
        items: List<Measurement>,
        zone: ZoneId,
        today: LocalDate
    ): List<WeightPoint> {
        val byMonth = items
            .mapNotNull { measurement ->
                measurement.weightKg?.let { weight ->
                    YearMonth.from(measurement.timestamp.toLocalDate(zone)) to weight
                }
            }
            .groupBy({ it.first }, { it.second })

        val result = mutableListOf<WeightPoint>()
        val lastMonth = YearMonth.from(today)
        var month = lastMonth.minusMonths(11)
        while (!month.isAfter(lastMonth)) {
            val weights = byMonth[month].orEmpty()
            if (weights.isNotEmpty()) {
                result += WeightPoint(
                    label = month.atDay(1).formatMonth(),
                    value = weights.average().toFloat()
                )
            }
            month = month.plusMonths(1)
        }
        return result
    }
}
