package ru.pressurediary.ui.form

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.content.Context
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.AccessTime
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ru.pressurediary.domain.model.ActivityType
import ru.pressurediary.domain.model.Arm
import ru.pressurediary.domain.model.BodyPosition
import ru.pressurediary.domain.model.MeasurementCondition
import ru.pressurediary.domain.model.SleepQuality
import ru.pressurediary.ui.util.formatDate
import ru.pressurediary.ui.util.formatTime
import java.time.Instant
import java.util.Calendar
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun MeasurementFormScreen(
    onNavigateBack: () -> Unit,
    viewModel: MeasurementFormViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current
    var showDeleteDialog by remember { mutableStateOf(false) }

    LaunchedEffect(state.isSaved, state.isDeleted) {
        if (state.isSaved || state.isDeleted) {
            onNavigateBack()
        }
    }

    LaunchedEffect(state.message) {
        val message = state.message
        if (message != null) {
            snackbarHostState.showSnackbar(message)
            viewModel.clearMessage()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(if (state.isEditing) "Изменить измерение" else "Новое измерение")
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Назад"
                        )
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = {
            Surface(tonalElevation = 3.dp) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Button(
                        onClick = viewModel::save,
                        enabled = !state.isSaving,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp)
                    ) {
                        if (state.isSaving) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                color = MaterialTheme.colorScheme.onPrimary,
                                strokeWidth = 2.dp
                            )
                        } else {
                            Text(if (state.isEditing) "Сохранить изменения" else "Сохранить")
                        }
                    }
                    if (state.isEditing) {
                        TextButton(
                            onClick = { showDeleteDialog = true },
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.textButtonColors(
                                contentColor = MaterialTheme.colorScheme.error
                            )
                        ) {
                            Text("Удалить измерение")
                        }
                    }
                }
            }
        },
        contentWindowInsets = WindowInsets(0, 0, 0, 0)
    ) { padding ->
        if (state.isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Column(
                    modifier = Modifier
                        .widthIn(max = 640.dp)
                        .fillMaxHeight()
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(20.dp)
                ) {
                FormSection(title = "Показатели") {
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        OutlinedTextField(
                            value = state.systolic,
                            onValueChange = viewModel::onSystolicChange,
                            label = { Text("САД") },
                            isError = state.errors.systolic != null,
                            supportingText = {
                                Text(
                                    text = state.errors.systolic
                                        ?: "Систолическое, мм рт. ст.",
                                    color = if (state.errors.systolic != null) {
                                        MaterialTheme.colorScheme.error
                                    } else {
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                    }
                                )
                            },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = state.diastolic,
                            onValueChange = viewModel::onDiastolicChange,
                            label = { Text("ДАД") },
                            isError = state.errors.diastolic != null,
                            supportingText = {
                                Text(
                                    text = state.errors.diastolic
                                        ?: "Диастолическое, мм рт. ст.",
                                    color = if (state.errors.diastolic != null) {
                                        MaterialTheme.colorScheme.error
                                    } else {
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                    }
                                )
                            },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    OutlinedTextField(
                        value = state.pulse,
                        onValueChange = viewModel::onPulseChange,
                        label = { Text("Пульс") },
                        isError = state.errors.pulse != null,
                        supportingText = {
                            Text(
                                text = state.errors.pulse ?: "Ударов в минуту",
                                color = if (state.errors.pulse != null) {
                                    MaterialTheme.colorScheme.error
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                }
                            )
                        },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                FormSection(title = "Когда и как") {
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        OutlinedButton(
                            onClick = {
                                openDatePicker(context, state.dateTimeMillis, viewModel::onDateTimeChange)
                            },
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.CalendarMonth,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(Instant.ofEpochMilli(state.dateTimeMillis).formatDate())
                        }
                        OutlinedButton(
                            onClick = {
                                openTimePicker(context, state.dateTimeMillis, viewModel::onDateTimeChange)
                            },
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.AccessTime,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(Instant.ofEpochMilli(state.dateTimeMillis).formatTime())
                        }
                    }

                    Text(
                        text = "Рука",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Arm.entries.forEach { arm ->
                            FilterChip(
                                selected = state.arm == arm,
                                onClick = { viewModel.onArmChange(arm) },
                                label = { Text(arm.label) }
                            )
                        }
                    }

                    Text(
                        text = "Положение тела",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        BodyPosition.entries.forEach { position ->
                            FilterChip(
                                selected = state.position == position,
                                onClick = { viewModel.onPositionChange(position) },
                                label = { Text(position.label) }
                            )
                        }
                    }
                }

                FormSection(title = "Условия измерения") {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        MeasurementCondition.entries.forEach { condition ->
                            FilterChip(
                                selected = condition in state.conditions,
                                onClick = { viewModel.toggleCondition(condition) },
                                label = { Text(condition.label) }
                            )
                        }
                    }
                }

                FormSection(title = "Самочувствие") {
                    Column {
                        Text(
                            text = "Уровень стресса",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = if (state.stressLevel == 0) {
                                "Не указан"
                            } else {
                                "${state.stressLevel} из 10"
                            },
                            style = MaterialTheme.typography.bodyLarge
                        )
                        Slider(
                            value = state.stressLevel.toFloat(),
                            onValueChange = { viewModel.onStressChange(it.roundToInt()) },
                            valueRange = 0f..10f,
                            steps = 9
                        )
                    }

                    Text(
                        text = "Качество сна",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        SleepQuality.entries
                            .filter { it != SleepQuality.NOT_SET }
                            .forEach { quality ->
                                FilterChip(
                                    selected = state.sleepQuality == quality,
                                    onClick = { viewModel.onSleepQualityChange(quality) },
                                    label = { Text(quality.label) }
                                )
                            }
                    }
                }

                FormSection(title = "Вес и активность") {
                    OutlinedTextField(
                        value = state.weight,
                        onValueChange = viewModel::onWeightChange,
                        label = { Text("Вес, кг") },
                        isError = state.errors.weight != null,
                        supportingText = {
                            Text(
                                text = state.errors.weight ?: "Необязательно, например 78,5",
                                color = if (state.errors.weight != null) {
                                    MaterialTheme.colorScheme.error
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                }
                            )
                        },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Text(
                        text = "Физическая активность",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        ActivityType.entries.forEach { activity ->
                            FilterChip(
                                selected = state.activityType == activity,
                                onClick = { viewModel.onActivityTypeChange(activity) },
                                label = { Text(activity.label) }
                            )
                        }
                    }
                    OutlinedTextField(
                        value = state.activityMinutes,
                        onValueChange = viewModel::onActivityMinutesChange,
                        label = { Text("Длительность, мин") },
                        isError = state.errors.activityMinutes != null,
                        supportingText = {
                            Text(
                                text = state.errors.activityMinutes
                                    ?: "Сколько минут длилась активность",
                                color = if (state.errors.activityMinutes != null) {
                                    MaterialTheme.colorScheme.error
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                }
                            )
                        },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                FormSection(title = "Алкоголь и курение") {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Алкоголь",
                                style = MaterialTheme.typography.bodyLarge
                            )
                            Text(
                                text = "Употребление в этот день",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = state.alcohol,
                            onCheckedChange = viewModel::onAlcoholChange
                        )
                    }
                    OutlinedTextField(
                        value = state.cigarettes,
                        onValueChange = viewModel::onCigarettesChange,
                        label = { Text("Выкурено сигарет") },
                        isError = state.errors.cigarettes != null,
                        supportingText = {
                            Text(
                                text = state.errors.cigarettes ?: "0 — не курил(а)",
                                color = if (state.errors.cigarettes != null) {
                                    MaterialTheme.colorScheme.error
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                }
                            )
                        },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                FormSection(title = "Симптомы") {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        MeasurementFormViewModel.SYMPTOMS.forEach { symptom ->
                            FilterChip(
                                selected = symptom in state.selectedSymptoms,
                                onClick = { viewModel.toggleSymptom(symptom) },
                                label = { Text(symptom) }
                            )
                        }
                    }
                }

                FormSection(title = "Лекарства") {
                    OutlinedTextField(
                        value = state.medicationName,
                        onValueChange = viewModel::onMedicationNameChange,
                        label = { Text("Название препарата") },
                        placeholder = { Text("Например, Эналаприл") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = state.medicationDose,
                        onValueChange = viewModel::onMedicationDoseChange,
                        label = { Text("Дозировка") },
                        placeholder = { Text("Например, 5 мг") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                FormSection(title = "Заметка") {
                    OutlinedTextField(
                        value = state.note,
                        onValueChange = viewModel::onNoteChange,
                        label = { Text("Комментарий") },
                        placeholder = { Text("Самочувствие, обстоятельства измерения") },
                        minLines = 3,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                Spacer(Modifier.height(8.dp))
                }
            }
        }
    }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Удалить измерение?") },
            text = { Text("Запись будет удалена без возможности восстановления.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteDialog = false
                        viewModel.delete()
                    }
                ) {
                    Text("Удалить", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
                    Text("Отмена")
                }
            }
        )
    }
}

@Composable
private fun FormSection(
    title: String,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(text = title, style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(8.dp))
        Column(
            verticalArrangement = Arrangement.spacedBy(12.dp),
            content = content
        )
    }
}

private fun openDatePicker(context: Context, currentMillis: Long, onPicked: (Long) -> Unit) {
    val calendar = Calendar.getInstance().apply { timeInMillis = currentMillis }
    DatePickerDialog(
        context,
        { _, year, month, dayOfMonth ->
            calendar.set(Calendar.YEAR, year)
            calendar.set(Calendar.MONTH, month)
            calendar.set(Calendar.DAY_OF_MONTH, dayOfMonth)
            onPicked(calendar.timeInMillis)
        },
        calendar.get(Calendar.YEAR),
        calendar.get(Calendar.MONTH),
        calendar.get(Calendar.DAY_OF_MONTH)
    ).show()
}

private fun openTimePicker(context: Context, currentMillis: Long, onPicked: (Long) -> Unit) {
    val calendar = Calendar.getInstance().apply { timeInMillis = currentMillis }
    TimePickerDialog(
        context,
        { _, hourOfDay, minute ->
            calendar.set(Calendar.HOUR_OF_DAY, hourOfDay)
            calendar.set(Calendar.MINUTE, minute)
            calendar.set(Calendar.SECOND, 0)
            onPicked(calendar.timeInMillis)
        },
        calendar.get(Calendar.HOUR_OF_DAY),
        calendar.get(Calendar.MINUTE),
        true
    ).show()
}
