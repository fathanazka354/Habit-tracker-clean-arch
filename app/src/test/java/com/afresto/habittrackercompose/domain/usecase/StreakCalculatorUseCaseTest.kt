package com.afresto.habittrackercompose.domain.usecase

import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import java.time.LocalDate

class StreakCalculatorUseCaseTest {

    private lateinit var streakCalculator: StreakCalculatorUseCase
    private val today = LocalDate.of(2023, 10, 10)

    @Before
    fun setUp() {
        streakCalculator = StreakCalculatorUseCase()
    }

    @Test
    fun `currentStreak - positive - consecutive days including today`() {
        val dates = listOf(
            today,
            today.minusDays(1),
            today.minusDays(2)
        )
        val result = streakCalculator.currentStreak(dates, today)
        assertEquals(3, result)
    }

    @Test
    fun `currentStreak - positive - consecutive days ending yesterday`() {
        val dates = listOf(
            today.minusDays(1),
            today.minusDays(2)
        )
        val result = streakCalculator.currentStreak(dates, today)
        assertEquals(2, result)
    }

    @Test
    fun `currentStreak - negative - gap in days`() {
        val dates = listOf(
            today,
            today.minusDays(2)
        )
        val result = streakCalculator.currentStreak(dates, today)
        assertEquals(1, result) // Only today
    }

    @Test
    fun `currentStreak - negative - empty list`() {
        val result = streakCalculator.currentStreak(emptyList(), today)
        assertEquals(0, result)
    }

    @Test
    fun `longestStreak - positive - multiple streaks`() {
        val dates = listOf(
            today.minusDays(10), today.minusDays(9), // Streak 2
            today.minusDays(5), today.minusDays(4), today.minusDays(3) // Streak 3
        )
        val result = streakCalculator.longestStreak(dates)
        assertEquals(3, result)
    }

    @Test
    fun `completionRate - positive - 30 days calculation`() {
        val dates = listOf(today, today.minusDays(1), today.minusDays(2))
        val result = streakCalculator.completionRate(dates, today, 30)
        assertEquals(3f / 30f, result, 0.01f)
    }
}
