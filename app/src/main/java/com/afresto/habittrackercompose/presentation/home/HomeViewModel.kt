package com.afresto.habittrackercompose.presentation.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.afresto.habittrackercompose.domain.model.HabitWithStats
import com.afresto.habittrackercompose.domain.usecase.GetActiveHabitsWithStatsUseCase
import com.afresto.habittrackercompose.domain.usecase.ToggleHabitCompletionUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.time.LocalDate
import javax.inject.Inject

sealed class HomeUiState {
    data object Loading : HomeUiState()
    data class Success(
        val habits: List<HabitWithStats>,
        val completedCount: Int,
        val totalCount: Int,
        val completionRate: Float
    ) : HomeUiState()
    data class Error(val message: String) : HomeUiState()
}

sealed class HomeEvent {
    data class ShowSnackbar(val message: String) : HomeEvent()
}

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val getHabitsWithStats: GetActiveHabitsWithStatsUseCase,
    private val toggleCompletion: ToggleHabitCompletionUseCase
) : ViewModel() {

    private val today get() = LocalDate.now()

    private val _uiState = MutableStateFlow<HomeUiState>(HomeUiState.Loading)
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    private val _events = MutableSharedFlow<HomeEvent>()
    val events: SharedFlow<HomeEvent> = _events.asSharedFlow()

    init { observe() }

    private fun observe() {
        viewModelScope.launch {
            getHabitsWithStats(today)
                .catch { _uiState.value = HomeUiState.Error(it.message ?: "Error") }
                .collect { list ->
                    val completed = list.count { it.isCompletedToday }
                    _uiState.value = HomeUiState.Success(
                        habits         = list,
                        completedCount = completed,
                        totalCount     = list.size,
                        completionRate = if (list.isEmpty()) 0f
                                         else completed.toFloat() / list.size
                    )
                }
        }
    }

    fun toggleHabit(habitId: Long) {
        viewModelScope.launch {
            toggleCompletion(habitId, today)
                .onFailure {
                    _events.emit(HomeEvent.ShowSnackbar("Gagal update habit"))
                }
        }
    }
}
