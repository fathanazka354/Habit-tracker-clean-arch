package com.afresto.habittrackercompose.data.retrofit_version.network.datasource

import com.afresto.habittrackercompose.data.retrofit_version.network.api.UserDto
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class UserLocalDataSourceImpl @Inject constructor() : UserLocalDataSource {
    private val users = mutableListOf<UserDto>()

    override suspend fun getUsers(): List<UserDto> = users

    override suspend fun saveUsers(users: List<UserDto>) {
        this.users.clear()
        this.users.addAll(users)
    }

    override suspend fun updateUser(user: UserDto) {
        val index = users.indexOfFirst { it.id == user.id }
        if (index != -1) users[index] = user
    }

    override suspend fun deleteUser(id: Long) {
        users.removeAll { it.id == id }
    }
}
