package com.sshborg.service

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Closing every session from the notification, and who gets told.
 *
 * A screen that reads from its session finds out by itself. The SFTP browser does not: it holds a
 * listing it fetched earlier and asks nothing more until the person touches something, so it has
 * to be told. [SessionManager.closedFromOutside] is that telling, and it says it only for the one
 * close that comes from outside a screen — a screen removing its own session already knows.
 */
class ExternalCloseTest {

    /** Long enough for the collector to be subscribed before anything is emitted. */
    private val warmUp = 150L

    @Test
    fun `disconnect all announces every session it closed`() = runBlocking {
        val manager = SessionManager()
        val shell = manager.create(1L, "one", SessionManager.SessionType.Shell)
        val files = manager.create(2L, "two", SessionManager.SessionType.Sftp)

        val announced = mutableListOf<String>()
        val watcher = launch(Dispatchers.Default) {
            manager.closedFromOutside.collect { announced += it }
        }
        delay(warmUp)

        manager.removeAll()

        withTimeout(2_000) { while (announced.size < 2) delay(5) }
        watcher.cancel()
        assertEquals(listOf(shell, files), announced)
        assertTrue(manager.sessions.value.isEmpty())
    }

    @Test
    fun `a screen closing its own session is not announced to it`() = runBlocking {
        val manager = SessionManager()
        val id = manager.create(1L, "one", SessionManager.SessionType.Sftp)

        val announced = mutableListOf<String>()
        val watcher = launch(Dispatchers.Default) {
            manager.closedFromOutside.collect { announced += it }
        }
        delay(warmUp)

        manager.remove(id)

        delay(warmUp)
        watcher.cancel()
        assertEquals(emptyList<String>(), announced)
    }
}
