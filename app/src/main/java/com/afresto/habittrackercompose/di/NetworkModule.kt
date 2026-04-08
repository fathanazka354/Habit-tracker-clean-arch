package com.afresto.habittrackercompose.di

import android.content.Context
import com.afresto.habittrackercompose.data.retrofit_version.network.api.UserApiService
import com.afresto.habittrackercompose.data.retrofit_version.network.api.RetrofitClient
import com.afresto.habittrackercompose.data.retrofit_version.network.interceptor.TokenProvider
import com.afresto.habittrackercompose.data.ktor_version.network.client.KtorClientFactory
import com.afresto.habittrackercompose.data.ktor_version.network.client.KtorClientConfig
import com.afresto.habittrackercompose.data.ktor_version.network.client.TokenStorage
import com.afresto.habittrackercompose.data.ktor_version.network.api.UserApiClient
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import io.ktor.client.*
import retrofit2.Retrofit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

    private const val BASE_URL = "https://api.example.com/"

    // --- SHARED CONFIG ---
    @Provides
    @Singleton
    fun provideAppConfig(): AppConfig = AppConfig(
        baseUrl = BASE_URL,
        version = "1.0.0",
        isDebug = true
    )

    // --- RETROFIT SECTION ---
    @Provides
    @Singleton
    fun provideRetrofit(
        @ApplicationContext context: Context,
        tokenProvider: TokenProvider,
        appConfig: AppConfig
    ): Retrofit = RetrofitClient.create(
        baseUrl       = appConfig.baseUrl,
        context       = context,
        tokenProvider = tokenProvider,
        appVersion    = appConfig.version,
        isDebug       = appConfig.isDebug
    )

    @Provides
    @Singleton
    fun provideUserApiService(retrofit: Retrofit): UserApiService =
        retrofit.create(UserApiService::class.java)


    // --- KTOR SECTION ---
    @Provides
    @Singleton
    fun provideTokenStorage(tokenProvider: TokenProvider): TokenStorage = object : TokenStorage {
        override fun getAccessToken(): String? = tokenProvider.getAccessToken()
        override fun getRefreshToken(): String? = tokenProvider.getRefreshToken()
        override fun saveTokens(accessToken: String, refreshToken: String) = tokenProvider.saveTokens(accessToken, refreshToken)
        override fun clearTokens() = tokenProvider.clearTokens()
    }

    @Provides
    @Singleton
    fun provideHttpClient(tokenStorage: TokenStorage, appConfig: AppConfig): HttpClient {
        return KtorClientFactory.create(
            KtorClientConfig(
                baseUrl      = appConfig.baseUrl,
                appVersion   = appConfig.version,
                isDebug      = appConfig.isDebug,
                tokenStorage = tokenStorage
            )
        )
    }

    @Provides
    @Singleton
    fun provideUserApiClient(client: HttpClient): UserApiClient = UserApiClient(client)
}

data class AppConfig(
    val baseUrl: String,
    val version: String,
    val isDebug: Boolean
)
