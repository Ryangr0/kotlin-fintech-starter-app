package com.ryangr0.fintechstarter.client.platform

import io.ktor.client.engine.HttpClientEngineFactory
import io.ktor.client.engine.okhttp.OkHttp

actual fun defaultBaseUrl(): String = "http://10.0.2.2:8080"

actual fun platformName(): String = "Android"

actual fun platformHttpEngine(): HttpClientEngineFactory<*> = OkHttp