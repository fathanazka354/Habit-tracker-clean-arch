package com.afresto.habittrackercompose.data.retrofit_version.network.di

import android.content.Context
import com.afresto.habittrackercompose.data.retrofit_version.network.api.RetrofitClient
import com.afresto.habittrackercompose.data.retrofit_version.network.api.UserApiService
import com.afresto.habittrackercompose.data.retrofit_version.network.api.create
import com.afresto.habittrackercompose.data.retrofit_version.network.interceptor.TokenProvider
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import retrofit2.Retrofit
import javax.inject.Named
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

    @Provides
    @Singleton
    fun provideAppConfig(): AppConfig = AppConfig(
        baseUrl = "https://api.example.com/",
        version = "1.0.0",
        isDebug = true
    )

    @Provides
    @Singleton
    fun provideRetrofit(
        @ApplicationContext context: Context,
        tokenProvider: TokenProvider,
        appConfig: AppConfig
    ): Retrofit = RetrofitClient.create(
        baseUrl          = appConfig.baseUrl,
        context          = context,
        tokenProvider    = tokenProvider,
        appVersion       = appConfig.version,
        apiKey           = appConfig.apiKey,
        isDebug          = appConfig.isDebug,
        onSessionExpired = { /* handle logout */ }
    )

    @Provides
    @Singleton
    @Named("payment")
    fun providePaymentRetrofit(
        @ApplicationContext context: Context,
        tokenProvider: TokenProvider,
        appConfig: AppConfig
    ): Retrofit = RetrofitClient.create(
        baseUrl          = appConfig.paymentBaseUrl,
        context          = context,
        tokenProvider    = tokenProvider,
        appVersion       = appConfig.version,
        isDebug          = appConfig.isDebug
    )

    @Provides
    @Singleton
    fun provideUserApiService(retrofit: Retrofit): UserApiService =
        retrofit.create()
}

data class AppConfig(
    val baseUrl: String,
    val paymentBaseUrl: String = "",
    val apiKey: String? = null,
    val version: String,
    val isDebug: Boolean
)
