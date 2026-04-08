package com.afresto.habittrackercompose.presentation.home

import app.cash.turbine.test
import com.afresto.habittrackercompose.domain.model.Habit
import com.afresto.habittrackercompose.domain.model.HabitWithStats
import com.afresto.habittrackercompose.domain.usecase.GetActiveHabitsWithStatsUseCase
import com.afresto.habittrackercompose.domain.usecase.ToggleHabitCompletionUseCase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.*
import org.junit.After
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.mockito.Mockito.mock
import org.mockito.kotlin.any
import org.mockito.kotlin.whenever

@OptIn(ExperimentalCoroutinesApi::class)
class HomeViewModelTest {

    private lateinit var viewModel: HomeViewModel
    private lateinit var getHabitsUseCase: GetActiveHabitsWithStatsUseCase
    private lateinit var toggleUseCase: ToggleHabitCompletionUseCase

    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        getHabitsUseCase = mock(GetActiveHabitsWithStatsUseCase::class.java)
        toggleUseCase = mock(ToggleHabitCompletionUseCase::class.java)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `uiState - positive - load habits successfully`() = runTest {
        val habits = listOf(
            HabitWithStats(
                habit = Habit(name = "Test"),
                isCompletedToday = false,
                currentStreak = 0,
                longestStreak = 0,
                completionRate = 0f,
                weeklyCompletions = emptyList()
            )
        )
        whenever(getHabitsUseCase(any())).thenReturn(flowOf(habits))

        viewModel = HomeViewModel(getHabitsUseCase, toggleUseCase)
        
        viewModel.uiState.test {
            // Initial state might be loading or the first emission
            val state = awaitItem()
            if (state is HomeUiState.Loading) {
                val successState = awaitItem()
                assertTrue(successState is HomeUiState.Success)
            } else {
                assertTrue(state is HomeUiState.Success)
            }
        }
    }

    @Test
    fun `uiState - negative - error loading habits`() = runTest {
        whenever(getHabitsUseCase(any())).thenReturn(kotlinx.coroutines.flow.flow { 
            throw Exception("Network Error") 
        })

        viewModel = HomeViewModel(getHabitsUseCase, toggleUseCase)

        viewModel.uiState.test {
            val state = awaitItem()
            if (state is HomeUiState.Loading) {
                val errorState = awaitItem()
                assertTrue(errorState is HomeUiState.Error)
            } else {
                assertTrue(state is HomeUiState.Error)
            }
        }
    }
}
