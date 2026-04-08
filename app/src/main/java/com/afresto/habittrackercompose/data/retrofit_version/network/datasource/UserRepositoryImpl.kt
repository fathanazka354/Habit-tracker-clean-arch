package com.afresto.habittrackercompose.data.retrofit_version.network.datasource

import com.afresto.habittrackercompose.core.network.NetworkResult
import com.afresto.habittrackercompose.data.mapper.toDomain
import com.afresto.habittrackercompose.domain.model.User
import com.afresto.habittrackercompose.domain.repository.UserRepository
import com.afresto.habittrackercompose.data.retrofit_version.network.api.UserRemoteDataSource
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject

class UserRepositoryImpl @Inject constructor(
    private val remoteDataSource: UserRemoteDataSource,
    private val localDataSource: UserLocalDataSource
) : UserRepository {

    override fun getUsers(): Flow<NetworkResult<List<User>>> = flow {
        // Logika cache
        val cached = localDataSource.getUsers()
        if (cached.isNotEmpty()) {
            emit(NetworkResult.Success(cached.map { it.toDomain() }))
        }

        val networkResult = remoteDataSource.getUsers()

        if (networkResult is NetworkResult.Success) {
            localDataSource.saveUsers(networkResult.data.items)
            emit(NetworkResult.Success(networkResult.data.items.map { it.toDomain() }))
        } else {
            // Handle error case
            val errorResult = networkResult as NetworkResult<Nothing>
            if (cached.isEmpty()) {
                emit(errorResult)
            }
        }
    }

    override suspend fun getUserById(id: Long): NetworkResult<User> {
        return remoteDataSource.getUserById(id).map { it.toDomain() }
    }
}
