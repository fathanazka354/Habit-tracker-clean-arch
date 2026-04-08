package com.afresto.habittrackercompose.data.ktor_version.network.datasource

import com.afresto.habittrackercompose.core.network.NetworkResult
import com.afresto.habittrackercompose.data.ktor_version.network.api.UserDto
import com.afresto.habittrackercompose.data.ktor_version.network.api.UserRemoteDataSource
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject

class UserRepositoryKtor @Inject constructor(
    private val remoteDataSource: UserRemoteDataSource
) {
    fun getUsers(): Flow<NetworkResult<List<UserDto>>> = flow {
        emit(remoteDataSource.getUsers())
    }

    suspend fun getUserById(id: Long): NetworkResult<UserDto> =
        remoteDataSource.getUserById(id)
}
