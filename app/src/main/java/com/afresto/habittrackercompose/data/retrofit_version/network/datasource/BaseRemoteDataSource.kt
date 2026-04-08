package com.afresto.habittrackercompose.data.retrofit_version.network.datasource

import com.afresto.habittrackercompose.core.network.NetworkResult
import com.afresto.habittrackercompose.data.retrofit_version.network.model.response.BaseResponse
import com.afresto.habittrackercompose.data.retrofit_version.network.util.safeApiCall
import retrofit2.Response

abstract class BaseRemoteDataSource {

    protected suspend fun <T> executeRequest(
        apiCall: suspend () -> Response<BaseResponse<T>>
    ): NetworkResult<T> {
        return when (val result = safeApiCall(apiCall)) {
            is NetworkResult.Success -> {
                val data = result.data.data
                if (data != null) NetworkResult.Success(data)
                else NetworkResult.UnexpectedError("Data dari server kosong")
            }
            is NetworkResult.Error -> result
            is NetworkResult.NoInternet -> result
            is NetworkResult.Timeout -> result
            is NetworkResult.UnexpectedError -> result
        }
    }

    protected suspend fun <T> executeListRequest(
        apiCall: suspend () -> Response<BaseResponse<List<T>>>
    ): NetworkResult<List<T>> {
        return when (val result = safeApiCall(apiCall)) {
            is NetworkResult.Success -> NetworkResult.Success(result.data.data ?: emptyList())
            is NetworkResult.Error -> result
            is NetworkResult.NoInternet -> result
            is NetworkResult.Timeout -> result
            is NetworkResult.UnexpectedError -> result
        }
    }

    protected suspend fun executeEmptyRequest(
        apiCall: suspend () -> Response<BaseResponse<Unit>>
    ): NetworkResult<Unit> {
        return when (val result = safeApiCall(apiCall)) {
            is NetworkResult.Success -> NetworkResult.Success(Unit)
            is NetworkResult.Error -> result
            is NetworkResult.NoInternet -> result
            is NetworkResult.Timeout -> result
            is NetworkResult.UnexpectedError -> result
        }
    }

    protected suspend fun <T> executePaginatedRequest(
        apiCall: suspend () -> Response<BaseResponse<List<T>>>
    ): NetworkResult<PaginatedData<T>> {
        return when (val result = safeApiCall(apiCall)) {
            is NetworkResult.Success -> {
                val response = result.data
                NetworkResult.Success(
                    PaginatedData(
                        items = response.data ?: emptyList(),
                        total = response.meta?.total ?: 0,
                        currentPage = response.meta?.currentPage ?: 1,
                        lastPage = response.meta?.lastPage ?: 1,
                        hasNextPage = response.meta?.hasNextPage ?: false
                    )
                )
            }
            is NetworkResult.Error -> result
            is NetworkResult.NoInternet -> result
            is NetworkResult.Timeout -> result
            is NetworkResult.UnexpectedError -> result
        }
    }
}

data class PaginatedData<T>(
    val items: List<T>,
    val total: Int,
    val currentPage: Int,
    val lastPage: Int,
    val hasNextPage: Boolean
)
