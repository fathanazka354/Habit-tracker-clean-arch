package com.afresto.habittrackercompose.presentation.user

import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.afresto.habittrackercompose.core.network.NetworkResult
import com.afresto.habittrackercompose.data.retrofit_version.network.datasource.UserRepository
import com.afresto.habittrackercompose.data.retrofit_version.network.api.UserDto
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import javax.inject.Inject

data class UserState(
    val isLoading: Boolean = false,
    val users: List<UserDto> = emptyList(),
    val error: String? = null
)

@HiltViewModel
class UserViewModel @Inject constructor(
    private val userRepository: UserRepository
) : ViewModel() {

    private val _state = mutableStateOf(UserState())
    val state: State<UserState> = _state

    init {
        getUsers()
    }

    fun getUsers() {
        userRepository.getUsers().onEach { result ->
            when (result) {
                is NetworkResult.Success -> {
                    _state.value = UserState(users = result.data)
                }
                is NetworkResult.Error -> {
                    _state.value = UserState(error = result.message)
                }
                is NetworkResult.NoInternet -> {
                    _state.value = UserState(error = result.message)
                }
                is NetworkResult.Timeout -> {
                    _state.value = UserState(error = result.message)
                }
                is NetworkResult.UnexpectedError -> {
                    _state.value = UserState(error = result.message)
                }
            }
        }.launchIn(viewModelScope)
    }
}
