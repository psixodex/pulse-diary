package ru.pressurediary.ui.detail

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ru.pressurediary.domain.model.ActivityType
import ru.pressurediary.domain.model.Measurement
import ru.pressurediary.domain.model.SleepAdvisor
import ru.pressurediary.domain.model.SleepQuality
import ru.pressurediary.ui.components.EmptyState
import ru.pressurediary.ui.components.PressureBadge
import ru.pressurediary.ui.util.formatDateTime
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MeasurementDetailScreen(
    onBack: () -> Unit,
    onEdit: (Long) -> Unit,
    viewModel: MeasurementDetailViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val deleted by viewModel.deleted.collectAsStateWithLifecycle()
    val deleteError by viewModel.deleteError.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    var showDeleteDialog by remember { mutableStateOf(false) }

    LaunchedEffect(deleted) {
        if (deleted) onBack()
    }

    LaunchedEffect(deleteError) {
        val message = deleteError
        if (message != null) {
            snackbarHostState.showSnackbar(message)
            viewModel.clearDeleteError()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Измерение") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Назад"
                        )
                    }
                },
                actions = {
                    val measurement = state.measurement
                    if (measurement != null) {
                        IconButton(onClick = { onEdit(measurement.id) }) {
                            Icon(Icons.Outlined.Edit, contentDescription = "Изменить")
                        }
                        IconButton(onClick = { showDeleteDialog = true }) {
                            Icon(Icons.Outlined.Delete, contentDescription = "Удалить")
                        }
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        contentWindowInsets = WindowInsets(0, 0, 0, 0)
    ) { padding ->
        when {
            state.isLoading -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }

            state.measurement == null -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding),
                    contentAlignment = Alignment.Center
                ) {
                    EmptyState(
                        title = "Запись не найдена",
                        description = state.error ?: "Возможно, она была удалена."
                    )
                }
            }

            else -> {
                val measurement = state.measurement!!
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding)
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    PressureHeader(measurement = measurement)

                    DetailCard(title = "Параметры") {
                        DetailRow("Дата и время", measurement.timestamp.formatDateTime())
                        DetailRow("Рука", measurement.arm.label)
                        DetailRow("Положение тела", measurement.position.label)
                        DetailRow("Пульсовое давление", "${measurement.pulsePressure} мм рт. ст.")
                    }

                    if (measurement.hasAdditionalData) {
                        DetailCard(title = "Дополнительно") {
                            if (measurement.conditions.isNotEmpty()) {
                                DetailRow(
                                    "Условия",
                                    measurement.conditions.joinToString(", ") { it.label }
                                )
                            }
                            if (measurement.stressLevel > 0) {
                                DetailRow("Стресс", "${measurement.stressLevel} из 10")
                            }
                            if (measurement.sleepQuality != SleepQuality.NOT_SET) {
                                DetailRow("Качество сна", measurement.sleepQuality.label)
                            }
                            measurement.sleepHours?.let { hours ->
                                DetailRow(
                                    "Сон",
                                    String.format(Locale.getDefault(), "%.1f ч", hours)
                                )
                            }
                            measurement.weightKg?.let { weight ->
                                DetailRow(
                                    "Вес",
                                    String.format(Locale.getDefault(), "%.1f кг", weight)
                                )
                            }
                            if (measurement.activityType != ActivityType.NONE ||
                                measurement.activityMinutes > 0
                            ) {
                                val activity = when {
                                    measurement.activityType == ActivityType.NONE ->
                                        "${measurement.activityMinutes} мин"
                                    measurement.activityMinutes > 0 ->
                                        "${measurement.activityType.label}, ${measurement.activityMinutes} мин"
                                    else -> measurement.activityType.label
                                }
                                DetailRow("Активность", activity)
                            }
                            if (measurement.alcohol) {
                                DetailRow("Алкоголь", "Да")
                            }
                            if (measurement.cigarettes > 0) {
                                DetailRow("Сигареты", "${measurement.cigarettes} шт.")
                            }
                        }
                    }

                    SleepAdvisor.advice(
                        measurement.sleepHours,
                        measurement.category
                    )?.let { advice ->
                        DetailCard(title = "Рекомендация") {
                            Text(
                                text = advice,
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }

                    if (measurement.symptoms.isNotEmpty()) {
                        DetailCard(title = "Симптомы") {
                            DetailRow(null, measurement.symptoms.joinToString(", "))
                        }
                    }

                    if (measurement.hasMedication) {
                        DetailCard(title = "Лекарства") {
                            DetailRow("Препарат", measurement.medicationName.ifBlank { "—" })
                            DetailRow("Дозировка", measurement.medicationDose.ifBlank { "—" })
                        }
                    }

                    if (measurement.note.isNotBlank()) {
                        DetailCard(title = "Заметка") {
                            Text(
                                text = measurement.note,
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }

                    Button(
                        onClick = { onEdit(measurement.id) },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Edit,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text("Редактировать")
                    }

                    OutlinedButton(
                        onClick = { showDeleteDialog = true },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = MaterialTheme.colorScheme.error
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Delete,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text("Удалить")
                    }

                    Spacer(Modifier.height(16.dp))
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
private fun PressureHeader(measurement: Measurement) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
        )
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "${measurement.systolic}/${measurement.diastolic}",
                    style = MaterialTheme.typography.headlineLarge,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.width(10.dp))
                Text(
                    text = "мм рт. ст.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(Modifier.height(6.dp))
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Пульс ${measurement.pulse} уд/мин",
                    style = MaterialTheme.typography.bodyLarge
                )
                PressureBadge(category = measurement.category)
            }
        }
    }
}

@Composable
private fun DetailCard(
    title: String,
    content: @Composable () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium
            )
            content()
        }
    }
}

@Composable
private fun DetailRow(label: String?, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (label != null) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.width(140.dp)
            )
        }
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium
        )
    }
}
