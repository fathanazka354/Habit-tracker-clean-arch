package com.afresto.habittrackercompose.presentation.stats

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.afresto.habittrackercompose.domain.usecase.GetWeeklyStatsUseCase
import com.afresto.habittrackercompose.domain.usecase.WeeklyStats
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.time.LocalDate
import javax.inject.Inject

sealed class StatsUiState {
    data object Loading : StatsUiState()
    data class Success(val stats: WeeklyStats) : StatsUiState()
    data class Error(val message: String) : StatsUiState()
}

@HiltViewModel
class StatsViewModel @Inject constructor(
    private val getWeeklyStatsUseCase: GetWeeklyStatsUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow<StatsUiState>(StatsUiState.Loading)
    val uiState: StateFlow<StatsUiState> = _uiState.asStateFlow()

    init {
        loadStats()
    }

    private fun loadStats() {
        viewModelScope.launch {
            try {
                val stats = getWeeklyStatsUseCase(LocalDate.now())
                _uiState.value = StatsUiState.Success(stats)
            } catch (e: Exception) {
                _uiState.value = StatsUiState.Error(e.message ?: "Gagal memuat statistik")
            }
        }
    }
}
