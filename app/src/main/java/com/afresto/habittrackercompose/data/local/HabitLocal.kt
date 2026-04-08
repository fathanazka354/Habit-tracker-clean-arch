package com.afresto.habittrackercompose.data.local

import androidx.room.*
import kotlinx.coroutines.flow.Flow

// ── Entities ─────────────────────────────────────────────────
@Entity(tableName = "habits")
data class HabitEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String, val description: String,
    val iconEmoji: String, val colorHex: String,
    val category: String, val frequency: String,
    val targetDaysPerWeek: Int,
    val reminderEnabled: Boolean, val reminderHour: Int, val reminderMinute: Int,
    val createdAt: Long, val isArchived: Boolean
)

@Entity(
    tableName   = "habit_records",
    foreignKeys = [ForeignKey(
        entity        = HabitEntity::class,
        parentColumns = ["id"], childColumns = ["habitId"],
        onDelete      = ForeignKey.CASCADE
    )],
    indices = [Index("habitId"), Index(value = ["habitId","date"], unique = true)]
)
data class HabitRecordEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val habitId: Long,
    val date: String,           // ISO "yyyy-MM-dd"
    val isCompleted: Boolean,
    val note: String
)

// ── DAO ──────────────────────────────────────────────────────
@Dao
interface HabitDao {
    @Query("SELECT * FROM habits WHERE isArchived = 0 ORDER BY createdAt DESC")
    fun getActiveHabits(): Flow<List<HabitEntity>>

    @Query("SELECT * FROM habits ORDER BY createdAt DESC")
    fun getAllHabits(): Flow<List<HabitEntity>>

    @Query("SELECT * FROM habits WHERE id = :id")
    suspend fun getHabitById(id: Long): HabitEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHabit(h: HabitEntity): Long

    @Update suspend fun updateHabit(h: HabitEntity)

    @Query("UPDATE habits SET isArchived = 1 WHERE id = :id")
    suspend fun archiveHabit(id: Long)

    @Query("DELETE FROM habits WHERE id = :id")
    suspend fun deleteHabit(id: Long)

    @Query("SELECT * FROM habit_records WHERE habitId = :habitId ORDER BY date DESC")
    fun getRecordsForHabit(habitId: Long): Flow<List<HabitRecordEntity>>

    @Query("SELECT * FROM habit_records WHERE date = :date")
    fun getRecordsForDate(date: String): Flow<List<HabitRecordEntity>>

    @Query("SELECT * FROM habit_records WHERE habitId = :habitId AND date = :date LIMIT 1")
    suspend fun getRecordForHabitAndDate(habitId: Long, date: String): HabitRecordEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRecord(r: HabitRecordEntity): Long

    @Query("DELETE FROM habit_records WHERE habitId = :habitId AND date = :date")
    suspend fun deleteRecord(habitId: Long, date: String)

    @Query("SELECT date FROM habit_records WHERE habitId = :habitId AND isCompleted = 1 ORDER BY date ASC")
    suspend fun getCompletedDates(habitId: Long): List<String>

    @Query("SELECT COUNT(*) FROM habit_records WHERE habitId = :habitId AND isCompleted = 1 AND date BETWEEN :from AND :to")
    suspend fun getCompletionCountInRange(habitId: Long, from: String, to: String): Int
}

// ── Database ─────────────────────────────────────────────────
@Database(entities = [HabitEntity::class, HabitRecordEntity::class], version = 1, exportSchema = true)
abstract class HabitDatabase : RoomDatabase() {
    abstract fun habitDao(): HabitDao
    companion object { const val DB_NAME = "habit_tracker.db" }
}
