package com.alexstyl.simpleanalytics

import android.app.Activity
import android.app.Application
import android.content.Context
import android.os.Bundle
import androidx.startup.Initializer
import java.lang.ref.WeakReference
import java.util.concurrent.CopyOnWriteArraySet

/** Which of the app's activities are on screen, followed from before the first one starts. */
internal class AppVisibility : Application.ActivityLifecycleCallbacks {
    private val started = mutableSetOf<Activity>()
    @Volatile private var latest: WeakReference<Activity>? = null
    private val listeners = CopyOnWriteArraySet<(Boolean) -> Unit>()

    /** Calls [onChange] with whether the app is on view now, and again whenever that may have changed. */
    fun watch(onChange: (Boolean) -> Unit): AutoCloseable {
        listeners += onChange
        onChange(synchronized(started) { started.isNotEmpty() })
        return AutoCloseable { listeners -= onChange }
    }

    /** The window's size in dp, or null before the app's first activity. Split screen makes it smaller than the screen. */
    fun windowSize(): Viewport? =
        latest?.get()?.resources?.configuration?.let { Viewport(it.screenWidthDp, it.screenHeightDp) }

    override fun onActivityStarted(activity: Activity) = update { started += activity }

    override fun onActivityStopped(activity: Activity) {
        // Rotating the screen replaces the activity with a new one; the app stays on view meanwhile.
        if (activity.isChangingConfigurations) synchronized(started) { started -= activity } else update { started -= activity }
    }

    private fun update(change: () -> Unit) {
        val visible = synchronized(started) { change(); started.isNotEmpty() }
        listeners.forEach { it(visible) }
    }

    override fun onActivityCreated(activity: Activity, savedInstanceState: Bundle?) {
        latest = WeakReference(activity)
    }

    override fun onActivityResumed(activity: Activity) {
        latest = WeakReference(activity)
    }

    override fun onActivityPaused(activity: Activity) = Unit
    override fun onActivitySaveInstanceState(activity: Activity, outState: Bundle) = Unit
    override fun onActivityDestroyed(activity: Activity) = Unit

    companion object {
        /** Null when the app turned off AndroidX Startup, so there's nothing to tell from. */
        @Volatile var current: AppVisibility? = null
    }
}

/** Starts following the app's activities as it launches, so apps don't have to pass a `Context`. */
internal class AppVisibilityInitializer : Initializer<Unit> {
    override fun create(context: Context) {
        val application = context.applicationContext as? Application ?: return
        AppVisibility.current = AppVisibility().also(application::registerActivityLifecycleCallbacks)
    }

    override fun dependencies(): List<Class<out Initializer<*>>> = emptyList()
}
