package com.afresto.habittrackercompose.data.ktor_version.network.client

import io.ktor.client.*
import io.ktor.client.call.body
import io.ktor.client.plugins.*
import io.ktor.client.plugins.auth.*
import io.ktor.client.plugins.auth.providers.*
import io.ktor.client.plugins.contentnegotiation.*
import io.ktor.client.plugins.logging.*
import io.ktor.client.request.*
import io.ktor.http.*
import io.ktor.serialization.kotlinx.json.*
import kotlinx.serialization.json.Json

object KtorClientFactory {

    fun create(
        config: KtorClientConfig
    ): HttpClient = HttpClient(getEngine()) {

        install(ContentNegotiation) {
            json(Json {
                ignoreUnknownKeys = true
                isLenient          = true
                encodeDefaults     = false
                prettyPrint        = false
            })
        }

        install(DefaultRequest) {
            url(config.baseUrl)
            header(HttpHeaders.ContentType, ContentType.Application.Json)
            header(HttpHeaders.Accept, ContentType.Application.Json)
            header("Platform", getPlatformName())
            header("App-Version", config.appVersion)
            config.apiKey?.let { header("X-Api-Key", it) }
        }

        install(HttpTimeout) {
            connectTimeoutMillis = config.connectTimeoutMs
            requestTimeoutMillis = config.requestTimeoutMs
            socketTimeoutMillis  = config.socketTimeoutMs
        }

        install(Auth) {
            bearer {
                loadTokens {
                    val access  = config.tokenStorage.getAccessToken()
                    val refresh = config.tokenStorage.getRefreshToken()
                    if (access != null && refresh != null) {
                        BearerTokens(access, refresh)
                    } else null
                }

                refreshTokens {
                    val refreshToken = config.tokenStorage.getRefreshToken()
                        ?: run {
                            config.onSessionExpired()
                            return@refreshTokens null
                        }

                    try {
                        val response = client.post("auth/refresh") {
                            markAsRefreshTokenRequest()
                            header("Refresh-Token", refreshToken)
                        }
                        val newTokens = response.body<TokenResponse>()
                        config.tokenStorage.saveTokens(
                            newTokens.accessToken,
                            newTokens.refreshToken
                        )
                        BearerTokens(newTokens.accessToken, newTokens.refreshToken)
                    } catch (e: Exception) {
                        config.onSessionExpired()
                        null
                    }
                }

                sendWithoutRequest { request ->
                    val skipPaths = listOf("auth/login", "auth/register")
                    skipPaths.none { request.url.encodedPath.contains(it) }
                }
            }
        }

        if (config.isDebug) {
            install(Logging) {
                level  = LogLevel.BODY
                logger = Logger.DEFAULT
            }
        }

        install(HttpRequestRetry) {
            retryOnServerErrors(maxRetries = 1)
            exponentialDelay()
        }
    }
}

data class KtorClientConfig(
    val baseUrl: String,
    val appVersion: String,
    val apiKey: String? = null,
    val isDebug: Boolean = false,
    val tokenStorage: TokenStorage,
    val connectTimeoutMs: Long = 30_000L,
    val requestTimeoutMs: Long = 30_000L,
    val socketTimeoutMs: Long  = 30_000L,
    val onSessionExpired: () -> Unit = {}
)

data class TokenResponse(
    val accessToken: String,
    val refreshToken: String
)

interface TokenStorage {
    fun getAccessToken(): String?
    fun getRefreshToken(): String?
    fun saveTokens(accessToken: String, refreshToken: String)
    fun clearTokens()
}
