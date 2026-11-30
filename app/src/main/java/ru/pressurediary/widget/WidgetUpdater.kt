package ru.pressurediary.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import ru.pressurediary.MainActivity
import ru.pressurediary.R
import ru.pressurediary.data.local.AppDatabase
import ru.pressurediary.data.local.DatabaseFactory
import ru.pressurediary.data.local.toDomain
import ru.pressurediary.domain.model.Measurement
import ru.pressurediary.ui.util.formatDateTime

object WidgetUpdater {

    @Volatile
    private var cachedDatabase: AppDatabase? = null

    fun requestRefresh(context: Context) {
        val appContext = context.applicationContext
        CoroutineScope(Dispatchers.IO).launch { updateAll(appContext) }
    }

    suspend fun updateAll(context: Context) {
        val manager = AppWidgetManager.getInstance(context)
        val ids = manager.getAppWidgetIds(
            ComponentName(context, MeasurementWidgetProvider::class.java)
        )
        if (ids.isEmpty()) return

        val measurement = runCatching {
            getDatabase(context).measurementDao().getLatest()?.toDomain()
        }.getOrNull()

        ids.forEach { id ->
            manager.updateAppWidget(id, buildViews(context, measurement))
        }
    }

    private fun getDatabase(context: Context): AppDatabase =
        cachedDatabase ?: synchronized(this) {
            cachedDatabase ?: DatabaseFactory.create(context).also { cachedDatabase = it }
        }

    private fun buildViews(context: Context, measurement: Measurement?): RemoteViews {
        val views = RemoteViews(context.packageName, R.layout.widget_measurement)

        if (measurement == null) {
            views.setTextViewText(R.id.widget_pressure, "—/—")
            views.setTextViewText(
                R.id.widget_pulse,
                context.getString(R.string.widget_no_data)
            )
            views.setTextViewText(R.id.widget_time, "")
        } else {
            views.setTextViewText(
                R.id.widget_pressure,
                "${measurement.systolic}/${measurement.diastolic}"
            )
            views.setTextViewText(
                R.id.widget_pulse,
                context.getString(
                    R.string.widget_pulse,
                    measurement.pulse,
                    measurement.category.label
                )
            )
            views.setTextViewText(
                R.id.widget_time,
                measurement.timestamp.formatDateTime()
            )
        }

        val openIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val openPendingIntent = PendingIntent.getActivity(
            context,
            0,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        views.setOnClickPendingIntent(R.id.widget_root, openPendingIntent)

        val addIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(MainActivity.EXTRA_OPEN_FORM, true)
        }
        val addPendingIntent = PendingIntent.getActivity(
            context,
            1,
            addIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        views.setOnClickPendingIntent(R.id.widget_add, addPendingIntent)

        return views
    }
}
