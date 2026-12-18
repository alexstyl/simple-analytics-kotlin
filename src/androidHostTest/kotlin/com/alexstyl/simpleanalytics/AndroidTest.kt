package com.alexstyl.simpleanalytics

import android.app.Activity
import android.content.Context
import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class AndroidTest {
    private val context: Context = RuntimeEnvironment.getApplication()

    private fun watched(): List<Boolean> {
        AppVisibilityInitializer().create(context)
        val seen = mutableListOf<Boolean>()
        assertNotNull(watchVisibility { seen += it })
        return seen
    }

    @Test
    fun `the app is on view while an activity is started`() {
        val seen = watched()
        val activity = Robolectric.buildActivity(Activity::class.java).setup()
        activity.pause().stop()
        assertEquals(listOf(false, true, false), seen)
    }

    @Test
    fun `rotating the screen keeps the app on view`() {
        val seen = watched()
        Robolectric.buildActivity(Activity::class.java).setup().recreate()
        assertEquals(setOf(true), seen.drop(1).toSet())
    }

    @Test
    fun `the user agent names the app and the Android version but not the device`() {
        assertEquals("MyApp/1.0.0 (Linux; Android 15; Mobile)", userAgent("MyApp", "1.0.0"))
    }

    @Test
    @Config(qualifiers = "sw800dp")
    fun `the user agent tells tablets from phones`() {
        assertEquals("MyApp/1.0.0 (Linux; Android 15; Tablet)", userAgent("MyApp", "1.0.0"))
    }

    @Test
    @Config(qualifiers = "w400dp-h700dp")
    fun `the window size is known from the first activity on`() {
        watched()
        assertEquals(null, currentViewport())
        Robolectric.buildActivity(Activity::class.java).create()
        assertEquals(Viewport(400, 700), currentViewport())
    }

    @Test
    fun `the screen size is in dp`() {
        val screen = context.resources.displayMetrics
        assertEquals((screen.widthPixels / screen.density).toInt(), currentDevice().screenWidth)
    }

    @Test
    fun `unsent events are kept for the next run`() {
        val file = File(context.noBackupFilesDir, "analytics/app.queue")
        assertEquals(null, AtomicFileQueueStorage(file).read())
        AtomicFileQueueStorage(file).write("first")
        AtomicFileQueueStorage(file).write("first\nsecond")
        assertEquals("first\nsecond", AtomicFileQueueStorage(file).read())
    }
}
