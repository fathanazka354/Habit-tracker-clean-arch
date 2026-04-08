package com.afresto.habittrackercompose.data.retrofit_version.network.api

import com.afresto.habittrackercompose.core.network.NetworkResult
import com.afresto.habittrackercompose.data.retrofit_version.network.datasource.BaseRemoteDataSource
import com.afresto.habittrackercompose.data.retrofit_version.network.datasource.PaginatedData
import com.afresto.habittrackercompose.data.retrofit_version.network.model.response.BaseResponse
import retrofit2.Response
import retrofit2.http.*
import javax.inject.Inject

// ── 1. DTO (Data Transfer Objects) ──────────────────────────
data class UserDto(
    val id: Long,
    val name: String,
    val email: String,
    val phone: String?,
    val avatar: String?,
    val createdAt: String
)

data class LoginResponse(
    val accessToken: String,
    val refreshToken: String,
    val expiresIn: Int,
    val user: UserDto
)

// ── 2. Request models ────────────────────────────────────────
data class LoginRequest(
    val email: String,
    val password: String,
    val deviceToken: String? = null
)

data class UpdateUserRequest(
    val name: String?,
    val phone: String?,
    val avatar: String?
)

// ── 3. ApiService interface (Retrofit) ───────────────────────
interface UserApiService {

    @POST("auth/login")
    @Headers("No-Auth: true")
    suspend fun login(
        @Body request: LoginRequest
    ): Response<BaseResponse<LoginResponse>>

    @POST("auth/logout")
    suspend fun logout(): Response<BaseResponse<Unit>>

    @POST("auth/refresh")
    @Headers("No-Auth: true")
    suspend fun refreshToken(
        @Header("Refresh-Token") refreshToken: String
    ): Response<BaseResponse<LoginResponse>>

    @GET("users")
    suspend fun getUsers(
        @Query("page")     page: Int = 1,
        @Query("per_page") perPage: Int = 10,
        @Query("search")   search: String? = null,
        @Query("sort_by")  sortBy: String? = null
    ): Response<BaseResponse<List<UserDto>>>

    @GET("users/{id}")
    suspend fun getUserById(
        @Path("id") id: Long
    ): Response<BaseResponse<UserDto>>

    @GET("users/me")
    suspend fun getCurrentUser(): Response<BaseResponse<UserDto>>

    @PUT("users/{id}")
    suspend fun updateUser(
        @Path("id")  id: Long,
        @Body request: UpdateUserRequest
    ): Response<BaseResponse<UserDto>>

    @DELETE("users/{id}")
    suspend fun deleteUser(
        @Path("id") id: Long
    ): Response<BaseResponse<Unit>>

    @Multipart
    @POST("users/{id}/avatar")
    suspend fun uploadAvatar(
        @Path("id")      id: Long,
        @Part file: okhttp3.MultipartBody.Part
    ): Response<BaseResponse<UserDto>>
}

// ── 4. RemoteDataSource ──────────────────────────────────────
class UserRemoteDataSource @Inject constructor(
    private val api: UserApiService
) : BaseRemoteDataSource() {

    suspend fun login(email: String, password: String): NetworkResult<LoginResponse> =
        executeRequest { api.login(LoginRequest(email, password)) }

    suspend fun logout(): NetworkResult<Unit> =
        executeEmptyRequest { api.logout() }

    suspend fun getUsers(
        page: Int = 1,
        perPage: Int = 10,
        search: String? = null
    ): NetworkResult<PaginatedData<UserDto>> =
        executePaginatedRequest { api.getUsers(page, perPage, search) }

    suspend fun getUserById(id: Long): NetworkResult<UserDto> =
        executeRequest { api.getUserById(id) }

    suspend fun getCurrentUser(): NetworkResult<UserDto> =
        executeRequest { api.getCurrentUser() }

    suspend fun updateUser(id: Long, name: String?, phone: String?): NetworkResult<UserDto> =
        executeRequest {
            api.updateUser(id, UpdateUserRequest(name, phone, null))
        }

    suspend fun deleteUser(id: Long): NetworkResult<Unit> =
        executeEmptyRequest { api.deleteUser(id) }
}
