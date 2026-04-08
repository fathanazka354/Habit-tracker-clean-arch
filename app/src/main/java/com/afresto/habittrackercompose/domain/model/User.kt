package com.afresto.habittrackercompose.domain.model

data class User(
    val id: Long,
    val name: String,
    val email: String,
    val phone: String?,
    val avatar: String?,
    val createdAt: String
)
