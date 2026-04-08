package com.afresto.habittrackercompose.data.repository

import android.os.Build
import androidx.annotation.RequiresApi
import com.afresto.habittrackercompose.data.local.HabitDao
import com.afresto.habittrackercompose.data.mapper.*
import com.afresto.habittrackercompose.domain.model.*
import com.afresto.habittrackercompose.domain.repository.HabitRepository
import kotlinx.coroutines.flow.map
import java.time.LocalDate
import javax.inject.Inject

class HabitRepositoryImpl @Inject constructor(
    private val dao: HabitDao
) : HabitRepository {
    override fun getAllHabits()    = dao.getAllHabits().map { it.toHabitDomainList() }
    override fun getActiveHabits() = dao.getActiveHabits().map { it.toHabitDomainList() }
    override suspend fun getHabitById(id: Long) = dao.getHabitById(id)?.toDomain()
    override suspend fun insertHabit(habit: Habit) = dao.insertHabit(habit.toEntity())
    override suspend fun updateHabit(habit: Habit) = dao.updateHabit(habit.toEntity())
    override suspend fun archiveHabit(id: Long)    = dao.archiveHabit(id)
    override suspend fun deleteHabit(id: Long)     = dao.deleteHabit(id)

    @RequiresApi(Build.VERSION_CODES.O)
    override fun getRecordsForHabit(habitId: Long) =
        dao.getRecordsForHabit(habitId).map { it.toRecordDomainList() }

    @RequiresApi(Build.VERSION_CODES.O)
    override fun getRecordsForDate(date: LocalDate) =
        dao.getRecordsForDate(date.toString()).map { it.toRecordDomainList() }

    @RequiresApi(Build.VERSION_CODES.O)
    override suspend fun getRecordForHabitAndDate(habitId: Long, date: LocalDate) =
        dao.getRecordForHabitAndDate(habitId, date.toString())?.toDomain()

    override suspend fun insertRecord(record: HabitRecord) =
        dao.insertRecord(record.toEntity())

    override suspend fun deleteRecord(habitId: Long, date: LocalDate) =
        dao.deleteRecord(habitId, date.toString())

    override suspend fun getCompletedDatesForHabit(habitId: Long) =
        dao.getCompletedDates(habitId).map { LocalDate.parse(it) }

    override suspend fun getCompletionCountInRange(habitId: Long, from: LocalDate, to: LocalDate) =
        dao.getCompletionCountInRange(habitId, from.toString(), to.toString())
}
