package ru.pressurediary.data.settings

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import ru.pressurediary.domain.model.ThemeMode
import ru.pressurediary.domain.model.ThemePalette
import java.io.IOException
import java.util.Locale
import javax.inject.Inject
import javax.inject.Singleton

private val Context.settingsDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "pressure_diary_settings"
)

data class ReminderTime(val hour: Int, val minute: Int) {
    val formatted: String
        get() = String.format(Locale.getDefault(), "%02d:%02d", hour, minute)
}

data class AppSettings(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val themePalette: ThemePalette = ThemePalette.MINIMAL,
    val customAccent: Int = 0xFFE62BBF.toInt(),
    val reminderEnabled: Boolean = false,
    val reminderTimes: List<ReminderTime> = listOf(ReminderTime(8, 0)),
    val onboardingCompleted: Boolean = false
) {
    val canAddReminder: Boolean
        get() = reminderTimes.size < MAX_REMINDERS

    companion object {
        const val MAX_REMINDERS = 5
    }
}

@Singleton
class SettingsRepository @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private object Keys {
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val THEME_PALETTE = stringPreferencesKey("theme_palette")
        val CUSTOM_ACCENT = intPreferencesKey("custom_accent")
        val REMINDER_ENABLED = booleanPreferencesKey("reminder_enabled")
        val REMINDER_HOUR = intPreferencesKey("reminder_hour")
        val REMINDER_MINUTE = intPreferencesKey("reminder_minute")
        val REMINDER_TIMES = stringPreferencesKey("reminder_times")
        val ONBOARDING_COMPLETED = booleanPreferencesKey("onboarding_completed")
    }

    val settings: Flow<AppSettings> = context.settingsDataStore.data
        .catch { throwable ->
            if (throwable is IOException) emit(emptyPreferences()) else throw throwable
        }
        .map { preferences ->
            val theme = preferences[Keys.THEME_MODE]
                ?.let { name -> ThemeMode.entries.firstOrNull { it.name == name } }
                ?: ThemeMode.SYSTEM

            val storedTimes = parseTimes(preferences[Keys.REMINDER_TIMES])
            val times = storedTimes.ifEmpty {
                listOf(
                    ReminderTime(
                        hour = (preferences[Keys.REMINDER_HOUR] ?: 8).coerceIn(0, 23),
                        minute = (preferences[Keys.REMINDER_MINUTE] ?: 0).coerceIn(0, 59)
                    )
                )
            }

            AppSettings(
                themeMode = theme,
                themePalette = preferences[Keys.THEME_PALETTE]
                    ?.let { name -> ThemePalette.entries.firstOrNull { it.name == name } }
                    ?: ThemePalette.MINIMAL,
                customAccent = preferences[Keys.CUSTOM_ACCENT] ?: 0xFFE62BBF.toInt(),
                reminderEnabled = preferences[Keys.REMINDER_ENABLED] ?: false,
                reminderTimes = times,
                onboardingCompleted = preferences[Keys.ONBOARDING_COMPLETED] ?: false
            )
        }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.settingsDataStore.edit { it[Keys.THEME_MODE] = mode.name }
    }

    suspend fun setThemePalette(palette: ThemePalette) {
        context.settingsDataStore.edit { it[Keys.THEME_PALETTE] = palette.name }
    }

    suspend fun setCustomAccent(color: Int) {
        context.settingsDataStore.edit { it[Keys.CUSTOM_ACCENT] = color }
    }

    suspend fun setReminderEnabled(enabled: Boolean) {
        context.settingsDataStore.edit { it[Keys.REMINDER_ENABLED] = enabled }
    }

    suspend fun setReminderTimes(times: List<ReminderTime>) {
        val normalized = times
            .map { ReminderTime(it.hour.coerceIn(0, 23), it.minute.coerceIn(0, 59)) }
            .distinct()
            .sortedBy { it.hour * 60 + it.minute }
            .take(AppSettings.MAX_REMINDERS)
            .ifEmpty { listOf(ReminderTime(8, 0)) }

        context.settingsDataStore.edit {
            it[Keys.REMINDER_TIMES] = normalizeTimes(normalized)
        }
    }

    suspend fun completeOnboarding() {
        context.settingsDataStore.edit { it[Keys.ONBOARDING_COMPLETED] = true }
    }

    private fun parseTimes(raw: String?): List<ReminderTime> {
        if (raw.isNullOrBlank()) return emptyList()
        return raw.split(';')
            .mapNotNull { part ->
                val pieces = part.split(':')
                val hour = pieces.getOrNull(0)?.trim()?.toIntOrNull()
                val minute = pieces.getOrNull(1)?.trim()?.toIntOrNull()
                if (hour == null || minute == null) {
                    null
                } else {
                    ReminderTime(hour.coerceIn(0, 23), minute.coerceIn(0, 59))
                }
            }
            .distinct()
            .take(AppSettings.MAX_REMINDERS)
    }

    private fun normalizeTimes(times: List<ReminderTime>): String =
        times.joinToString(";") { "${it.hour}:${it.minute}" }
}
