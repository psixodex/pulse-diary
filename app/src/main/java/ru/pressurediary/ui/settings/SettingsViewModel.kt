package ru.pressurediary.ui.settings

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import ru.pressurediary.data.backup.BackupManager
import ru.pressurediary.data.export.CsvExporter
import ru.pressurediary.data.settings.AppSettings
import ru.pressurediary.data.settings.ReminderTime
import ru.pressurediary.data.settings.SettingsRepository
import ru.pressurediary.domain.model.ThemeMode
import ru.pressurediary.domain.model.ThemePalette
import ru.pressurediary.work.ReminderScheduler
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val settingsRepository: SettingsRepository,
    private val scheduler: ReminderScheduler,
    private val csvExporter: CsvExporter,
    private val backupManager: BackupManager
) : ViewModel() {

    val settings: StateFlow<AppSettings> = settingsRepository.settings
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = AppSettings()
        )

    private val _message = MutableStateFlow<String?>(null)
    val message: StateFlow<String?> = _message.asStateFlow()

    private val _busy = MutableStateFlow(false)
    val busy: StateFlow<Boolean> = _busy.asStateFlow()

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch {
            settingsRepository.setThemeMode(mode)
        }
    }

    fun setThemePalette(palette: ThemePalette) {
        viewModelScope.launch {
            settingsRepository.setThemePalette(palette)
        }
    }

    fun setCustomAccent(color: Int) {
        viewModelScope.launch {
            settingsRepository.setCustomAccent(color)
        }
    }

    fun setReminderEnabled(enabled: Boolean) {
        viewModelScope.launch {
            settingsRepository.setReminderEnabled(enabled)
            val current = settingsRepository.settings.first()
            if (enabled) {
                scheduler.schedule(current.reminderTimes)
                _message.value = "Напоминания включены"
            } else {
                scheduler.cancel()
                _message.value = "Напоминания выключены"
            }
        }
    }

    fun setReminderTime(index: Int, hour: Int, minute: Int) {
        viewModelScope.launch {
            val current = settingsRepository.settings.first()
            val times = current.reminderTimes.toMutableList()
            if (index !in times.indices) return@launch

            times[index] = ReminderTime(hour, minute)
            settingsRepository.setReminderTimes(times)

            val updated = settingsRepository.settings.first()
            if (updated.reminderEnabled) {
                scheduler.schedule(updated.reminderTimes)
            }
        }
    }

    fun addReminderTime(hour: Int, minute: Int) {
        viewModelScope.launch {
            val current = settingsRepository.settings.first()
            if (current.reminderTimes.size >= AppSettings.MAX_REMINDERS) {
                _message.value = "Можно добавить не более ${AppSettings.MAX_REMINDERS} напоминаний"
                return@launch
            }

            settingsRepository.setReminderTimes(
                current.reminderTimes + ReminderTime(hour, minute)
            )
            val updated = settingsRepository.settings.first()
            if (updated.reminderEnabled) {
                scheduler.schedule(updated.reminderTimes)
            }
            _message.value = "Напоминание добавлено"
        }
    }

    fun removeReminderTime(index: Int) {
        viewModelScope.launch {
            val current = settingsRepository.settings.first()
            if (current.reminderTimes.size <= 1 || index !in current.reminderTimes.indices) {
                return@launch
            }

            val times = current.reminderTimes.toMutableList().apply { removeAt(index) }
            settingsRepository.setReminderTimes(times)

            val updated = settingsRepository.settings.first()
            if (updated.reminderEnabled) {
                scheduler.schedule(updated.reminderTimes)
            }
        }
    }

    fun exportCsv(uri: Uri) {
        viewModelScope.launch {
            _busy.value = true
            csvExporter.export(uri)
                .onSuccess { count ->
                    _message.value = "Экспортировано записей: $count"
                }
                .onFailure { error ->
                    _message.value =
                        "Ошибка экспорта: ${error.message ?: "неизвестная ошибка"}"
                }
            _busy.value = false
        }
    }

    fun createBackup(uri: Uri) {
        viewModelScope.launch {
            _busy.value = true
            backupManager.export(uri)
                .onSuccess { count ->
                    _message.value = "Резервная копия сохранена. Записей: $count"
                }
                .onFailure { error ->
                    _message.value =
                        "Ошибка резервного копирования: ${error.message ?: "неизвестная ошибка"}"
                }
            _busy.value = false
        }
    }

    fun restoreBackup(uri: Uri) {
        viewModelScope.launch {
            _busy.value = true
            backupManager.restore(uri)
                .onSuccess { count ->
                    _message.value = "Восстановлено записей: $count"
                }
                .onFailure { error ->
                    _message.value =
                        "Ошибка восстановления: ${error.message ?: "неизвестная ошибка"}"
                }
            _busy.value = false
        }
    }

    fun showMessage(text: String) {
        _message.value = text
    }

    fun clearMessage() {
        _message.value = null
    }
}
