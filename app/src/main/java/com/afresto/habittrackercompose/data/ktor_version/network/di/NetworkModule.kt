package com.afresto.habittrackercompose.data.ktor_version.network.di

import com.afresto.habittrackercompose.data.ktor_version.network.api.UserApiClient
import com.afresto.habittrackercompose.data.ktor_version.network.api.UserRemoteDataSource
import com.afresto.habittrackercompose.data.ktor_version.network.client.KtorClientConfig
import com.afresto.habittrackercompose.data.ktor_version.network.client.KtorClientFactory
import com.afresto.habittrackercompose.data.ktor_version.network.client.TokenStorage
import com.afresto.habittrackercompose.data.retrofit_version.network.interceptor.TokenProvider
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import io.ktor.client.*
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object KtorNetworkModule {

    @Provides
    @Singleton
    fun provideTokenStorage(tokenProvider: TokenProvider): TokenStorage {
        return object : TokenStorage {
            override fun getAccessToken(): String? = tokenProvider.getAccessToken()
            override fun getRefreshToken(): String? = tokenProvider.getRefreshToken()
            override fun saveTokens(accessToken: String, refreshToken: String) {
                tokenProvider.saveTokens(accessToken, refreshToken)
            }
            override fun clearTokens() {
                tokenProvider.clearTokens()
            }
        }
    }

    @Provides
    @Singleton
    fun provideHttpClient(tokenStorage: TokenStorage): HttpClient {
        return KtorClientFactory.create(
            KtorClientConfig(
                baseUrl = "https://api.example.com/", // Ganti dengan URL asli
                appVersion = "1.0.0",
                isDebug = true,
                tokenStorage = tokenStorage
            )
        )
    }

    @Provides
    @Singleton
    fun provideUserApiClient(client: HttpClient): UserApiClient {
        return UserApiClient(client)
    }

    @Provides
    @Singleton
    fun provideUserRemoteDataSource(apiClient: UserApiClient): UserRemoteDataSource {
        return UserRemoteDataSource(apiClient)
    }
}
