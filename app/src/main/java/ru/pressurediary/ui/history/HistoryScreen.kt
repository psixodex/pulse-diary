package ru.pressurediary.ui.history

import android.app.DatePickerDialog
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.outlined.Clear
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.SwapVert
import androidx.compose.material.icons.outlined.Timeline
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ru.pressurediary.R
import ru.pressurediary.domain.model.Measurement
import ru.pressurediary.ui.components.EmptyState
import ru.pressurediary.ui.components.MeasurementListItem
import ru.pressurediary.ui.components.PressureBadge
import ru.pressurediary.ui.util.formatDate
import ru.pressurediary.ui.util.formatDayMonth
import ru.pressurediary.ui.util.formatFull
import ru.pressurediary.ui.util.formatTime
import java.time.LocalDate
import java.time.YearMonth

private enum class HistoryView(val label: String) {
    LIST("Список"),
    TABLE("Таблица"),
    CALENDAR("Календарь")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistoryScreen(
    onOpenMeasurement: (Long) -> Unit,
    viewModel: HistoryViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    var sortMenuExpanded by remember { mutableStateOf(false) }
    var historyView by rememberSaveable { mutableStateOf(HistoryView.LIST) }
    var monthKey by rememberSaveable {
        mutableStateOf(YearMonth.now().year * 12 + YearMonth.now().monthValue - 1)
    }
    val calendarMonth = YearMonth.of(monthKey / 12, monthKey % 12 + 1)

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("История") },
                actions = {
                    Box {
                        IconButton(onClick = { sortMenuExpanded = true }) {
                            Icon(
                                imageVector = Icons.Outlined.SwapVert,
                                contentDescription = "Сортировка"
                            )
                        }
                        DropdownMenu(
                            expanded = sortMenuExpanded,
                            onDismissRequest = { sortMenuExpanded = false }
                        ) {
                            SortOrder.entries.forEach { order ->
                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            text = order.label,
                                            color = if (order == state.sort) {
                                                MaterialTheme.colorScheme.primary
                                            } else {
                                                MaterialTheme.colorScheme.onSurface
                                            }
                                        )
                                    },
                                    onClick = {
                                        viewModel.onSortChange(order)
                                        sortMenuExpanded = false
                                    }
                                )
                            }
                        }
                    }
                }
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
            return@Scaffold
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            OutlinedTextField(
                value = state.query,
                onValueChange = viewModel::onQueryChange,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                placeholder = { Text("Поиск по заметкам, лекарствам, симптомам") },
                leadingIcon = {
                    Icon(Icons.Outlined.Search, contentDescription = null)
                },
                trailingIcon = {
                    if (state.query.isNotEmpty()) {
                        IconButton(onClick = { viewModel.onQueryChange("") }) {
                            Icon(Icons.Outlined.Clear, contentDescription = "Очистить")
                        }
                    }
                },
                singleLine = true
            )

            SingleChoiceSegmentedButtonRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            ) {
                HistoryView.entries.forEachIndexed { index, view ->
                    SegmentedButton(
                        selected = historyView == view,
                        onClick = { historyView = view },
                        shape = SegmentedButtonDefaults.itemShape(
                            index = index,
                            count = HistoryView.entries.size
                        )
                    ) {
                        Text(view.label)
                    }
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                DateFilter.entries.forEach { dateFilter ->
                    if (dateFilter == DateFilter.CUSTOM) {
                        FilterChip(
                            selected = state.filter == DateFilter.CUSTOM,
                            onClick = {
                                val now = LocalDate.now()
                                DatePickerDialog(
                                    context,
                                    { _, year, month, day ->
                                        viewModel.onCustomDateChange(
                                            LocalDate.of(year, month + 1, day)
                                        )
                                    },
                                    state.customDate?.year ?: now.year,
                                    (state.customDate?.monthValue ?: now.monthValue) - 1,
                                    state.customDate?.dayOfMonth ?: now.dayOfMonth
                                ).show()
                            },
                            label = {
                                Text(
                                    state.customDate?.formatDayMonth() ?: dateFilter.label
                                )
                            }
                        )
                    } else {
                        FilterChip(
                            selected = state.filter == dateFilter,
                            onClick = { viewModel.onFilterChange(dateFilter) },
                            label = { Text(dateFilter.label) }
                        )
                    }
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Найдено: ${state.items.size} из ${state.totalCount}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (state.query.isNotEmpty() || state.filter != DateFilter.ALL) {
                    Text(
                        text = "Сбросить",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier
                            .clickable { viewModel.clearFilters() }
                            .padding(4.dp)
                    )
                }
            }

            if (historyView == HistoryView.CALENDAR) {
                HistoryCalendar(
                    measurements = state.items,
                    counts = state.dayCounts,
                    month = calendarMonth,
                    selected = state.customDate.takeIf { state.filter == DateFilter.CUSTOM },
                    onPrevMonth = { monthKey -= 1 },
                    onNextMonth = { monthKey += 1 },
                    onSelectDay = viewModel::onDaySelected,
                    onOpenMeasurement = onOpenMeasurement
                )
            } else if (state.items.isEmpty()) {
                EmptyState(
                    imageRes = R.drawable.illustration_search,
                    imageResDark = R.drawable.illustration_search_dark,
                    icon = Icons.Outlined.Timeline,
                    title = "Записей не найдено",
                    description = if (state.totalCount == 0) {
                        "Добавьте первое измерение — оно появится здесь."
                    } else {
                        "Измените период или поисковый запрос."
                    }
                )
            } else if (historyView == HistoryView.TABLE) {
                HistoryTable(measurements = state.items, onOpenMeasurement = onOpenMeasurement)
            } else {
                HistoryList(measurements = state.items, onOpenMeasurement = onOpenMeasurement)
            }
        }
    }
}

@Composable
private fun HistoryList(
    measurements: List<Measurement>,
    onOpenMeasurement: (Long) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = 16.dp,
            end = 16.dp,
            top = 4.dp,
            bottom = 24.dp
        ),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        items(measurements, key = { it.id }) { measurement ->
            MeasurementListItem(
                measurement = measurement,
                onClick = { onOpenMeasurement(measurement.id) }
            )
        }
    }
}

@Composable
private fun HistoryTable(
    measurements: List<Measurement>,
    onOpenMeasurement: (Long) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 24.dp)
    ) {
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                Text(
                    text = "Дата",
                    modifier = Modifier.weight(1.2f),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "САД/ДАД",
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.End
                )
                Text(
                    text = "Пульс",
                    modifier = Modifier.weight(0.8f),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.End
                )
                Text(
                    text = "Статус",
                    modifier = Modifier.weight(1.1f),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.End
                )
            }
            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
        }
        items(measurements, key = { it.id }) { measurement ->
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onOpenMeasurement(measurement.id) }
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1.2f)) {
                        Text(
                            text = measurement.timestamp.formatDate(),
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Medium
                        )
                        Text(
                            text = measurement.timestamp.formatTime(),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Text(
                        text = "${measurement.systolic}/${measurement.diastolic}",
                        modifier = Modifier.weight(1f),
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        textAlign = TextAlign.End
                    )
                    Text(
                        text = measurement.pulse.toString(),
                        modifier = Modifier.weight(0.8f),
                        style = MaterialTheme.typography.bodyMedium,
                        textAlign = TextAlign.End
                    )
                    Box(
                        modifier = Modifier.weight(1.1f),
                        contentAlignment = Alignment.CenterEnd
                    ) {
                        PressureBadge(category = measurement.category)
                    }
                }
                HorizontalDivider(
                    color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)
                )
            }
        }
    }
}

@Composable
private fun HistoryCalendar(
    measurements: List<Measurement>,
    counts: Map<LocalDate, Int>,
    month: YearMonth,
    selected: LocalDate?,
    onPrevMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onSelectDay: (LocalDate) -> Unit,
    onOpenMeasurement: (Long) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = 16.dp,
            end = 16.dp,
            top = 4.dp,
            bottom = 24.dp
        ),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item {
            CalendarCard(
                month = month,
                counts = counts,
                selected = selected,
                onPrevMonth = onPrevMonth,
                onNextMonth = onNextMonth,
                onSelectDay = onSelectDay
            )
        }
        if (selected == null) {
            item {
                Text(
                    text = "Выберите день, чтобы отфильтровать записи.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(vertical = 8.dp)
                )
            }
        } else if (measurements.isEmpty()) {
            item {
                Text(
                    text = "За этот день записей нет.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(vertical = 8.dp)
                )
            }
        } else {
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = selected.formatFull(),
                        style = MaterialTheme.typography.titleSmall
                    )
                    Text(
                        text = "${measurements.size} изм.",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            items(measurements, key = { it.id }) { measurement ->
                MeasurementListItem(
                    measurement = measurement,
                    onClick = { onOpenMeasurement(measurement.id) }
                )
            }
        }
    }
}

@Composable
private fun CalendarCard(
    month: YearMonth,
    counts: Map<LocalDate, Int>,
    selected: LocalDate?,
    onPrevMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onSelectDay: (LocalDate) -> Unit
) {
    val monthNames = listOf(
        "Январь", "Февраль", "Март", "Апрель", "Май", "Июнь",
        "Июль", "Август", "Сентябрь", "Октябрь", "Ноябрь", "Декабрь"
    )
    val weekDays = listOf("Пн", "Вт", "Ср", "Чт", "Пт", "Сб", "Вс")
    val firstDay = month.atDay(1)
    val daysInMonth = month.lengthOfMonth()
    val offset = (firstDay.dayOfWeek.value + 6) % 7

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onPrevMonth) {
                    Icon(
                        Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Предыдущий месяц"
                    )
                }
                Text(
                    text = "${monthNames[month.monthValue - 1]} ${month.year}",
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.titleMedium,
                    textAlign = TextAlign.Center
                )
                IconButton(onClick = onNextMonth) {
                    Icon(
                        Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = "Следующий месяц"
                    )
                }
            }
            Spacer(Modifier.height(4.dp))
            Row(modifier = Modifier.fillMaxWidth()) {
                weekDays.forEach { day ->
                    Text(
                        text = day,
                        modifier = Modifier.weight(1f),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                }
            }
            Spacer(Modifier.height(6.dp))
            var day = 1
            val cells = offset + daysInMonth
            val rows = (cells + 6) / 7
            repeat(rows) { row ->
                Row(modifier = Modifier.fillMaxWidth()) {
                    repeat(7) { column ->
                        val cellIndex = row * 7 + column
                        if (cellIndex < offset || day > daysInMonth) {
                            Box(modifier = Modifier.weight(1f).height(44.dp))
                        } else {
                            val date = month.atDay(day)
                            val count = counts[date] ?: 0
                            DayCell(
                                day = day,
                                count = count,
                                selected = selected == date,
                                modifier = Modifier.weight(1f),
                                onClick = { onSelectDay(date) }
                            )
                            day++
                        }
                    }
                }
            }
            Spacer(Modifier.height(8.dp))
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .clip(RoundedCornerShape(3.dp))
                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.18f))
                )
                Text(
                    text = "1 измерение",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .clip(RoundedCornerShape(3.dp))
                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.9f))
                )
                Text(
                    text = "2 и больше",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun DayCell(
    day: Int,
    count: Int,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val shape = RoundedCornerShape(10.dp)
    val background = when {
        count <= 0 -> Color.Transparent
        count == 1 -> MaterialTheme.colorScheme.primary.copy(alpha = 0.16f)
        count == 2 -> MaterialTheme.colorScheme.primary.copy(alpha = 0.55f)
        else -> MaterialTheme.colorScheme.primary.copy(alpha = 0.9f)
    }
    val textColor = if (count >= 2) {
        MaterialTheme.colorScheme.onPrimary
    } else {
        MaterialTheme.colorScheme.onSurface
    }
    val selectedBorder = if (count >= 2) {
        MaterialTheme.colorScheme.onPrimary
    } else {
        MaterialTheme.colorScheme.primary
    }
    Box(
        modifier = modifier
            .padding(2.dp)
            .height(44.dp)
            .clip(shape)
            .background(background)
            .border(
                1.dp,
                MaterialTheme.colorScheme.outline.copy(alpha = 0.25f),
                shape
            )
            .then(
                if (selected) {
                    Modifier.border(2.dp, selectedBorder, shape)
                } else {
                    Modifier
                }
            )
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = day.toString(),
            style = MaterialTheme.typography.labelLarge,
            color = textColor
        )
    }
}
