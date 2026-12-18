package com.alexstyl.simpleanalytics

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlin.time.Clock
import kotlin.time.Duration.Companion.seconds
import kotlinx.coroutines.test.runTest

class BrowserTest {
    private val sent = mutableListOf<Delivery>()
    private var now = Clock.System.now()

    private fun session() = SimpleAnalytics.Session("app.example.com", userAgent("MyApp", "1.0.0"), currentDevice(), queueStorage = null,
        post = { sent += it; 200 }, clock = { now }, viewport = ::currentViewport)

    @Test fun eventsCarryTheBrowserAndItsSettings() = runTest {
        val session = session()
        session.track("app_opened")
        session.flush()

        val fields = jsonFields(sent.single().body)
        assertTrue(fields.getValue("ua").startsWith("Mozilla/5.0"))
        assertTrue(fields.getValue("timezone").isNotEmpty())
        assertTrue(fields.getValue("language").isNotEmpty())
        assertTrue(fields.getValue("screen_width").toInt() > 0)
        assertTrue(fields.getValue("viewport_width").toInt() > 0)
    }

    @Test fun timeOnPageIsAddedToThePageview() = runTest {
        val session = session()
        session.pageview("/")
        now += 42.seconds
        session.pageview("/settings")
        session.flush()

        assertEquals(listOf(Delivery.Kind.Pageview, Delivery.Kind.Append, Delivery.Kind.Pageview), sent.map { it.kind })
        assertEquals("42", jsonFields(sent[1].body)["duration"])
    }

    @Test fun startingAndStoppingFollowsTheTab() {
        val changes = mutableListOf<Boolean>()
        val watching = watchVisibility { changes += it }
        assertEquals(1, changes.size)
        watching!!.close()
    }
}
