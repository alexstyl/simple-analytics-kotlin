package com.alexstyl.simpleanalytics

import io.ktor.client.HttpClient
import io.ktor.client.HttpClientConfig

internal actual val setsUserAgent: Boolean = true

internal actual fun httpClient(configure: HttpClientConfig<*>.() -> Unit): HttpClient = HttpClient(configure)
