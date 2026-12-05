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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Insights
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ru.pressurediary.R
import ru.pressurediary.domain.model.ChartPoint
import ru.pressurediary.domain.model.MeasurementStats
import ru.pressurediary.domain.model.ValueStats
import ru.pressurediary.ui.components.ChartLegend
import ru.pressurediary.ui.components.ChartSeries
import ru.pressurediary.ui.components.EmptyState
import ru.pressurediary.ui.components.LineChart
import ru.pressurediary.ui.components.MarkerShape
import ru.pressurediary.ui.theme.ChartDiastolic
import ru.pressurediary.ui.theme.ChartPulse
import ru.pressurediary.ui.theme.ChartSystolic
import ru.pressurediary.ui.theme.PressureHigh
import ru.pressurediary.ui.theme.PressureNormal
import ru.pressurediary.ui.theme.ChartWeight
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StatsScreen(viewModel: StatsViewModel = hiltViewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var selectedPoint by remember { mutableStateOf<ChartPoint?>(null) }
    var selectedWeight by remember { mutableStateOf<WeightPoint?>(null) }

    selectedPoint?.let { point ->
        AlertDialog(
            onDismissRequest = { selectedPoint = null },
            title = { Text(point.label) },
            text = {
                Column {
                    Text("Систолическое: ${point.systolic} мм рт. ст.")
                    Text("Диастолическое: ${point.diastolic} мм рт. ст.")
                    Text("Пульс: ${point.pulse} уд/мин")
                }
            },
            confirmButton = {
                TextButton(onClick = { selectedPoint = null }) { Text("Закрыть") }
            }
        )
    }

    selectedWeight?.let { weight ->
        AlertDialog(
            onDismissRequest = { selectedWeight = null },
            title = { Text(weight.label) },
            text = { Text("Вес: ${formatWeight(weight.value)} кг") },
            confirmButton = {
                TextButton(onClick = { selectedWeight = null }) { Text("Закрыть") }
            }
        )
    }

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
                    imageResDark = R.drawable.illustration_stats_dark,
                    icon = Icons.Outlined.Insights,
                    title = "Недостаточно данных",
                    description = "За выбранный период измерений нет. Добавьте записи или выберите другой период."
                )
            } else {
                StatsCard(
                    systolic = state.stats.systolic,
                    diastolic = state.stats.diastolic,
                    pulse = state.stats.pulse,
                    count = state.stats.count,
                    previous = state.previous
                )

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
                            values = state.points.map { it.diastolic.toFloat() },
                            shape = MarkerShape.DIAMOND
                        )
                    )
                    ChartLegend(series = series)
                    Text(
                        text = "Целевой диапазон 60–140",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(12.dp))
                    LineChart(
                        labels = state.points.map { it.label },
                        series = series,
                        band = 60f..140f,
                        contentDescription = "График давления, измерений: ${state.points.size}. " +
                            "Систолическое от ${state.points.minOf { it.systolic }} " +
                            "до ${state.points.maxOf { it.systolic }}, диастолическое от " +
                            "${state.points.minOf { it.diastolic }} до " +
                            "${state.points.maxOf { it.diastolic }}.",
                        onPointTap = { index ->
                            state.points.getOrNull(index)?.let { selectedPoint = it }
                        }
                    )
                }

                if (state.morning.count > 0 || state.evening.count > 0) {
                    DayPartCard(morning = state.morning, evening = state.evening)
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
                        series = series,
                        onPointTap = { index ->
                            state.points.getOrNull(index)?.let { selectedPoint = it }
                        }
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
                            series = series,
                            onPointTap = { index ->
                                state.weightPoints.getOrNull(index)?.let { selectedWeight = it }
                            }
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
    count: Int,
    previous: MeasurementStats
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
            if (previous.count > 0 && systolic != null && diastolic != null) {
                Spacer(Modifier.height(8.dp))
                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
                Spacer(Modifier.height(8.dp))
                DeltaRow(
                    currentSystolic = systolic,
                    currentDiastolic = diastolic,
                    previous = previous
                )
            }
        }
    }
}

@Composable
private fun DeltaRow(
    currentSystolic: ValueStats,
    currentDiastolic: ValueStats,
    previous: MeasurementStats
) {
    val previousSystolic = previous.systolic ?: return
    val previousDiastolic = previous.diastolic ?: return
    val deltaSystolic = currentSystolic.average - previousSystolic.average
    val deltaDiastolic = currentDiastolic.average - previousDiastolic.average
    val worse = deltaSystolic > 0 || deltaDiastolic > 0
    val color = if (worse) PressureHigh else PressureNormal
    val arrow = if (deltaSystolic <= 0 && deltaDiastolic <= 0) "↓" else "↑"
    val signed = { value: Int -> (if (value > 0) "+" else "") + value }
    Text(
        text = "$arrow к прошлому периоду: ${signed(deltaSystolic)} / " +
            "${signed(deltaDiastolic)} мм рт. ст.",
        style = MaterialTheme.typography.labelMedium,
        color = color
    )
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

@Composable
private fun DayPartCard(
    morning: MeasurementStats,
    evening: MeasurementStats
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Утро и вечер",
                style = MaterialTheme.typography.titleMedium
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = "Средние по времени суток",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                DayPartCell(
                    label = "Утро",
                    stats = morning,
                    modifier = Modifier.weight(1f)
                )
                DayPartCell(
                    label = "Вечер",
                    stats = evening,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun RowScope.DayPartCell(
    label: String,
    stats: MeasurementStats,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                text = "$label · ${stats.count}",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = if (stats.systolic != null && stats.diastolic != null) {
                    "${stats.systolic.average}/${stats.diastolic.average}"
                } else {
                    "—"
                },
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = stats.pulse?.let { "пульс ${it.average}" } ?: "нет данных",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

private fun formatWeight(value: Float): String =
    String.format(Locale.getDefault(), "%.1f", value)
