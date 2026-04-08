package com.afresto.habittrackercompose.domain.usecase

import com.afresto.habittrackercompose.core.network.NetworkResult
import com.afresto.habittrackercompose.domain.model.User
import com.afresto.habittrackercompose.domain.repository.UserRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetUsersUseCase @Inject constructor(
    private val repository: UserRepository
) {
    operator fun invoke(): Flow<NetworkResult<List<User>>> {
        return repository.getUsers()
    }
}

// Anda bisa menambah UseCase lain di sini, misal: UpdateUserUseCase, DeleteUserUseCase
