package com.afresto.habittrackercompose.data.retrofit_version.network.util

/**
 * Universal wrapper untuk semua response API.
 */
sealed class NetworkResult<out T> {

    data class Success<T>(val data: T) : NetworkResult<T>()

    data class Error(
        val code: Int,
        val message: String,
        val errorBody: String? = null
    ) : NetworkResult<Nothing>()

    data class NoInternet(
        val message: String = "Tidak ada koneksi internet"
    ) : NetworkResult<Nothing>()

    data class Timeout(
        val message: String = "Koneksi timeout, coba lagi"
    ) : NetworkResult<Nothing>()

    data class UnexpectedError(
        val message: String,
        val throwable: Throwable? = null
    ) : NetworkResult<Nothing>()

    val isSuccess: Boolean get() = this is Success
    val isError: Boolean get() = this !is Success

    fun getOrNull(): T? = (this as? Success)?.data

    fun <R> map(transform: (T) -> R): NetworkResult<R> = when (this) {
        is Success -> Success(transform(data))
        is Error -> this
        is NoInternet -> this
        is Timeout -> this
        is UnexpectedError -> this
    }

    fun onSuccess(block: (T) -> Unit): NetworkResult<T> {
        if (this is Success) block(data)
        return this
    }

    fun onError(block: (NetworkResult<Nothing>) -> Unit): NetworkResult<T> {
        if (this !is Success) block(this as NetworkResult<Nothing>)
        return this
    }
}
