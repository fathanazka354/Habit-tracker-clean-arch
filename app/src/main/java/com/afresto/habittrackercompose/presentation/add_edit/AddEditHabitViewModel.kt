package com.afresto.habittrackercompose.presentation.add_edit

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.afresto.habittrackercompose.domain.model.Habit
import com.afresto.habittrackercompose.domain.model.HabitCategory
import com.afresto.habittrackercompose.domain.model.HabitFrequency
import com.afresto.habittrackercompose.domain.usecase.AddHabitUseCase
import com.afresto.habittrackercompose.domain.usecase.UpdateHabitUseCase
import com.afresto.habittrackercompose.domain.repository.HabitRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class AddEditUiState(
    val name: String = "",
    val description: String = "",
    val iconEmoji: String = "🌱",
    val category: HabitCategory = HabitCategory.HEALTH,
    val frequency: HabitFrequency = HabitFrequency.DAILY,
    val targetDays: Int = 7,
    val isEditMode: Boolean = false,
    val isLoading: Boolean = false
)

sealed class AddEditEvent {
    object HabitSaved : AddEditEvent()
    data class ShowSnackbar(val message: String) : AddEditEvent()
}

@HiltViewModel
class AddEditHabitViewModel @Inject constructor(
    private val addHabitUseCase: AddHabitUseCase,
    private val updateHabitUseCase: UpdateHabitUseCase,
    private val repository: HabitRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    var state by mutableStateOf(AddEditUiState())
        private set

    private val _eventFlow = MutableSharedFlow<AddEditEvent>()
    val eventFlow = _eventFlow.asSharedFlow()

    private var currentHabitId: Long? = null

    init {
        savedStateHandle.get<Long>("habitId")?.let { id ->
            if (id != -1L) {
                currentHabitId = id
                loadHabit(id)
            }
        }
    }

    private fun loadHabit(id: Long) {
        viewModelScope.launch {
            state = state.copy(isLoading = true)
            repository.getHabitById(id)?.let { habit ->
                state = state.copy(
                    name = habit.name,
                    description = habit.description,
                    iconEmoji = habit.iconEmoji,
                    category = habit.category,
                    frequency = habit.frequency,
                    targetDays = habit.targetDaysPerWeek,
                    isEditMode = true,
                    isLoading = false
                )
            }
        }
    }

    fun onNameChange(name: String) { state = state.copy(name = name) }
    fun onDescriptionChange(desc: String) { state = state.copy(description = desc) }
    fun onEmojiChange(emoji: String) { state = state.copy(iconEmoji = emoji) }
    fun onCategoryChange(cat: HabitCategory) { state = state.copy(category = cat) }
    fun onTargetDaysChange(days: Int) { state = state.copy(targetDays = days) }

    fun saveHabit() {
        viewModelScope.launch {
            val habit = Habit(
                id = currentHabitId ?: 0,
                name = state.name,
                description = state.description,
                iconEmoji = state.iconEmoji,
                category = state.category,
                frequency = state.frequency,
                targetDaysPerWeek = state.targetDays
            )

            val result = if (state.isEditMode) {
                updateHabitUseCase(habit).map { Unit }
            } else {
                addHabitUseCase(habit).map { Unit }
            }

            result.onSuccess {
                _eventFlow.emit(AddEditEvent.HabitSaved)
            }.onFailure {
                _eventFlow.emit(AddEditEvent.ShowSnackbar(it.message ?: "Gagal menyimpan habit"))
            }
        }
    }
}
