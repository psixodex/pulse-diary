package ru.pressurediary.data.local

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "measurements")
data class MeasurementEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val systolic: Int,
    val diastolic: Int,
    val pulse: Int,
    /** Время измерения в epoch millis. */
    val timestamp: Long,
    /** Имя enum [ru.pressurediary.domain.model.Arm]. */
    val arm: String,
    /** Имя enum [ru.pressurediary.domain.model.BodyPosition]. */
    val position: String,
    /** Симптомы через разделитель "|". */
    val symptoms: String,
    val note: String,
    val medicationName: String,
    val medicationDose: String,
    /** Условия измерения (имена enum) через разделитель "|". */
    @ColumnInfo(defaultValue = "''")
    val conditions: String = "",
    @ColumnInfo(defaultValue = "0")
    val stressLevel: Int = 0,
    @ColumnInfo(defaultValue = "'NOT_SET'")
    val sleepQuality: String = "NOT_SET",
    val sleepHours: Double? = null,
    val weightKg: Double? = null,
    @ColumnInfo(defaultValue = "'NONE'")
    val activityType: String = "NONE",
    @ColumnInfo(defaultValue = "0")
    val activityMinutes: Int = 0,
    @ColumnInfo(defaultValue = "0")
    val alcohol: Boolean = false,
    @ColumnInfo(defaultValue = "0")
    val cigarettes: Int = 0
)
