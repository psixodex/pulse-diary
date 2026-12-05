package ru.pressurediary.data.local

import android.content.Context
import androidx.room.Room
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

/**
 * Единая точка создания базы. Используется и Hilt-модулем, и виджетом,
 * чтобы схема и миграции были одинаковыми.
 */
object DatabaseFactory {

    fun create(context: Context): AppDatabase =
        Room.databaseBuilder(
            context.applicationContext,
            AppDatabase::class.java,
            "pressure_diary.db"
        )
            .addMigrations(MIGRATION_1_2, MIGRATION_2_3)
            .fallbackToDestructiveMigration()
            .build()

    private val MIGRATION_1_2 = object : Migration(1, 2) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL("ALTER TABLE measurements ADD COLUMN conditions TEXT NOT NULL DEFAULT ''")
            db.execSQL("ALTER TABLE measurements ADD COLUMN stressLevel INTEGER NOT NULL DEFAULT 0")
            db.execSQL("ALTER TABLE measurements ADD COLUMN sleepQuality TEXT NOT NULL DEFAULT 'NOT_SET'")
            db.execSQL("ALTER TABLE measurements ADD COLUMN weightKg REAL")
            db.execSQL("ALTER TABLE measurements ADD COLUMN activityType TEXT NOT NULL DEFAULT 'NONE'")
            db.execSQL("ALTER TABLE measurements ADD COLUMN activityMinutes INTEGER NOT NULL DEFAULT 0")
            db.execSQL("ALTER TABLE measurements ADD COLUMN alcohol INTEGER NOT NULL DEFAULT 0")
            db.execSQL("ALTER TABLE measurements ADD COLUMN cigarettes INTEGER NOT NULL DEFAULT 0")
        }
    }

    private val MIGRATION_2_3 = object : Migration(2, 3) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL("ALTER TABLE measurements ADD COLUMN sleepHours REAL")
        }
    }
}
