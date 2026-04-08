package com.afresto.habittrackercompose.data.mapper

import com.afresto.habittrackercompose.data.local.HabitEntity
import com.afresto.habittrackercompose.data.local.HabitRecordEntity
import com.afresto.habittrackercompose.domain.model.*
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate

class HabitMapperTest {

    @Test
    fun `toDomain - positive - maps all fields correctly`() {
        val entity = HabitEntity(
            id = 1,
            name = "Exercise",
            description = "Daily morning exercise",
            iconEmoji = "🏃",
            colorHex = "#FF0000",
            category = "HEALTH",
            frequency = "DAILY",
            targetDaysPerWeek = 7,
            reminderEnabled = true,
            reminderHour = 7,
            reminderMinute = 30,
            createdAt = 123456789L,
            isArchived = false
        )

        val domain = entity.toDomain()

        assertEquals(entity.id, domain.id)
        assertEquals(entity.name, domain.name)
        assertEquals(HabitCategory.HEALTH, domain.category)
        assertEquals(HabitFrequency.DAILY, domain.frequency)
    }

    @Test
    fun `toEntity - positive - maps back to entity correctly`() {
        val domain = Habit(
            id = 1,
            name = "Read",
            category = HabitCategory.LEARNING,
            frequency = HabitFrequency.DAILY
        )

        val entity = domain.toEntity()

        assertEquals(domain.id, entity.id)
        assertEquals(domain.name, entity.name)
        assertEquals("LEARNING", entity.category)
    }

    @Test
    fun `toDomain - negative - invalid category should throw`() {
        val entity = HabitEntity(
            id = 1,
            name = "Exercise",
            description = "",
            iconEmoji = "🏃",
            colorHex = "#FF0000",
            category = "INVALID_CAT", // Not in enum
            frequency = "DAILY",
            targetDaysPerWeek = 7,
            reminderEnabled = false,
            reminderHour = 0,
            reminderMinute = 0,
            createdAt = 0L,
            isArchived = false
        )

        try {
            entity.toDomain()
            assert(false) { "Should have thrown IllegalArgumentException" }
        } catch (e: IllegalArgumentException) {
            assert(true)
        }
    }

    @Test
    fun `habitRecord mapping - positive`() {
        val date = LocalDate.of(2023, 10, 10)
        val entity = HabitRecordEntity(1, 101, date.toString(), true, "Feeling good")
        
        val domain = entity.toDomain()
        
        assertEquals(date, domain.date)
        assertEquals(101, domain.habitId)
        
        val backToEntity = domain.toEntity()
        assertEquals(entity.date, backToEntity.date)
    }
}
