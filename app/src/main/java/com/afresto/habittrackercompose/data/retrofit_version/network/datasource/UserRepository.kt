package com.afresto.habittrackercompose.data.retrofit_version.network.datasource

import com.afresto.habittrackercompose.core.network.NetworkResult
import com.afresto.habittrackercompose.data.retrofit_version.network.api.UserDto
import com.afresto.habittrackercompose.data.retrofit_version.network.api.UserRemoteDataSource
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject

class UserRepository @Inject constructor(
    private val remoteDataSource: UserRemoteDataSource,
    private val localDataSource: UserLocalDataSource
) {

    fun getUsers(): Flow<NetworkResult<List<UserDto>>> = flow {
        val cached = localDataSource.getUsers()
        if (cached.isNotEmpty()) {
            emit(NetworkResult.Success(cached))
        }

        val networkResult = remoteDataSource.getUsers()

        // Simpan ke lokal jika berhasil
        if (networkResult is NetworkResult.Success) {
            localDataSource.saveUsers(networkResult.data.items)
        }

        // Map hasil network dari PaginatedData ke List agar tipe datanya sesuai
        val mappedResult = networkResult.map { it.items }

        when (mappedResult) {
            is NetworkResult.Success -> {
                emit(mappedResult)
            }
            is NetworkResult.NoInternet -> {
                if (cached.isEmpty()) emit(mappedResult)
            }
            else -> emit(mappedResult)
        }
    }

    suspend fun getUserById(id: Long): NetworkResult<UserDto> =
        remoteDataSource.getUserById(id)

    suspend fun updateUser(id: Long, name: String?, phone: String?): NetworkResult<UserDto> {
        val result = remoteDataSource.updateUser(id, name, phone)
        if (result is NetworkResult.Success) {
            localDataSource.updateUser(result.data)
        }
        return result
    }

    suspend fun deleteUser(id: Long): NetworkResult<Unit> {
        val result = remoteDataSource.deleteUser(id)
        if (result is NetworkResult.Success) {
            localDataSource.deleteUser(id)
        }
        return result
    }
}

interface UserLocalDataSource {
    suspend fun getUsers(): List<UserDto>
    suspend fun saveUsers(users: List<UserDto>)
    suspend fun updateUser(user: UserDto)
    suspend fun deleteUser(id: Long)
}
