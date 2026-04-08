package com.afresto.habittrackercompose.data.ktor_version.network.util

import com.afresto.habittrackercompose.core.network.NetworkResult
import com.afresto.habittrackercompose.data.retrofit_version.network.model.response.BaseResponse
import io.ktor.client.network.sockets.*
import io.ktor.client.plugins.*
import io.ktor.http.*

/**
 * Safe wrapper untuk semua Ktor call.
 */
suspend fun <T> safeKtorCall(
    apiCall: suspend () -> T
): NetworkResult<T> {
    return try {
        val result = apiCall()
        NetworkResult.Success(result)
    } catch (e: ConnectTimeoutException) {
        NetworkResult.Timeout()
    } catch (e: SocketTimeoutException) {
        NetworkResult.Timeout()
    } catch (e: HttpRequestTimeoutException) {
        NetworkResult.Timeout()
    } catch (e: ResponseException) {
        val code    = e.response.status.value
        val message = parseErrorMessage(code)
        NetworkResult.Error(code = code, message = message)
    } catch (e: Exception) {
        val msg = e.message?.lowercase() ?: ""
        if (msg.contains("unable to resolve") ||
            msg.contains("no route to host") ||
            msg.contains("network unreachable") ||
            msg.contains("connection refused")) {
            NetworkResult.NoInternet()
        } else {
            NetworkResult.UnexpectedError(
                message   = e.message ?: "Terjadi kesalahan",
                throwable = e
            )
        }
    }
}

private fun parseErrorMessage(code: Int): String = when (code) {
    400 -> "Request tidak valid"
    401 -> "Sesi kamu habis, silakan login kembali"
    403 -> "Kamu tidak memiliki akses"
    404 -> "Data tidak ditemukan"
    422 -> "Data yang dikirim tidak valid"
    429 -> "Terlalu banyak request, tunggu sebentar"
    500 -> "Server sedang bermasalah"
    502, 503 -> "Server tidak merespon"
    else -> "Error (code: $code)"
}

abstract class BaseRemoteDataSource {

    protected suspend fun <T> executeRequest(
        apiCall: suspend () -> BaseResponse<T>
    ): NetworkResult<T> {
        return when (val result = safeKtorCall(apiCall)) {
            is NetworkResult.Success -> {
                val data = result.data.data
                if (data != null) NetworkResult.Success(data)
                else NetworkResult.UnexpectedError("Data dari server kosong")
            }
            is NetworkResult.Error          -> result
            is NetworkResult.NoInternet     -> result
            is NetworkResult.Timeout        -> result
            is NetworkResult.UnexpectedError -> result
        }
    }

    protected suspend fun <T> executeListRequest(
        apiCall: suspend () -> BaseResponse<List<T>>
    ): NetworkResult<List<T>> {
        return when (val result = safeKtorCall(apiCall)) {
            is NetworkResult.Success -> NetworkResult.Success(result.data.data ?: emptyList())
            is NetworkResult.Error          -> result
            is NetworkResult.NoInternet     -> result
            is NetworkResult.Timeout        -> result
            is NetworkResult.UnexpectedError -> result
        }
    }

    protected suspend fun executeEmptyRequest(
        apiCall: suspend () -> BaseResponse<Unit>
    ): NetworkResult<Unit> {
        return when (val result = safeKtorCall(apiCall)) {
            is NetworkResult.Success        -> NetworkResult.Success(Unit)
            is NetworkResult.Error          -> result
            is NetworkResult.NoInternet     -> result
            is NetworkResult.Timeout        -> result
            is NetworkResult.UnexpectedError -> result
        }
    }
}
