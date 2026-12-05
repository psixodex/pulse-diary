package ru.pressurediary.domain.model

import java.time.Instant

/**
 * Доменная модель одного измерения артериального давления
 * вместе с сопутствующими факторами (условия, сон, стресс, вес и т. д.).
 */
data class Measurement(
    val id: Long = 0L,
    val systolic: Int,
    val diastolic: Int,
    val pulse: Int,
    val timestamp: Instant,
    val arm: Arm = Arm.LEFT,
    val position: BodyPosition = BodyPosition.SITTING,
    val symptoms: List<String> = emptyList(),
    val note: String = "",
    val medicationName: String = "",
    val medicationDose: String = "",
    val conditions: List<MeasurementCondition> = emptyList(),
    /** 0 — не указан, иначе 1..10. */
    val stressLevel: Int = 0,
    val sleepQuality: SleepQuality = SleepQuality.NOT_SET,
    /** Продолжительность сна за день в часах, например 7.5. */
    val sleepHours: Double? = null,
    val weightKg: Double? = null,
    val activityType: ActivityType = ActivityType.NONE,
    val activityMinutes: Int = 0,
    val alcohol: Boolean = false,
    val cigarettes: Int = 0
) {
    val category: PressureCategory
        get() = PressureCategory.of(systolic, diastolic)

    val pulsePressure: Int
        get() = systolic - diastolic

    val hasMedication: Boolean
        get() = medicationName.isNotBlank() || medicationDose.isNotBlank()

    val hasAdditionalData: Boolean
        get() = conditions.isNotEmpty() ||
            stressLevel > 0 ||
            sleepQuality != SleepQuality.NOT_SET ||
            sleepHours != null ||
            weightKg != null ||
            activityType != ActivityType.NONE ||
            activityMinutes > 0 ||
            alcohol ||
            cigarettes > 0
}
