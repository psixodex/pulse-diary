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
         * Классификация для цветовой индикации. Повышенные значения имеют
         * приоритет над низкими: например, 160/50 — высокое, а не низкое.
         */
        fun of(systolic: Int, diastolic: Int): PressureCategory = when {
            systolic >= 140 || diastolic >= 90 -> HIGH
            systolic >= 130 || diastolic >= 85 -> ELEVATED
            systolic < 90 || diastolic < 60 -> LOW
            else -> NORMAL
        }
    }
}

enum class ThemeMode(val label: String) {
    SYSTEM("Системная"),
    LIGHT("Светлая"),
    DARK("Тёмная")
}

enum class ThemePalette(val label: String) {
    MINIMAL("Минимализм"),
    GRAPHITE("Графит"),
    PINK("Розовая"),
    CUSTOM("Своя")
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
