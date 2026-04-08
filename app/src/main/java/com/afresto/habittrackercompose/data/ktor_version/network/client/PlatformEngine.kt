package com.afresto.habittrackercompose.data.ktor_version.network.client

import io.ktor.client.engine.*
import io.ktor.client.engine.okhttp.*

fun getEngine(): HttpClientEngineFactory<*> = OkHttp
fun getPlatformName(): String = "android"
