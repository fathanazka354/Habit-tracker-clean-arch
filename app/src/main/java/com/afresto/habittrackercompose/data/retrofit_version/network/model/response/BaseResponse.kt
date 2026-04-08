package com.afresto.habittrackercompose.data.retrofit_version.network.model.response

import com.google.gson.annotations.SerializedName
import kotlinx.serialization.Serializable
import kotlinx.serialization.SerialName

/**
 * Wrapper response standar dari server.
 * Mendukung Retrofit (Gson) dan Ktor (kotlinx.serialization).
 */
@Serializable
data class BaseResponse<T>(
    @SerializedName("status")  @SerialName("status")  val status: String,
    @SerializedName("message") @SerialName("message") val message: String,
    @SerializedName("data")    @SerialName("data")    val data: T? = null,
    @SerializedName("meta")    @SerialName("meta")    val meta: MetaResponse? = null
)

@Serializable
data class MetaResponse(
    @SerializedName("total")        @SerialName("total")        val total: Int = 0,
    @SerializedName("per_page")     @SerialName("per_page")     val perPage: Int = 0,
    @SerializedName("current_page") @SerialName("current_page") val currentPage: Int = 1,
    @SerializedName("last_page")    @SerialName("last_page")    val lastPage: Int = 1,
    @SerializedName("from")         @SerialName("from")         val from: Int? = null,
    @SerializedName("to")           @SerialName("to")           val to: Int? = null
) {
    val hasNextPage: Boolean get() = currentPage < lastPage
    val hasPreviousPage: Boolean get() = currentPage > 1
}

typealias BaseListResponse<T> = BaseResponse<List<T>>
typealias EmptyResponse = BaseResponse<Unit>
