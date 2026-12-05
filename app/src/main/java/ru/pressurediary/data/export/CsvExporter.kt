package ru.pressurediary.data.export

import android.content.Context
import android.net.Uri
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import ru.pressurediary.domain.model.ActivityType
import ru.pressurediary.domain.model.SleepQuality
import ru.pressurediary.domain.repository.MeasurementRepository
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CsvExporter @Inject constructor(
    @ApplicationContext private val context: Context,
    private val repository: MeasurementRepository
) {
    private val dateTimeFormatter =
        DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm", Locale("ru"))

    private val weightFormatter =
        java.text.DecimalFormat("#0.0", java.text.DecimalFormatSymbols(Locale("ru")))

    suspend fun export(uri: Uri): Result<Int> = withContext(Dispatchers.IO) {
        runCatching {
            val measurements = repository.getAllOnce()
            val zone = ZoneId.systemDefault()
            val builder = StringBuilder()

            // BOM, чтобы Excel корректно определил UTF-8
            builder.append('\uFEFF')
            builder.append(
                "Дата и время;Систолическое;Диастолическое;Пульс;Рука;" +
                    "Положение;Симптомы;Препарат;Дозировка;Заметка;" +
                    "Условия;Стресс;Качество сна;Сон, ч;Вес, кг;Активность;Минуты активности;" +
                    "Алкоголь;Сигареты\n"
            )

            measurements.sortedBy { it.timestamp }.forEach { measurement ->
                builder.append(
                    listOf(
                        dateTimeFormatter.format(measurement.timestamp.atZone(zone)),
                        measurement.systolic.toString(),
                        measurement.diastolic.toString(),
                        measurement.pulse.toString(),
                        measurement.arm.label,
                        measurement.position.label,
                        measurement.symptoms.joinToString(", "),
                        measurement.medicationName,
                        measurement.medicationDose,
                        measurement.note,
                        measurement.conditions.joinToString(", ") { it.label },
                        measurement.stressLevel.takeIf { it > 0 }?.toString().orEmpty(),
                        measurement.sleepQuality
                            .takeIf { it != SleepQuality.NOT_SET }?.label.orEmpty(),
                        measurement.sleepHours?.let { weightFormatter.format(it) }.orEmpty(),
                        measurement.weightKg?.let { weightFormatter.format(it) }.orEmpty(),
                        measurement.activityType
                            .takeIf { it != ActivityType.NONE }?.label.orEmpty(),
                        measurement.activityMinutes
                            .takeIf { it > 0 }?.toString().orEmpty(),
                        if (measurement.alcohol) "Да" else "Нет",
                        measurement.cigarettes.toString()
                    ).joinToString(";") { escape(it) }
                )
                builder.append('\n')
            }

            val stream = context.contentResolver.openOutputStream(uri)
                ?: error("Не удалось открыть файл для записи")
            stream.use { it.write(builder.toString().toByteArray(Charsets.UTF_8)) }
            measurements.size
        }
    }

    private fun escape(value: String): String = value
        .replace('\n', ' ')
        .replace('\r', ' ')
        .replace(';', ',')
        .trim()
}
