package ru.pressurediary.data.backup

import android.content.Context
import android.net.Uri
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import ru.pressurediary.domain.model.ActivityType
import ru.pressurediary.domain.model.Arm
import ru.pressurediary.domain.model.BodyPosition
import ru.pressurediary.domain.model.Measurement
import ru.pressurediary.domain.model.MeasurementCondition
import ru.pressurediary.domain.model.SleepQuality
import ru.pressurediary.domain.repository.MeasurementRepository
import ru.pressurediary.domain.validation.MeasurementValidator
import java.time.Instant
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class BackupManager @Inject constructor(
    @ApplicationContext private val context: Context,
    private val repository: MeasurementRepository
) {
    private val json = Json {
        ignoreUnknownKeys = true
        prettyPrint = true
        encodeDefaults = true
    }

    suspend fun export(uri: Uri): Result<Int> = withContext(Dispatchers.IO) {
        runCatching {
            val measurements = repository.getAllOnce()
            val payload = BackupFile(
                createdAt = Instant.now().toString(),
                measurements = measurements.map { it.toBackup() }
            )
            val text = json.encodeToString(BackupFile.serializer(), payload)
            val stream = context.contentResolver.openOutputStream(uri)
                ?: error("Не удалось открыть файл для записи")
            stream.use { it.write(text.toByteArray(Charsets.UTF_8)) }
            measurements.size
        }
    }

    suspend fun restore(uri: Uri): Result<Int> = withContext(Dispatchers.IO) {
        runCatching {
            val text = context.contentResolver.openInputStream(uri)?.use { input ->
                input.readBytes().toString(Charsets.UTF_8)
            } ?: error("Не удалось прочитать файл")

            val payload = json.decodeFromString(BackupFile.serializer(), text)
            if (payload.measurements.isEmpty()) {
                error("В файле нет измерений")
            }

            val restored = payload.measurements.mapNotNull { it.toDomainOrNull() }
            if (restored.isEmpty()) {
                error("В файле нет корректных измерений")
            }

            repository.replaceAll(restored).getOrThrow()
            restored.size
        }
    }
}

private fun Measurement.toBackup(): BackupMeasurement = BackupMeasurement(
    id = id,
    systolic = systolic,
    diastolic = diastolic,
    pulse = pulse,
    timestamp = timestamp.toEpochMilli(),
    arm = arm.name,
    position = position.name,
    symptoms = symptoms,
    note = note,
    medicationName = medicationName,
    medicationDose = medicationDose,
    conditions = conditions.map { it.name },
    stressLevel = stressLevel,
    sleepQuality = sleepQuality.name,
    sleepHours = sleepHours,
    weightKg = weightKg,
    activityType = activityType.name,
    activityMinutes = activityMinutes,
    alcohol = alcohol,
    cigarettes = cigarettes
)

private fun BackupMeasurement.toDomainOrNull(): Measurement? {
    if (!MeasurementValidator.isValid(systolic, diastolic, pulse)) return null
    if (timestamp <= 0L) return null
    return Measurement(
        id = id,
        systolic = systolic,
        diastolic = diastolic,
        pulse = pulse,
        timestamp = Instant.ofEpochMilli(timestamp),
        arm = Arm.fromName(arm),
        position = BodyPosition.fromName(position),
        symptoms = symptoms.map { it.trim() }.filter { it.isNotEmpty() },
        note = note,
        medicationName = medicationName,
        medicationDose = medicationDose,
        conditions = conditions.mapNotNull { MeasurementCondition.fromName(it) },
        stressLevel = stressLevel.coerceIn(0, 10),
        sleepQuality = SleepQuality.fromName(sleepQuality),
        sleepHours = sleepHours?.takeIf { it in MeasurementValidator.SLEEP_HOURS_RANGE },
        weightKg = weightKg?.takeIf { it in MeasurementValidator.WEIGHT_RANGE },
        activityType = ActivityType.fromName(activityType),
        activityMinutes = activityMinutes.coerceIn(0, 600),
        alcohol = alcohol,
        cigarettes = cigarettes.coerceIn(0, 100)
    )
}
