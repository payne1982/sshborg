package com.sshborg.ui.terminal

import com.sshborg.data.terminal.TerminalTransport
import com.sshborg.service.SessionManager
import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * The three ways a terminal's reader reaches the end of its transport.
 *
 * The case that matters is the third one: a session closed from outside, which is what
 * **Disconnect all** in the notification does. A reader that found its session already gone used
 * to be indistinguishable from a reader whose transport had been replaced, and both said nothing
 * — leaving the last frame of a closed session on the screen.
 */
class ReaderEndingTest {

    private class FakeTransport : TerminalTransport {
        override val isConnected = true
        override fun write(data: ByteArray) = Unit
        override fun resize(columns: Int, rows: Int) = Unit
        override suspend fun read(onBytes: (ByteArray, Int) -> Unit) = TerminalTransport.End.CleanExit
        override fun close() = Unit
    }

    private fun session(transport: TerminalTransport?) = SessionManager.ActiveSession(
        id = "session",
        hostId = 1L,
        hostLabel = "host",
        type = SessionManager.SessionType.Shell,
        transport = transport,
    )

    @Test
    fun `a reader still holding the session's transport owns the end`() {
        val transport = FakeTransport()
        assertEquals(ReaderEnding.Ours, ReaderEnding.of(session(transport), transport))
    }

    @Test
    fun `a reader whose transport has been replaced keeps quiet`() {
        val old = FakeTransport()
        val now = FakeTransport()
        assertEquals(ReaderEnding.NotOurs, ReaderEnding.of(session(now), old))
    }

    @Test
    fun `a session gone from the manager was closed from outside`() {
        assertEquals(ReaderEnding.ClosedFromOutside, ReaderEnding.of(null, FakeTransport()))
    }

    @Test
    fun `a session with no transport recorded yet is not this reader's to end`() {
        // Only reachable if a reader somehow ran before the transport was recorded; it must not
        // be read as "closed from outside", which would leave the screen on a live session.
        assertEquals(ReaderEnding.NotOurs, ReaderEnding.of(session(null), FakeTransport()))
    }
}
