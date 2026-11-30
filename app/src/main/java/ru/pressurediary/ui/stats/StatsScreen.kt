package ru.pressurediary.ui.stats

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Insights
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ru.pressurediary.R
import ru.pressurediary.domain.model.ValueStats
import ru.pressurediary.ui.components.ChartLegend
import ru.pressurediary.ui.components.ChartSeries
import ru.pressurediary.ui.components.EmptyState
import ru.pressurediary.ui.components.LineChart
import ru.pressurediary.ui.theme.ChartDiastolic
import ru.pressurediary.ui.theme.ChartPulse
import ru.pressurediary.ui.theme.ChartSystolic
import ru.pressurediary.ui.theme.ChartWeight
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StatsScreen(viewModel: StatsViewModel = hiltViewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        topBar = { TopAppBar(title = { Text("Статистика") }) },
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
            return@Scaffold
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                StatsPeriod.entries.forEach { period ->
                    FilterChip(
                        selected = state.period == period,
                        onClick = { viewModel.onPeriodChange(period) },
                        label = { Text(period.label) }
                    )
                }
            }

            if (state.points.isEmpty()) {
                EmptyState(
                    imageRes = R.drawable.illustration_stats,
                    icon = Icons.Outlined.Insights,
                    title = "Недостаточно данных",
                    description = "За выбранный период измерений нет. Добавьте записи или выберите другой период."
                )
            } else {
                ChartCard(title = "Артериальное давление") {
                    val series = listOf(
                        ChartSeries(
                            label = "Систолическое",
                            color = ChartSystolic,
                            values = state.points.map { it.systolic.toFloat() }
                        ),
                        ChartSeries(
                            label = "Диастолическое",
                            color = ChartDiastolic,
                            values = state.points.map { it.diastolic.toFloat() }
                        )
                    )
                    ChartLegend(series = series)
                    Spacer(Modifier.height(12.dp))
                    LineChart(
                        labels = state.points.map { it.label },
                        series = series
                    )
                }

                ChartCard(title = "Пульс") {
                    val series = listOf(
                        ChartSeries(
                            label = "Пульс",
                            color = ChartPulse,
                            values = state.points.map { it.pulse.toFloat() }
                        )
                    )
                    ChartLegend(series = series)
                    Spacer(Modifier.height(12.dp))
                    LineChart(
                        labels = state.points.map { it.label },
                        series = series
                    )
                }

                if (state.weightPoints.isNotEmpty()) {
                    ChartCard(title = "Вес") {
                        val series = listOf(
                            ChartSeries(
                                label = "Вес, кг",
                                color = ChartWeight,
                                values = state.weightPoints.map { it.value }
                            )
                        )
                        ChartLegend(series = series)
                        Spacer(Modifier.height(12.dp))
                        LineChart(
                            labels = state.weightPoints.map { it.label },
                            series = series
                        )
                        Spacer(Modifier.height(8.dp))
                        val min = state.weightPoints.minOf { it.value }
                        val max = state.weightPoints.maxOf { it.value }
                        val average = state.weightPoints.map { it.value }.average().toFloat()
                        Text(
                            text = "Мин ${formatWeight(min)} · Сред ${
                                formatWeight(average)
                            } · Макс ${formatWeight(max)} кг",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                StatsCard(
                    systolic = state.stats.systolic,
                    diastolic = state.stats.diastolic,
                    pulse = state.stats.pulse,
                    count = state.stats.count
                )
            }
        }
    }
}

@Composable
private fun ChartCard(
    title: String,
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            content = {
                Text(text = title, style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(12.dp))
                content()
            }
        )
    }
}

@Composable
private fun StatsCard(
    systolic: ValueStats?,
    diastolic: ValueStats?,
    pulse: ValueStats?,
    count: Int
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Показатели за период",
                style = MaterialTheme.typography.titleMedium
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = "Измерений: $count",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(12.dp))
            Row(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "",
                    modifier = Modifier.weight(1.4f),
                    style = MaterialTheme.typography.labelMedium
                )
                HeaderCell("Мин")
                HeaderCell("Сред")
                HeaderCell("Макс")
            }
            Spacer(Modifier.height(8.dp))
            HorizontalDivider()
            Spacer(Modifier.height(8.dp))
            StatRow("САД", systolic, ChartSystolic)
            StatRow("ДАД", diastolic, ChartDiastolic)
            StatRow("Пульс", pulse, ChartPulse)
        }
    }
}

@Composable
private fun RowScope.HeaderCell(text: String) {
    Text(
        text = text,
        modifier = Modifier.weight(1f),
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.Center
    )
}

@Composable
private fun StatRow(label: String, stats: ValueStats?, color: Color) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp)
    ) {
        Text(
            text = label,
            modifier = Modifier.weight(1.4f),
            style = MaterialTheme.typography.bodyMedium,
            color = color,
            fontWeight = FontWeight.SemiBold
        )
        ValueCell(stats?.min?.toString())
        ValueCell(stats?.average?.toString())
        ValueCell(stats?.max?.toString())
    }
}

@Composable
private fun RowScope.ValueCell(value: String?) {
    Text(
        text = value ?: "—",
        modifier = Modifier.weight(1f),
        style = MaterialTheme.typography.bodyMedium,
        textAlign = TextAlign.Center
    )
}

private fun formatWeight(value: Float): String =
    String.format(Locale.getDefault(), "%.1f", value)
