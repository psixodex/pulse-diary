package ru.pressurediary.domain.validation

/**
 * Общие правила проверки показателей. Используются и в форме, и при импорте
 * резервной копии, чтобы невалидные данные не попадали в базу.
 */
object MeasurementValidator {

    val SYSTOLIC_RANGE = 60..260
    val DIASTOLIC_RANGE = 30..200
    val PULSE_RANGE = 30..220
    val WEIGHT_RANGE = 20.0..300.0
    val SLEEP_HOURS_RANGE = 0.0..24.0
    val ACTIVITY_MINUTES_RANGE = 0..600
    val CIGARETTES_RANGE = 0..100

    fun validateSystolic(value: Int?): String? = when {
        value == null -> "Введите систолическое давление"
        value !in SYSTOLIC_RANGE -> "Допустимо от ${SYSTOLIC_RANGE.first} до ${SYSTOLIC_RANGE.last}"
        else -> null
    }

    fun validateDiastolic(value: Int?): String? = when {
        value == null -> "Введите диастолическое давление"
        value !in DIASTOLIC_RANGE -> "Допустимо от ${DIASTOLIC_RANGE.first} до ${DIASTOLIC_RANGE.last}"
        else -> null
    }

    fun validatePulse(value: Int?): String? = when {
        value == null -> "Введите пульс"
        value !in PULSE_RANGE -> "Допустимо от ${PULSE_RANGE.first} до ${PULSE_RANGE.last}"
        else -> null
    }

    fun validatePair(systolic: Int?, diastolic: Int?): String? {
        if (systolic == null || diastolic == null) return null
        return if (systolic <= diastolic) {
            "Систолическое должно быть больше диастолического"
        } else {
            null
        }
    }

    fun validateWeight(value: Double?): String? = when {
        value == null -> null
        value !in WEIGHT_RANGE -> "Допустимо от 20 до 300 кг"
        else -> null
    }

    fun validateSleepHours(value: Double?): String? = when {
        value == null -> null
        value !in SLEEP_HOURS_RANGE -> "Допустимо от 0 до 24 часов"
        else -> null
    }

    fun validateActivityMinutes(value: Int?): String? = when {
        value == null -> null
        value !in ACTIVITY_MINUTES_RANGE ->
            "Допустимо от ${ACTIVITY_MINUTES_RANGE.first} до ${ACTIVITY_MINUTES_RANGE.last} минут"
        else -> null
    }

    fun validateCigarettes(value: Int?): String? = when {
        value == null -> null
        value !in CIGARETTES_RANGE ->
            "Допустимо от ${CIGARETTES_RANGE.first} до ${CIGARETTES_RANGE.last}"
        else -> null
    }

    fun isValid(systolic: Int, diastolic: Int, pulse: Int): Boolean =
        systolic in SYSTOLIC_RANGE &&
            diastolic in DIASTOLIC_RANGE &&
            pulse in PULSE_RANGE &&
            systolic > diastolic
}
