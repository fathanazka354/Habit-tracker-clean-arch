package com.afresto.habittrackercompose.presentation.user

import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.afresto.habittrackercompose.core.network.NetworkResult
import com.afresto.habittrackercompose.domain.model.User
import com.afresto.habittrackercompose.domain.usecase.GetUsersUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import javax.inject.Inject

enum class ApiProvider { RETROFIT, KTOR }

data class UserState(
    val isLoading: Boolean = false,
    val users: List<User> = emptyList(),
    val error: String? = null,
    val provider: ApiProvider = ApiProvider.RETROFIT
)

@HiltViewModel
class UserViewModel @Inject constructor(
    private val getUsersUseCase: GetUsersUseCase
) : ViewModel() {

    private val _state = mutableStateOf(UserState())
    val state: State<UserState> = _state

    init {
        getUsers()
    }

    fun setProvider(provider: ApiProvider) {
        _state.value = _state.value.copy(provider = provider)
        getUsers()
    }

    fun getUsers() {
        _state.value = _state.value.copy(isLoading = true, error = null, users = emptyList())
        
        getUsersUseCase().onEach { result ->
            when (result) {
                is NetworkResult.Success -> {
                    _state.value = _state.value.copy(users = result.data, isLoading = false)
                }
                is NetworkResult.Error -> {
                    _state.value = _state.value.copy(error = result.message, isLoading = false)
                }
                is NetworkResult.NoInternet -> {
                    _state.value = _state.value.copy(error = result.message, isLoading = false)
                }
                else -> {
                    _state.value = _state.value.copy(error = "An unexpected error occurred", isLoading = false)
                }
            }
        }.launchIn(viewModelScope)
    }
}
