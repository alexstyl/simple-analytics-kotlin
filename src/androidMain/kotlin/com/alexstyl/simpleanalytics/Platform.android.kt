package com.alexstyl.simpleanalytics

import android.content.res.Resources
import android.util.Log
import java.util.Locale
import java.util.TimeZone

internal actual fun currentViewport(): Viewport? = AppVisibility.current?.windowSize()

private const val Tag = "SimpleAnalytics"

/** The screen size is in dp, which like a browser's pixels doesn't grow with the screen's density. */
internal actual fun currentDevice(): DeviceInfo {
    val screen = Resources.getSystem().displayMetrics
    return DeviceInfo(
        TimeZone.getDefault().id,
        Locale.getDefault().toLanguageTag(),
        (screen.widthPixels / screen.density).toInt(),
        (screen.heightPixels / screen.density).toInt(),
    )
}

internal actual fun logWarning(message: String, error: Throwable?) {
    Log.w(Tag, message, error)
}

internal actual fun logDebug(message: String, error: Throwable?) {
    Log.d(Tag, message, error)
}

internal actual fun watchVisibility(onChange: (Boolean) -> Unit): AutoCloseable? = AppVisibility.current?.watch(onChange)

/** Android ends apps without telling them. The time on view is already sent when the app leaves the screen. */
internal actual fun onAppQuit(send: suspend () -> Unit): AutoCloseable? = null
