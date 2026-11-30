package ru.pressurediary.domain.model

enum class Arm(val label: String) {
    LEFT("Левая"),
    RIGHT("Правая");

    companion object {
        fun fromName(value: String?): Arm =
            entries.firstOrNull { it.name == value } ?: LEFT
    }
}

enum class BodyPosition(val label: String) {
    SITTING("Сидя"),
    STANDING("Стоя"),
    LYING("Лёжа");

    companion object {
        fun fromName(value: String?): BodyPosition =
            entries.firstOrNull { it.name == value } ?: SITTING
    }
}

enum class PressureCategory(val label: String) {
    LOW("Низкое"),
    NORMAL("Нормальное"),
    ELEVATED("Повышенное"),
    HIGH("Высокое");

    companion object {
        /**
         * Упрощённая бытовая классификация для цветовой индикации:
         * низкое — ниже 90/60, нормальное — ниже 130/85,
         * повышенное — ниже 140/90, высокое — 140/90 и выше.
         */
        fun of(systolic: Int, diastolic: Int): PressureCategory = when {
            systolic < 90 || diastolic < 60 -> LOW
            systolic < 130 && diastolic < 85 -> NORMAL
            systolic < 140 && diastolic < 90 -> ELEVATED
            else -> HIGH
        }
    }
}

enum class ThemeMode(val label: String) {
    SYSTEM("Системная"),
    LIGHT("Светлая"),
    DARK("Тёмная")
}

/** Обстоятельства измерения. */
enum class MeasurementCondition(val label: String) {
    AFTER_SLEEP("После сна"),
    AFTER_MEAL("После еды"),
    AFTER_COFFEE("После кофе"),
    AFTER_EXERCISE("После нагрузки");

    companion object {
        fun fromName(value: String?): MeasurementCondition? =
            entries.firstOrNull { it.name == value }
    }
}

/** Качество сна прошедшей ночи. */
enum class SleepQuality(val label: String) {
    NOT_SET("Не указано"),
    POOR("Плохое"),
    FAIR("Среднее"),
    GOOD("Хорошее"),
    EXCELLENT("Отличное");

    companion object {
        fun fromName(value: String?): SleepQuality =
            entries.firstOrNull { it.name == value } ?: NOT_SET
    }
}

/** Вид физической активности. */
enum class ActivityType(val label: String) {
    NONE("Нет"),
    WALK("Ходьба"),
    RUN("Бег"),
    BIKE("Велосипед"),
    STRENGTH("Силовая"),
    OTHER("Другое");

    companion object {
        fun fromName(value: String?): ActivityType =
            entries.firstOrNull { it.name == value } ?: NONE
    }
}
