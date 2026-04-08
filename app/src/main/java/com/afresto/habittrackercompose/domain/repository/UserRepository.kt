package com.afresto.habittrackercompose.domain.repository

import com.afresto.habittrackercompose.core.network.NetworkResult
import com.afresto.habittrackercompose.domain.model.User
import kotlinx.coroutines.flow.Flow

interface UserRepository {
    fun getUsers(): Flow<NetworkResult<List<User>>>
    suspend fun getUserById(id: Long): NetworkResult<User>
}
