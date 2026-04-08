package com.afresto.habittrackercompose.data.retrofit_version.network.interceptor

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import okhttp3.Interceptor
import okhttp3.Request
import okhttp3.Response
import java.io.IOException

// ── 1. AuthInterceptor ───────────────────────────────────────
/**
 * Otomatis menambahkan Authorization header ke setiap request.
 * Token diambil dari TokenProvider — bisa dari DataStore/SharedPrefs.
 *
 * Kenapa interceptor, bukan manual di tiap @Headers?
 * Karena kalau token berubah (refresh token), cukup update di satu tempat.
 */
class AuthInterceptor(
    private val tokenProvider: TokenProvider
) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val originalRequest = chain.request()

        // Skip auth untuk endpoint yang tidak butuh token (login, register)
        if (originalRequest.header("No-Auth") == "true") {
            return chain.proceed(
                originalRequest.newBuilder()
                    .removeHeader("No-Auth")
                    .build()
            )
        }

        val token = tokenProvider.getAccessToken()
        val authenticatedRequest = if (token != null) {
            originalRequest.newBuilder()
                .header("Authorization", "Bearer $token")
                .build()
        } else {
            originalRequest
        }

        return chain.proceed(authenticatedRequest)
    }
}

// ── 2. TokenRefreshInterceptor ───────────────────────────────
/**
 * Handles token expiry (401 response).
 * Otomatis refresh token dan retry request yang gagal.
 *
 * Penting: ini adalah Authenticator (bukan Interceptor biasa)
 * karena dieksekusi khusus saat response 401.
 */
class TokenRefreshAuthenticator(
    private val tokenProvider: TokenProvider,
    private val onSessionExpired: () -> Unit
) : okhttp3.Authenticator {

    override fun authenticate(route: okhttp3.Route?, response: Response): Request? {
        // Kalau sudah retry dan masih 401 → session expired
        if (response.request.header("Authorization-Retry") != null) {
            onSessionExpired()  // logout user, navigasi ke login
            return null
        }

        // Coba refresh token
        val newToken = tokenProvider.refreshToken()
            ?: run {
                onSessionExpired()
                return null
            }

        // Retry request asli dengan token baru
        return response.request.newBuilder()
            .header("Authorization", "Bearer $newToken")
            .header("Authorization-Retry", "true")
            .build()
    }
}

// ── 3. HeaderInterceptor ─────────────────────────────────────
/**
 * Menambahkan header standar ke semua request:
 * - Accept: application/json
 * - Content-Type: application/json
 * - App-Version: 1.0.0
 * - Platform: android
 */
class HeaderInterceptor(
    private val appVersion: String,
    private val apiKey: String? = null
) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request().newBuilder()
            .header("Accept", "application/json")
            .header("Content-Type", "application/json")
            .header("Platform", "android")
            .header("App-Version", appVersion)
            .apply {
                if (apiKey != null) header("X-Api-Key", apiKey)
            }
            .build()
        return chain.proceed(request)
    }
}

// ── 4. ConnectivityInterceptor ───────────────────────────────
/**
 * Cek koneksi internet SEBELUM request dikirim.
 * Tanpa ini, error koneksi baru ketahuan setelah timeout.
 * Dengan ini, langsung throw IOException → ditangkap safeApiCall.
 */
class ConnectivityInterceptor(
    private val context: Context
) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        if (!isConnected()) {
            throw IOException("Tidak ada koneksi internet")
        }
        return chain.proceed(chain.request())
    }

    private fun isConnected(): Boolean {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE)
                as ConnectivityManager
        val network = cm.activeNetwork ?: return false
        val caps    = cm.getNetworkCapabilities(network) ?: return false
        return caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    }
}

// ── TokenProvider interface ──────────────────────────────────
/**
 * Interface untuk token management.
 * Implementasi bisa pakai DataStore, SharedPreferences, atau EncryptedPrefs.
 */
interface TokenProvider {
    fun getAccessToken(): String?
    fun getRefreshToken(): String?
    fun refreshToken(): String?   // synchronous karena dipanggil dari OkHttp Authenticator
    fun saveTokens(accessToken: String, refreshToken: String)
    fun clearTokens()
}
