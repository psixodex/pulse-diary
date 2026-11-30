package ru.pressurediary.ui.util

import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

private val RU: Locale = Locale("ru")

private val DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm", RU)
private val DATE_FORMATTER = DateTimeFormatter.ofPattern("dd.MM.yyyy", RU)
private val TIME_FORMATTER = DateTimeFormatter.ofPattern("HH:mm", RU)
private val DAY_MONTH_FORMATTER = DateTimeFormatter.ofPattern("dd.MM", RU)
private val MONTH_FORMATTER = DateTimeFormatter.ofPattern("LLL yy", RU)

fun Instant.toLocalDate(zone: ZoneId = ZoneId.systemDefault()): LocalDate =
    atZone(zone).toLocalDate()

fun Instant.formatDateTime(zone: ZoneId = ZoneId.systemDefault()): String =
    DATE_TIME_FORMATTER.format(atZone(zone))

fun Instant.formatDate(zone: ZoneId = ZoneId.systemDefault()): String =
    DATE_FORMATTER.format(atZone(zone))

fun Instant.formatTime(zone: ZoneId = ZoneId.systemDefault()): String =
    TIME_FORMATTER.format(atZone(zone))

fun LocalDate.formatFull(): String = DATE_FORMATTER.format(this)

fun LocalDate.formatDayMonth(): String = DAY_MONTH_FORMATTER.format(this)

fun LocalDate.formatMonth(): String = MONTH_FORMATTER.format(this)

fun LocalDate.startOfDayMillis(zone: ZoneId = ZoneId.systemDefault()): Long =
    atStartOfDay(zone).toInstant().toEpochMilli()

fun LocalDate.endOfDayMillis(zone: ZoneId = ZoneId.systemDefault()): Long =
    plusDays(1).atStartOfDay(zone).toInstant().toEpochMilli() - 1
