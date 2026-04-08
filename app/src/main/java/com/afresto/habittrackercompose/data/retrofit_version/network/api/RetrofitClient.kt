package com.afresto.habittrackercompose.data.retrofit_version.network.api

import android.content.Context
import com.afresto.habittrackercompose.data.retrofit_version.network.interceptor.AuthInterceptor
import com.afresto.habittrackercompose.data.retrofit_version.network.interceptor.ConnectivityInterceptor
import com.afresto.habittrackercompose.data.retrofit_version.network.interceptor.HeaderInterceptor
import com.afresto.habittrackercompose.data.retrofit_version.network.interceptor.TokenProvider
import com.afresto.habittrackercompose.data.retrofit_version.network.interceptor.TokenRefreshAuthenticator
import com.google.gson.GsonBuilder
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object RetrofitClient {

    private const val CONNECT_TIMEOUT_SEC = 30L
    private const val READ_TIMEOUT_SEC    = 30L
    private const val WRITE_TIMEOUT_SEC   = 30L

    fun create(
        baseUrl: String,
        context: Context,
        tokenProvider: TokenProvider,
        appVersion: String,
        apiKey: String? = null,
        isDebug: Boolean = false,
        onSessionExpired: () -> Unit = {}
    ): Retrofit {
        val okHttpClient = buildOkHttpClient(
            context          = context,
            tokenProvider    = tokenProvider,
            appVersion       = appVersion,
            apiKey           = apiKey,
            isDebug          = isDebug,
            onSessionExpired = onSessionExpired
        )

        val gson = GsonBuilder()
            .setLenient()
            .setDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'")
            .create()

        return Retrofit.Builder()
            .baseUrl(baseUrl)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create(gson))
            .build()
    }

    private fun buildOkHttpClient(
        context: Context,
        tokenProvider: TokenProvider,
        appVersion: String,
        apiKey: String?,
        isDebug: Boolean,
        onSessionExpired: () -> Unit
    ): OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(CONNECT_TIMEOUT_SEC, TimeUnit.SECONDS)
        .readTimeout(READ_TIMEOUT_SEC, TimeUnit.SECONDS)
        .writeTimeout(WRITE_TIMEOUT_SEC, TimeUnit.SECONDS)
        .addInterceptor(ConnectivityInterceptor(context))
        .addInterceptor(HeaderInterceptor(appVersion, apiKey))
        .addInterceptor(AuthInterceptor(tokenProvider))
        .apply { if (isDebug) addInterceptor(buildLoggingInterceptor()) }
        .authenticator(TokenRefreshAuthenticator(tokenProvider, onSessionExpired))
        .build()

    private fun buildLoggingInterceptor() =
        HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        }
}

inline fun <reified T> Retrofit.create(): T = create(T::class.java)
