package ru.pressurediary.ui.home

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.Timeline
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ru.pressurediary.domain.model.Measurement
import ru.pressurediary.domain.model.PressureAverage
import ru.pressurediary.domain.model.SleepAdvisor
import ru.pressurediary.R
import ru.pressurediary.ui.components.EmptyState
import ru.pressurediary.ui.components.MeasurementListItem
import ru.pressurediary.ui.components.PressureBadge
import ru.pressurediary.ui.components.SectionHeader
import ru.pressurediary.ui.util.formatDateTime

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    onAddMeasurement: () -> Unit,
    onOpenMeasurement: (Long) -> Unit,
    onOpenHistory: () -> Unit,
    onOpenStats: () -> Unit,
    viewModel: HomeViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Дневник давления") },
                actions = {
                    IconButton(onClick = onOpenStats) {
                        Icon(
                            imageVector = Icons.Outlined.BarChart,
                            contentDescription = "Статистика"
                        )
                    }
                }
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onAddMeasurement,
                icon = { Icon(Icons.Outlined.Add, contentDescription = null) },
                text = { Text("Добавить измерение") }
            )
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
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentPadding = PaddingValues(
                    start = 16.dp,
                    end = 16.dp,
                    top = 8.dp,
                    bottom = 96.dp
                ),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (state.errorMessage != null) {
                    item {
                        Text(
                            text = state.errorMessage.orEmpty(),
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }

                if (state.totalCount == 0) {
                    item {
                        EmptyState(
                            imageRes = R.drawable.illustration_empty,
                            imageResDark = R.drawable.illustration_empty_dark,
                            title = "Добавьте первое измерение",
                            description = "Нажмите «Добавить измерение» — появятся средние значения и динамика."
                        )
                    }
                } else {
                    item {
                        LastMeasurementCard(measurement = state.lastMeasurement)
                    }

                    val advice = state.lastMeasurement?.let {
                        SleepAdvisor.advice(it.sleepHours, it.category)
                    }
                    if (advice != null) {
                        item {
                            Card(modifier = Modifier.fillMaxWidth()) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Text(
                                        text = "Совет",
                                        style = MaterialTheme.typography.titleMedium
                                    )
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        text = advice,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }

                    item {
                        AveragesCard(
                            day = state.averageDay,
                            week = state.averageWeek,
                            month = state.averageMonth
                        )
                    }

                    item {
                        SectionHeader(
                            title = "Сегодня",
                            actionLabel = "Вся история",
                            onAction = onOpenHistory
                        )
                    }

                    if (state.todayMeasurements.isEmpty()) {
                        item {
                            Text(
                                text = "Сегодня измерений ещё нет.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    } else {
                        items(state.todayMeasurements, key = { it.id }) { measurement ->
                            MeasurementListItem(
                                measurement = measurement,
                                onClick = { onOpenMeasurement(measurement.id) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LastMeasurementCard(measurement: Measurement?) {
    val gradient = Brush.linearGradient(
        colors = listOf(
            MaterialTheme.colorScheme.primary,
            MaterialTheme.colorScheme.tertiary
        )
    )
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .animateContentSize()
            .clip(RoundedCornerShape(28.dp))
            .background(gradient)
            .padding(20.dp)
    ) {
        Column {
            if (measurement == null) {
                Text(
                    text = "Пока нет измерений",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onPrimary
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "Добавьте первое измерение, чтобы видеть динамику.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onPrimary
                )
            } else {
                Text(
                    text = "Последнее измерение",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onPrimary
                )
                Spacer(Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.Bottom) {
                    Text(
                        text = "${measurement.systolic}/${measurement.diastolic}",
                        style = MaterialTheme.typography.headlineLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "мм рт. ст.",
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(bottom = 6.dp),
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                }
                Spacer(Modifier.height(2.dp))
                Text(
                    text = "Пульс ${measurement.pulse} уд/мин · ${measurement.timestamp.formatDateTime()}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onPrimary
                )
                Spacer(Modifier.height(10.dp))
                PressureBadge(category = measurement.category)
            }
        }
    }
}

@Composable
private fun AveragesCard(
    day: PressureAverage?,
    week: PressureAverage?,
    month: PressureAverage?
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Среднее давление",
                style = MaterialTheme.typography.titleMedium
            )
            Spacer(Modifier.height(12.dp))
            Row(modifier = Modifier.fillMaxWidth()) {
                AverageColumn(
                    label = "День",
                    average = day,
                    modifier = Modifier.weight(1f)
                )
                VerticalDivider(modifier = Modifier.height(44.dp))
                AverageColumn(
                    label = "Неделя",
                    average = week,
                    modifier = Modifier.weight(1f)
                )
                VerticalDivider(modifier = Modifier.height(44.dp))
                AverageColumn(
                    label = "Месяц",
                    average = month,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun AverageColumn(
    label: String,
    average: PressureAverage?,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = average?.let { "${it.systolic}/${it.diastolic}" } ?: "—",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold
        )
        Text(
            text = average?.let { "пульс ${it.pulse}" } ?: "нет данных",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
