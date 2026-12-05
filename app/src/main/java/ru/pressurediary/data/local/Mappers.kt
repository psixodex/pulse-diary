package ru.pressurediary.data.local

import ru.pressurediary.domain.model.ActivityType
import ru.pressurediary.domain.model.Arm
import ru.pressurediary.domain.model.BodyPosition
import ru.pressurediary.domain.model.Measurement
import ru.pressurediary.domain.model.MeasurementCondition
import ru.pressurediary.domain.model.SleepQuality
import java.time.Instant

private const val SEPARATOR = "|"

fun MeasurementEntity.toDomain(): Measurement = Measurement(
    id = id,
    systolic = systolic,
    diastolic = diastolic,
    pulse = pulse,
    timestamp = Instant.ofEpochMilli(timestamp),
    arm = Arm.fromName(arm),
    position = BodyPosition.fromName(position),
    symptoms = splitValues(symptoms),
    note = note,
    medicationName = medicationName,
    medicationDose = medicationDose,
    conditions = splitValues(conditions).mapNotNull { MeasurementCondition.fromName(it) },
    stressLevel = stressLevel.coerceIn(0, 10),
    sleepQuality = SleepQuality.fromName(sleepQuality),
    sleepHours = sleepHours,
    weightKg = weightKg,
    activityType = ActivityType.fromName(activityType),
    activityMinutes = activityMinutes.coerceAtLeast(0),
    alcohol = alcohol,
    cigarettes = cigarettes.coerceAtLeast(0)
)

fun Measurement.toEntity(): MeasurementEntity = MeasurementEntity(
    id = id,
    systolic = systolic,
    diastolic = diastolic,
    pulse = pulse,
    timestamp = timestamp.toEpochMilli(),
    arm = arm.name,
    position = position.name,
    symptoms = joinValues(symptoms),
    note = note,
    medicationName = medicationName,
    medicationDose = medicationDose,
    conditions = conditions.joinToString(SEPARATOR) { it.name },
    stressLevel = stressLevel.coerceIn(0, 10),
    sleepQuality = sleepQuality.name,
    sleepHours = sleepHours,
    weightKg = weightKg,
    activityType = activityType.name,
    activityMinutes = activityMinutes.coerceAtLeast(0),
    alcohol = alcohol,
    cigarettes = cigarettes.coerceAtLeast(0)
)

private fun splitValues(raw: String): List<String> = raw
    .split(SEPARATOR)
    .map { it.trim() }
    .filter { it.isNotEmpty() }

private fun joinValues(values: List<String>): String = values
    .map { it.replace(SEPARATOR, " ").trim() }
    .filter { it.isNotEmpty() }
    .joinToString(SEPARATOR)
