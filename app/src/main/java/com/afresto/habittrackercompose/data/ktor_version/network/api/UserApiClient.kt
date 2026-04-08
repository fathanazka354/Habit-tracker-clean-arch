package com.afresto.habittrackercompose.data.ktor_version.network.api

import com.afresto.habittrackercompose.core.network.NetworkResult
import com.afresto.habittrackercompose.data.ktor_version.network.util.BaseRemoteDataSource
import com.afresto.habittrackercompose.data.retrofit_version.network.model.response.BaseResponse
import io.ktor.client.*
import io.ktor.client.call.*
import io.ktor.client.request.*
import io.ktor.client.request.forms.*
import io.ktor.http.*
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import javax.inject.Inject

// ── Serializable DTOs (kotlinx.serialization, bukan Gson) ───
@Serializable
data class UserDto(
    val id: Long,
    val name: String,
    val email: String,
    val phone: String? = null,
    val avatar: String? = null,
    @SerialName("created_at") val createdAt: String
)

@Serializable
data class LoginResponse(
    @SerialName("access_token")  val accessToken: String,
    @SerialName("refresh_token") val refreshToken: String,
    @SerialName("expires_in")    val expiresIn: Int,
    val user: UserDto
)

@Serializable
data class LoginRequest(
    val email: String,
    val password: String,
    @SerialName("device_token") val deviceToken: String? = null
)

// ── Ktor API Client ──────────────────────────────────────────
class UserApiClient @Inject constructor(private val client: HttpClient) {

    suspend fun login(
        email: String,
        password: String
    ): BaseResponse<LoginResponse> =
        client.post("auth/login") {
            setBody(LoginRequest(email, password))
        }.body()

    suspend fun logout(): BaseResponse<Unit> =
        client.post("auth/logout").body()

    suspend fun getUsers(
        page: Int = 1,
        perPage: Int = 10,
        search: String? = null
    ): BaseResponse<List<UserDto>> =
        client.get("users") {
            parameter("page", page)
            parameter("per_page", perPage)
            search?.let { parameter("search", it) }
        }.body()

    suspend fun getUserById(id: Long): BaseResponse<UserDto> =
        client.get("users/$id").body()

    suspend fun getCurrentUser(): BaseResponse<UserDto> =
        client.get("users/me").body()

    suspend fun updateUser(
        id: Long,
        name: String?,
        phone: String?
    ): BaseResponse<UserDto> =
        client.put("users/$id") {
            setBody(buildMap {
                name?.let  { put("name",  it) }
                phone?.let { put("phone", it) }
            })
        }.body()

    suspend fun deleteUser(id: Long): BaseResponse<Unit> =
        client.delete("users/$id").body()

    suspend fun uploadAvatar(
        id: Long,
        imageBytes: ByteArray,
        fileName: String
    ): BaseResponse<UserDto> =
        client.submitFormWithBinaryData(
            url       = "users/$id/avatar",
            formData  = formData {
                append("file", imageBytes, Headers.build {
                    append(HttpHeaders.ContentType, "image/jpeg")
                    append(HttpHeaders.ContentDisposition, "filename=$fileName")
                })
            }
        ).body()
}

// ── UserRemoteDataSource Ktor version ───────────────────────
class UserRemoteDataSource @Inject constructor(
    private val apiClient: UserApiClient
) : BaseRemoteDataSource() {

    suspend fun login(email: String, password: String): NetworkResult<LoginResponse> =
        executeRequest { apiClient.login(email, password) }

    suspend fun logout(): NetworkResult<Unit> =
        executeEmptyRequest { apiClient.logout() }

    suspend fun getUsers(
        page: Int = 1,
        perPage: Int = 10,
        search: String? = null
    ): NetworkResult<List<UserDto>> =
        executeListRequest { apiClient.getUsers(page, perPage, search) }

    suspend fun getUserById(id: Long): NetworkResult<UserDto> =
        executeRequest { apiClient.getUserById(id) }

    suspend fun getCurrentUser(): NetworkResult<UserDto> =
        executeRequest { apiClient.getCurrentUser() }

    suspend fun updateUser(
        id: Long,
        name: String?,
        phone: String?
    ): NetworkResult<UserDto> =
        executeRequest { apiClient.updateUser(id, name, phone) }

    suspend fun deleteUser(id: Long): NetworkResult<Unit> =
        executeEmptyRequest { apiClient.deleteUser(id) }
}
