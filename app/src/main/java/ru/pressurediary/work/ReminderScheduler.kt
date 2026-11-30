package ru.pressurediary.work

import android.content.Context
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import dagger.hilt.android.qualifiers.ApplicationContext
import ru.pressurediary.data.settings.AppSettings
import ru.pressurediary.data.settings.ReminderTime
import java.time.Duration
import java.time.LocalDateTime
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ReminderScheduler @Inject constructor(
    @ApplicationContext private val context: Context
) {
    fun schedule(times: List<ReminderTime>) {
        cancel()
        times.take(AppSettings.MAX_REMINDERS).forEachIndexed { index, time ->
            val request = PeriodicWorkRequestBuilder<ReminderWorker>(1, TimeUnit.DAYS)
                .setInitialDelay(
                    initialDelayMillis(time.hour, time.minute),
                    TimeUnit.MILLISECONDS
                )
                .addTag(ReminderWorker.WORK_TAG)
                .build()

            WorkManager.getInstance(context).enqueueUniquePeriodicWork(
                workName(index),
                ExistingPeriodicWorkPolicy.UPDATE,
                request
            )
        }
    }

    fun cancel() {
        val manager = WorkManager.getInstance(context)
        repeat(AppSettings.MAX_REMINDERS) { index ->
            manager.cancelUniqueWork(workName(index))
        }
    }

    private fun workName(index: Int): String = "${ReminderWorker.WORK_NAME}_$index"

    private fun initialDelayMillis(hour: Int, minute: Int): Long {
        val now = LocalDateTime.now()
        var next = now.toLocalDate().atTime(hour, minute)
        if (!next.isAfter(now)) {
            next = next.plusDays(1)
        }
        return Duration.between(now, next).toMillis().coerceAtLeast(0L)
    }
}
