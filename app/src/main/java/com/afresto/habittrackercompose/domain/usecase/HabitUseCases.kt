package com.afresto.habittrackercompose.domain.usecase

import com.afresto.habittrackercompose.domain.model.*
import com.afresto.habittrackercompose.domain.repository.HabitRepository
import kotlinx.coroutines.flow.*
import java.time.LocalDate
import javax.inject.Inject

// ── StreakCalculatorUseCase ──────────────────────────────────
class StreakCalculatorUseCase @Inject constructor() {

    fun currentStreak(dates: List<LocalDate>, today: LocalDate): Int {
        if (dates.isEmpty()) return 0
        val sorted = dates.toSortedSet(reverseOrder())
        var streak  = 0
        var cursor  = today
        for (date in sorted) {
            if (date > today) continue
            if (date == cursor || (streak == 0 && date == today.minusDays(1))) {
                streak++
                cursor = date.minusDays(1)
            } else if (date == cursor) {
                streak++
                cursor = date.minusDays(1)
            } else break
        }
        return streak
    }

    fun longestStreak(dates: List<LocalDate>): Int {
        if (dates.isEmpty()) return 0
        val sorted  = dates.sorted()
        var longest = 1; var current = 1
        for (i in 1 until sorted.size) {
            val diff = sorted[i].toEpochDay() - sorted[i - 1].toEpochDay()
            if (diff == 1L) { current++; if (current > longest) longest = current }
            else if (diff > 1L) current = 1
        }
        return longest
    }

    fun completionRate(dates: List<LocalDate>, today: LocalDate, days: Int = 30): Float {
        val set   = dates.toSet()
        var count = 0
        for (i in 0 until days) if (today.minusDays(i.toLong()) in set) count++
        return count.toFloat() / days
    }

    fun weeklyMap(dates: List<LocalDate>, today: LocalDate): List<Boolean> {
        val set = dates.toSet()
        return (6 downTo 0).map { today.minusDays(it.toLong()) in set }
    }
}

// ── GetActiveHabitsWithStatsUseCase ──────────────────────────
class GetActiveHabitsWithStatsUseCase @Inject constructor(
    private val repository: HabitRepository,
    private val streakCalc: StreakCalculatorUseCase
) {
    operator fun invoke(today: LocalDate): Flow<List<HabitWithStats>> =
        combine(repository.getActiveHabits(), repository.getRecordsForDate(today)) { habits, todayRecords ->
            val completedIds = todayRecords.filter { it.isCompleted }.map { it.habitId }.toSet()
            habits.map { habit ->
                val allDates = repository.getCompletedDatesForHabit(habit.id)
                HabitWithStats(
                    habit             = habit,
                    isCompletedToday  = habit.id in completedIds,
                    currentStreak     = streakCalc.currentStreak(allDates, today),
                    longestStreak     = streakCalc.longestStreak(allDates),
                    completionRate    = streakCalc.completionRate(allDates, today),
                    weeklyCompletions = streakCalc.weeklyMap(allDates, today)
                )
            }
        }
}

// ── AddHabitUseCase ──────────────────────────────────────────
class AddHabitUseCase @Inject constructor(private val repository: HabitRepository) {
    suspend operator fun invoke(habit: Habit): Result<Long> {
        if (habit.name.isBlank())
            return Result.failure(IllegalArgumentException("Nama habit tidak boleh kosong"))
        if (habit.targetDaysPerWeek !in 1..7)
            return Result.failure(IllegalArgumentException("Target hari harus antara 1–7"))
        return runCatching { repository.insertHabit(habit) }
    }
}

// ── UpdateHabitUseCase ───────────────────────────────────────
class UpdateHabitUseCase @Inject constructor(private val repository: HabitRepository) {
    suspend operator fun invoke(habit: Habit): Result<Unit> {
        if (habit.name.isBlank())
            return Result.failure(IllegalArgumentException("Nama habit tidak boleh kosong"))
        return runCatching { repository.updateHabit(habit) }
    }
}

// ── ToggleHabitCompletionUseCase ─────────────────────────────
class ToggleHabitCompletionUseCase @Inject constructor(private val repository: HabitRepository) {
    suspend operator fun invoke(habitId: Long, date: LocalDate): Result<Unit> = runCatching {
        val existing = repository.getRecordForHabitAndDate(habitId, date)
        if (existing != null) repository.deleteRecord(habitId, date)
        else repository.insertRecord(HabitRecord(habitId = habitId, date = date))
    }
}

// ── DeleteHabitUseCase ───────────────────────────────────────
class DeleteHabitUseCase @Inject constructor(private val repository: HabitRepository) {
    suspend operator fun invoke(id: Long): Result<Unit> =
        runCatching { repository.deleteHabit(id) }
}

// ── GetWeeklyStatsUseCase ────────────────────────────────────
data class WeeklyStats(
    val dailyCompletions: Map<LocalDate, Int>,
    val totalHabits     : Int,
    val weeklyRate      : Float,
    val perfectDays     : Int
)

class GetWeeklyStatsUseCase @Inject constructor(
    private val repository: HabitRepository
) {
    suspend operator fun invoke(today: LocalDate): WeeklyStats {
        val startOfWeek = today.minusDays(today.dayOfWeek.ordinal.toLong())
        val habits      = repository.getActiveHabits().first()
        val dailyMap = (0..6).associate { offset ->
            val date  = startOfWeek.plusDays(offset.toLong())
            val count = habits.sumOf { repository.getCompletionCountInRange(it.id, date, date) }
            date to count
        }
        val totalPossible = habits.size * 7
        val totalDone     = dailyMap.values.sum()
        return WeeklyStats(
            dailyCompletions = dailyMap,
            totalHabits      = habits.size,
            weeklyRate       = if (totalPossible > 0) totalDone.toFloat() / totalPossible else 0f,
            perfectDays      = dailyMap.values.count { it == habits.size }
        )
    }
}
