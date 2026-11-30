package ru.pressurediary.domain.model

import kotlin.math.roundToInt

data class ValueStats(
    val min: Int,
    val max: Int,
    val average: Int
)

data class MeasurementStats(
    val systolic: ValueStats? = null,
    val diastolic: ValueStats? = null,
    val pulse: ValueStats? = null,
    val count: Int = 0
) {
    val isEmpty: Boolean
        get() = count == 0

    companion object {
        fun from(measurements: List<Measurement>): MeasurementStats {
            if (measurements.isEmpty()) return MeasurementStats()
            return MeasurementStats(
                systolic = statsOf(measurements.map { it.systolic }),
                diastolic = statsOf(measurements.map { it.diastolic }),
                pulse = statsOf(measurements.map { it.pulse }),
                count = measurements.size
            )
        }

        private fun statsOf(values: List<Int>): ValueStats =
            ValueStats(
                min = values.min(),
                max = values.max(),
                average = values.average().roundToInt()
            )
    }
}

data class PressureAverage(
    val systolic: Int,
    val diastolic: Int,
    val pulse: Int,
    val count: Int
)

fun List<Measurement>.pressureAverage(): PressureAverage? {
    if (isEmpty()) return null
    return PressureAverage(
        systolic = map { it.systolic }.average().roundToInt(),
        diastolic = map { it.diastolic }.average().roundToInt(),
        pulse = map { it.pulse }.average().roundToInt(),
        count = size
    )
}

/**
 * Точка графика: подпись по оси X и значения показателей.
 */
data class ChartPoint(
    val label: String,
    val systolic: Int,
    val diastolic: Int,
    val pulse: Int
)
