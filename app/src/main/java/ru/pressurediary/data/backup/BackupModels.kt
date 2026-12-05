package ru.pressurediary.data.backup

import kotlinx.serialization.Serializable

@Serializable
data class BackupFile(
    val schema: String = "pressure_diary_backup",
    val version: Int = 1,
    val createdAt: String = "",
    val measurements: List<BackupMeasurement> = emptyList()
)

@Serializable
data class BackupMeasurement(
    val id: Long = 0L,
    val systolic: Int,
    val diastolic: Int,
    val pulse: Int,
    val timestamp: Long,
    val arm: String = "LEFT",
    val position: String = "SITTING",
    val symptoms: List<String> = emptyList(),
    val note: String = "",
    val medicationName: String = "",
    val medicationDose: String = "",
    val conditions: List<String> = emptyList(),
    val stressLevel: Int = 0,
    val sleepQuality: String = "NOT_SET",
    val sleepHours: Double? = null,
    val weightKg: Double? = null,
    val activityType: String = "NONE",
    val activityMinutes: Int = 0,
    val alcohol: Boolean = false,
    val cigarettes: Int = 0
)
