package com.ryangr0.fintechstarter.client.platform

import io.ktor.client.engine.HttpClientEngineFactory
import io.ktor.client.engine.cio.CIO

actual fun defaultBaseUrl(): String = "http://localhost:8080"

actual fun platformName(): String = "Desktop"

actual fun platformHttpEngine(): HttpClientEngineFactory<*> = CIO