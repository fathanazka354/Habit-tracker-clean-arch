package com.afresto.habittrackercompose.data.mapper

import android.os.Build
import androidx.annotation.RequiresApi
import com.afresto.habittrackercompose.data.local.HabitEntity
import com.afresto.habittrackercompose.data.local.HabitRecordEntity
import com.afresto.habittrackercompose.domain.model.*
import java.time.LocalDate

fun HabitEntity.toDomain() = Habit(
    id = id, name = name, description = description,
    iconEmoji = iconEmoji, colorHex = colorHex,
    category = HabitCategory.valueOf(category),
    frequency = HabitFrequency.valueOf(frequency),
    targetDaysPerWeek = targetDaysPerWeek,
    reminderEnabled = reminderEnabled, reminderHour = reminderHour,
    reminderMinute = reminderMinute, createdAt = createdAt, isArchived = isArchived
)

fun Habit.toEntity() = HabitEntity(
    id = id, name = name, description = description,
    iconEmoji = iconEmoji, colorHex = colorHex,
    category = category.name, frequency = frequency.name,
    targetDaysPerWeek = targetDaysPerWeek,
    reminderEnabled = reminderEnabled, reminderHour = reminderHour,
    reminderMinute = reminderMinute, createdAt = createdAt, isArchived = isArchived
)

@RequiresApi(Build.VERSION_CODES.O)
fun HabitRecordEntity.toDomain() = HabitRecord(
    id = id, habitId = habitId,
    date = LocalDate.parse(date),
    isCompleted = isCompleted, note = note
)

fun HabitRecord.toEntity() = HabitRecordEntity(
    id = id, habitId = habitId,
    date = date.toString(),
    isCompleted = isCompleted, note = note
)

fun List<HabitEntity>.toHabitDomainList()       = map { it.toDomain() }
@RequiresApi(Build.VERSION_CODES.O)
fun List<HabitRecordEntity>.toRecordDomainList() = map { it.toDomain() }
