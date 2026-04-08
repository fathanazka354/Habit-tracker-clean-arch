package com.afresto.habittrackercompose.domain.usecase

import com.afresto.habittrackercompose.domain.model.Habit
import com.afresto.habittrackercompose.domain.repository.HabitRepository
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.mockito.Mockito.mock
import org.mockito.kotlin.any
import org.mockito.kotlin.whenever

class AddHabitUseCaseTest {

    private lateinit var addHabitUseCase: AddHabitUseCase
    private lateinit var repository: HabitRepository

    @Before
    fun setUp() {
        repository = mock(HabitRepository::class.java)
        addHabitUseCase = AddHabitUseCase(repository)
    }

    @Test
    fun `invoke - positive - valid habit`() = runBlocking {
        val habit = Habit(name = "Lari Pagi", targetDaysPerWeek = 5)
        whenever(repository.insertHabit(any())).thenReturn(1L)

        val result = addHabitUseCase(habit)
        assertTrue(result.isSuccess)
    }

    @Test
    fun `invoke - negative - blank name`() = runBlocking {
        val habit = Habit(name = "  ", targetDaysPerWeek = 5)

        val result = addHabitUseCase(habit)
        assertTrue(result.isFailure)
        assertTrue(result.exceptionOrNull() is IllegalArgumentException)
    }

    @Test
    fun `invoke - negative - invalid target days`() = runBlocking {
        val habit = Habit(name = "Lari Pagi", targetDaysPerWeek = 10)

        val result = addHabitUseCase(habit)
        assertTrue(result.isFailure)
    }
}
