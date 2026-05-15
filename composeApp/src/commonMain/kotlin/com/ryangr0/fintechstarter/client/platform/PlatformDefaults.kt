package com.ryangr0.fintechstarter.client.platform

import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

expect fun defaultBaseUrl(): String

expect fun platformName(): String

@OptIn(ExperimentalUuidApi::class)
fun newIdempotencyKey(): String = "${platformName().lowercase()}-${Uuid.random()}"
