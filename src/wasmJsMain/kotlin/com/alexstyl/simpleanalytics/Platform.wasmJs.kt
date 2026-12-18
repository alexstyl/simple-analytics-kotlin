@file:OptIn(ExperimentalWasmJsInterop::class)

package com.alexstyl.simpleanalytics

import io.ktor.client.HttpClient
import io.ktor.client.HttpClientConfig
import io.ktor.client.engine.js.Js
import kotlin.js.ExperimentalWasmJsInterop

internal actual fun currentDevice(): DeviceInfo = DeviceInfo(timezone(), language(), screenWidth(), screenHeight())

/** The browser tab's size. */
internal actual fun currentViewport(): Viewport? = Viewport(windowWidth(), windowHeight())

/** Requests outlive the tab, so the last screen's time on view is still sent when the tab closes. */
internal actual fun httpClient(configure: HttpClientConfig<*>.() -> Unit): HttpClient = HttpClient(Js) {
    configure()
    engine { configureRequest { keepalive = true } }
}

/** Browsers send their own, and some ask the server for permission to send another, which Simple Analytics doesn't give. */
internal actual val setsUserAgent: Boolean = false

internal actual fun watchVisibility(onChange: (Boolean) -> Unit): AutoCloseable? {
    val listener = { onChange(isVisible()) }
    val stop = onVisibilityChange(listener)
    listener()
    return AutoCloseable { stop() }
}

/** Closing a tab hides it first, which already sends the time on view. */
internal actual fun onAppQuit(send: suspend () -> Unit): AutoCloseable? = null

internal actual fun logWarning(message: String, error: Throwable?) = warn(withCause(message, error))

internal actual fun logDebug(message: String, error: Throwable?) = debug(withCause(message, error))

/** The browser's own, so the dashboard shows which browser people use, as for any website. */
internal actual fun userAgent(appName: String, appVersion: String): String = browserUserAgent()

private fun withCause(message: String, error: Throwable?) = if (error == null) message else "$message: $error"

private fun timezone(): String = js("Intl.DateTimeFormat().resolvedOptions().timeZone")

private fun language(): String = js("navigator.language")

private fun screenWidth(): Int = js("screen.width")

private fun screenHeight(): Int = js("screen.height")

private fun windowWidth(): Int = js("window.innerWidth")

private fun windowHeight(): Int = js("window.innerHeight")

private fun browserUserAgent(): String = js("navigator.userAgent")

private fun isVisible(): Boolean = js("document.visibilityState === 'visible'")

private fun onVisibilityChange(listener: () -> Unit): () -> Unit =
    js("""{
        document.addEventListener('visibilitychange', listener);
        return () => document.removeEventListener('visibilitychange', listener);
    }""")

private fun warn(message: String): Unit = js("console.warn(message)")

private fun debug(message: String): Unit = js("console.debug(message)")
