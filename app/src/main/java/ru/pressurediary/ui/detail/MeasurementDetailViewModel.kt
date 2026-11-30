package ru.pressurediary.ui.detail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import ru.pressurediary.domain.model.Measurement
import ru.pressurediary.domain.repository.MeasurementRepository
import ru.pressurediary.domain.usecase.DeleteMeasurementUseCase
import javax.inject.Inject

data class DetailUiState(
    val isLoading: Boolean = true,
    val measurement: Measurement? = null,
    val error: String? = null
)

@HiltViewModel
class MeasurementDetailViewModel @Inject constructor(
    repository: MeasurementRepository,
    private val deleteMeasurement: DeleteMeasurementUseCase,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val measurementId: Long = savedStateHandle.get<Long>("measurementId") ?: -1L

    private val _deleted = MutableStateFlow(false)
    val deleted: StateFlow<Boolean> = _deleted.asStateFlow()

    private val _deleteError = MutableStateFlow<String?>(null)
    val deleteError: StateFlow<String?> = _deleteError.asStateFlow()

    val uiState: StateFlow<DetailUiState> = repository.observeById(measurementId)
        .map { measurement ->
            DetailUiState(
                isLoading = false,
                measurement = measurement,
                error = if (measurement == null) "Запись не найдена" else null
            )
        }
        .catch {
            emit(
                DetailUiState(
                    isLoading = false,
                    error = "Не удалось загрузить запись"
                )
            )
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = DetailUiState()
        )

    fun delete() {
        viewModelScope.launch {
            deleteMeasurement(measurementId)
                .onSuccess { _deleted.value = true }
                .onFailure { error ->
                    _deleteError.value =
                        "Не удалось удалить запись: ${error.message ?: "ошибка базы данных"}"
                }
        }
    }

    fun clearDeleteError() {
        _deleteError.value = null
    }
}
