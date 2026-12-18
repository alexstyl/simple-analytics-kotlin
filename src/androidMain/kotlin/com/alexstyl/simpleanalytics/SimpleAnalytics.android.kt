package com.alexstyl.simpleanalytics

import android.content.res.Resources
import android.os.Build
import java.io.File
import kotlin.time.Duration

/**
 * The same settings as the other `SimpleAnalytics()`, keeping events that can't be sent yet in [queueDirectory], such
 * as your app's `noBackupFilesDir`, so they're sent on the app's next run.
 */
fun SimpleAnalytics(
    hostname: String,
    appName: String,
    appVersion: String,
    queueDirectory: File,
    pings: List<Duration> = emptyList(),
): SimpleAnalytics = SimpleAnalytics(
    hostname, appName, appVersion, AtomicFileQueueStorage(File(queueDirectory, "simple-analytics-$hostname.queue")), pings)

/**
 * `appName/appVersion` followed by the Android version and whether it's a phone or a tablet, in the words browsers use,
 * such as `MyApp/1.0.0 (Linux; Android 16; Mobile)`. It leaves out the device's model.
 */
internal actual fun userAgent(appName: String, appVersion: String): String {
    val form = if (Resources.getSystem().configuration.smallestScreenWidthDp >= 600) "Tablet" else "Mobile"
    return "$appName/$appVersion (Linux; Android ${Build.VERSION.RELEASE}; $form)"
}
