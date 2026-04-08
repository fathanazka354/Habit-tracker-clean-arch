package com.afresto.habittrackercompose.data.mapper

import com.afresto.habittrackercompose.domain.model.User
import com.afresto.habittrackercompose.data.retrofit_version.network.api.UserDto as RetrofitUserDto
import com.afresto.habittrackercompose.data.ktor_version.network.api.UserDto as KtorUserDto

fun RetrofitUserDto.toDomain(): User {
    return User(
        id = id,
        name = name,
        email = email,
        phone = phone,
        avatar = avatar,
        createdAt = createdAt
    )
}

fun KtorUserDto.toDomain(): User {
    return User(
        id = id,
        name = name,
        email = email,
        phone = phone,
        avatar = avatar,
        createdAt = createdAt
    )
}
