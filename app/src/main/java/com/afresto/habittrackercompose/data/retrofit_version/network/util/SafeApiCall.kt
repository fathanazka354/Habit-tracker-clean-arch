package com.afresto.habittrackercompose.data.retrofit_version.network.util

import com.afresto.habittrackercompose.core.network.NetworkResult
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import retrofit2.HttpException
import retrofit2.Response
import java.io.IOException
import java.net.SocketTimeoutException
import java.net.UnknownHostException

suspend fun <T> safeApiCall(
    apiCall: suspend () -> Response<T>
): NetworkResult<T> = withContext(Dispatchers.IO) {
    try {
        val response = apiCall()
        handleResponse(response)
    } catch (e: SocketTimeoutException) {
        NetworkResult.Timeout()
    } catch (e: UnknownHostException) {
        NetworkResult.NoInternet()
    } catch (e: IOException) {
        NetworkResult.NoInternet("Periksa koneksi internet kamu")
    } catch (e: HttpException) {
        NetworkResult.Error(
            code    = e.code(),
            message = e.message ?: "HTTP Error"
        )
    } catch (e: Exception) {
        NetworkResult.UnexpectedError(
            message   = e.localizedMessage ?: "Terjadi kesalahan",
            throwable = e
        )
    }
}

private fun <T> handleResponse(response: Response<T>): NetworkResult<T> {
    return if (response.isSuccessful) {
        val body = response.body()
        if (body != null) {
            NetworkResult.Success(body)
        } else {
            NetworkResult.Error(
                code    = response.code(),
                message = "Response body kosong"
            )
        }
    } else {
        val errorBody = response.errorBody()?.string()
        NetworkResult.Error(
            code      = response.code(),
            message   = parseErrorMessage(response.code(), errorBody),
            errorBody = errorBody
        )
    }
}

private fun parseErrorMessage(code: Int, errorBody: String?): String = when (code) {
    400 -> "Request tidak valid"
    401 -> "Sesi kamu habis, silakan login kembali"
    403 -> "Kamu tidak memiliki akses ke resource ini"
    404 -> "Data tidak ditemukan"
    422 -> "Data yang dikirim tidak valid"
    429 -> "Terlalu banyak request, tunggu sebentar"
    500 -> "Server sedang bermasalah, coba lagi nanti"
    else -> errorBody ?: "Error tidak diketahui (code: $code)"
}
