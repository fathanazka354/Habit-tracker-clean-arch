package com.afresto.habittrackercompose.domain.repository

import com.afresto.habittrackercompose.domain.model.Habit
import com.afresto.habittrackercompose.domain.model.HabitRecord
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

interface HabitRepository {
    fun getAllHabits(): Flow<List<Habit>>
    fun getActiveHabits(): Flow<List<Habit>>
    suspend fun getHabitById(id: Long): Habit?
    suspend fun insertHabit(habit: Habit): Long
    suspend fun updateHabit(habit: Habit)
    suspend fun archiveHabit(id: Long)
    suspend fun deleteHabit(id: Long)

    fun getRecordsForHabit(habitId: Long): Flow<List<HabitRecord>>
    fun getRecordsForDate(date: LocalDate): Flow<List<HabitRecord>>
    suspend fun getRecordForHabitAndDate(habitId: Long, date: LocalDate): HabitRecord?
    suspend fun insertRecord(record: HabitRecord): Long
    suspend fun deleteRecord(habitId: Long, date: LocalDate)
    suspend fun getCompletedDatesForHabit(habitId: Long): List<LocalDate>
    suspend fun getCompletionCountInRange(habitId: Long, from: LocalDate, to: LocalDate): Int
}
