package com.afresto.habittrackercompose.presentation.detail

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.afresto.habittrackercompose.domain.model.HabitWithStats
import com.afresto.habittrackercompose.domain.repository.HabitRepository
import com.afresto.habittrackercompose.domain.usecase.DeleteHabitUseCase
import com.afresto.habittrackercompose.domain.usecase.GetActiveHabitsWithStatsUseCase
import com.afresto.habittrackercompose.domain.usecase.ToggleHabitCompletionUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.time.LocalDate
import javax.inject.Inject

sealed class DetailUiState {
    data object Loading : DetailUiState()
    data class Success(val habitStats: HabitWithStats) : DetailUiState()
    data class Error(val message: String) : DetailUiState()
}

sealed class DetailEvent {
    data object HabitDeleted : DetailEvent()
    data class ShowSnackbar(val message: String) : DetailEvent()
}

@RequiresApi(Build.VERSION_CODES.O)
@HiltViewModel
class HabitDetailViewModel @Inject constructor(
    private val getHabitsWithStats: GetActiveHabitsWithStatsUseCase,
    private val toggleCompletion: ToggleHabitCompletionUseCase,
    private val deleteHabitUseCase: DeleteHabitUseCase,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val habitId: Long = checkNotNull(savedStateHandle["habitId"])
    private val today = LocalDate.now()

    private val _uiState = MutableStateFlow<DetailUiState>(DetailUiState.Loading)
    val uiState: StateFlow<DetailUiState> = _uiState.asStateFlow()

    private val _events = MutableSharedFlow<DetailEvent>()
    val events: SharedFlow<DetailEvent> = _events.asSharedFlow()

    init {
        observeHabit()
    }

    private fun observeHabit() {
        viewModelScope.launch {
            getHabitsWithStats(today)
                .map { list -> list.find { it.habit.id == habitId } }
                .collect { stats ->
                    _uiState.value = if (stats != null) {
                        DetailUiState.Success(stats)
                    } else {
                        DetailUiState.Error("Habit tidak ditemukan")
                    }
                }
        }
    }

    fun toggleCompletion() {
        viewModelScope.launch {
            toggleCompletion(habitId, today)
        }
    }

    fun deleteHabit() {
        viewModelScope.launch {
            deleteHabitUseCase(habitId).onSuccess {
                _events.emit(DetailEvent.HabitDeleted)
            }.onFailure {
                _events.emit(DetailEvent.ShowSnackbar("Gagal menghapus habit"))
            }
        }
    }
}
