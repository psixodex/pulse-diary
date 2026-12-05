package ru.pressurediary.domain.model

/**
 * Короткие рекомендации по сну с привязкой к уровню давления.
 */
object SleepAdvisor {

    fun advice(hours: Double?, category: PressureCategory): String? {
        if (hours == null) return null

        val base = when {
            hours < 5.0 ->
                "Очень короткий сон — меньше 5 часов. Недосып повышает давление " +
                    "и нагрузку на сердце. Постарайтесь спать 7–8 часов."
            hours < 7.0 ->
                "Сон короче рекомендуемых 7–8 часов. Попробуйте ложиться раньше " +
                    "и убирать экраны за час до сна."
            hours <= 9.0 ->
                "Продолжительность сна в норме (7–9 часов) — хорошая поддержка " +
                    "для давления."
            else ->
                "Сон дольше 9 часов. Если это повторяется регулярно, " +
                    "стоит обсудить с врачом."
        }

        return if (hours < 7.0 &&
            (category == PressureCategory.HIGH || category == PressureCategory.ELEVATED)
        ) {
            "$base При повышенном давлении полноценный сон особенно важен."
        } else {
            base
        }
    }
}
