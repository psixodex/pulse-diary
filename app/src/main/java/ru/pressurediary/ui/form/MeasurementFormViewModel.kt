package ru.pressurediary.ui.form

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import ru.pressurediary.domain.model.ActivityType
import ru.pressurediary.domain.model.Arm
import ru.pressurediary.domain.model.BodyPosition
import ru.pressurediary.domain.model.Measurement
import ru.pressurediary.domain.model.MeasurementCondition
import ru.pressurediary.domain.model.SleepQuality
import ru.pressurediary.domain.repository.MeasurementRepository
import ru.pressurediary.domain.usecase.DeleteMeasurementUseCase
import ru.pressurediary.domain.usecase.SaveMeasurementUseCase
import ru.pressurediary.domain.validation.MeasurementValidator
import java.time.Instant
import java.util.Locale
import javax.inject.Inject

data class FormErrors(
    val systolic: String? = null,
    val diastolic: String? = null,
    val pulse: String? = null,
    val weight: String? = null,
    val sleepHours: String? = null,
    val activityMinutes: String? = null,
    val cigarettes: String? = null
)

data class MeasurementFormUiState(
    val measurementId: Long = 0L,
    val systolic: String = "",
    val diastolic: String = "",
    val pulse: String = "",
    val dateTimeMillis: Long = System.currentTimeMillis(),
    val arm: Arm = Arm.LEFT,
    val position: BodyPosition = BodyPosition.SITTING,
    val selectedSymptoms: Set<String> = emptySet(),
    val note: String = "",
    val medicationName: String = "",
    val medicationDose: String = "",
    val conditions: Set<MeasurementCondition> = emptySet(),
    val stressLevel: Int = 0,
    val sleepQuality: SleepQuality = SleepQuality.NOT_SET,
    val sleepHours: String = "",
    val weight: String = "",
    val activityType: ActivityType = ActivityType.NONE,
    val activityMinutes: String = "",
    val alcohol: Boolean = false,
    val cigarettes: String = "",
    val errors: FormErrors = FormErrors(),
    val isLoading: Boolean = false,
    val isSaving: Boolean = false,
    val isSaved: Boolean = false,
    val isDeleted: Boolean = false,
    val message: String? = null
) {
    val isEditing: Boolean
        get() = measurementId > 0L

    val canSave: Boolean
        get() {
            val s = systolic.toIntOrNull() ?: return false
            val d = diastolic.toIntOrNull() ?: return false
            val p = pulse.toIntOrNull() ?: return false
            return MeasurementValidator.isValid(s, d, p)
        }
}

@HiltViewModel
class MeasurementFormViewModel @Inject constructor(
    private val repository: MeasurementRepository,
    private val saveMeasurement: SaveMeasurementUseCase,
    private val deleteMeasurement: DeleteMeasurementUseCase,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val incomingId: Long = savedStateHandle.get<Long>("measurementId") ?: -1L

    private val _uiState = MutableStateFlow(
        MeasurementFormUiState(
            measurementId = if (incomingId > 0L) incomingId else 0L,
            isLoading = incomingId > 0L
        )
    )
    val uiState: StateFlow<MeasurementFormUiState> = _uiState.asStateFlow()

    init {
        if (incomingId > 0L) {
            loadMeasurement(incomingId)
        }
    }

    private fun loadMeasurement(id: Long) {
        viewModelScope.launch {
            val measurement = repository.getById(id)
            if (measurement == null) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        message = "Запись не найдена. Возможно, она была удалена."
                    )
                }
            } else {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        systolic = measurement.systolic.toString(),
                        diastolic = measurement.diastolic.toString(),
                        pulse = measurement.pulse.toString(),
                        dateTimeMillis = measurement.timestamp.toEpochMilli(),
                        arm = measurement.arm,
                        position = measurement.position,
                        selectedSymptoms = measurement.symptoms.toSet(),
                        note = measurement.note,
                        medicationName = measurement.medicationName,
                        medicationDose = measurement.medicationDose,
                        conditions = measurement.conditions.toSet(),
                        stressLevel = measurement.stressLevel,
                        sleepQuality = measurement.sleepQuality,
                        sleepHours = measurement.sleepHours?.let(::formatWeight).orEmpty(),
                        weight = measurement.weightKg?.let(::formatWeight).orEmpty(),
                        activityType = measurement.activityType,
                        activityMinutes = measurement.activityMinutes
                            .takeIf { it > 0 }?.toString().orEmpty(),
                        alcohol = measurement.alcohol,
                        cigarettes = measurement.cigarettes
                            .takeIf { it > 0 }?.toString().orEmpty()
                    )
                }
            }
        }
    }

    fun onSystolicChange(value: String) {
        _uiState.update {
            it.copy(
                systolic = value.filter(Char::isDigit).take(3),
                errors = it.errors.copy(systolic = null, diastolic = null)
            )
        }
    }

    fun onDiastolicChange(value: String) {
        _uiState.update {
            it.copy(
                diastolic = value.filter(Char::isDigit).take(3),
                errors = it.errors.copy(diastolic = null, systolic = null)
            )
        }
    }

    fun onPulseChange(value: String) {
        _uiState.update {
            it.copy(
                pulse = value.filter(Char::isDigit).take(3),
                errors = it.errors.copy(pulse = null)
            )
        }
    }

    fun onDateTimeChange(millis: Long) {
        _uiState.update { it.copy(dateTimeMillis = millis) }
    }

    fun onArmChange(arm: Arm) {
        _uiState.update { it.copy(arm = arm) }
    }

    fun onPositionChange(position: BodyPosition) {
        _uiState.update { it.copy(position = position) }
    }

    fun toggleSymptom(symptom: String) {
        _uiState.update { state ->
            val updated = state.selectedSymptoms.toMutableSet()
            if (symptom == NO_SYMPTOMS) {
                return@update state.copy(selectedSymptoms = setOf(NO_SYMPTOMS))
            }
            updated.remove(NO_SYMPTOMS)
            if (!updated.add(symptom)) updated.remove(symptom)
            state.copy(selectedSymptoms = updated)
        }
    }

    fun toggleCondition(condition: MeasurementCondition) {
        _uiState.update { state ->
            val updated = state.conditions.toMutableSet()
            if (!updated.add(condition)) updated.remove(condition)
            state.copy(conditions = updated)
        }
    }

    fun onStressChange(level: Int) {
        _uiState.update { it.copy(stressLevel = level.coerceIn(0, 10)) }
    }

    fun onSleepQualityChange(quality: SleepQuality) {
        _uiState.update {
            it.copy(
                sleepQuality = if (it.sleepQuality == quality) SleepQuality.NOT_SET else quality
            )
        }
    }

    fun onSleepHoursChange(value: String) {
        val filtered = StringBuilder()
        var separatorUsed = false
        for (char in value) {
            when {
                char.isDigit() -> filtered.append(char)
                (char == ',' || char == '.') && !separatorUsed -> {
                    filtered.append(char)
                    separatorUsed = true
                }
            }
            if (filtered.length >= 4) break
        }
        _uiState.update {
            it.copy(
                sleepHours = filtered.toString(),
                errors = it.errors.copy(sleepHours = null)
            )
        }
    }

    fun clearSymptoms() {
        _uiState.update { it.copy(selectedSymptoms = emptySet()) }
    }

    fun onWeightChange(value: String) {
        val filtered = StringBuilder()
        var separatorUsed = false
        for (char in value) {
            when {
                char.isDigit() -> filtered.append(char)
                (char == ',' || char == '.') && !separatorUsed -> {
                    filtered.append(char)
                    separatorUsed = true
                }
            }
            if (filtered.length >= 6) break
        }
        _uiState.update {
            it.copy(
                weight = filtered.toString(),
                errors = it.errors.copy(weight = null)
            )
        }
    }

    fun onActivityTypeChange(type: ActivityType) {
        _uiState.update { it.copy(activityType = type) }
    }

    fun onActivityMinutesChange(value: String) {
        _uiState.update {
            it.copy(
                activityMinutes = value.filter(Char::isDigit).take(3),
                errors = it.errors.copy(activityMinutes = null)
            )
        }
    }

    fun onAlcoholChange(value: Boolean) {
        _uiState.update { it.copy(alcohol = value) }
    }

    fun onCigarettesChange(value: String) {
        _uiState.update {
            it.copy(
                cigarettes = value.filter(Char::isDigit).take(3),
                errors = it.errors.copy(cigarettes = null)
            )
        }
    }

    fun onNoteChange(value: String) {
        _uiState.update { it.copy(note = value) }
    }

    fun onMedicationNameChange(value: String) {
        _uiState.update { it.copy(medicationName = value) }
    }

    fun onMedicationDoseChange(value: String) {
        _uiState.update { it.copy(medicationDose = value) }
    }

    fun clearMessage() {
        _uiState.update { it.copy(message = null) }
    }

    fun save() {
        val state = _uiState.value
        val systolic = state.systolic.toIntOrNull()
        val diastolic = state.diastolic.toIntOrNull()
        val pulse = state.pulse.toIntOrNull()

        val sleepHoursText = state.sleepHours.trim()
        val sleepHoursValue = sleepHoursText.replace(',', '.').toDoubleOrNull()
        val sleepHoursError = when {
            sleepHoursText.isEmpty() -> null
            sleepHoursValue == null -> "Введите число, например 7,5"
            else -> MeasurementValidator.validateSleepHours(sleepHoursValue)
        }

        val weightText = state.weight.trim()
        val weightValue = weightText.replace(',', '.').toDoubleOrNull()
        val weightError = when {
            weightText.isEmpty() -> null
            weightValue == null -> "Введите число, например 78,5"
            else -> MeasurementValidator.validateWeight(weightValue)
        }

        val activityMinutesValue = state.activityMinutes.toIntOrNull()
        val activityError = when {
            state.activityMinutes.isBlank() -> null
            activityMinutesValue == null -> "Введите целое число минут"
            else -> MeasurementValidator.validateActivityMinutes(activityMinutesValue)
        }

        val cigarettesValue = state.cigarettes.toIntOrNull()
        val cigarettesError = when {
            state.cigarettes.isBlank() -> null
            cigarettesValue == null -> "Введите целое число"
            else -> MeasurementValidator.validateCigarettes(cigarettesValue)
        }

        val errors = FormErrors(
            systolic = MeasurementValidator.validateSystolic(systolic),
            diastolic = MeasurementValidator.validateDiastolic(diastolic)
                ?: MeasurementValidator.validatePair(systolic, diastolic),
            pulse = MeasurementValidator.validatePulse(pulse),
            sleepHours = sleepHoursError,
            weight = weightError,
            activityMinutes = activityError,
            cigarettes = cigarettesError
        )

        if (errors.systolic != null || errors.diastolic != null || errors.pulse != null ||
            errors.weight != null || errors.sleepHours != null ||
            errors.activityMinutes != null || errors.cigarettes != null
        ) {
            _uiState.update { it.copy(errors = errors) }
            return
        }

        val measurement = Measurement(
            id = state.measurementId,
            systolic = systolic ?: return,
            diastolic = diastolic ?: return,
            pulse = pulse ?: return,
            timestamp = Instant.ofEpochMilli(state.dateTimeMillis),
            arm = state.arm,
            position = state.position,
            symptoms = state.selectedSymptoms.toList(),
            note = state.note.trim(),
            medicationName = state.medicationName.trim(),
            medicationDose = state.medicationDose.trim(),
            conditions = state.conditions.toList(),
            stressLevel = state.stressLevel,
            sleepQuality = state.sleepQuality,
            sleepHours = sleepHoursValue,
            weightKg = weightValue,
            activityType = state.activityType,
            activityMinutes = activityMinutesValue ?: 0,
            alcohol = state.alcohol,
            cigarettes = cigarettesValue ?: 0
        )

        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true) }
            saveMeasurement(measurement)
                .onSuccess {
                    _uiState.update { it.copy(isSaving = false, isSaved = true) }
                }
                .onFailure { error ->
                    _uiState.update {
                        it.copy(
                            isSaving = false,
                            message = "Не удалось сохранить запись: ${
                                error.message ?: "ошибка базы данных"
                            }"
                        )
                    }
                }
        }
    }

    fun delete() {
        val id = _uiState.value.measurementId
        if (id <= 0L) return
        viewModelScope.launch {
            deleteMeasurement(id)
                .onSuccess {
                    _uiState.update { it.copy(isDeleted = true) }
                }
                .onFailure { error ->
                    _uiState.update {
                        it.copy(
                            message = "Не удалось удалить запись: ${
                                error.message ?: "ошибка базы данных"
                            }"
                        )
                    }
                }
        }
    }

    private fun formatWeight(value: Double): String =
        if (value % 1.0 == 0.0) {
            value.toInt().toString()
        } else {
            String.format(Locale.US, "%.1f", value)
        }

    companion object {
        const val NO_SYMPTOMS = "Нет симптомов"

        val SYMPTOMS = listOf(
            "Головная боль",
            "Головокружение",
            "Шум в ушах",
            "Мушки перед глазами",
            "Тошнота",
            "Слабость",
            "Одышка",
            "Боль в груди",
            "Учащённое сердцебиение",
            "Онемение рук",
            "Отеки",
            "Тревога",
            "Нарушение зрения",
            "Нет симптомов"
        )
    }
}
