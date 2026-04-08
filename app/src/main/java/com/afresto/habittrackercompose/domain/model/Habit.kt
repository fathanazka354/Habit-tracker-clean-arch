package com.afresto.habittrackercompose.domain.model

import java.time.LocalDate

enum class HabitFrequency { DAILY, WEEKLY }
enum class HabitCategory  { HEALTH, FITNESS, LEARNING, MINDFULNESS, PRODUCTIVITY, OTHER }

data class Habit(
    val id               : Long    = 0,
    val name             : String,
    val description      : String  = "",
    val iconEmoji        : String  = "✅",
    val colorHex         : String  = "#6200EE",
    val category         : HabitCategory  = HabitCategory.OTHER,
    val frequency        : HabitFrequency = HabitFrequency.DAILY,
    val targetDaysPerWeek: Int     = 7,
    val reminderEnabled  : Boolean = false,
    val reminderHour     : Int     = 9,
    val reminderMinute   : Int     = 0,
    val createdAt        : Long    = System.currentTimeMillis(),
    val isArchived       : Boolean = false
)

data class HabitRecord(
    val id          : Long      = 0,
    val habitId     : Long,
    val date        : LocalDate,
    val isCompleted : Boolean   = true,
    val note        : String    = ""
)

data class HabitWithStats(
    val habit             : Habit,
    val isCompletedToday  : Boolean,
    val currentStreak     : Int,
    val longestStreak     : Int,
    val completionRate    : Float,
    val weeklyCompletions : List<Boolean>   // last 7 days, index 0 = oldest
)
