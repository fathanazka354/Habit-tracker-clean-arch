package com.afresto.habittrackercompose.data.remote

import com.afresto.habittrackercompose.core.network.NetworkResult
import com.afresto.habittrackercompose.domain.model.User
import kotlinx.coroutines.flow.Flow

interface UserRemoteDataSource {
    fun getUsers(): Flow<NetworkResult<List<User>>>
}
