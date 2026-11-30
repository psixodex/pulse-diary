package ru.pressurediary.ui.about

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import ru.pressurediary.BuildConfig
import ru.pressurediary.R

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AboutScreen(onBack: () -> Unit) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("О приложении") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Назад"
                        )
                    }
                }
            )
        },
        contentWindowInsets = WindowInsets(0, 0, 0, 0)
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Icon(
                painter = painterResource(id = R.drawable.ic_launcher_foreground),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(96.dp)
            )

            Text(
                text = "Дневник давления",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Версия ${BuildConfig.VERSION_NAME}",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(Modifier.height(4.dp))

            AboutCard(title = "О приложении") {
                Text(
                    text = "Простой дневник артериального давления и пульса. " +
                        "Записывайте измерения вручную, следите за динамикой " +
                        "по графикам и получайте ежедневные напоминания.",
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            AboutCard(title = "Возможности") {
                AboutBullet("Внесение, редактирование и удаление измерений")
                AboutBullet("Цветовая индикация уровня давления")
                AboutBullet("Средние значения за день, неделю и месяц")
                AboutBullet("История с поиском, фильтрами и сортировкой")
                AboutBullet("Графики давления и пульса за любой период")
                AboutBullet("Напоминания через WorkManager")
                AboutBullet("Экспорт в CSV и резервная копия в JSON")
                AboutBullet("Светлая и тёмная тема")
            }

            AboutCard(title = "Конфиденциальность") {
                Text(
                    text = "Все измерения хранятся локально на устройстве. " +
                        "Приложение не требует регистрации, не отправляет данные " +
                        "в интернет и не использует аналитику.",
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            AboutCard(title = "Важно") {
                Text(
                    text = "Приложение не является медицинским изделием и не заменяет " +
                        "консультацию врача. Оно помогает вести наблюдения, но не ставит " +
                        "диагноз и не назначает лечение. При резком ухудшении самочувствия " +
                        "обратитесь за медицинской помощью.",
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }
    }
}

@Composable
private fun AboutCard(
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
private fun AboutBullet(text: String) {
    Text(
        text = "• $text",
        style = MaterialTheme.typography.bodyMedium
    )
}
